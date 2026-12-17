package ast;
import symboltable.SymbolTable;
import types.*;

public class AstExpCall extends AstExp
{
	public String funcName;
	public AstExpList params;
	public AstExpVar from_class;
	public int line;

	public AstExpCall(String funcName, AstExpList params,AstExpVar from_class,int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.funcName = funcName;
		this.params = params;
		this.from_class = from_class;
		this.line = line;
	}

	/************************************************/
	/* The printing message for a call exp AST node */
	/************************************************/
	public void printMe()
	{
		/********************************/
		/* AST NODE TYPE = AST CALL EXP */
		/********************************/
		System.out.format("CALL(%s)\nWITH:\n",funcName);

		/***************************************/
		/* RECURSIVELY PRINT params + body ... */
		/***************************************/
		if (params != null) params.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("CALL(%s)\nWITH",funcName));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (params != null) AstGraphviz.getInstance().logEdge(serialNumber,params.serialNumber);
	}

	public Type semantMe()
	{
		SymbolTable symbols = SymbolTable.getInstance();
		Type functionType;
		if (from_class != null)//calling a method from a class
		{
			Type receiverType = from_class.semantMe();
			if (!(receiverType instanceof TypeClass))
			{
				throw new IllegalStateException(String.valueOf(line));
			}
			functionType = symbols.findMember((TypeClass) receiverType, funcName);
		}
		else if (symbols.hasActiveClassScope())
		{
			functionType = symbols.findInActiveScopes(funcName);
			if (functionType == null) functionType = symbols.findInClassHierarchy(funcName);
			if (functionType == null) functionType = symbols.findInGlobal(funcName);
		}
		else
		{
			functionType = symbols.find(funcName);
		}

		if (!(functionType instanceof TypeFunction))
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		// Check that the number and types of parameters match the function signature
		TypeList expected = ((TypeFunction) functionType).params;
		AstExpList actual = params;
		while (expected != null && actual != null)
		{
			Type actualType = actual.head == null ? null : actual.head.semantMe();
			if (!TypeCompatibility.isAssignable(expected.head, actualType))
			{
				throw new IllegalStateException(String.valueOf(line));
			}
			expected = expected.tail;
			actual = actual.tail;
		}
		if (expected != null || actual != null)
		{
			throw new IllegalStateException(String.valueOf(line));
		}

		return ((TypeFunction) functionType).returnType;
	}
}
