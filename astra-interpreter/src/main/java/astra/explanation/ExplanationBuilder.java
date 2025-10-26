package astra.explanation;

import java.util.List;

import astra.explanation.store.ExplanationUnit;

public class ExplanationBuilder {
    
    @SuppressWarnings("rawtypes")
    public Explanation build(List<ExplanationUnit> units) {
        return new Explanation(units);
    }
}
