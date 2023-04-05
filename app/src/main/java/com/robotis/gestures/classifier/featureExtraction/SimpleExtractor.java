package com.robotis.gestures.classifier.featureExtraction;

import com.robotis.gestures.Gesture;

public class SimpleExtractor implements IFeatureExtractor {

	public Gesture sampleSignal(Gesture signal) {
		return signal;
	}
}
