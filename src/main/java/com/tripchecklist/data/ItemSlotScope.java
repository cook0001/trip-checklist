package com.tripchecklist.data;

import lombok.Getter;

@Getter
public enum ItemSlotScope
{
	ANY("Inv or Worn"),
	INVENTORY("Inventory"),
	EQUIPMENT("Worn");

	private final String displayName;

	ItemSlotScope(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
