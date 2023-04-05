package com.robotis.smart;

import android.graphics.drawable.Drawable;


public class AppRowModel implements Comparable<Object> {
	int id;
	int itemNo;
	String title;
	String packageName;
	String etc;
	Drawable icon;
	
	AppRowModel(int id, int itemNo, String title, String packageName, String etc) {
		this.id = id;
		this.itemNo = itemNo;
		this.title = title;
		this.packageName = packageName;
		this.etc = etc;
	}

	public int compareTo(Object another) {
		String id1 = String.format("%03d", this.itemNo);
		String id2 = String.format("%03d", ((AppRowModel)another).itemNo);
		return id1.compareToIgnoreCase(id2);
	}
}
