/***********/
/* PACKAGE */
/***********/
package ast;

/*******************/
/* PROJECT IMPORTS */
/*******************/
import types.*;
import symboltable.*;

public class AstTypeName extends AstNode
{
	/****************/
	/* DATA MEMBERS */
	/****************/
	public String type;
	public String name;
	public int line;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstTypeName(String type, String name,int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();
	
		this.type = type;
		this.name = name;
		this.line = line;
	}

	/*************************************************/
	/* The printing message for a type name AST node */
	/*************************************************/
	public void printMe()
	{
		/**************************************/
		/* AST NODE TYPE = AST TYPE NAME NODE */
		/**************************************/
		System.out.format("NAME(%s):TYPE(%s)\n",name,type);

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("NAME:TYPE\n%s:%s",name,type));
	}

	public Type semantMe()
	{
		Type t = SymbolTable.getInstance().findInGlobal(type);
		if (!TypeCompatibility.isValueType(t))
		{
			/**************************/
			/* ERROR: undeclared type */
			/**************************/
			throw new IllegalStateException(String.valueOf(line));
		}
		else
		{
			/*******************************************************/
			/* Enter var with name=name and type=t to symbol table */
			/*******************************************************/
			if (SymbolTable.getInstance().enter(name,t))
			{
				throw new IllegalStateException(String.valueOf(line));
			}
		}

		/****************************/
		/* return (existing) type t */
		/****************************/
		return t;
	}	
}
