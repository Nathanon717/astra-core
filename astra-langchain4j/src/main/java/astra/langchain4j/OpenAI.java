package astra.langchain4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import astra.core.ActionParam;
import astra.core.Module;
import astra.term.Funct;
import astra.term.ListTerm;
import astra.term.Primitive;
import astra.term.Term;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel.OpenAiChatModelBuilder;

public class OpenAI extends Module {
    public static final String DEFAULT_MODEL = "gpt-4o-mini";
    public static final ListTerm NO_PARAMS = new ListTerm();
    private String apiKey;
    private String modelName;
    private OpenAiChatModel model;

    public OpenAI() {
    }

    public OpenAI(String apiKey) {
        this(apiKey, DEFAULT_MODEL);
    }

    public OpenAI(String apiKey, String modelName) {
        this.apiKey = apiKey;
        this.modelName = modelName;
        model = OpenAiChatModel.builder()
            .apiKey(this.apiKey)
            .modelName(this.modelName)
            .build();
    }

    @ACTION
    public boolean initializeWithDemoApiKey() {
        this.apiKey = "demo";
        this.modelName = DEFAULT_MODEL;
        model = OpenAiChatModel.builder()
            .baseUrl("http://langchain4j.dev/demo/openai/v1")
            .apiKey(this.apiKey)
            .modelName(this.modelName)
            .build();
        return true;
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
        return initialize(DEFAULT_MODEL, NO_PARAMS);
    }

    @ACTION 
    public boolean initialize(ListTerm params) {
        return initialize(DEFAULT_MODEL, params);
    }

    @ACTION 
    public boolean initialize(String modelName) {
        return initialize(modelName, NO_PARAMS);
    }

    @SuppressWarnings("rawtypes")
    @ACTION 
    public boolean initialize(String modelName, ListTerm params) {
        this.modelName = modelName;
        OpenAiChatModelBuilder builder = OpenAiChatModel.builder()
            .apiKey(this.apiKey)
            .modelName(this.modelName);

        for (Term term : params) {
            if (!Funct.class.isInstance(term)) {
                return false;
            }
            Funct param = (Funct) term;
            if (param.functor().equals("temperature")) {
                builder.temperature(Double.parseDouble(((Primitive) param.termAt(0)).value().toString()));
            } else if (param.functor().equals("topP")) {
                builder.topP(Double.parseDouble(((Primitive) param.termAt(0)).value().toString()));
            }
        }
        model = builder.build();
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