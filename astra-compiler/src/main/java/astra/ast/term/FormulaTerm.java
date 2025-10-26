package astra.ast.term;

import astra.ast.core.AbstractElement;
import astra.ast.core.IElementVisitor;
import astra.ast.core.IFormula;
import astra.ast.core.ITerm;
import astra.ast.core.IType;
import astra.ast.core.ParseException;
import astra.ast.core.Token;

public class FormulaTerm extends AbstractElement implements ITerm {
	
	IFormula value;
	IType type;
	
	public FormulaTerm(IFormula value, IType type, Token start, Token end, String source) {
		super(start, end, source);
		this.value = value;
		this.type = type;
	}

	public Object accept(IElementVisitor visitor, Object data) throws ParseException {
		return visitor.visit(this, data);
	}

	public IType type() {
		return type;
	}

	public String toString() {
		return value.toString();
	}

	public IFormula value() {
		return value;
	}
}
