package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiLearningService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiLearningService {
    private val storySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Playful short story title"),
            "chapter" to Schema.integer(description = "Chapter number 1 to 3"),
            "text" to Schema.string(description = "Short vivid kid-friendly story paragraph (3-4 sentences)"),
            "voicePrompt" to Schema.string(description = "Warm spoken line inviting the child to pick a choice"),
            "visualScene" to Schema.enumeration(
                values = VisualScene.entries.map { it.name },
                description = "Background illustration theme matching this scene"
            ),
            "funWord" to Schema.string(description = "One fun vocabulary word from the story"),
            "funWordMeaning" to Schema.string(description = "Simple kid-friendly meaning in under 10 words"),
            "choices" to Schema.array(
                items = Schema.string(),
                description = "2 or 3 short playful choices for what happens next (empty if isEnding is true)"
            ),
            "isEnding" to Schema.boolean(description = "True on chapter 3 concluding the story happily")
        )
    )

    private val moderationSchema = Schema.obj(
        properties = mapOf(
            "approved" to Schema.boolean(description = "True if kind, age-appropriate, and contains no personal info"),
            "friendlyMessage" to Schema.string(description = "Short warm encouragement or gentle suggestion if not approved")
        )
    )

    private val chatSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Warm, playful, kid-safe explanation in 2-3 short sentences"),
            "visualScene" to Schema.enumeration(
                values = VisualScene.entries.map { it.name },
                description = "Best matching visual learning scene"
            ),
            "keyFact" to Schema.string(description = "One tiny memorable fact or visual takeaway under 12 words")
        )
    )

    private fun createStoryModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "You are a gentle, joyful children's storybook writer for ages 5 to 9. " +
                        "Write cozy, safe, imaginative 3-chapter interactive stories guided by friendly animal characters. " +
                        "Always keep content strictly wholesome, cheerful, and easy to read aloud."
                )
            }
        )

    private fun createChatModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chatSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "You are a friendly animal learning buddy in a children's app (ages 5-9). " +
                        "Respond with short, cheerful, vivid explanations using simple words, wonder, and encouragement. " +
                        "Never ask for personal information."
                )
            }
        )

    private fun createModerationModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = moderationSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "You are a strict child-safety moderator for a kids achievement clubhouse (ages 5-9). " +
                        "Approve ONLY kind, positive, safe messages about reading, learning, pets, badges, or encouragement. " +
                        "Reject anything unkind, rude, scary, inappropriate, spammy, or containing personal details " +
                        "(real address, phone number, email, school name, social media handle, full name)."
                )
            }
        )

    private val primaryStoryModel by lazy { createStoryModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackStoryModel by lazy { createStoryModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryModerationModel by lazy { createModerationModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }
    private val fallbackModerationModel by lazy { createModerationModel(PRIMARY_MODEL, ThinkingLevel.LOW) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateStoryChapter(
        guide: AnimalGuide,
        topic: String,
        chapter: Int,
        previousSummary: String,
        chosenOption: String?,
        childAge: Int = 0,
        childName: String = ""
    ): StoryScene {
        val prompt = buildString {
            append("Character guide: ${guide.displayName}, a ${guide.personality}. ")
            if (childAge in 3..12) {
                append("Audience: a $childAge-year-old child (${readingLevelLabelForAge(childAge)} level — match vocabulary and sentence length to age $childAge). ")
            }
            if (childName.isNotBlank()) {
                append("Reader's name is ${childName.take(20)}. ")
            }
            append("Story topic: '$topic'. ")
            append("Write chapter $chapter of 3. ")
            if (chapter == 1) {
                append("Introduce the magical setting and present 3 playful choices. isEnding must be false.")
            } else if (chapter == 2) {
                append("Earlier: $previousSummary. The reader chose: '$chosenOption'. Continue with a gentle discovery and 2 playful choices. isEnding must be false.")
            } else {
                append("Earlier: $previousSummary. The reader chose: '$chosenOption'. Finish the story happily and proudly! choices must be empty. isEnding must be true.")
            }
        }

        val rawJson = runWithFallback(primaryStoryModel, fallbackStoryModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) throw IllegalStateException("The storybook returned an empty page.")
        val json = JSONObject(rawJson)
        val choicesArr = json.optJSONArray("choices")
        val choices = buildList {
            if (choicesArr != null) {
                for (i in 0 until choicesArr.length()) {
                    val value = choicesArr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }
        val ending = json.optBoolean("isEnding", chapter >= 3)
        return StoryScene(
            title = json.optString("title", topic),
            chapter = json.optInt("chapter", chapter).coerceIn(1, 3),
            text = json.optString("text", ""),
            voicePrompt = json.optString("voicePrompt", "What should we do next?"),
            visualScene = VisualScene.fromRaw(json.optString("visualScene", guide.defaultScene.name)),
            funWord = json.optString("funWord", "Wonder"),
            funWordMeaning = json.optString("funWordMeaning", "A happy surprise!"),
            choices = if (ending) emptyList() else choices.take(3),
            isEnding = ending
        )
    }

    suspend fun sendGuideChat(
        guide: AnimalGuide,
        history: List<Content>,
        userQuestion: String,
        childAge: Int = 0,
        childName: String = ""
    ): ChatMessage {
        val audience = buildString {
            if (childAge in 3..12) append("You are talking to a $childAge-year-old child. ")
            if (childName.isNotBlank()) append("Their name is ${childName.take(20)}. ")
        }
        val prompt = "Stay in character as ${guide.displayName} (${guide.personality}). " +
            audience + "Child asked: $userQuestion"

        val rawJson = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) throw IllegalStateException("${guide.displayName} stayed quiet. Try asking again!")
        val json = JSONObject(rawJson)
        return ChatMessage(
            id = "ai_${System.currentTimeMillis()}",
            isFromGuide = true,
            text = json.optString("reply", "What a great question!"),
            visualScene = VisualScene.fromRaw(json.optString("visualScene", guide.defaultScene.name)),
            keyFact = json.optString("keyFact", "")
        )
    }

    suspend fun moderateClubhousePost(text: String): ModerationResult {
        localKidSafetyCheck(text)?.let { return it }

        val rawJson = runWithFallback(primaryModerationModel, fallbackModerationModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream("Check this kid's clubhouse message: \"$text\"").collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            return ModerationResult(false, "Please try posting again in a moment.")
        }
        val json = JSONObject(rawJson)
        return ModerationResult(
            approved = json.optBoolean("approved", false),
            friendlyMessage = json.optString(
                "friendlyMessage",
                if (json.optBoolean("approved", false)) "Kind and safe!" else "Let's try saying that in a kinder, safer way!"
            )
        )
    }
}
