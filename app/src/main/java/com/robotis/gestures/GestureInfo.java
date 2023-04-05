package com.robotis.gestures;

import android.os.Parcel;
import android.os.Parcelable;

public class GestureInfo implements Parcelable {
	public String label;
	public String identifier;
	public String description;
	
	public GestureInfo(String label) {
		super();
		this.label = label;
	}

	public GestureInfo(String label, String identifier, String description) {
		super();
		this.label = label;
		this.identifier = identifier;
		this.description = description;
	}

	private GestureInfo(Parcel in) {
		label = in.readString();
		identifier = in.readString();
		description = in.readString();
	}
	
	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel out, int flags) {
		out.writeString(label);
		out.writeString(identifier);
		out.writeString(description);
	}
	
	public static final Parcelable.Creator<GestureInfo> CREATOR = new Creator<GestureInfo>() {

		@Override
		public GestureInfo[] newArray(int size) {
			return new GestureInfo[size];
		}

		@Override
		public GestureInfo createFromParcel(Parcel in) {
			return new GestureInfo(in);
		}
	};
}