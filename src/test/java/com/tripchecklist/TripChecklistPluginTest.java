package com.tripchecklist;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class TripChecklistPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(TripChecklistPlugin.class);
		RuneLite.main(args);
	}
}
