package astra.langchain4j;

import astra.core.Module;
import astra.term.Funct;
import astra.term.ListTerm;
import astra.term.Primitive;
import astra.term.Term;

public class Templater extends Module {
    @TERM
    public CompositeTemplate createCompositeTemplate() {
        return new CompositeTemplate();
    }

    @ACTION
    public boolean addTemplate(CompositeTemplate compositeTemplate, Template template) {
        compositeTemplate.addTemplate(template);
        return true;
    }

    @TERM
    public PromptTemplate createPromptTemplate(String prompt) {
        return new PromptTemplate(prompt);
    }

    @TERM
    public String toString(PromptTemplate template) {
        return template.toString();
    }

    @ACTION
    public boolean addBinding(Template template, String variable, String value) {
        return template.addBinding(variable, value);
    }

    @SuppressWarnings("unchecked")
    @ACTION
    public boolean addBinding(PromptTemplate template, Funct function) {
        // Assumes function is of the form <name>(<value>) and <value> is a string.
        return template.addBinding(function.functor(), ((Primitive<String>) function.getTerm(0)).value());
    }

    @ACTION
    public boolean reset(Template template) {
        template.reset();
        return true;
    }

    @TERM
    public ResponseTemplate createResponseTemplate(String prompt) {
        return new ResponseTemplate(prompt);
    }

    @TERM
    public String toString(ResponseTemplate template) {
        return template.toString();
    }

    @TERM
    public String toString(ResponseTemplate template, ListTerm memory) {
        StringBuffer buf = new StringBuffer();
        for (Term item : memory) {
            if (Primitive.class.isInstance(item)) {
                buf.append(((Primitive<?>)item).value().toString());
            } else {
                buf.append(item.toString());
            }
            buf.append("\n");
        }
        buf.append(template);
        return buf.toString();
    }

    @ACTION
    public boolean inferBindings(ResponseTemplate template, String reply) {
        return template.inferBindings(reply);
    }

    @TERM
    public String getBinding(ResponseTemplate template, String variable) {
        return template.getBinding(variable);
    }
}
