package com.robotis.gestures.classifier;

import android.content.Context;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.widget.Toast;

import com.robotis.gestures.Gesture;
import com.robotis.gestures.GestureInfo;
import com.robotis.gestures.classifier.featureExtraction.IFeatureExtractor;
import com.robotis.sdk.connection.ApplicationROBOTIS;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

public class GestureClassifier {

	private final String PREFIX_COMMENT = "#";
	public static final String PREFIX_LABEL = "LABEL:";						// char type id
	public static final String PREFIX_IDENTIFIER = "IDENTIFIER:";			// int type id
	public static final String PREFIX_DESCRIPTION = "DESCRIPTION:";
	private final String PREFIX_ACC_VALUE = "ACC";
	
	protected List<Gesture> trainingSet = Collections.emptyList();
	protected IFeatureExtractor featureExtractor;
	protected String activeTrainingSet = "";
	protected File dir = null;
	private final Context context;
	
	public GestureClassifier(IFeatureExtractor fE, Context context, File dir) {
		trainingSet = new ArrayList<Gesture>();
		featureExtractor = fE;
		this.context = context;
		this.dir = dir;
	}

	public boolean commitData() {
		if (dir != null && activeTrainingSet != null && activeTrainingSet != "") {
			try {
//				FileOutputStream fos = new FileOutputStream(new File(context.getExternalFilesDir(null), activeTrainingSet + ".gst" + "-" + language).toString());
//				FileOutputStream fos = new FileOutputStream(new File(Environment.getExternalStorageDirectory(), activeTrainingSet + ".gst" + "-" + language).toString());
//				ObjectOutputStream o = new ObjectOutputStream(fos);
				
//				o.writeObject(trainingSet);
//				o.close();
//				fos.close();

				String language = ApplicationROBOTIS.isUserProject(context) ? "" : "-" + ApplicationROBOTIS.getLanguageByGstFile(context);
				BufferedWriter out = new BufferedWriter(new FileWriter(new File(dir, activeTrainingSet + ".gst" + language)));
				for (Gesture gesture : trainingSet) {
					out.write(PREFIX_LABEL + gesture.getLabel());
					out.newLine();
					out.write(PREFIX_IDENTIFIER + (gesture.getIdentifier() == null ? "" : gesture.getIdentifier()));
					out.newLine();
					out.write(PREFIX_DESCRIPTION + (gesture.getDescription() == null ? "" : gesture.getDescription()));
					out.newLine();
					for (float[] values : gesture.getValues()) {
						out.write(PREFIX_ACC_VALUE + Arrays.toString(values));
						out.newLine();
					}
				}
				out.flush();
				out.close();
				
				return true;
			} catch (IOException e) {
				e.printStackTrace();
				return false;
			}
		} else {
			return false;
		}
	}

	public boolean trainData(String trainingSetName, Gesture signal) {
		loadTrainingSet(trainingSetName);
		trainingSet.add(featureExtractor.sampleSignal(signal));
		return true;
	}

