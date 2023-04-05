package com.robotis.smart;


public class AudioRowModel implements Comparable<Object> {
	String path;
	String title;
	String fileName;
	String mimeType;
	boolean isPlaying;
	
	AudioRowModel(String path, String title, String fileName, String mimeType) {
		this.path = path;
		this.title = title;
		this.fileName = fileName;
		this.mimeType = mimeType;
		this.isPlaying = false;
	}
	
	public int compareTo(Object another) {
		String name1 = "";
		String name2 = "";
		if (this.fileName != null) name1 = this.fileName;
		if (((AudioRowModel)another).fileName != null) name2 = ((AudioRowModel)another).fileName;
		return name1.compareToIgnoreCase(name2);
	}
}
