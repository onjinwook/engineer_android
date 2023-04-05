
package com.robotis.gestures;
import com.robotis.gestures.IGestureRecognitionListener;
import com.robotis.gestures.GestureInfo;

interface IGestureRecognitionService {
    void startClassificationMode(String trainingSetName);
    
    void stopClassificationMode();
			
	void registerListener(IGestureRecognitionListener listener);
	
	void unregisterListener(IGestureRecognitionListener listener);
    
	void startLearnMode(String trainingSetName, String gestureName);
	
	void stopLearnMode();	
	
	void setThreshold(float thresholdStart, float thresholdEnd);
	
	void onPushToGesture(boolean pushed);
						
	void deleteTrainingSet(String trainingSetName);
	
	void deleteGesture(String trainingSetName, String gestureName);
	
	boolean updateIdentifier(String trainingSetName, String oldIdentifier, String newIdentifier);
	
	boolean deleteByIdentifier(String trainingSetName, String identifier);
	
	void cancelGesture(String trainingSetName);
	
	List<String> getGestureList(String trainingSet);
	
	List<GestureInfo> getGestureInfoList(String trainingSet);
	
	boolean isLearning();
	
	void setActiveDir(String value);
	
	void setIdentifier(String identifier);
	
	void setDescription(String description);
} 