	@SuppressWarnings("unchecked")
	public void loadTrainingSet(String trainingSetName) {
		if (!trainingSetName.equals(activeTrainingSet)) {
			activeTrainingSet = trainingSetName;
//			FileInputStream input;
//			ObjectInputStream o;
			try {
//				input = new FileInputStream(new File(context.getExternalFilesDir(null), activeTrainingSet + ".gst" + "-" + language));
//				input = new FileInputStream(new File(Environment.getExternalStorageDirectory(), activeTrainingSet + ".gst" + "-" + language));
//				android.util.Log.i("ROBOTIS",new File(Environment.getExternalStorageDirectory(), activeTrainingSet + ".gst" + "-" + language).toString());
//				o = new ObjectInputStream(input);
				
//				trainingSet = (ArrayList<Gesture>) o.readObject();
//				try {
//					o.close();
//					input.close();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}

				boolean isBlocked = false;
				String line;
				Gesture gesture = null;
				trainingSet = new ArrayList<Gesture>();

				String language = ApplicationROBOTIS.isUserProject(context) ? "" : "-" + ApplicationROBOTIS.getLanguageByGstFile(context);
				BufferedReader in = new BufferedReader(new FileReader(new File(dir, activeTrainingSet + ".gst" + language)));
				while(in.ready()) {
					line = in.readLine();
					if (line.startsWith(PREFIX_COMMENT)) {
						isBlocked = true;
						continue;
					} else if (line.startsWith(PREFIX_LABEL)) { // isn't a comment
						isBlocked = false;
						gesture = new Gesture(new ArrayList<float[]>(), new GestureInfo(line.replaceAll(PREFIX_LABEL, "")));
						trainingSet.add(gesture);
					} else if (line.startsWith(PREFIX_IDENTIFIER) && !isBlocked) {
						String identifier = line.replaceAll(PREFIX_IDENTIFIER, "");
						gesture.setIdentifier(identifier.length() <= 0 ? null : identifier);
					} else if (line.startsWith(PREFIX_DESCRIPTION) && !isBlocked) {
						String description = line.replaceAll(PREFIX_DESCRIPTION, "");
						gesture.setDescription(description.length() <= 0 ? null : description);
					} else if (line.startsWith(PREFIX_ACC_VALUE) && !isBlocked) {
						line = line.replaceAll(PREFIX_ACC_VALUE, "");
						line = line.replaceAll("\\[", "").replaceAll("\\]", "");
						String[] strValue = line.split(",");
						gesture.addValue(new float[] {Float.parseFloat(strValue[0]), Float.parseFloat(strValue[1]), Float.parseFloat(strValue[2])});
					}
				}
				in.close();
			} catch (Exception e) {
				trainingSet = new ArrayList<Gesture>();
				e.printStackTrace();
//				Toast.makeText(context, "Loading gestures failure", Toast.LENGTH_SHORT).show();
				Message msg = new Message();
				msg.obj ="Loading gestures failure";
//				mHandler.sendMessage(msg);
			}
		}
	}
	
	Handler mHandler = new Handler(new Callback() {
		
		@Override
		public boolean handleMessage(Message msg) {
			Toast.makeText(context, msg.obj.toString(), Toast.LENGTH_SHORT).show();
			return true;
		}
	});

	public boolean checkForLabel(String trainingSetName, String label) {
		loadTrainingSet(trainingSetName);
		for (Gesture s : trainingSet) {
			if (s.getLabel().equals(label)) {
				return true;
			}
		}
		return false;
	}

	public boolean checkForTrainingSet(String trainingSetName) {
		String language = ApplicationROBOTIS.isUserProject(context) ? "" : "-" + ApplicationROBOTIS.getLanguageByGstFile(context);
		File file = new File(trainingSetName + ".gst" + language);
		return file.exists();
	}

	public boolean deleteTrainingSet(String trainingSetName) {
		System.out.printf("Try to delete training set %s\n", trainingSetName);
		if (activeTrainingSet != null && activeTrainingSet.equals(trainingSetName)) {
			trainingSet = new ArrayList<Gesture>();
		}
		// File file = new File("\\sdcard\\" + activeTrainingSet + ".gst" + "-" + language);
		// if (file.exists()) {
		// file.delete();
		// return true;
		// }
		// return false;

		String language = ApplicationROBOTIS.isUserProject(context) ? "" : "-" + ApplicationROBOTIS.getLanguageByGstFile(context);
		return context.deleteFile(activeTrainingSet + ".gst" + language);
	}

	public boolean deleteByLabel(String trainingSetName, String label) {
		loadTrainingSet(trainingSetName);
		boolean labelExisted = false;
		ListIterator<Gesture> it = trainingSet.listIterator();
		while (it.hasNext()) {
			Gesture s = it.next();
			if (s.getLabel().equals(label)) {
				it.remove();
				labelExisted = true;
			}
		}
		return labelExisted;
	}
	
