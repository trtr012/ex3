package ast;

import symboltable.*;
import types.*;

public class AstStmtWhile extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;
	public int line;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtWhile(AstExp cond, AstStmtList body,int line)
	{
		this.cond = cond;
		this.body = body;
		this.line = line;
	}

	public Type semantMe()
	{
		/****************************/
		/* [0] Semant the Condition */
		/****************************/
		if (cond.semantMe() != TypeInt.getInstance())
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		
		/*************************/
		/* [1] Begin while Scope */
		/*************************/
		SymbolTable.getInstance().beginScope();
		try
		{
			body.semantMe();
		}
		finally
		{
			SymbolTable.getInstance().endScope();
		}


		/******************************************************/
		/* [4] Return value is irrelevant for while statement */
		/******************************************************/
		return null;		
	}	
}