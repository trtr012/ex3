package ast;

import types.*;

public class AstExpVarSubscript extends AstExpVar
{
	public AstExpVar var;
	public AstExp subscript;
	public int line;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpVarSubscript(AstExpVar var, AstExp subscript, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== var -> var [ exp ]\n");
		this.var = var;
		this.subscript = subscript;
		this.line = line;
	}

	/*****************************************************/
	/* The printing message for a subscript var AST node */
	/*****************************************************/
	public void printMe()
	{
		/*************************************/
		/* AST NODE TYPE = AST SUBSCRIPT VAR */
		/*************************************/
		System.out.print("AST NODE SUBSCRIPT VAR\n");

		/****************************************/
		/* RECURSIVELY PRINT VAR + SUBSRIPT ... */
		/****************************************/
		if (var != null) var.printMe();
		if (subscript != null) subscript.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "SUBSCRIPT VAR");
		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
		if (subscript != null) AstGraphviz.getInstance().logEdge(serialNumber, subscript.serialNumber);
	}

	public Type semantMe()
	{
		Type arrayType = var == null ? null : var.semantMe();
		if (!(arrayType instanceof TypeArray) || subscript == null
			|| subscript.semantMe() != TypeInt.getInstance())
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		Integer constantIndex;
		try
		{
			constantIndex = subscript.constantIntValue();
		}
		catch (ArithmeticException e)
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		if (constantIndex != null && constantIndex < 0)
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		return ((TypeArray) arrayType).innerType;
	}
}
