package types;

public final class TypeCompatibility
{
	private TypeCompatibility()
	{
	}

	public static boolean isValueType(Type type)
	{
		return type instanceof TypeInt
			|| type instanceof TypeString
			|| type instanceof TypeClass
			|| type instanceof TypeArray;
	}

	public static boolean isAssignable(Type target, Type source)
	{
		if (!isValueType(target)) return false;
		if (source == null) return target.isClass() || target.isArray();
		if (!isValueType(source)) return false;

		if (source instanceof TypeArray && ((TypeArray) source).isAllocation())
		{
			return target instanceof TypeArray
				&& ((TypeArray) target).innerType == ((TypeArray) source).innerType;
		}

		if (target == source) return true;
		if (target instanceof TypeClass && source instanceof TypeClass)
		{
			for (TypeClass current = (TypeClass) source; current != null; current = current.father)
			{
				if (current == target) return true;
			}
		}
		return false;
	}

	public static boolean areComparable(Type left, Type right)
	{
		if (left == TypeVoid.getInstance() || right == TypeVoid.getInstance()) return false;
		if (left == null || right == null)
		{
			return left == null && right == null
				|| isAssignable(left, right)
				|| isAssignable(right, left);
		}
		if (!isValueType(left) || !isValueType(right)) return false;

		if (left instanceof TypeArray && right instanceof TypeArray)
		{
			if (((TypeArray) left).isAllocation() || ((TypeArray) right).isAllocation())
			{
				return ((TypeArray) left).innerType == ((TypeArray) right).innerType;
			}
			return left == right;
		}

		return left == right
			|| isAssignable(left, right)
			|| isAssignable(right, left);
	}
}
