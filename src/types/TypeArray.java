package types;

public class TypeArray extends Type
{
	public Type innerType;
	private boolean allocation;

	/****************/
	/* CTROR(S) ... */
	/****************/
	public TypeArray(String name, Type innerType)
	{
		this.name = name;
		this.innerType = innerType;
		this.allocation = false;
	}

	private TypeArray(Type innerType, boolean allocation)
	{
		this.name = "array allocation";
		this.innerType = innerType;
		this.allocation = allocation;
	}

	public static TypeArray allocation(Type innerType)
	{
		return new TypeArray(innerType, true);
	}

	public boolean isAllocation()
	{
		return allocation;
	}

	public boolean isArray()
	{
		return true;
	}
}
