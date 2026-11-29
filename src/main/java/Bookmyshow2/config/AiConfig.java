package Bookmyshow2.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Central resolution of the AI provider used by Nova (chat + speech-to-text).
 *
 * <p>Both providers speak the same OpenAI-shaped wire protocol, so only the
 * base URL and the model ids differ. The provider is chosen from the shape of
 * the key that is actually configured:
 *
 * <ul>
 *   <li>a Groq key (prefix {@code gsk_}) &rarr; api.groq.com, gpt-oss-120b /
 *       whisper-large-v3</li>
 *   <li>anything else &rarr; api.openai.com, gpt-4o-mini / whisper-1</li>
 * </ul>
 *
 * <p>{@code GROQ_API_KEY} wins when both are set. Because the key shape alone
 * selects the provider, switching Nova between OpenAI and Groq is a one-value
 * change in the deployment environment — no code edit and no redeploy of a
 * different branch.
 */
@Component
public class AiConfig {

    @Value("${groq.api.key:}")
    private String groqKey;

    @Value("${openai.api.key:}")
    private String openaiKey;

    /** The key actually in use, or "" when neither is configured. */
    public String getApiKey() {
        if (groqKey != null && !groqKey.isBlank()) return groqKey.trim();
        return openaiKey == null ? "" : openaiKey.trim();
    }

    public boolean isConfigured() {
        return !getApiKey().isBlank();
    }

    public boolean isGroq() {
        return getApiKey().startsWith("gsk_");
    }

    public String chatUrl() {
        return isGroq()
                ? "https://api.groq.com/openai/v1/chat/completions"
                : "https://api.openai.com/v1/chat/completions";
    }

    public String transcriptionUrl() {
        return isGroq()
                ? "https://api.groq.com/openai/v1/audio/transcriptions"
                : "https://api.openai.com/v1/audio/transcriptions";
    }

    public String chatModel() {
        return isGroq() ? "openai/gpt-oss-120b" : "gpt-4o-mini";
    }

    public String whisperModel() {
        return isGroq() ? "whisper-large-v3" : "whisper-1";
    }

    /** Human-readable provider label for the UI status line. */
    public String label() {
        if (!isConfigured()) return "AI offline";
        return isGroq() ? "gpt-oss-120b + Whisper v3" : "GPT-4o + Whisper";
    }
}
