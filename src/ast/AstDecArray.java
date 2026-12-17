package ast;

import symboltable.SymbolTable;
import types.*;

public class AstDecArray extends AstDec
{
	public String elementTypeName;
	public int line;

	public AstDecArray(String name, String elementTypeName, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.elementTypeName = elementTypeName;
		this.line = line;
	}

	public void printMe()
	{
		System.out.format("ARRAY DEC(%s):%s[]\n", name, elementTypeName);
		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("ARRAY\n%s:%s[]", name, elementTypeName));
	}

	public Type semantMe()
	{
		SymbolTable symbols = SymbolTable.getInstance();
		Type elementType = symbols.findInGlobal(elementTypeName);

		//check that the element type is a value type (not void, function...)
		if (!TypeCompatibility.isValueType(elementType))  throw new IllegalStateException(String.valueOf(line));

		//enter the array type into the symbol table
		TypeArray arrayType = new TypeArray(name, elementType);
		if (symbols.enterType(name, arrayType))
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		return arrayType;
	}
}
