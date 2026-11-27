package com.tripchecklist.data;

import lombok.Getter;

@Getter
public enum SpellbookType
{
	ANY("Any Spellbook", -1),
	STANDARD("Standard", 0),
	ANCIENT("Ancient", 1),
	LUNAR("Lunar", 2),
	ARCEUUS("Arceuus", 3);

	private final String displayName;
	private final int varbitValue;

	SpellbookType(String displayName, int varbitValue)
	{
		this.displayName = displayName;
		this.varbitValue = varbitValue;
	}

	public static SpellbookType fromVarbit(int value)
	{
		for (SpellbookType book : values())
		{
			if (book.varbitValue == value)
			{
				return book;
			}
		}
		return STANDARD;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
