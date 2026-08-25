package com.robotis.smart.util;

import android.content.res.AssetManager;
import android.graphics.Bitmap;

import java.util.ArrayList;
import java.util.List;

/**
 * Stub for object detection. Replaced with TensorFlow Lite migration.
 * The original implementation using tensorflow-android was removed for
 * 16KB page size compatibility.
 */
public class TensorFlowObjectDetectionAPIModel implements Classifier {

    private TensorFlowObjectDetectionAPIModel() {
    }

    public static Classifier create(
            final AssetManager assetManager,
            final String modelFilename,
            final String labelFilename,
            final int inputSize) {
        return new TensorFlowObjectDetectionAPIModel();
    }

    @Override
    public List<Recognition> recognizeImage(final Bitmap bitmap) {
        return new ArrayList<Recognition>();
    }

    @Override
    public void enableStatLogging(final boolean logStats) {
    }

    @Override
    public String getStatString() {
        return "";
    }

    @Override
    public void close() {
    }
}
