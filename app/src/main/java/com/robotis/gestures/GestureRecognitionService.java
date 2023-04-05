package com.robotis.gestures;

import android.app.Service;
import android.content.Intent;
import android.os.Environment;
import android.os.IBinder;
import android.os.RemoteException;

import com.robotis.gestures.classifier.Distribution;
import com.robotis.gestures.classifier.GestureClassifier;
import com.robotis.gestures.classifier.featureExtraction.NormedGridExtractor;
import com.robotis.gestures.recorder.GestureRecorder;
import com.robotis.gestures.recorder.GestureRecorderListener;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GestureRecognitionService extends Service implements GestureRecorderListener {

	GestureRecorder recorder;
	GestureClassifier classifier;
	String activeTrainingSet;
	String activeLearnLabel;
	String activeLearnIdentifier;
	String activeLearnDescription;
	boolean isLearning, isClassifying;

	Set<IGestureRecognitionListener> listeners = new HashSet<IGestureRecognitionListener>();

	IBinder gestureRecognitionServiceStub = new IGestureRecognitionService.Stub() {

		@Override
		public void deleteTrainingSet(String trainingSetName) throws RemoteException {
			if (classifier.deleteTrainingSet(trainingSetName)) {
				for (IGestureRecognitionListener listener : listeners) {
					try {
						listener.onTrainingSetDeleted(trainingSetName);
					} catch (RemoteException e) {
						e.printStackTrace();
					}
				}
			}
		}

		@Override
		public void onPushToGesture(boolean pushed) throws RemoteException {
			recorder.onPushToGesture(pushed);
		}

		@Override
		public void registerListener(IGestureRecognitionListener listener) throws RemoteException {
			if (listener != null) {
				listeners.add(listener);
			}
		}

		@Override
		public void startClassificationMode(String trainingSetName) throws RemoteException {
			activeTrainingSet = trainingSetName;
			isClassifying = true;
			recorder.start();
			classifier.loadTrainingSet(trainingSetName);
		}

		@Override
		public void startLearnMode(String trainingSetName, String gestureName) throws RemoteException {
			activeTrainingSet = trainingSetName;
			activeLearnLabel = gestureName;
			isLearning = true;
			// recorder.setRecordMode(GestureRecorder.RecordMode.PUSH_TO_GESTURE);
		}
		
		@Override
		public void stopLearnMode() throws RemoteException {
			isLearning = false;

			// recorder.setRecordMode(GestureRecorder.RecordMode.MOTION_DETECTION);
		}

		@Override
		public void unregisterListener(IGestureRecognitionListener listener) throws RemoteException {
			listeners.remove(listener);
			if (listeners.isEmpty()) {
				stopClassificationMode();
			}
		}

		@Override
		public List<String> getGestureList(String trainingSet) throws RemoteException {
			return classifier.getLabels(trainingSet);
		}
		
		@Override
		public List<GestureInfo> getGestureInfoList(String trainingSet) throws RemoteException {
			return classifier.getGestureInfo(trainingSet);
		}
		
		@Override
		public void stopClassificationMode() throws RemoteException {
			isClassifying = false;
			recorder.stop();
		}

		@Override
		public void deleteGesture(String trainingSetName, String gestureName) throws RemoteException {
			classifier.deleteByLabel(trainingSetName, gestureName);
			classifier.commitData();
		}
		
		@Override
		public void cancelGesture(String trainingSetName)
				throws RemoteException {
			classifier.cancelGesture(trainingSetName);
			classifier.commitData();
		}

		@Override
		public boolean isLearning() throws RemoteException {
			return isLearning;
		}

		@Override
		public void setThreshold(float thresholdStart, float thresholdEnd) throws RemoteException {
			recorder.setThreshold(thresholdStart, thresholdEnd);
		}
		
		@Override
		public void setActiveDir(String value) {
			classifier = new GestureClassifier(new NormedGridExtractor(), getApplicationContext(), new File(value));
		}

		@Override
		public void setIdentifier(String identifier) throws RemoteException {
			activeLearnIdentifier = identifier;
		}

		@Override
		public void setDescription(String description) throws RemoteException {
			activeLearnDescription = description;
		}

		@Override
		public boolean updateIdentifier(String trainingSetName,
                                        String oldIdentifier, String newIdentifier)
				throws RemoteException {
			boolean isUpdated = classifier.updateIdentifier(trainingSetName, oldIdentifier, newIdentifier);
			classifier.commitData();
			
			return isUpdated;
		}

		@Override
		public boolean deleteByIdentifier(String trainingSetName,
				String identifier) throws RemoteException {
			boolean isDeleted = classifier.deleteByIdentifier(trainingSetName, identifier);
			classifier.commitData();
			return isDeleted;
		}
	};

	@Override
	public IBinder onBind(Intent intent) {
		recorder.registerListener(this);
		return gestureRecognitionServiceStub;
	}

	@Override
	public void onCreate() {
		recorder = new GestureRecorder(this);
		classifier = new GestureClassifier(new NormedGridExtractor(), this, Environment.getExternalStorageDirectory());
		super.onCreate();
	}

	@Override
	public void onGestureRecorded(List<float[]> values) {
		if (isLearning) {
			GestureInfo gestureInfo = new GestureInfo(activeLearnLabel);
			gestureInfo.identifier = activeLearnIdentifier;
			gestureInfo.description = activeLearnDescription;
			
			Gesture gesture = new Gesture(values, gestureInfo);
			classifier.trainData(activeTrainingSet, gesture);
			classifier.commitData();
			for (IGestureRecognitionListener listener : listeners) {
				try {
					listener.onGestureLearned(activeLearnLabel);
				} catch (RemoteException e) {
					e.printStackTrace();
				}
			}
			System.out.println("Trained");
		} else if (isClassifying) {
			recorder.pause(true);
			Distribution distribution = classifier.classifySignal(activeTrainingSet, new Gesture(values, null));
			recorder.pause(false);
			if (distribution != null && distribution.size() > 0) {
				for (IGestureRecognitionListener listener : listeners) {
					try {
						listener.onGestureRecognized(distribution);
					} catch (RemoteException e) {
						e.printStackTrace();
					}
				}
			}
		}
	}

	@Override
	public boolean onUnbind(Intent intent) {
		recorder.unregisterListener(this);
		return super.onUnbind(intent);
	}
}
