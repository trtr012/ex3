/***********/
/* PACKAGE */
/***********/
package symboltable;

/*******************/
/* GENERAL IMPORTS */
/*******************/
import java.io.PrintWriter;
import types.*;

/****************/
/* SYMBOL TABLE */
/****************/
public class SymbolTable
{
	private int hashArraySize = 13;
	
	/**********************************************/
	/* The actual symbol table data structure ... */
	/**********************************************/
	private SymbolTableEntry[] table = new SymbolTableEntry[hashArraySize];
	private SymbolTableEntry top;
	private int topIndex = 0;
	private ClassScope classScope;

	private static class ClassScope
	{
		TypeClass type;
		SymbolTableEntry boundary;
		ClassScope previous;

		ClassScope(TypeClass type, SymbolTableEntry boundary, ClassScope previous)
		{
			this.type = type;
			this.boundary = boundary;
			this.previous = previous;
		}
	}
	
	/**************************************************************/
	/* A very primitive hash function for exposition purposes ... */
	/**************************************************************/
	private int hash(String s)
	{
		if (s.charAt(0) == 'l') {return 1;}
		if (s.charAt(0) == 'm') {return 1;}
		if (s.charAt(0) == 'r') {return 3;}
		if (s.charAt(0) == 'i') {return 6;}
		if (s.charAt(0) == 'd') {return 6;}
		if (s.charAt(0) == 'k') {return 6;}
		if (s.charAt(0) == 'f') {return 6;}
		if (s.charAt(0) == 'S') {return 6;}
		return 12;
	}

	public boolean isInScope(String name)
	{
		SymbolTableEntry e;
		for (e = top; e != null && !e.name.equals("SCOPE-BOUNDARY"); e = e.prevtop)
		{
			if (name.equals(e.name))
			{
				return true;
			}
		}
		return false;
	}
	/****************************************************************************/
	/* Enter a variable, function, class type or array type to the symbol table */
	/****************************************************************************/
	public boolean enter(String name, Type t)
	{
		return enter(name, t, false);
	}

	public boolean enterType(String name, Type t)
	{
		return enter(name, t, true);
	}

	private boolean enter(String name, Type t, boolean isTypeName)
	{
		/*************************************************/
		/* [1] Compute the hash value for this new entry */
		/*************************************************/
		if(isInScope(name))
		{
			return true;
		}

		int hashValue = hash(name);

		/******************************************************************************/
		/* [2] Extract what will eventually be the next entry in the hashed position  */
		/*     NOTE: this entry can very well be null, but the behaviour is identical */
		/******************************************************************************/
		SymbolTableEntry next = table[hashValue];
	
		/**************************************************************************/
		/* [3] Prepare a new symbol table entry with name, type, next and prevtop */
		/**************************************************************************/
		SymbolTableEntry e = new SymbolTableEntry(name,t,isTypeName,hashValue,next,top, topIndex++);

		/**********************************************/
		/* [4] Update the top of the symbol table ... */
		/**********************************************/
		top = e;
		
		/****************************************/
		/* [5] Enter the new entry to the table */
		/****************************************/
		table[hashValue] = e;
		
		/**************************/
		/* [6] Print Symbol Table */
		/**************************/
		printMe();
		return false;
	}

	/***********************************************/
	/* Find the inner-most scope element with name */
	/***********************************************/
	public Type find(String name)
	{
		SymbolTableEntry e;
				
		for (e = table[hash(name)]; e != null; e = e.next)
		{
			if (name.equals(e.name))
			{
				return e.type;
			}
		}
		
		return null;
	}

	private SymbolTableEntry findEntry(String name)
	{
		for (SymbolTableEntry entry = table[hash(name)]; entry != null; entry = entry.next)
		{
			if (name.equals(entry.name)) return entry;
		}
		return null;
	}

	public Type findValue(String name)
	{
		SymbolTableEntry entry = findEntry(name);
		return entry == null || entry.isTypeName ? null : entry.type;
	}

