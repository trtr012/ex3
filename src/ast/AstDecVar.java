package ast;

import symboltable.*;
import types.*;

public class AstDecVar extends AstDec
{
	public String type;
	public AstExp initialValue;
	public int has_minus;//if var started as -var and not as a binop
	public int line;
	
	public AstDecVar(String type, String name, AstExp initialValue,int has_minus,int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.name = name;
		this.initialValue = initialValue;
		this.has_minus = has_minus;
		this.line = line;
	}

	/************************************************************/
	/* The printing message for a variable declaration AST node */
	/************************************************************/
	public void printMe()
	{
		/****************************************/
		/* AST NODE TYPE = AST VAR DECLARATION */
		/***************************************/
		if (initialValue != null) System.out.format("VAR-DEC(%s):%s := initialValue\n",name,type);
		if (initialValue == null) System.out.format("VAR-DEC(%s):%s                \n",name,type);

		/**************************************/
		/* RECURSIVELY PRINT initialValue ... */
		/**************************************/
		if (initialValue != null) initialValue.printMe();

		/**********************************/
		/* PRINT to AST GRAPHVIZ DOT file */
		/**********************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("VAR\nDEC(%s)\n:%s",name,type));

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (initialValue != null) AstGraphviz.getInstance().logEdge(serialNumber,initialValue.serialNumber);
			
	}

	public Type semantMe()
	{
		Type t;
	
		/****************************/
		/* [1] Check If Type exists */
		/****************************/
		t = SymbolTable.getInstance().findInGlobal(type);
		if (!TypeCompatibility.isValueType(t))
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		/**************************************/
		/* [2] Check That Name does NOT exist */
		/**************************************/
		if (SymbolTable.getInstance().isInScope(name))
		{
			throw new IllegalStateException(String.valueOf(line));				
		}

		//if has preceding - and is not of type int
		if (has_minus == 1 && !type.equals("int"))
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		if (initialValue != null)
		{
			Type initialType = initialValue.semantMe();
			if (has_minus == 1 && initialType != TypeInt.getInstance())
			{
				throw new IllegalStateException(String.valueOf(line));
			}

			if (initialType instanceof TypeArray && ((TypeArray) initialType).isAllocation())//array checks
			{
				if (!(t instanceof TypeArray)
					|| ((TypeArray) t).innerType != ((TypeArray) initialType).innerType)
				{
					throw new IllegalStateException(String.valueOf(line));
				}
			}
			else if (!TypeCompatibility.isAssignable(t, initialType))
			{
				throw new IllegalStateException(String.valueOf(line));
			}
		}
		/************************************************/
		/* [3] Enter the Identifier to the Symbol Table */
		/************************************************/
		SymbolTable.getInstance().enter(name,t);

		/************************************************************/
		/* [4] Return value is irrelevant for variable declarations */
		/************************************************************/
		return t;
	}
	
}
