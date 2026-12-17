package ast;

import types.Type;

public class AstExpNil extends AstExp
{
	public AstExpNil()
	{
		serialNumber = AstNodeSerialNumber.getFresh();
	}

	public void printMe()
	{
		AstGraphviz.getInstance().logNode(serialNumber, "NIL");
	}

	public Type semantMe()
	{
		return null;
	}
}
