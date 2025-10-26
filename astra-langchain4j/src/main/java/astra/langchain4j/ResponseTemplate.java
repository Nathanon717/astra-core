package astra.langchain4j;

import java.util.LinkedList;
import java.util.List;

public class ResponseTemplate extends AbstractTemplate {
    private List<String> tokens;

    public ResponseTemplate(String prompt) {
        super(prompt);
    }

    protected void createVariableTable() {
        tokens = new LinkedList<>();
        boolean variable = false;
        StringBuffer tokenBuffer = new StringBuffer();
        for(char ch: prompt.toCharArray()) {
            switch (ch) {
                case '$':
                    if (!variable) variable = true;
                    break;
                case '{':
                    if (variable) {
                        tokens.add(tokenBuffer.toString());
                        tokenBuffer = new StringBuffer();
                    } else {
                        tokenBuffer.append(ch);
                    }
                    break;
                case '}':
                    if (variable) {
                        variables.add(tokenBuffer.toString());
                        tokens.add(tokenBuffer.toString());
                        variable = false;
                        tokenBuffer = new StringBuffer();;
                    }
                    break;
                default:
                    tokenBuffer.append(ch);
            }
        }
        tokens.add(tokenBuffer.toString());
    }

    public boolean inferBindings(String reply) {
        // System.out.println("tokens: " + tokens);
        // System.out.println("reply: " + reply);
        int tokenIndex = 0;
        int beforeIndex = 0;
        int afterIndex = 0;
        while (tokenIndex < tokens.size()) {
            String token = tokens.get(tokenIndex);
            // System.out.println("token: " + token);
            if (variables.contains(token)) {
                String afterToken = tokens.get(++tokenIndex);
                // System.out.println("after token: " + afterToken);
                // System.out.println("part: " + reply.substring(beforeIndex));
                afterIndex = reply.indexOf(afterToken, beforeIndex);

                String value = reply.substring(beforeIndex,afterIndex).trim();
                if (bindings.containsKey(token)) {
                    // System.out.println("Checking: " + bindings.get(token) + "/"+value);
                    if (!bindings.get(token).equals(value)) return false;
                } else {
                    this.addBinding(token, value);
                }
                beforeIndex = afterIndex + afterToken.length();
            } else {
                beforeIndex = reply.indexOf(token, afterIndex) + token.length();
            }

            tokenIndex++;
        }
        return true;
    }
}
