package ast;

import types.*;

public class AstExpBinop extends AstExp
{
	int op;
	public AstExp left;
	public AstExp right;
	public int line;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpBinop(AstExp left, AstExp right, int op)
	{
		this(left, right, op, 0);
	}

	public AstExpBinop(AstExp left, AstExp right, int op, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== exp -> exp BINOP exp\n");
		this.left = left;
		this.right = right;
		this.op = op;
		this.line = line;
	}
	
	/*************************************************/
	/* The printing message for a binop exp AST node */
	/*************************************************/
	public void printMe()
	{
		String sop="";
		
		/*********************************/
		/* CONVERT OP to a printable sop */
		/*********************************/
		if (op == 0) {sop = "+";}
		if (op == 1) {sop = "-";}
		if (op == 2) {sop = "*";}
		if (op == 3) {sop = "/";}
		if (op == 4) {sop = "<";}
		if (op == 5) {sop = ">";}
		if (op == 6) {sop = "=";}
		if (op == 7) {sop = "AND";}
		if (op == 8) {sop = "OR";}


		/**********************************/
		/* AST NODE TYPE = AST BINOP EXP */
		/*********************************/
		System.out.print("AST NODE BINOP EXP\n");
		System.out.format("BINOP EXP(%s)\n",sop);

		/**************************************/
		/* RECURSIVELY PRINT left + right ... */
		/**************************************/
		if (left != null) left.printMe();
		if (right != null) right.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("BINOP(%s)",sop));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (left  != null) AstGraphviz.getInstance().logEdge(serialNumber,left.serialNumber);
		if (right != null) AstGraphviz.getInstance().logEdge(serialNumber,right.serialNumber);
	}

	public Type semantMe()
	{
		Type t1 = null;
		Type t2 = null;
		
		if (left  != null) t1 = left.semantMe();
		if (right != null) t2 = right.semantMe();
		
		if (op == 6)
		{
			if (TypeCompatibility.areComparable(t1, t2))
			{
				return TypeInt.getInstance();
			}
			throw new IllegalStateException(String.valueOf(line));
		}

		if (op == 0 && t1 == TypeString.getInstance() && t2 == TypeString.getInstance())
		{
			return TypeString.getInstance();
		}
		if (t1 != TypeInt.getInstance() || t2 != TypeInt.getInstance())
		{
			throw new IllegalStateException(String.valueOf(line));
		}
		if (op == 3)
		{
			try
			{
				Integer divisor = right.constantIntValue();
				if (divisor != null && divisor == 0)
				{
					throw new IllegalStateException(String.valueOf(line));
				}
			}
			catch (ArithmeticException e)
			{
				throw new IllegalStateException(String.valueOf(line));
			}
		}
		return TypeInt.getInstance();
	}

	public Integer constantIntValue()
	{
		Integer leftValue = left == null ? null : left.constantIntValue();
		Integer rightValue = right == null ? null : right.constantIntValue();
		if (leftValue == null || rightValue == null) return null;

		switch (op)
		{
			case 0: return leftValue + rightValue;
			case 1: return leftValue - rightValue;
			case 2: return leftValue * rightValue;
			case 3:
				if (rightValue == 0) throw new ArithmeticException();
				return leftValue / rightValue;
			case 4: return leftValue < rightValue ? 1 : 0;
			case 5: return leftValue > rightValue ? 1 : 0;
			case 6: return leftValue.intValue() == rightValue.intValue() ? 1 : 0;
			case 7: return leftValue != 0 && rightValue != 0 ? 1 : 0;
			case 8: return leftValue != 0 || rightValue != 0 ? 1 : 0;
			default: return null;
		}
	}

}
