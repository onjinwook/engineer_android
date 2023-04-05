package com.robotis.smart;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class CustomRecognizerDialog extends Dialog {
	Context mContext;

	public CustomRecognizerDialog(Context context) {
		super(context);
		mContext = context;
	}

	private int MARGIN = 10;

	private ProgressBar mProgress;
	private TextView mProgressText;
	
	private ImageView mLeftVolume[], mRightVolume[];		//���� �̹���
	private SpeechRecognizer mRecognizer;					//�����ν� ��ü
	private ArrayList<String> resultList;
	private boolean mRmsChanged = false;
	
	private final int READY = 0, END = 1, FINISH = 2;		//�ڵ鷯 �޽���. �����ν� �غ�, ��, �� ����
	private Handler mHandler = new Handler(){
		public void handleMessage(Message msg){
			switch (msg.what) {
			case READY:
				mProgress.setVisibility(View.GONE);
//				mProgressText.setText(getContext().getString(R.string.label_input_order));
				break;
			case END:
//				Log.i("robotis", "@@@ onEndOfSpeech mHandler END");
				mProgress.setVisibility(View.VISIBLE);
				mProgressText.setText(getContext().getString(R.string.label_recognizing));
				sendEmptyMessageDelayed(FINISH, 3000);		//�ν� �ð� 3�ʷ� ����. 3�� ������ �Ű�Ⱦ�.
				break;
			case FINISH:
//				Log.i("robotis", "@@@ onEndOfSpeech mHandler FINISH");
				mProgressText.setText("");
				dismiss();
				break;
			}
		}
	};

	private Toast mToast;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);

		mToast = Toast.makeText(getContext(), "", Toast.LENGTH_SHORT);
		
		resultList = new ArrayList<String>();

		LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		params.gravity = Gravity.CENTER;
		
		LinearLayout root = new LinearLayout(getContext());
		root.setGravity(Gravity.CENTER);
		
		setContentView(root);
		
		LinearLayout layout = new LinearLayout(getContext());
		layout.setLayoutParams(params);
		layout.setGravity(Gravity.CENTER);
		layout.setOrientation(LinearLayout.VERTICAL);
		
		mLeftVolume = new ImageView[3];
		mRightVolume = new ImageView[3];
		
		// show sound volume
		LinearLayout dotLayout = new LinearLayout(getContext());
		dotLayout.setLayoutParams(params);
		dotLayout.setGravity(Gravity.CENTER);
		
		for (int i = 0; i < 3; i++) {
			ImageView leftDotImage = new ImageView(getContext());
			leftDotImage.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_dot));
			leftDotImage.setVisibility(View.INVISIBLE);
			
			ImageView rightDotImage = new ImageView(getContext());
			rightDotImage.setImageDrawable(getContext().getResources().getDrawable(R.drawable.ic_dot));
			rightDotImage.setVisibility(View.INVISIBLE);
			
			mLeftVolume[i] = leftDotImage;
			mRightVolume[i] = rightDotImage;
		}
		
		for (int i = mLeftVolume.length - 1; i >= 0; i--) {
			dotLayout.addView(mLeftVolume[i]);			
		}
		
		FrameLayout frameLayout = new FrameLayout(getContext());
		frameLayout.setLayoutParams(params);
		
		// show mic
		ImageView mic = new ImageView(getContext());
		mic.setImageDrawable(getContext().getResources().getDrawable(R.drawable.img_microphone));
		mic.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);
		frameLayout.addView(mic);
		
		// progress bar
		android.widget.FrameLayout.LayoutParams progressBarParams = new android.widget.FrameLayout.LayoutParams(android.widget.FrameLayout.LayoutParams.WRAP_CONTENT, android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
		progressBarParams.gravity = Gravity.CENTER;
		
		mProgress = new ProgressBar(getContext());
		mProgress.setIndeterminateDrawable(getContext().getResources().getDrawable(R.drawable.custom_progress_indeterminate));
		mProgress.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);
		mProgress.setLayoutParams(progressBarParams);
		frameLayout.addView(mProgress);
		
		dotLayout.addView(frameLayout);
		
		for (int i = 0; i < mRightVolume.length; i++) {
			dotLayout.addView(mRightVolume[i]);			
		}
		
		// show text
		mProgressText = new TextView(getContext());
		mProgressText.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);
