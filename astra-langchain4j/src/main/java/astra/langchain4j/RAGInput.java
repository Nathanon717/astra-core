package astra.langchain4j;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import astra.core.Agent;
import astra.formula.Predicate;
import astra.reasoner.util.VariableVisitor;
import astra.term.Primitive;
import astra.term.Term;
import astra.term.Variable;

public class RAGInput extends AbstractTemplate {
    private Predicate predicate;

    public RAGInput(Predicate predicate, String prompt) {
        super(prompt);
        this.predicate = predicate;
    }

    public List<String> generate(Agent agent) {
        List<String> inputs = new LinkedList<>();
        
        // Extract variables from Prediate...
        VariableVisitor visitor = new VariableVisitor();
        predicate.accept(visitor);
        Set<Variable> variables = visitor.variables();

        // Query beliefs and get bindings...
        List<Map<Integer, Term>> bindings = agent.queryAll(predicate);
        if (bindings != null) {
            for(Map<Integer, Term> binding: bindings) {
                reset();

                for (Variable variable : variables) {
                    Term term = binding.get(variable.id());

                    if (Primitive.class.isInstance(term)) {
                        addBinding(variable.identifier(), ((Primitive<?>) term).value().toString());
                    } else {
                        addBinding(variable.identifier(), term.toString());
                    }
                }
                inputs.add(toString());
            }
        }
        return inputs;
    }

    public boolean addBinding(String variable, String value) {
        return false;
    }

    public String toMessage(Agent agent) {
        StringBuffer buf = new StringBuffer();
        for (String input : generate(agent)) {
            buf.append(input).append("\n");
        }
        return buf.toString();
    }
}
