package com.robotis.smart;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.Surface;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;

public class SensorSlopeActivity extends AppCompatActivity implements SensorEventListener {

	private SensorManager mSensorManager;
	private Sensor mAccelerometer;
	private Sensor mMagnetometer;
	
	private TextView mValueL;
	private TextView mValueR;
	private TextView mValueU;
	private TextView mValueD;
	private CheckBox mFixOrientation;
	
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
		
		mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
		
		mAccelerometer = mSensorManager
				.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
		mMagnetometer = mSensorManager
				.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);
	    layout.setGravity(Gravity.TOP);
	    
	    LinearLayout optionLayout = new LinearLayout(getApplicationContext());
	    optionLayout.setGravity(Gravity.CENTER);
	    
		mFixOrientation = new CheckBox(getApplicationContext());
		mFixOrientation.setButtonDrawable(R.drawable.checkbox_white);
		mFixOrientation.setTextColor(Color.WHITE);
		mFixOrientation.setText(getString(R.string.label_fix_orientation));
		mFixOrientation.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				if (isChecked) {
					switch (getResources().getConfiguration().orientation) {
						case Configuration.ORIENTATION_PORTRAIT:
							if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO) {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
							} else {
								int rotation = getWindowManager().getDefaultDisplay().getRotation();
								if (rotation == android.view.Surface.ROTATION_90 || rotation == android.view.Surface.ROTATION_180) {
									setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
								} else {
									setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
								}
							}
							break;
						case Configuration.ORIENTATION_LANDSCAPE:
							if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO) {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
							} else {
								int rotation = getWindowManager().getDefaultDisplay().getRotation();
								if (rotation == android.view.Surface.ROTATION_0
										|| rotation == android.view.Surface.ROTATION_90) {
									setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
								} else {
									setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
								}
							}
							break;
					}
				} else {
					setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
				}
			}
		});
		
		optionLayout.addView(mFixOrientation);
		layout.addView(optionLayout);
	    
	    LinearLayout valueLayout = new LinearLayout(getApplicationContext());
	    valueLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
	    valueLayout.setGravity(Gravity.CENTER);
	    valueLayout.setOrientation(LinearLayout.VERTICAL);
	    
	    TextView labelU = new TextView(getApplicationContext());
		labelU.setTextColor(Color.WHITE);
	    labelU.setGravity(Gravity.CENTER);
	    labelU.setText(R.string.label_up_value);
	    
	    mValueU = new TextView(getApplicationContext());
		mValueU.setTextColor(Color.WHITE);
	    mValueU.setGravity(Gravity.CENTER);
	    mValueU.setTextSize(25);
	    
	    TextView labelL = new TextView(getApplicationContext());
		labelL.setTextColor(Color.WHITE);
	    labelL.setGravity(Gravity.CENTER);
	    labelL.setText(R.string.label_left_value);
	    
	    mValueL = new TextView(getApplicationContext());
		mValueL.setTextColor(Color.WHITE);
	    mValueL.setGravity(Gravity.CENTER);
	    mValueL.setTextSize(25);
	    
	    LinearLayout valueLayoutL = new LinearLayout(getApplicationContext());
	    valueLayoutL.setPadding(0, 0, 50, 0);
	    valueLayoutL.setGravity(Gravity.CENTER);
	    valueLayoutL.setOrientation(LinearLayout.VERTICAL);
	    valueLayoutL.addView(labelL);
	    valueLayoutL.addView(mValueL);
	    
	    TextView labelR = new TextView(getApplicationContext());
		labelR.setTextColor(Color.WHITE);
	    labelR.setGravity(Gravity.CENTER);
	    labelR.setText(R.string.label_right_value);
	    
	    mValueR = new TextView(getApplicationContext());
		mValueR.setTextColor(Color.WHITE);
	    mValueR.setGravity(Gravity.CENTER);
	    mValueR.setTextSize(25);
	    
	    LinearLayout valueLayoutR = new LinearLayout(getApplicationContext());
	    valueLayoutR.setPadding(50, 0, 0, 0);
	    valueLayoutR.setGravity(Gravity.CENTER);
	    valueLayoutR.setOrientation(LinearLayout.VERTICAL);
	    valueLayoutR.addView(labelR);
	    valueLayoutR.addView(mValueR);
	    
	    LinearLayout valueLayoutLR = new LinearLayout(getApplicationContext());
	    valueLayoutLR.setGravity(Gravity.CENTER);
	    valueLayoutLR.setOrientation(LinearLayout.HORIZONTAL);
	    valueLayoutLR.addView(valueLayoutL);
	    valueLayoutLR.addView(valueLayoutR);
	    
	    TextView labelD = new TextView(getApplicationContext());
		labelD.setTextColor(Color.WHITE);
	    labelD.setGravity(Gravity.CENTER);
	    labelD.setText(R.string.label_down_value);
	    
	    mValueD = new TextView(getApplicationContext());
		mValueD.setTextColor(Color.WHITE);
	    mValueD.setGravity(Gravity.CENTER);
	    mValueD.setTextSize(25);
	    
	    valueLayout.addView(labelU);
	    valueLayout.addView(mValueU);
	    valueLayout.addView(valueLayoutLR);
	    valueLayout.addView(labelD);
	    valueLayout.addView(mValueD);
	    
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
		mSensorManager.registerListener(this, mAccelerometer, SensorManager.SENSOR_DELAY_GAME);
	    mSensorManager.registerListener(this, mMagnetometer, SensorManager.SENSOR_DELAY_GAME);
		super.onResume();
	}

	@Override
	protected void onPause() {
		mSensorManager.unregisterListener(this);
		super.onPause();
	}

	float[] mGravity;
	float[] mGeomagnetic;

	@Override
	public void onSensorChanged(SensorEvent event) {
		float[] valuesClone = event.values.clone();
		
		if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER)
			mGravity = valuesClone;
		if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD)
			mGeomagnetic = valuesClone;
		if (mGravity != null && mGeomagnetic != null) {
			float R[] = new float[9];
			float I[] = new float[9];
			boolean success = SensorManager.getRotationMatrix(R, I, mGravity,
					mGeomagnetic);
			if (success) {
				float orientation[] = new float[3];
				
				SensorManager.getOrientation(R, orientation);
				float lrVal = orientation[1]; // X / pitch
				float udVal = orientation[2]; // Y / roll
				
				lrVal = (float) ((lrVal)*(180.0f/ Math.PI));
				udVal = (float) ((udVal)*(180.0f/ Math.PI));
				
				lrVal = (lrVal > 90) ? 90 : (lrVal < -90) ? -90 : lrVal;
				udVal = (udVal > 90) ? 90 : (udVal < -90) ? -90 : udVal;
				
				switch (getWindowManager().getDefaultDisplay().getRotation()) {
					case Surface.ROTATION_0:
						mValueU.setText(Integer.toString(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mValueD.setText(Integer.toString(((int) lrVal > 0) ? (int) lrVal : 0));
						mValueL.setText(Integer.toString(((int) udVal > 0) ? (int) udVal : 0));
						mValueR.setText(Integer.toString(((int) udVal < 0) ? (int) udVal * -1 : 0));
						break;
					case Surface.ROTATION_90:
						mValueU.setText(Integer.toString(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mValueD.setText(Integer.toString(((int) udVal > 0) ? (int) udVal : 0));
						mValueL.setText(Integer.toString(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mValueR.setText(Integer.toString(((int) lrVal > 0) ? (int) lrVal : 0));
						break;
					case Surface.ROTATION_180:
						mValueU.setText(Integer.toString(((int) lrVal > 0) ? (int) lrVal : 0));
						mValueD.setText(Integer.toString(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mValueL.setText(Integer.toString(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mValueR.setText(Integer.toString(((int) udVal > 0) ? (int) udVal : 0));
						break;
					case Surface.ROTATION_270:
						mValueU.setText(Integer.toString(((int) udVal > 0) ? (int) udVal : 0));
						mValueD.setText(Integer.toString(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mValueL.setText(Integer.toString(((int) lrVal > 0) ? (int) lrVal : 0));
						mValueR.setText(Integer.toString(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						break;
				}
			} else {
				
			}
		}
	}

	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}
	
}
