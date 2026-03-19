package com.robotis.smart;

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
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;

public class SensorOrientationActivity extends AppCompatActivity implements SensorEventListener {

	private SensorManager mSensorManager;
	private Sensor mAccelerometer;
	private Sensor mMagnetometer;
	
	private TextView mValue;
	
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
	    
		TextView mFixOrientation = new TextView(getApplicationContext());
		mFixOrientation.setTextColor(Color.WHITE);
		mFixOrientation.setText(getString(R.string.label_orientation_desc));
		mFixOrientation.setGravity(Gravity.CENTER);
		
		layout.addView(mFixOrientation);
	    
	    LinearLayout valueLayout = new LinearLayout(getApplicationContext());
	    valueLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
	    valueLayout.setGravity(Gravity.CENTER);
	    valueLayout.setOrientation(LinearLayout.VERTICAL);
	    
	    TextView label = new TextView(getApplicationContext());
		label.setTextColor(Color.WHITE);
	    label.setGravity(Gravity.CENTER);
	    label.setText(R.string.label_orientation);
	    
	    mValue = new TextView(getApplicationContext());
		mValue.setTextColor(Color.WHITE);
	    mValue.setGravity(Gravity.CENTER);
	    mValue.setTextSize(25);
	    
	    valueLayout.addView(label);
	    valueLayout.addView(mValue);
	    
	    layout.addView(valueLayout);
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
				float orientationVal = orientation[0];
				
				orientationVal = (float) ((orientationVal)*(180.0f/ Math.PI));
				if (orientationVal < 0) {
					orientationVal = 360 + orientationVal;
				}
				
				mValue.setText(Integer.toString((int) orientationVal));
			}
		}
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
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}
	
}