	public int countBounds()//count bounds
	{
		int bounds = 0;
		SymbolTableEntry e = top;
		while (e != null)
		{
			if (e.name.equals("SCOPE-BOUNDARY")) bounds++;
			e = e.prevtop;
		}

		return bounds;
	}
	public SymbolTableEntry getLastGlobalEntry()//get number of bounds and get the first variable who is not in bounds(global)
	{
		SymbolTableEntry e = top;
		int bounds = countBounds();

		while (bounds > 0 && e != null)
		{
			if (e.name.equals("SCOPE-BOUNDARY")) bounds--;
			e = e.prevtop;
		}

		return e;
	}

	public Type findInGlobal(String name)
	{
		SymbolTableEntry e = getLastGlobalEntry();
		while (e != null)
		{
			if (!e.name.equals("SCOPE-BOUNDARY") && name.equals(e.name))
			{
				return e.type;
			}
			e = e.prevtop;
		}
		return null;
	}

	public Type findValueInGlobal(String name)
	{
		for (SymbolTableEntry entry = getLastGlobalEntry(); entry != null; entry = entry.prevtop)
		{
			if (!entry.name.equals("SCOPE-BOUNDARY") && name.equals(entry.name))
			{
				return entry.isTypeName ? null : entry.type;
			}
		}
		return null;
	}

	public Type findFuncDec()
	{
		for (SymbolTableEntry e = top; e != null; e = e.prevtop)
		{
			if (e.type instanceof TypeFunction)
			{
				return ((TypeFunction) e.type).returnType;
			}
		}
		return null;
	}

	public void beginClassScope(TypeClass type)
	{
		beginScope();
		classScope = new ClassScope(type, top, classScope);
	}

	public void endClassScope()
	{
		if (classScope == null)
		{
			throw new IllegalStateException("no active class scope");
		}
		ClassScope current = classScope;
		endScope();
		classScope = current.previous;
	}

	public boolean hasActiveClassScope()
	{
		return classScope != null;
	}

	public Type findInActiveScopes(String name)
	{
		if (classScope == null) return null;
		for (SymbolTableEntry e = top; e != null && e != classScope.boundary; e = e.prevtop)
		{
			if (!e.name.equals("SCOPE-BOUNDARY") && name.equals(e.name))
			{
				return e.type;
			}
		}
		return null;
	}

	public Type findInClassHierarchy(String name)
	{
		if (classScope == null) return null;
		for (TypeClass current = classScope.type; current != null; current = current.father)
		{
			for (TypeClassVarDecList member = current.dataMembers; member != null; member = member.tail)
			{
				if (member.head != null && name.equals(member.head.name))
				{
					return member.head.t;
				}
			}
		}
		return null;
	}

	public Type findMember(TypeClass type, String name)
	{
		if (type == null || name == null) return null;
		for (TypeClass current = type; current != null; current = current.father)
		{
			for (TypeClassVarDecList member = current.dataMembers; member != null; member = member.tail)
			{
				if (member.head != null && name.equals(member.head.name))
				{
					return member.head.t;
				}
			}
		}
		return null;
	}


	/***************************************************************************/
	/* begine scope = Enter the <SCOPE-BOUNDARY> element to the data structure */
	/***************************************************************************/
	public void beginScope()
	{
		/************************************************************************/
		/* Though <SCOPE-BOUNDARY> entries are present inside the symbol table, */
		/* they are not really types. In order to be able to debug print them,  */
		/* a special TYPE_FOR_SCOPE_BOUNDARIES was developed for them. This     */
		/* class only contain their type name which is the bottom sign: _|_     */
		/************************************************************************/
		enter(
			"SCOPE-BOUNDARY",
			new TypeForScopeBoundaries("NONE"));

		/*********************************************/
		/* Print the symbol table after every change */
		/*********************************************/
		printMe();
	}

