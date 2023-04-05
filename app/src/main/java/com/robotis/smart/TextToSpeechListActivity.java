package com.robotis.smart;

import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.Engine;
import android.speech.tts.TextToSpeech.OnInitListener;
import android.speech.tts.TextToSpeech.OnUtteranceCompletedListener;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Locale;

public class TextToSpeechListActivity extends TextListActivity {
	TextToSpeech mTts;
	HashMap<String, String> mParams;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		super.setMode(getString(R.string.tts));
		
		mParams = new HashMap<String, String>();
		mParams.put(Engine.KEY_PARAM_UTTERANCE_ID, "1");
		
		mTts = new TextToSpeech(getApplicationContext(), new OnInitListener() {
			@Override
			public void onInit(int status) {
//				if (status == TextToSpeech.SUCCESS) {
//					mTts.setOnUtteranceCompletedListener(new OnUtteranceCompletedListener() {
//						@Override
//						public void onUtteranceCompleted(String utteranceId) {
//							// Engine.KEY_PARAM_UTTERANCE_ID 占쏙옙 占쏙옙占쏙옙 占실억옙占� 占쏙옙
////							final HashMap<String, String> params = new HashMap<String, String>();
////							params.put(Engine.KEY_PARAM_UTTERANCE_ID, "1");
//						}
//					});
//
//					int result = mTts.setLanguage(Locale.getDefault());
//					if (result == TextToSpeech.LANG_MISSING_DATA ||
//							result == TextToSpeech.LANG_NOT_SUPPORTED) {
//						result = mTts.setLanguage(Locale.US);
//					} else {
//					}
//				} else {
//					Toast.makeText(getApplicationContext(), getString(R.string.tts_not_supported), Toast.LENGTH_SHORT).show();
//				}

				if (status == TextToSpeech.SUCCESS) {
					mTts.setOnUtteranceCompletedListener(new OnUtteranceCompletedListener() {
						@Override
						public void onUtteranceCompleted(String utteranceId) {
							// Engine.KEY_PARAM_UTTERANCE_ID 占쏙옙 占쏙옙占쏙옙 占실억옙占� 占쏙옙
//							final HashMap<String, String> params = new HashMap<String, String>();
//							params.put(Engine.KEY_PARAM_UTTERANCE_ID, "1");
						}
					});

					//ko_KR
					int result = 0;
					String language = "";
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
						language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
					} else {
						language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
					}
					Log.i("ROBOTIS", "### language : " + language);
					if ("ko".equalsIgnoreCase(language)) {
						result = mTts.setLanguage(Locale.KOREAN);
					} else {
						result = mTts.setLanguage(Locale.ENGLISH);
					}

					if (result == TextToSpeech.LANG_MISSING_DATA ||
							result == TextToSpeech.LANG_NOT_SUPPORTED) {
						Log.i("ROBOTIS", "### result 1 : " + result);
						result = mTts.setLanguage(Locale.US);
					}
					Log.i("ROBOTIS", "### result 2 : " + result);
				} else {
					Toast.makeText(getApplicationContext(), getString(R.string.tts_not_supported), Toast.LENGTH_SHORT).show();
				}
			}
		});

		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				mTts.stop();
				mTts.speak(getList().get(position).text, TextToSpeech.QUEUE_FLUSH, mParams);
			}
		});
	}
}
