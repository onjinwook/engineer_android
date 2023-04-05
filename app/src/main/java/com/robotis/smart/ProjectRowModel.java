package com.robotis.smart;

public class ProjectRowModel implements Comparable<Object> {
	public int resid;
	public String label;
	public String groupName;
	public String projectName;
	public String exampleName;
	public boolean canDelete;
	public boolean canAdd;
	public boolean show;
	
	public ProjectRowModel(int resid, String label, boolean canDelete, boolean show) {
		super();
		this.resid = resid;
		this.label = label;
		try {
			this.groupName = label.split("/")[0];
		} catch (Exception e) {
		}
		try {
			this.projectName = label.split("/")[1];
		} catch (Exception e) {
		}
		try {
			this.canAdd = Boolean.parseBoolean(label.split("/")[2]);
		} catch (Exception e) {
			this.canAdd = false;
		}
		this.canDelete = canDelete;
		this.show = show;
	}
	
	public ProjectRowModel(int resid, String label, String exampleName, boolean canDelete, boolean show) {
		super();
		this.resid = resid;
		this.label = label;
		try {
			this.groupName = label.split("/")[0];
		} catch (Exception e) {
		}
		try {
			this.projectName = label.split("/")[1];
		} catch (Exception e) {
		}
		this.exampleName = exampleName;		
		try {
			this.canAdd = Boolean.parseBoolean(label.split("/")[2]);
		} catch (Exception e) {
			this.canAdd = false;
		}
		this.canDelete = canDelete;
		this.show = show;
	}

	public int compareTo(Object another) {
		String label1 = String.format("%03d", this.label);
		String label2 = String.format("%03d", ((ProjectRowModel)another).label);
		return label1.compareToIgnoreCase(label2);
	}
}
