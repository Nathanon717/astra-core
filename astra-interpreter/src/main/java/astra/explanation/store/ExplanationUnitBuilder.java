package astra.explanation.store;

import java.util.List;

import astra.core.Rule;
import astra.learn.LearningProcess;

public abstract class ExplanationUnitBuilder  {
	
    @SuppressWarnings("rawtypes")
    public abstract List<ExplanationUnit> build(LearningProcess l);

    @SuppressWarnings("rawtypes")
    public abstract List<ExplanationUnit> build(Rule r, String source, double score);

}
