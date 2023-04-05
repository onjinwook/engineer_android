package com.robotis.gestures.classifier.featureExtraction;

import com.robotis.gestures.Gesture;

public interface IFeatureExtractor {
	public abstract Gesture sampleSignal(Gesture signal);
}