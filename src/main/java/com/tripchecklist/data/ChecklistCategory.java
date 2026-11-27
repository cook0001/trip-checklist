package com.tripchecklist.data;

import lombok.Getter;

@Getter
public enum ChecklistCategory
{
	FARM_RUNS("Farm Runs"),
	BOSSING("Bossing"),
	SLAYER("Slayer"),
	CLUES("Clues"),
	SKILLING("Skilling"),
	MINIGAMES("Minigames"),
	CUSTOM("Custom");

	private final String displayName;

	ChecklistCategory(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
