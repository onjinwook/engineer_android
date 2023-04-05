package com.robotis.smart;

public class FunctionRowModel implements Comparable<Object> {
	public int resid;
	public String label;
	public String groupName;
	public String functionName;
	public boolean canAdd;
	
	public FunctionRowModel(int rId, String label) {
		super();
		this.resid = rId;
		this.label = label;
		try {
			this.groupName = label.split("/")[0];
			
		} catch (Exception e) {
		}
		try {
			this.functionName = label.split("/")[1];
		} catch (Exception e) {
		}
		try {
			this.canAdd = Boolean.parseBoolean(label.split("/")[2]);
		} catch (Exception e) {
			this.canAdd = false;
		}
	}

	
	public int compareTo(Object another) {
		String label1 = String.format("%03d", this.label);
		String label2 = String.format("%03d", ((FunctionRowModel)another).label);
		return label1.compareToIgnoreCase(label2);
	}
}