	public boolean cancelGesture(String trainingSetName) {
		loadTrainingSet(trainingSetName);
		boolean labelExisted = false;
		ListIterator<Gesture> it = trainingSet.listIterator();
		while (it.hasNext()) {
			Gesture s = it.next();
			if (!it.hasNext()) {
				it.remove();
				labelExisted = true;
			}
		}
		return labelExisted;
	}
	
	public boolean deleteByIdentifier(String trainingSetName, String identifier) {
		loadTrainingSet(trainingSetName);
		boolean labelExisted = false;
		ListIterator<Gesture> it = trainingSet.listIterator();
		while (it.hasNext()) {
			Gesture s = it.next();
			if (s.getIdentifier().equals(identifier)) {
				it.remove();
				labelExisted = true;
			}
		}
		return labelExisted;
	}
	
	public boolean updateIdentifier(String trainingSetName, String identifier, String newIdentifier) {
		loadTrainingSet(trainingSetName);
		boolean identifierChanged = false;
		ListIterator<Gesture> it = trainingSet.listIterator();
		while (it.hasNext()) {
			Gesture s = it.next();
			if (s.getIdentifier().equals(identifier)) {
				s.setIdentifier(newIdentifier);
				identifierChanged = true;
			}
		}
		return identifierChanged;
	}
	
	public boolean updateInfoByIdentifier(String trainingSetName, String identifier, HashMap<String, String> info) {
		loadTrainingSet(trainingSetName);
		boolean infoChanged = false;
		ListIterator<Gesture> it = trainingSet.listIterator();
		while (it.hasNext()) {
			Gesture s = it.next();
			if (s.getIdentifier().equals(identifier)) {
				s.setLabel(info.get(PREFIX_LABEL));
				s.setDescription(info.get(PREFIX_DESCRIPTION));
				infoChanged = true;
			}
		}
		return infoChanged;
	}

	public List<String> getLabels(String trainingSetName) {
		loadTrainingSet(trainingSetName);
		List<String> labels = new ArrayList<String>();

		for (Gesture s : trainingSet) {
			if (!labels.contains(s.getLabel())) {
				labels.add(s.getLabel());
			}
		}
		return labels;
	}
	
	public List<GestureInfo> getGestureInfo(String trainingSetName) {
		loadTrainingSet(trainingSetName);
		List<GestureInfo> infoList = new ArrayList<GestureInfo>();

		for (Gesture s : trainingSet) {
			GestureInfo info = new GestureInfo(s.getLabel(), s.getIdentifier(), s.getDescription());
			if (!infoList.contains(info)) {
				infoList.add(new GestureInfo(s.getLabel(), s.getIdentifier(), s.getDescription()));
			}
		}
		return infoList;
	}
	
	public List<Gesture> getGestureSet() {
		return trainingSet;
	}

	public IFeatureExtractor getFeatureExtractor() {
		return featureExtractor;
	}

	public void setFeatureExtractor(IFeatureExtractor featureExtractor) {
		this.featureExtractor = featureExtractor;
	}

	public Distribution classifySignal(String trainingSetName, Gesture signal) {
		if (trainingSetName == null) {
			System.err.println("No Training Set Name specified");
			trainingSetName = "default";
		}
		if (!trainingSetName.equals(activeTrainingSet)) {
			loadTrainingSet(trainingSetName);
		}

		Distribution distribution = new Distribution();
		Gesture sampledSignal = featureExtractor.sampleSignal(signal);

		for (Gesture s : trainingSet) {
			double dist = DTWAlgorithm.calcDistance(s, sampledSignal);
//			android.util.Log.i("ROBOTIS", "" + dist);
			distribution.addEntry(s.getLabel(), s.getIdentifier(), dist);
		}
		if (trainingSet.isEmpty()) {
			System.err.printf("No training data for trainingSet %s available.\n", trainingSetName);
		}

		return distribution;
	}

}