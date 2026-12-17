package ast;

import symboltable.*;
import types.*;

public class AstDecClass extends AstDec
{
	public String name;
	public String father;
	public AstDecList dataMembers;
	public int line;

	public AstDecClass(String name,String father, AstDecList dataMembers,int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.father = father;
		this.dataMembers = dataMembers;
		this.line = line;
	}

	/*********************************************************/
	/* The printing message for a class declaration AST node */
	/*********************************************************/
	public void printMe()
	{
		/*************************************/
		/* RECURSIVELY PRINT HEAD + TAIL ... */
		/*************************************/
		System.out.format("CLASS DEC = %s\n",name);
		if (dataMembers != null) dataMembers.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("CLASS\n%s",name));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		AstGraphviz.getInstance().logEdge(serialNumber, dataMembers.serialNumber);
	}
	
	public Type semantMe()
	{	

		SymbolTable symbols = SymbolTable.getInstance();
		TypeClass dad = null;
		if(father != null)
		{	
			Type t = symbols.findInGlobal(father);

			if (t == null)  throw new IllegalStateException(String.valueOf(line));

			//dad needs to be a class
			if (t instanceof TypeClass) dad = (TypeClass)t;
			else throw new IllegalStateException(String.valueOf(line));

			for (AstDecList e = dataMembers; e != null; e = e.tail)//check that the members of the class are compatible with the inherited members
			{
				if (e.head == null) continue;
				Type inheritedType = symbols.findMember(dad, e.head.name);
				if (inheritedType != null)
				{
					if (e.head instanceof AstDecFunc && inheritedType instanceof TypeFunction)//check function overriding
					{
						AstDecFunc function = (AstDecFunc) e.head;
						Type declaredReturnType = symbols.findInGlobal(function.returnTypeName);
						TypeFunction inheritedFunction = (TypeFunction) inheritedType;
						if (declaredReturnType != inheritedFunction.returnType || !matchingParams(function.params, inheritedFunction.params))//not mathing return type or parameters mismatch
							throw new IllegalStateException(String.valueOf(function.line));
					}
					else throw new IllegalStateException(String.valueOf(e.head instanceof AstDecFunc
						? ((AstDecFunc) e.head).line
						: ((AstDecVar) e.head).line));
				}
			}
		}
		

		TypeClass v = new TypeClass(dad,name, null);
		if(SymbolTable.getInstance().enterType(name,v))//insert the class def before entering the scope to allow for recursive references
			throw new IllegalStateException(String.valueOf(line));

		v.dataMembers = collectMembers(symbols);//get data members without semantic check
		
		//-----------------------------------enter new scope ------------------------------
		symbols.beginClassScope(v);
		try
		{
			v.dataMembers = dataMembers == null ? null : dataMembers.semantMe();
		}
		finally
		{
			symbols.endClassScope();
			//---------------------end scope--------------------------
		}

		return null;		
	}

	private TypeClassVarDecList collectMembers(SymbolTable symbols)
	{
		TypeClassVarDecList members = null;
		TypeClassVarDecList last = null;
		for (AstDecList declaration = dataMembers; declaration != null; declaration = declaration.tail)
		{
			if (declaration.head == null) continue;

			Type memberType;
			if (declaration.head instanceof AstDecVar)
			{
				AstDecVar variable = (AstDecVar) declaration.head;
				memberType = symbols.findInGlobal(variable.type);
				if (!TypeCompatibility.isValueType(memberType))
				{
					throw new IllegalStateException(String.valueOf(variable.line));
				}
			}
			else if (declaration.head instanceof AstDecFunc)
			{
				AstDecFunc function = (AstDecFunc) declaration.head;
				Type returnType = symbols.findInGlobal(function.returnTypeName);
				if (returnType != TypeVoid.getInstance()
					&& !TypeCompatibility.isValueType(returnType))
				{
					throw new IllegalStateException(String.valueOf(function.line));
				}

				TypeList parameterTypes = null;
				TypeList lastParameter = null;
				for (AstTypeNameList parameter = function.params; parameter != null; parameter = parameter.tail)
				{
					Type parameterType = symbols.findInGlobal(parameter.head.type);
					if (!TypeCompatibility.isValueType(parameterType))
					{
						throw new IllegalStateException(String.valueOf(function.line));
					}
					TypeList entry = new TypeList(parameterType, null);
					if (parameterTypes == null) parameterTypes = entry;
					else lastParameter.tail = entry;
					lastParameter = entry;
				}
				memberType = new TypeFunction(returnType, function.name, parameterTypes);
			}
			else
			{
				throw new IllegalStateException(String.valueOf(line));
			}

			TypeClassVarDecList entry =
				new TypeClassVarDecList(new TypeClassVarDec(memberType, declaration.head.name), null);
			if (members == null) members = entry;
			else last.tail = entry;
			last = entry;
		}
		return members;
	}

	private boolean matchingParams(AstTypeNameList pr1, TypeList pr2)
	{
		AstTypeNameList tmp1 = pr1;
		TypeList tmp2 = pr2;
		while (tmp1 != null && tmp2 != null)
		{
			if (tmp1.head == null || tmp2.head == null
				|| !tmp1.head.type.equals(tmp2.head.name)) return false;

			tmp1 = tmp1.tail;
			tmp2 = tmp2.tail;
		}
		return tmp1 == null && tmp2 == null;
	}
}
