package com.robotis.smart.util;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;

public class MicrophoneInput implements Runnable {
	int mSampleRate = 8000;
	int mAudioSource = MediaRecorder.AudioSource.VOICE_RECOGNITION;
	final int mChannelConfig = AudioFormat.CHANNEL_IN_MONO;
	final int mAudioFormat = AudioFormat.ENCODING_PCM_16BIT;

	private final MicrophoneInputListener mListener;
	private Thread mThread;
	private boolean mRunning;
	private boolean mRecording;

	AudioRecord mRecorder;
	
	int mTotalSamples = 0;
	
	short[] buffer20ms;
	int buffer1000msSize;

	public MicrophoneInput(MicrophoneInputListener listener) {
		mListener = listener;
	}

	public void setSampleRate(int sampleRate) {
		mSampleRate = sampleRate;
	}

	public void setAudioSource(int audioSource) {
		mAudioSource = audioSource;
	}

	public void start() {
		if (false == mRunning) {
			// Buffer for 20 milliseconds of data, e.g. 160 samples at 8kHz.
			buffer20ms = new short[mSampleRate / 50];
			// Buffer size of AudioRecord buffer, which will be at least 1 second.
			buffer1000msSize = bufferSize(mSampleRate, mChannelConfig,
					mAudioFormat);
			mRecorder = new AudioRecord(mAudioSource, mSampleRate,
					mChannelConfig, mAudioFormat, buffer1000msSize);

			mRunning = true;
			mThread = new Thread(this);
			try {
				mThread.start();
			} catch (IllegalThreadStateException e) {
				Log.e("ROBOTIS", "### Mic start() : " + e.toString());
			}
		}
	}

	public void stop() {
		try {
			if (mRunning) {
				mRecorder.stop();
				mRecorder.release();
				mRecording = false;

				mRunning = false;
				mThread.interrupt();
			}
		} catch (Exception e) {
			Log.e("ROBOTIS", "### Mic stop() : " + e.toString());
		}
	}
	
	public boolean isRunning() {
		return mRunning;
	}

	private long mLastTime;
	
	@Override
	public void run() {
		while (mRunning) {
			long currentTime = System.currentTimeMillis();
            long gabOfTime = (currentTime - mLastTime);

//            Log.i("ROBOTIS", "### mRecorder.getState() : " + mRecorder.getState());
            if (gabOfTime > 500) {
            	mLastTime = currentTime;
            	if (mRecorder.getState() != AudioRecord.STATE_INITIALIZED) {
            		mRecorder = new AudioRecord(mAudioSource, mSampleRate,
        					mChannelConfig, mAudioFormat, buffer1000msSize);
            	}
            }

			if (mRecorder.getState() == AudioRecord.STATE_INITIALIZED) {
				try {
					if (!mRecording) {
						// FIXME : 12-05 10:28:57.226: E/AndroidRuntime(11622): 	at com.robotis.smart2.util.MicrophoneInput.run(MicrophoneInput.java:89)
						mRecorder.startRecording();
						mRecording = true;
//						Log.i("ROBOTIS", "### Mic run() : " + "OK");
					} else {
						int numSamples = mRecorder
								.read(buffer20ms, 0, buffer20ms.length);
						mTotalSamples += numSamples;
						mListener.processAudioFrame(buffer20ms);
					}
				} catch (Exception e) {
//					Log.e("ROBOTIS", "### Mic run() : " + e.toString());
				}
			}
		}
	}
	
	public int totalSamples() {
		return mTotalSamples;
	}

	public void setTotalSamples(int totalSamples) {
		mTotalSamples = totalSamples;
	}

	/**
	 * Helper method to find a buffer size for AudioRecord which will be at
	 * least 1 second.
	 * 
	 * @param sampleRateInHz
	 *            the sample rate expressed in Hertz.
	 * @param channelConfig
	 *            describes the configuration of the audio channels.
	 * @param audioFormat
	 *            the format in which the audio data is represented.
	 * @return buffSize the size of the audio record input buffer.
	 */
	private int bufferSize(int sampleRateInHz, int channelConfig,
			int audioFormat) {
		int buffSize = AudioRecord.getMinBufferSize(sampleRateInHz,
				channelConfig, audioFormat);
		if (buffSize < sampleRateInHz) {
			buffSize = sampleRateInHz;
		}
		return buffSize;
	}
}