package ast;

import types.*;

public class AstStmtAssign extends AstStmt
{
	/***************/
	/*  var := exp */
	/***************/
	public AstExpVar var;
	public AstExp exp;
	int has_minus;
	int line;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtAssign(AstExpVar var, AstExp exp,int has_minus,int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.print("====================== stmt -> var ASSIGN exp SEMICOLON\n");

		/*******************************/
		/* COPY INPUT DATA MENBERS ... */
		/*******************************/
		this.var = var;
		this.exp = exp;
		this.has_minus = has_minus;
		this.line = line;
	}

	/*********************************************************/
	/* The printing message for an assign statement AST node */
	/*********************************************************/
	public void printMe()
	{
		/********************************************/
		/* AST NODE TYPE = AST ASSIGNMENT STATEMENT */
		/********************************************/
		System.out.print("AST NODE ASSIGN STMT\n");

		/***********************************/
		/* RECURSIVELY PRINT VAR + EXP ... */
		/***********************************/
		if (var != null) var.printMe();
		if (exp != null) exp.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			"ASSIGN\nleft := right\n");
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		AstGraphviz.getInstance().logEdge(serialNumber,var.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber,exp.serialNumber);
	}

	public Type semantMe()
	{
		Type t1 = null;
		Type t2 = null;
		
		if (var != null) t1 = var.semantMe();
		else throw new IllegalStateException(String.valueOf(line));//cant assign to null

		if (exp != null) t2 = exp.semantMe();
		
		if (has_minus == 1 && (t2 == null || !"int".equals(t2.name)))//check minus before asssign
		{
			throw new IllegalStateException(String.valueOf(line));	
		}

		if (t2 instanceof TypeArray && ((TypeArray) t2).isAllocation())
		{
			if (!(t1 instanceof TypeArray)
				|| ((TypeArray) t1).innerType != ((TypeArray) t2).innerType)
			{
				throw new IllegalStateException(String.valueOf(line));
			}
			return null;
		}

		if (!TypeCompatibility.isAssignable(t1, t2))
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		return null;
	}
}
