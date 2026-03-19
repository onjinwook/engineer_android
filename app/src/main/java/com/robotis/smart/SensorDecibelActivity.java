package com.robotis.smart;

import android.graphics.Color;
import android.media.MediaRecorder;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.FrameLayout.LayoutParams;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.robotis.smart.util.MicrophoneInput;
import com.robotis.smart.util.MicrophoneInputListener;

import java.text.DecimalFormat;

public class SensorDecibelActivity extends AppCompatActivity implements MicrophoneInputListener {

	private TextView mValueDecibel;
	
	private MicrophoneInput mSoundMeter;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.preview_empty);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);
		
		mSoundMeter = new MicrophoneInput(this);
		mSoundMeter.setSampleRate(mSampleRate);
		mSoundMeter.setAudioSource(mAudioSource);
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);
	    layout.setGravity(Gravity.TOP);
	    
	    TextView labelDecibelDesc = new TextView(getApplicationContext());
		labelDecibelDesc.setTextColor(Color.WHITE);
	    labelDecibelDesc.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
	    labelDecibelDesc.setText(R.string.label_decibel_desc);
	    
	    LinearLayout valueLayout = new LinearLayout(getApplicationContext());
	    valueLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
	    valueLayout.setGravity(Gravity.CENTER);
	    valueLayout.setOrientation(LinearLayout.VERTICAL);
	    
	    TextView labelDecibel = new TextView(getApplicationContext());
		labelDecibel.setTextColor(Color.WHITE);
	    labelDecibel.setGravity(Gravity.CENTER);
	    labelDecibel.setText(R.string.label_decibel);
	    
	    mValueDecibel = new TextView(getApplicationContext());
		mValueDecibel.setTextColor(Color.WHITE);
	    mValueDecibel.setGravity(Gravity.CENTER);
	    mValueDecibel.setTextSize(25);
	    mValueDecibel.setText("" + 0);
	    
	    valueLayout.addView(labelDecibel);
	    valueLayout.addView(mValueDecibel);
	    
	    layout.addView(labelDecibelDesc);
		layout.addView(valueLayout);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();;
				return true;
		}
		return super.onOptionsItemSelected(item);
	}
	
	@Override
	protected void onResume() {
		mSoundMeter.start();
		super.onResume();
	}

	@Override
	protected void onPause() {
		mSoundMeter.stop();
		super.onPause();
	}

	private int mSampleRate = 8000; // The audio sampling rate to use.
	private int mAudioSource = MediaRecorder.AudioSource.VOICE_RECOGNITION;  // The audio source to use.
	  
	double mRmsSmoothed; // Temporally filtered version of RMS.
	double mAlpha = 0.9; // Coefficient of IIR smoothing filter for RMS.
	double mGain = 2500.0 / Math.pow(10.0, 90.0 / 20.0);
	double mRmsdB;
	
	@Override
	public void processAudioFrame(short[] audioFrame) {
		// Compute the RMS value. (Note that this does not remove DC).
		double rms = 0;
		for (int i = 0; i < audioFrame.length; i++) {
			rms += audioFrame[i] * audioFrame[i];
		}
		rms = Math.sqrt(rms / audioFrame.length);

		if (rms > 0) {
			// Compute a smoothed version for less flickering of the display.
			mRmsSmoothed = mRmsSmoothed * mAlpha + (1 - mAlpha) * rms;
			mRmsdB = 20.0 * Math.log10(mGain * mRmsSmoothed);
		} else {
			mRmsdB = -20;
		}
		
		if ("0".equals(mValueDecibel.getText().toString()) && mRmsdB == -20) {
			return;
		}
		
		mValueDecibel.post(new Runnable() {
			
			@Override
			public void run() {
				DecimalFormat df = new DecimalFormat("##");
				mValueDecibel.setText("" + df.format(20 + mRmsdB));
			}
		});
	}
}