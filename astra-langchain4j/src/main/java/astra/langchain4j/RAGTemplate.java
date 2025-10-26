package astra.langchain4j;

import java.util.LinkedList;
import java.util.List;

import astra.core.Agent;

public class RAGTemplate implements Template {
    private String message;
    private List<RAGInput> templates = new LinkedList<>();

    public RAGTemplate(String message) { this.message = message; }
    public RAGTemplate() { }
    
    public void addTemplate(RAGInput template) { templates.add(template); }
    @Override public boolean addBinding(String variable, String value) { return false; }
    @Override public void reset() {}
    @Override public boolean hasVariables() { return false; }

    @Override
    public String toMessage(Agent agent) {
        StringBuffer buf = new StringBuffer();
        if (message != null) buf.append(message).append("\n");
        for (RAGInput template : templates) {
            for(String input : template.generate(agent)) {
                buf.append(input).append("\n");
            }
        }
        return buf.toString();
    }
}
