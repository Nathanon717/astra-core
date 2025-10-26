package astra.langchain4j;

import astra.core.Agent;

public interface Template {
    String toMessage(Agent agent);
    boolean addBinding(String variable, String value);
    void reset();
    boolean hasVariables();
}
