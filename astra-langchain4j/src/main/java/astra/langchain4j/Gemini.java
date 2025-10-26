package astra.langchain4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import astra.core.ActionParam;
import astra.core.Module;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

public class Gemini extends Module {
    public static final String DEFAULT_MODEL = "gemini-1.5-flash";
    private String apiKey;
    private String modelName;
    private ChatModel model;

    public Gemini() {
    }

    public Gemini(String apiKey) {
        this(apiKey, DEFAULT_MODEL);
    }

    public Gemini(String apiKey, String modelName) {
        this.apiKey = apiKey;
        this.modelName = modelName;
        model = GoogleAiGeminiChatModel.builder()
            .apiKey(this.apiKey)
            .modelName(this.modelName)
            .build();
    }

    @ACTION
    public boolean loadApiKeyFromEnv(String key) {
        apiKey = System.getenv(key);
        return apiKey != null;
    }

    @ACTION
    public boolean setApiKey(String apiKey) {
        this.apiKey = apiKey;
        return true;
    }

    @ACTION
    public boolean loadApiKeyFromFile(String file) {
        try {
            apiKey = Files.readAllLines(Paths.get(file)).get(0);
        } catch (IOException e) {
            System.out.println("Failed to read file: " + file);
            return false;
        }
        return apiKey != null;
    }

    @ACTION 
    public boolean initialize() {
        return initialize(DEFAULT_MODEL);
    }

    @ACTION 
    public boolean initialize(String modelName) {
        this.modelName = modelName;
        model = GoogleAiGeminiChatModel.builder()
            .apiKey(this.apiKey)
            .modelName(this.modelName)
            .build();
        return true;
    }

    @ACTION
    public boolean chat(String text, ActionParam<String> response) {
        if (model == null) return false;
        response.set(model.chat(text));
        return true;
    }

    @ACTION
    public boolean chat(Template template, ActionParam<String> response) {
        if (model == null) return false;
        if (template.hasVariables()) return false;
        response.set(model.chat(template.toMessage(agent)));
        return true;
    }
}