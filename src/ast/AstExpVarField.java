package ast;

import types.*;
import symboltable.*;

public class AstExpVarField extends AstExpVar
{
	public AstExpVar var;
	public String fieldName;
	public int line;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpVarField(AstExpVar var, String fieldName,int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		System.out.format("====================== var -> var DOT ID( %s )\n",fieldName);
		this.var = var;
		this.fieldName = fieldName;
		this.line = line;
	}

	/*************************************************/
	/* The printing message for a field var AST node */
	/*************************************************/
	public void printMe()
	{
		/*********************************/
		/* AST NODE TYPE = AST FIELD VAR */
		/*********************************/
		System.out.format("FIELD\nNAME\n(___.%s)\n",fieldName);

		/**********************************************/
		/* RECURSIVELY PRINT VAR, then FIELD NAME ... */
		/**********************************************/
		if (var != null) var.printMe();

		/**********************************/
		/* PRINT to AST GRAPHVIZ DOT file */
		/**********************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("FIELD\nVAR\n___.%s",fieldName));

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (var  != null) AstGraphviz.getInstance().logEdge(serialNumber,var.serialNumber);
	}

	public Type semantMe()
	{
		Type t = null;
		TypeClass tc = null;
		
		/******************************/
		/* [1] Recursively semant var */
		/******************************/
		if (var != null) t = var.semantMe();
		
		/*********************************/
		/* [2] Make sure type is a class */
		/*********************************/
		if (!(t instanceof TypeClass))
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		else
		{
			tc = (TypeClass)t;
		}
		
		/************************************/
		/* [3] Look for fiedlName inside tc */
		/************************************/
		while (tc != null)
		{
			for (TypeClassVarDecList it = tc.dataMembers; it != null; it=it.tail)
			{
				if (it.head != null && fieldName.equals(it.head.name))
				{
					if (it.head.t instanceof TypeFunction)
					{
						throw new IllegalStateException(String.valueOf(line));
					}
					return it.head.t;
				}
			}
			tc = tc.father;//iterate over parent variables
		}
		/*********************************************/
		/* [4] fieldName does not exist in class var */
		/*********************************************/
		throw new IllegalStateException(String.valueOf(line));

	}
}
