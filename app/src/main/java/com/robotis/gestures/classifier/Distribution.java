package com.robotis.gestures.classifier;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.HashMap;
import java.util.Map;

public class Distribution implements Parcelable {
	private final Map<String, Double> distribution;
	String bestLabel;
	String bestIdentifier;
	double minDistance = Double.MAX_VALUE;

	public Distribution() {
		distribution = new HashMap<String, Double>();
	}

	private Distribution(Parcel in) {

		distribution = new HashMap<String, Double>();
		Bundle bundle = in.readBundle();
		for (String key : bundle.keySet()) {
			distribution.put(key, bundle.getDouble(key));
		}
		bestLabel = in.readString();
		bestIdentifier = in.readString();
		minDistance = in.readDouble();
	}

	public void addEntry(String label, String identifier, double distance) {
		if (!distribution.containsKey(label) || distance < distribution.get(label)) {
			distribution.put(label, distance);
			if (distance < minDistance) {
				minDistance = distance;
				bestLabel = label;
				bestIdentifier = identifier;
			}
		}
	}

	public String getBestLabel() {
		return bestLabel;
	}
	
	public String getBestIdentifier() {
		return bestIdentifier;
	}

	public double getBestDistance() {
		return minDistance;
	}

	public int size() {
		return distribution.size();
	}

	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel out, int flags) {
		Bundle bundle = new Bundle();
		for (String key : distribution.keySet()) {
			bundle.putDouble(key, distribution.get(key));
		}
		out.writeBundle(bundle);
		out.writeString(bestLabel);
		out.writeString(bestIdentifier);
		out.writeDouble(minDistance);
	}

	public static final Parcelable.Creator<Distribution> CREATOR = new Creator<Distribution>() {

		@Override
		public Distribution[] newArray(int size) {
			return new Distribution[size];
		}

		@Override
		public Distribution createFromParcel(Parcel in) {
			return new Distribution(in);
		}
	};
}
