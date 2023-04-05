package com.robotis.gestures;

import java.io.Serializable;
import java.util.List;

public class Gesture implements Serializable {

	private static final long serialVersionUID = 7148492971634218981L;
//	private String label;
//	private String identifier;
//	private String description;
	private GestureInfo info;
	private List<float[]> values;

	public Gesture(List<float[]> values, GestureInfo info) {
		setValues(values);
		setGestureInfo(info);
	}
	
	public void addValue(float[] value) {
		this.values.add(value);
	}

	public void setValues(List<float[]> values) {
		this.values = values;
	}

	public String getLabel() {
		return info.label;
	}
	
	public String getIdentifier() {
		return info.identifier;
	}
	
	public String getDescription() {
		return info.description;
	}
	
	public GestureInfo getGestureInfo() {
		return info;
	}

	public List<float[]> getValues() {
		return values;
	}

	public void setIdentifier(String identifier) {
		info.identifier = identifier;
	}
	
	public void setLabel(String label) {
		info.label = label;
	}
	
	public void setDescription(String description) {
		info.description = description;
	}
	
	public void setGestureInfo(GestureInfo info) {
		this.info = info;
	}

	public float getValue(int index, int dim) {
		return values.get(index)[dim];
	}

	public void setValue(int index, int dim, float f) {
		values.get(index)[dim] = f;
	}

	public int length() {
		return values.size();
	}
}
