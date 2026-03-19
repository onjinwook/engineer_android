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
import android.widget.TextView;

public class SensorMagneticFieldActivity extends AppCompatActivity implements SensorEventListener {

	private SensorManager mSensorManager;
	private Sensor mSensorMagnetic;
	
	private TextView mValueMagneticField;
	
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
		
		mSensorMagnetic = mSensorManager
				.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);
	    
	    
	    TextView labelMagneticField = new TextView(getApplicationContext());
		labelMagneticField.setTextColor(Color.WHITE);
	    labelMagneticField.setGravity(Gravity.CENTER);
	    labelMagneticField.setText(R.string.label_magnetic_field);
	    
	    mValueMagneticField = new TextView(getApplicationContext());
		mValueMagneticField.setTextColor(Color.WHITE);
	    mValueMagneticField.setGravity(Gravity.CENTER);
	    mValueMagneticField.setTextSize(25);
	    mValueMagneticField.setText("" + 0);
	    
	    layout.addView(labelMagneticField);
		layout.addView(mValueMagneticField);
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
		mSensorManager.registerListener(this, mSensorMagnetic, SensorManager.SENSOR_DELAY_GAME);
		super.onResume();
	}

	@Override
	protected void onPause() {
		mSensorManager.unregisterListener(this);
		super.onPause();
	}
    
	@Override
	public void onSensorChanged(SensorEvent event) {
		
		if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
			double value = Math.sqrt(Math.pow(event.values[0], 2) + Math.pow(event.values[1], 2)
					+ Math.pow(event.values[2], 2));
			mValueMagneticField.setText("" + Math.round(value));
		}
	}
	
	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}
	
}
