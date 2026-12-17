package ast;

import symboltable.*;
import types.*;

public class AstDecFunc extends AstDec
{
	/****************/
	/* DATA MEMBERS */
	/****************/
	public String returnTypeName;
	public AstTypeNameList params;
	public AstStmtList body;
	public int line;
	
	public AstDecFunc(
		String returnTypeName,
		String name,
		AstTypeNameList params,
		AstStmtList body,
		int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.returnTypeName = returnTypeName;
		this.name = name;
		this.params = params;
		this.body = body;
		this.line = line;
	}

	/************************************************************/
	/* The printing message for a function declaration AST node */
	/************************************************************/
	public void printMe()
	{
		/*************************************************/
		/* AST NODE TYPE = AST NODE FUNCTION DECLARATION */
		/*************************************************/
		System.out.format("FUNC(%s):%s\n",name,returnTypeName);

		/***************************************/
		/* RECURSIVELY PRINT params + body ... */
		/***************************************/
		if (params != null) params.printMe();
		if (body   != null) body.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
                serialNumber,
			String.format("FUNC(%s)\n:%s\n",name,returnTypeName));
		
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (params != null) AstGraphviz.getInstance().logEdge(serialNumber,params.serialNumber);
		if (body   != null) AstGraphviz.getInstance().logEdge(serialNumber,body.serialNumber);
	}

	public Type semantMe()
	{
		Type t;
		Type returnType = null;
		TypeList type_list = null;

		//check return type
		returnType = SymbolTable.getInstance().findInGlobal(returnTypeName);
		if (returnType != TypeVoid.getInstance() && !TypeCompatibility.isValueType(returnType))
		{
			throw new IllegalStateException(String.valueOf(line));		
		}
	
		//check parameter types
		TypeList typeListTail = null;
		for (AstTypeNameList it = params; it != null; it = it.tail)
		{
			t = SymbolTable.getInstance().findInGlobal(it.head.type);
			if (!TypeCompatibility.isValueType(t))
			{
				throw new IllegalStateException(String.valueOf(line));				
			}
			else
			{
				TypeList parameterType = new TypeList(t, null);
				if (type_list == null) type_list = parameterType;
				else typeListTail.tail = parameterType;
				typeListTail = parameterType;
			}
		}
		//insert function type to symbol table
		if(SymbolTable.getInstance().enter(name,new TypeFunction(returnType,name,type_list)))
		{
			throw new IllegalStateException(String.valueOf(line));	
		}

		/****************************/
		/* [1] Begin Function Scope */
		/****************************/
		SymbolTable.getInstance().beginScope();

		try
		{
			/***************************/
			/* [2] Semant Input Params */
			/***************************/
			for (AstTypeNameList it = params; it != null; it = it.tail)
			{
				t = SymbolTable.getInstance().findInGlobal(it.head.type);
				if (t == null || t == TypeVoid.getInstance()
					|| SymbolTable.getInstance().enter(it.head.name, t))
				{
					throw new IllegalStateException(String.valueOf(line));
				}
			}

			/*******************/
			/* [3] Semant Body */
			/*******************/
			body.semantMe();
		}
		finally
		{
			SymbolTable.getInstance().endScope();
		}



		/************************************************************/
		/* [6] Return value is irrelevant for function declarations */ //it is for class to have him declared as data member
		/************************************************************/
		return new TypeFunction(returnType,name,type_list);		
	}
	
}
