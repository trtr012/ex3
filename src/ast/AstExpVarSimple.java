package ast;

import types.*;
import symboltable.*;

public class AstExpVarSimple extends AstExpVar
{
	/************************/
	/* simple variable name */
	/************************/
	public String name;
	public int line;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpVarSimple(String name)
	{
		this(name, 0);
	}

	public AstExpVarSimple(String name, int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		System.out.format("====================== var -> ID( %s )\n",name);
		this.name = name;
		this.line = line;
	}

	/**************************************************/
	/* The printing message for a simple var AST node */
	/**************************************************/
	public void printMe()
	{
		/**********************************/
		/* AST NODE TYPE = AST SIMPLE VAR */
		/**********************************/
		System.out.format("AST NODE SIMPLE VAR( %s )\n",name);

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("SIMPLE\nVAR\n(%s)",name));
	}

	public Type semantMe()
	{
		SymbolTable symbols = SymbolTable.getInstance();
		Type type;
		if (symbols.hasActiveClassScope())
		{
			type = symbols.findInActiveScopes(name);
			if (type == null) type = symbols.findInClassHierarchy(name);
			if (type == null) type = symbols.findValueInGlobal(name);
		}
		else
		{
			type = symbols.findValue(name);
		}

		if (type == null || type instanceof TypeFunction)
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		return type;
	}
}
