package com.robotis.gestures.recorder;

import java.util.List;

public interface GestureRecorderListener {
	public void onGestureRecorded(List<float[]> values);
}
