package ast;

import symboltable.SymbolTable;
import types.*;

public class AstExpNewArray extends AstExp
{
	public String elementTypeName;
	public AstExp size;
	public int line;

	public AstExpNewArray(String elementTypeName, AstExp size, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.elementTypeName = elementTypeName;
		this.size = size;
		this.line = line;
	}

	public void printMe()
	{
		System.out.format("NEW ARRAY(%s)\n", elementTypeName);
		if (size != null) size.printMe();
		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("NEW ARRAY\n%s", elementTypeName));
		if (size != null) AstGraphviz.getInstance().logEdge(serialNumber, size.serialNumber);
	}

	public Type semantMe()
	{
		Type elementType = SymbolTable.getInstance().findInGlobal(elementTypeName);
		if (!TypeCompatibility.isValueType(elementType)
			|| size == null || size.semantMe() != TypeInt.getInstance())
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		Integer constantSize;
		try
		{
			constantSize = size.constantIntValue();
		}
		catch (ArithmeticException e)
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		if (constantSize != null && constantSize <= 0)
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		return TypeArray.allocation(elementType);
	}
}
