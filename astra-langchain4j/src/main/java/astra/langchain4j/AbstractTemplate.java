package astra.langchain4j;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import astra.core.Agent;

public class AbstractTemplate implements Template {
    protected String prompt;
    protected Set<String> variables = new HashSet<>();
    protected Map<String, String> bindings = new HashMap<>();

    public AbstractTemplate(String prompt) {
        this.prompt = prompt;

        createVariableTable();
    }

    protected void createVariableTable() {
        StringBuffer tokenBuffer = null;
        boolean variable = false;
        for(char ch: prompt.toCharArray()) {
            switch (ch) {
                case '$':
                    if (!variable) variable = true;
                    break;
                case '{':
                    if (variable) {
                        tokenBuffer = new StringBuffer();
                    } else {
                        if (tokenBuffer != null) tokenBuffer.append(ch);
                    }
                    break;
                case '}':
                    if (variable) {
                        variables.add(tokenBuffer.toString());
                        variable = false;
                        tokenBuffer = null;
                    }
                default:
                    if (tokenBuffer != null) tokenBuffer.append(ch);
            }
        }
    }

    public boolean hasVariables() {
        return variables.size() > bindings.size();
    }

    public boolean addBinding(String variable, String value) {
        if (!variables.contains(variable)) {
            // System.out.println("Skipping: " + variable);
            return false;
        }

        bindings.put(variable, value);
        // System.out.println("Added: " + variable + "=" + value);
        return true;
    }

    public void reset() {
        bindings.clear();
    }

    public String toString() {
        StringBuffer tokenBuffer = null;
        StringBuffer textBuffer = new StringBuffer();
        boolean variable = false;
        for(char ch: prompt.toCharArray()) {
            switch (ch) {
                case '$':
                    if (!variable) variable = true;
                    break;
                case '{':
                    if (variable) {
                        tokenBuffer = new StringBuffer();
                    } else {
                        if (tokenBuffer == null) {
                            textBuffer.append(ch);
                        } else {
                            tokenBuffer.append(ch);
                        }
                    }
                    break;
                case '}':
                    if (variable) {
                        String token = tokenBuffer.toString();
                        textBuffer.append(bindings.containsKey(token)?bindings.get(token):"{"+token+"}");
                        tokenBuffer = null;
                        variable = false;
                    }
                    break;
                default:
                    if (tokenBuffer == null) {
                        textBuffer.append(ch);
                    } else {
                        tokenBuffer.append(ch);
                    }
            }
        }

        return textBuffer.toString();        
    }

    public String getBinding(String variable) {
        return bindings.get(variable);
    }

    public String toMessage(Agent agent) {
        return toString();
    }
}