	/********************************************************************************/
	/* end scope = Keep popping elements out of the data structure,                 */
	/* from most recent element entered, until a <NEW-SCOPE> element is encountered */
	/********************************************************************************/
	public void endScope()
	{
		/**************************************************************************/
		/* Pop elements from the symbol table stack until a SCOPE-BOUNDARY is hit */		
		/**************************************************************************/
		while (!top.name.equals("SCOPE-BOUNDARY"))
		{
			table[top.index] = top.next;
			topIndex = topIndex -1;
			top = top.prevtop;
		}
		/**************************************/
		/* Pop the SCOPE-BOUNDARY sign itself */		
		/**************************************/
		table[top.index] = top.next;
		topIndex = topIndex -1;
		top = top.prevtop;

		/*********************************************/
		/* Print the symbol table after every change */		
		/*********************************************/
		printMe();
	}
	
	public static int n=0;
	
	public void printMe()
	{
		int i=0;
		int j=0;
		String dirname="./output/";
		String filename=String.format("SYMBOL_TABLE_%d_IN_GRAPHVIZ_DOT_FORMAT.txt",n++);

		try
		{
			/*******************************************/
			/* [1] Open Graphviz text file for writing */
			/*******************************************/
			PrintWriter fileWriter = new PrintWriter(dirname+filename);

			/*********************************/
			/* [2] Write Graphviz dot prolog */
			/*********************************/
			fileWriter.print("digraph structs {\n");
			fileWriter.print("rankdir = LR\n");
			fileWriter.print("node [shape=record];\n");

			/*******************************/
			/* [3] Write Hash Table Itself */
			/*******************************/
			fileWriter.print("hashTable [label=\"");
			for (i=0;i<hashArraySize-1;i++) { fileWriter.format("<f%d>\n%d\n|",i,i); }
			fileWriter.format("<f%d>\n%d\n\"];\n",hashArraySize-1,hashArraySize-1);
		
			/****************************************************************************/
			/* [4] Loop over hash table array and print all linked lists per array cell */
			/****************************************************************************/
			for (i=0;i<hashArraySize;i++)
			{
				if (table[i] != null)
				{
					/*****************************************************/
					/* [4a] Print hash table array[i] -> entry(i,0) edge */
					/*****************************************************/
					fileWriter.format("hashTable:f%d -> node_%d_0:f0;\n",i,i);
				}
				j=0;
				for (SymbolTableEntry it = table[i]; it!=null; it=it.next)
				{
					/*******************************/
					/* [4b] Print entry(i,it) node */
					/*******************************/
					fileWriter.format("node_%d_%d ",i,j);
					fileWriter.format("[label=\"<f0>%s|<f1>%s|<f2>prevtop=%d|<f3>next\"];\n",
						it.name,
						it.type.name,
						it.prevtopIndex);

					if (it.next != null)
					{
						/***************************************************/
						/* [4c] Print entry(i,it) -> entry(i,it.next) edge */
						/***************************************************/
						fileWriter.format(
							"node_%d_%d -> node_%d_%d [style=invis,weight=10];\n",
							i,j,i,j+1);
						fileWriter.format(
							"node_%d_%d:f3 -> node_%d_%d:f0;\n",
							i,j,i,j+1);
					}
					j++;
				}
			}
			fileWriter.print("}\n");
			fileWriter.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}		
	}
	
	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static SymbolTable instance = null;

	/*****************************/
	/* PREVENT INSTANTIATION ... */
	/*****************************/
	protected SymbolTable() {}

	/******************************/
	/* GET SINGLETON INSTANCE ... */
	/******************************/
	public static SymbolTable getInstance()
	{
		if (instance == null)
		{
			/*******************************/
			/* [0] The instance itself ... */
			/*******************************/
			instance = new SymbolTable();

			/*****************************************/
			/* [1] Enter primitive types int, string */
			/*****************************************/
			instance.enterType("int",   TypeInt.getInstance());
			instance.enterType("string", TypeString.getInstance());

			/*************************************/
			/* [2] How should we handle void ??? */
			/*************************************/
			instance.enterType("void",   TypeVoid.getInstance()); //syntax only recives void func

			/***************************************/
			/* [3] Enter library function PrintInt and print string */
			/***************************************/
			instance.enter(
				"PrintInt",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintInt",
					new TypeList(
						TypeInt.getInstance(),
						null)));

			instance.enter(
				"PrintString",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintString",
					new TypeList(
						TypeString.getInstance(),
						null)));
			
		}
		return instance;
	}
}
