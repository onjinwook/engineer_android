package com.robotis.smart;

import android.graphics.Color;

public class TextRowModel implements Comparable<Object> {
	int id;
	int itemNo;
	String text;
	String type;
	String etc; // for voice training data
	int color;
	
	TextRowModel(int id, int itemNo, String text, String type, String etc) {
		this.id = id;
		this.itemNo = itemNo;
		this.text = text;
		this.type = type;
		this.etc = etc;
		this.color = Color.LTGRAY;
	}

	public int compareTo(Object another) {
		String id1 = String.format("%03d", this.itemNo);
		String id2 = String.format("%03d", ((TextRowModel)another).itemNo);
		return id1.compareToIgnoreCase(id2);
	}
}
