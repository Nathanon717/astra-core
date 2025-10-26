package astra.langchain4j;

import astra.core.Module;
import astra.formula.Predicate;
import astra.term.Funct;

public class BelRAG extends Module {
    @TERM
    public RAGTemplate createRAGTemplate() {
        return new RAGTemplate();
    }

    @TERM
    public RAGTemplate createRAGTemplate(String message) {
        return new RAGTemplate(message);
    }

    @ACTION
    public boolean addInput(RAGTemplate model, Funct funct, String description) {
        model.addTemplate(new RAGInput(toPredicate(funct), description));
        return true;
    }

    private Predicate toPredicate(Funct funct) {
        return new Predicate(funct.functor(), funct.terms());
    }
}
