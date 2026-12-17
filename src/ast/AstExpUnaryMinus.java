package ast;

import types.Type;
import types.TypeInt;

public class AstExpUnaryMinus extends AstExp
{
	public AstExp exp;
	public int line;

	public AstExpUnaryMinus(AstExp exp, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.exp = exp;
		this.line = line;
	}

	public void printMe()
	{
		if (exp != null) exp.printMe();
		AstGraphviz.getInstance().logNode(serialNumber, "UNARY MINUS");
		if (exp != null) AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
	}

	public Type semantMe()
	{
		if (exp == null || exp.semantMe() != TypeInt.getInstance())
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		return TypeInt.getInstance();
	}

	public Integer constantIntValue()
	{
		Integer value = exp == null ? null : exp.constantIntValue();
		return value == null ? null : -value;
	}
}
