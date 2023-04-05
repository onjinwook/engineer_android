
package com.robotis.smart.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.os.Trace;
import android.util.Log;

import com.robotis.sdk.connection.ApplicationROBOTIS;

import org.tensorflow.Operation;
import org.tensorflow.contrib.android.TensorFlowInferenceInterface;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Vector;

import static com.robotis.smart.HomeActivity.OC_VALUE_FILE;

/**
 * A classifier specialized to label images using TensorFlow.
 */
public class TensorFlowImageClassifier implements Classifier {
    private static final String TAG = "TensorFlowImageClassifier";

    // Only return this many results with at least this confidence.
    private static final int MAX_RESULTS = 3;
    // doesn't use this THRESHOLD value 0.1f because this app doesn't use inception1
//  private static final float THRESHOLD = 0.1f;

    public static float THRESHOLD = 0.9f;

    private static boolean isCustom = false;
//    for mobilenet
//  private static final int MAX_RESULTS = 3;
//  private static final float THRESHOLD_CUSTOM = 0.9f;

    // Config values.
    private String inputName;
    private String outputName;
    private int inputSize;
    private int imageMean;
    private float imageStd;

    // Pre-allocated buffers.
    private Vector<String> labels = new Vector<String>();
    private int[] intValues;
    private float[] floatValues;
    private float[] outputs;
    private String[] outputNames;

    private boolean logStats = false;

    private TensorFlowInferenceInterface inferenceInterface;

    private TensorFlowImageClassifier() {
    }

    /**
     * Initializes a native TensorFlow session for classifying images.
     *
     * @param assetManager  The asset manager to be used to load assets.
     * @param modelFilename The filepath of the model GraphDef protocol buffer.
     * @param labelFilename The filepath of label file for classes.
     * @param inputSize     The input size. A square image of inputSize x inputSize is assumed.
     * @param imageMean     The assumed mean of the image values.
     * @param imageStd      The assumed std of the image values.
     * @param inputName     The label of the image input node.
     * @param outputName    The label of the output node.
     * @throws IOException
     */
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
        c.inputName = inputName;
        c.outputName = outputName;

        String savedThreadHold = "0.9";
        try {
            InputStream inputStream = new FileInputStream(((ApplicationROBOTIS) context).DB_DIR + "/" + OC_VALUE_FILE);
            if (inputStream != null) {
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

                // read every line of the file into the line-variable, on line at the time
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }

                    Float.parseFloat(line);
                    savedThreadHold = line;
                }

                inputStream.close();

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        THRESHOLD = Float.parseFloat(savedThreadHold);

        if (usDefaultModel) {
            // 기본 모델 사용
            // Read the label names into memory.
            // TODO(andrewharp): make this handle non-assets.
            String actualFilename = labelFilename.split("file:///android_asset/")[1];
            Log.i("ROBOTIS", "Reading labels from: " + actualFilename);
            BufferedReader br = null;
            try {
                br = new BufferedReader(new InputStreamReader(assetManager.open(actualFilename)));
                String line;
                while ((line = br.readLine()) != null) {
                    c.labels.add(line);
                }
                br.close();
            } catch (IOException e) {
                throw new RuntimeException("Problem reading label file!", e);
            }
            c.inferenceInterface = new TensorFlowInferenceInterface(assetManager, modelFilename);

            isCustom = false;
        } else {
            // 사용자 모델 사용
            String actualFilename = labelFilename;
            Log.i("ROBOTIS", "Reading labels from: " + actualFilename);
            BufferedReader br = null;
            try {
                br = new BufferedReader(new FileReader(actualFilename));
                String line;
                while ((line = br.readLine()) != null) {
                    c.labels.add(line);
                }
                br.close();
            } catch (Exception e) {
                throw new RuntimeException("Problem reading label file!", e);
            }

            InputStream is = null;
            try {
                is = new FileInputStream(new File(modelFilename));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            if (is != null) {
                c.inferenceInterface = new TensorFlowInferenceInterface(is);
            }

            isCustom = true;
        }

        // The shape of the output is [N, NUM_CLASSES], where N is the batch size.
        final Operation operation = c.inferenceInterface.graphOperation(outputName);
        final int numClasses = (int) operation.output(0).shape().size(1);
        Log.i("ROBOTIS", "Read " + c.labels.size() + " labels, output layer size is " + numClasses);

        // Ideally, inputSize could have been retrieved from the shape of the input operation.  Alas,
        // the placeholder node for input in the graphdef typically used does not specify a shape, so it
        // must be passed in as a parameter.
        c.inputSize = inputSize;
        c.imageMean = imageMean;
        c.imageStd = imageStd;

        // Pre-allocate buffers.
        c.outputNames = new String[]{outputName};
        c.intValues = new int[inputSize * inputSize];
        c.floatValues = new float[inputSize * inputSize * 3];
        c.outputs = new float[numClasses];

        return c;
    }

