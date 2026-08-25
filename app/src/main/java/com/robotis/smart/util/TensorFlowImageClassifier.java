package com.robotis.smart.util;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.os.Trace;
import android.util.Log;

import com.robotis.sdk.connection.ApplicationROBOTIS;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Vector;

import static com.robotis.smart.HomeActivity.OC_VALUE_FILE;

/**
 * A classifier specialized to label images using TensorFlow Lite.
 */
public class TensorFlowImageClassifier implements Classifier {
    private static final String TAG = "TensorFlowImageClassifier";

    private static final int MAX_RESULTS = 3;
    public static float THRESHOLD = 0.9f;
    private static boolean isCustom = false;

    private int inputSize;
    private int imageMean;
    private float imageStd;

    private Vector<String> labels = new Vector<String>();
    private int[] intValues;
    private ByteBuffer imgData;
    private float[][] outputs;
    private int numClasses;

    private Interpreter tflite;

    private TensorFlowImageClassifier() {
    }

    public static Classifier create(
            Context context,
            AssetManager assetManager,
            String modelFilename,
            String labelFilename,
            int inputSize,
            int imageMean,
            float imageStd,
            String inputName,
            String outputName,
            boolean usDefaultModel) {

        TensorFlowImageClassifier c = new TensorFlowImageClassifier();

        String savedThreadHold = "0.9";
        try {
            InputStream inputStream = new FileInputStream(((ApplicationROBOTIS) context).DB_DIR + "/" + OC_VALUE_FILE);
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) break;
                Float.parseFloat(line);
                savedThreadHold = line;
            }
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        THRESHOLD = Float.parseFloat(savedThreadHold);

        try {
            if (usDefaultModel) {
                String actualLabelFile = labelFilename.split("file:///android_asset/")[1];
                String actualModelFile = modelFilename.split("file:///android_asset/")[1];
                Log.i("ROBOTIS", "Reading labels from: " + actualLabelFile);
                BufferedReader br = new BufferedReader(new InputStreamReader(assetManager.open(actualLabelFile)));
                String line;
                while ((line = br.readLine()) != null) {
                    c.labels.add(line);
                }
                br.close();
                c.tflite = new Interpreter(loadModelFromAsset(assetManager, actualModelFile));
                isCustom = false;
            } else {
                Log.i("ROBOTIS", "Reading labels from: " + labelFilename);
                BufferedReader br = new BufferedReader(new FileReader(labelFilename));
                String line;
                while ((line = br.readLine()) != null) {
                    c.labels.add(line);
                }
                br.close();
                c.tflite = new Interpreter(loadModelFromFile(modelFilename));
                isCustom = true;
            }
        } catch (IOException e) {
            throw new RuntimeException("Problem reading model/label file!", e);
        }

        int[] outputShape = c.tflite.getOutputTensor(0).shape();
        c.numClasses = outputShape[outputShape.length - 1];
        Log.i("ROBOTIS", "Read " + c.labels.size() + " labels, output layer size is " + c.numClasses);

        c.inputSize = inputSize;
        c.imageMean = imageMean;
        c.imageStd = imageStd;

        c.intValues = new int[inputSize * inputSize];
        c.imgData = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4);
        c.imgData.order(ByteOrder.nativeOrder());
        c.outputs = new float[1][c.numClasses];

        return c;
    }

    private static MappedByteBuffer loadModelFromAsset(AssetManager assetManager, String modelPath) throws IOException {
        AssetFileDescriptor fileDescriptor = assetManager.openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private static MappedByteBuffer loadModelFromFile(String modelPath) throws IOException {
        FileInputStream inputStream = new FileInputStream(new File(modelPath));
        FileChannel fileChannel = inputStream.getChannel();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, 0, fileChannel.size());
    }

    @Override
    public List<Recognition> recognizeImage(final Bitmap bitmap) {
        Trace.beginSection("recognizeImage");

        Trace.beginSection("preprocessBitmap");
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        imgData.rewind();
        for (int i = 0; i < intValues.length; ++i) {
            final int val = intValues[i];
            imgData.putFloat((((val >> 16) & 0xFF) - imageMean) / imageStd);
            imgData.putFloat((((val >> 8) & 0xFF) - imageMean) / imageStd);
            imgData.putFloat(((val & 0xFF) - imageMean) / imageStd);
        }
        Trace.endSection();

        Trace.beginSection("run");
        tflite.run(imgData, outputs);
        Trace.endSection();

        PriorityQueue<Recognition> pq = new PriorityQueue<Recognition>(
                3,
                new Comparator<Recognition>() {
                    @Override
                    public int compare(Recognition lhs, Recognition rhs) {
                        return Float.compare(rhs.getConfidence(), lhs.getConfidence());
                    }
                });
        for (int i = 0; i < numClasses; ++i) {
            float confidence = outputs[0][i];
            if (confidence > THRESHOLD) {
                pq.add(new Recognition(
                        "" + i, labels.size() > i ? labels.get(i) : "unknown", confidence, null));
            }
        }
        final ArrayList<Recognition> recognitions = new ArrayList<Recognition>();
        int recognitionsSize = Math.min(pq.size(), MAX_RESULTS);
        for (int i = 0; i < recognitionsSize; ++i) {
            recognitions.add(pq.poll());
        }
        Trace.endSection();
        return recognitions;
    }

    @Override
    public void enableStatLogging(boolean logStats) {
    }

    @Override
    public String getStatString() {
        return "";
    }

    @Override
    public void close() {
        if (tflite != null) {
            tflite.close();
            tflite = null;
        }
    }
}