//		mProgressText.setText(getContext().getString(R.string.label_input_order));
		mProgressText.setGravity(Gravity.CENTER);
		mProgressText.setTextColor(Color.BLACK);
		
		layout.addView(mProgressText);
		layout.addView(dotLayout);
		
		root.addView(layout);
	}
	
	@Override
	public void show() {
		mRmsChanged = false;
		new Handler().post(new Runnable() {
			@Override
			public void run() {
				mProgressText.setText(R.string.wait_for_a_minute);
			}
		});

		mHandler.sendEmptyMessage(READY);

		mHandler.postDelayed(new Runnable() {
			@Override
			public void run() {
				Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
				i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getContext().getPackageName());
				i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 100);
				i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

				//[인식 도중 침묵 길이] 조절 할 수 없음.
//				i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000);


				mRecognizer = SpeechRecognizer.createSpeechRecognizer(getContext());
				mRecognizer.setRecognitionListener(listener);


				if (SpeechRecognizer.isRecognitionAvailable(getContext())) {
					AudioManager manager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
					manager.setStreamMute(AudioManager.STREAM_MUSIC, true);
					manager.startBluetoothSco();
					mRecognizer.startListening(i);			
				}

				mProgressText.setText(getContext().getString(R.string.label_input_order));
			}
		}, 0);

		super.show();
	}
	
	private void reShow() {
		if (mRecognizer!= null) {
//			mRecognizer.stopListening();	//�����ν� ����
			try {
				mRecognizer.destroy();
				AudioManager manager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
				manager.setStreamMute(AudioManager.STREAM_MUSIC, false);
				manager.startBluetoothSco();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		show();
	}
	
	@Override
	public void dismiss() {
		mRmsChanged = false;
		if (mRecognizer!= null) {
//			mRecognizer.stopListening();	//�����ν� ����
			try {
				mRecognizer.destroy();
				AudioManager manager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
				manager.setStreamMute(AudioManager.STREAM_MUSIC, false);
				manager.startBluetoothSco();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
//		Log.i("robotis", "@@@ onResults remove END 1");
		mHandler.removeMessages(READY);
		mHandler.removeMessages(END);
		mHandler.removeMessages(FINISH);
		try {
			super.dismiss();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void setVolumeImg(int step){
		for(int i=0; i<3; i++){
			if(i<step)
			{
				mLeftVolume[i].setVisibility(View.VISIBLE);
				mRightVolume[i].setVisibility(View.VISIBLE);
			}
			else{
				mLeftVolume[i].setVisibility(View.INVISIBLE);
				mRightVolume[i].setVisibility(View.INVISIBLE);
			}
		}
	}
	
	//�����ν� ������
	private RecognitionListener listener = new RecognitionListener() {
		long speechTime = -1;
//		int interval = 1000;
		
		//�Է� �Ҹ� ���� ��
		@Override
		public void onRmsChanged(float rmsdB) {
			mRmsChanged = true;
//			Log.i("robotis", "### rms : " + rmsdB);
			int step = (int)(rmsdB/5);
			setVolumeImg(step);
			
			// Jelly bean ���׷� ���� ���� ȣ��			
//			if (step >= 2) {
//				if (speechTime == 0) {
//					speechTime = Calendar.getInstance().getTimeInMillis();
//				}
//			} else {
//				if (speechTime > 0 &&
//						Calendar.getInstance().getTimeInMillis() - speechTime >= interval) {
//					onEndOfSpeech();
//					speechTime = -1;
//				}
//			}
		}
		
		//���� �ν� ��� ����
		@Override
		public void onResults(Bundle results) {
			resultList.clear();
			if (results != null) {
				resultList = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
			}
//			Log.i("robotis", "@@@ onResults remove END 2");
//			mHandler.removeMessages(END);
		}
		
		//���� �ν� �غ� �Ǿ�����
		@Override
		public void onReadyForSpeech(Bundle params) {
			speechTime = 0;
			resultList.clear();
			mHandler.sendEmptyMessage(READY);
		}
		
		//���� �Է��� ��������
		@Override
		public void onEndOfSpeech() {
			mRecognizer.stopListening();	//�����ν� ����
			AudioManager manager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
			manager.setStreamMute(AudioManager.STREAM_MUSIC, false);
			manager.startBluetoothSco();
			speechTime = -1;
			mHandler.sendEmptyMessage(END);
//			Log.i("robotis", "@@@ onEndOfSpeech");
		}
		
		//������ �߻��ϸ�
		@Override
		public void onError(int error) {
//			Log.e("ROBOTIS", "## " + error);
			switch (error) {
			case SpeechRecognizer.ERROR_AUDIO:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_audio), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_audio);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_audio));
				break;
			case SpeechRecognizer.ERROR_CLIENT:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_client), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_client);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_client));
				break;
			case SpeechRecognizer.ERROR_NETWORK:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_network), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_network);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_network));
				break;
			case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_network_timeout), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_network_timeout);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_network_timeout));
				break;
//			case SpeechRecognizer.ERROR_NO_MATCH:
//				Toast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_no_match), Toast.LENGTH_SHORT).show();
//				break;
			case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_recognizer_busy), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_recognizer_busy);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_recognizer_busy));
				break;
			case SpeechRecognizer.ERROR_SERVER:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_server), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_server);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_server));
				break;
			case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
//				mToast.makeText(getContext(), getContext().getString(R.string.speechrecognizer_error_speech_timeout), Toast.LENGTH_SHORT).show();
//				mToast.setText(R.string.speechrecognizer_error_speech_timeout);
//				mToast.show();
				Log.i("ROBOTIS", "### onError : " + getContext().getString(R.string.speechrecognizer_error_speech_timeout));
				break;
			default:
				break;
			}

			if (error == SpeechRecognizer.ERROR_NO_MATCH && !mRmsChanged) {
				reShow();
			} else {
				dismiss();
			}
		}

		//�Է��� ���۵Ǹ�
		@Override
		public void onBeginningOfSpeech() {
		}
		
		//�ν� ����� �Ϻΰ� ��ȿ�� ��
		@Override
		public void onPartialResults(Bundle partialResults) {
		}
		
		//�̷��� �̺�Ʈ�� �߰��ϱ� ���� �̸� ����Ǿ��� �Լ�
		@Override
		public void onEvent(int eventType, Bundle params) {
		}
		
		//�� ���� �Ҹ��� ���� ��
		@Override
		public void onBufferReceived(byte[] buffer) {
		}
	};

	public ArrayList<String> getResultList() {
		ArrayList<String> result = (ArrayList<String>) resultList.clone();
		resultList.clear();
		return result;
//		return resultList;
	}
}