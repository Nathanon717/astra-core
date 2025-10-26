package astra.langchain4j;

import java.util.LinkedList;
import java.util.List;

import astra.core.Agent;

public class CompositeTemplate implements Template {
    List<Template> templates = new LinkedList<>();
    
    public void addTemplate(Template template) {
        templates.add(template);
    }

    public boolean addBinding(String variable, String value) {
        boolean added = false;
        for (Template template : templates) {
            if (template.addBinding(variable, value)) {
                added = true;
            }
        }
        return added;
    }

    public void reset() {
        for (Template template : templates) {
            template.reset();
        }
    }

    @Override
    public boolean hasVariables() {
        for (Template template : templates) {
            if (template.hasVariables()) return true;
        }
        return false;
    }


    public String toMessage(Agent agent) {
        StringBuffer buf = new StringBuffer();
        for (Template template : templates) {
            buf.append(template.toMessage(agent)).append("\n");
        }
        return buf.toString();
    }
    
}
