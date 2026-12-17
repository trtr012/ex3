package ast;

import symboltable.SymbolTable;
import types.Type;
import types.TypeClass;

public class AstExpNewClass extends AstExp
{
	public String typeName;
	public int line;

	public AstExpNewClass(String typeName, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.typeName = typeName;
		this.line = line;
	}

	public void printMe()
	{
		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("NEW CLASS\n%s", typeName));
	}

	public Type semantMe()
	{
		Type type = SymbolTable.getInstance().findInGlobal(typeName);
		if (!(type instanceof TypeClass))
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		return type;
	}
}