    @Override
    public List<Recognition> recognizeImage(final Bitmap bitmap) {
        // Log this method so that it can be analyzed with systrace.
        Trace.beginSection("recognizeImage");

        Trace.beginSection("preprocessBitmap");
        // Preprocess the image data from 0-255 int to normalized float based
        // on the provided parameters.
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        for (int i = 0; i < intValues.length; ++i) {
            final int val = intValues[i];
            floatValues[i * 3 + 0] = (((val >> 16) & 0xFF) - imageMean) / imageStd;
            floatValues[i * 3 + 1] = (((val >> 8) & 0xFF) - imageMean) / imageStd;
            floatValues[i * 3 + 2] = ((val & 0xFF) - imageMean) / imageStd;
        }
        Trace.endSection();

        // Copy the input data into TensorFlow.
        Trace.beginSection("feed");
        inferenceInterface.feed(inputName, floatValues, 1, inputSize, inputSize, 3);
        Trace.endSection();

        // Run the inference call.
        Trace.beginSection("run");
        inferenceInterface.run(outputNames, logStats);
        Trace.endSection();

        // Copy the output Tensor back into the output array.
        Trace.beginSection("fetch");
        inferenceInterface.fetch(outputName, outputs);
        Trace.endSection();

        // Find the best classifications.
        PriorityQueue<Recognition> pq =
                new PriorityQueue<Recognition>(
                        3,
                        new Comparator<Recognition>() {
                            @Override
                            public int compare(Recognition lhs, Recognition rhs) {
                                // Intentionally reversed to put high confidence at the head of the queue.
                                return Float.compare(rhs.getConfidence(), lhs.getConfidence());
                            }
                        });
        for (int i = 0; i < outputs.length; ++i) {
            if (isCustom) {
                if (outputs[i] > THRESHOLD/*THRESHOLD_CUSTOM*/) {
                    pq.add(
                            new Recognition(
                                    "" + i, labels.size() > i ? labels.get(i) : "unknown", outputs[i], null));
                }
            } else {
                if (outputs[i] > THRESHOLD) {
                    pq.add(
                            new Recognition(
                                    "" + i, labels.size() > i ? labels.get(i) : "unknown", outputs[i], null));
                }
            }
        }
        final ArrayList<Recognition> recognitions = new ArrayList<Recognition>();
        int recognitionsSize = Math.min(pq.size(), MAX_RESULTS);
        for (int i = 0; i < recognitionsSize; ++i) {
            recognitions.add(pq.poll());
        }
        Trace.endSection(); // "recognizeImage"
        return recognitions;
    }

    @Override
    public void enableStatLogging(boolean logStats) {
        this.logStats = logStats;
    }

    @Override
    public String getStatString() {
        return inferenceInterface.getStatString();
    }

    @Override
    public void close() {
        inferenceInterface.close();
    }
}
