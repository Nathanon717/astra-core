package astra.explanation;

import java.util.List;

import astra.explanation.store.ExplanationUnit;

public class Explanation {
    
    @SuppressWarnings("rawtypes")
    List<ExplanationUnit> units;

    public Explanation(@SuppressWarnings("rawtypes") List<ExplanationUnit> units) {
        this.units = units;
    }

    @SuppressWarnings("rawtypes")
    public List<ExplanationUnit> getUnits() {
        return units;
    }

    /*
     * 
     */
    @Override
    public String toString() {
        String retval = "";
        boolean first = true;
        for (@SuppressWarnings("rawtypes") ExplanationUnit eu : units) {
            if (first) {
                first = false;
            } else {
                retval += "\n";
            }
            retval += eu.toString();
        }
        return retval;
    }
}
