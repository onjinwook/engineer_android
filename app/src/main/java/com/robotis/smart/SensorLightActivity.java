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

public class SensorLightActivity extends AppCompatActivity implements SensorEventListener {

	private SensorManager mSensorManager;
	private Sensor mSensorLight;
	
	private TextView mValueLight;
	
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
		
		mSensorLight = mSensorManager
				.getDefaultSensor(Sensor.TYPE_LIGHT);
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);

	    TextView labelLight = new TextView(getApplicationContext());
		labelLight.setTextColor(Color.WHITE);
	    labelLight.setGravity(Gravity.CENTER);
	    labelLight.setText(R.string.label_light);
	    
	    mValueLight = new TextView(getApplicationContext());
		mValueLight.setTextColor(Color.WHITE);
	    mValueLight.setGravity(Gravity.CENTER);
	    mValueLight.setTextSize(25);
	    mValueLight.setText("" + 0);
	    
	    layout.addView(labelLight);
		layout.addView(mValueLight);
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
		mSensorManager.registerListener(this, mSensorLight, SensorManager.SENSOR_DELAY_GAME);
		super.onResume();
	}

	@Override
	protected void onPause() {
		mSensorManager.unregisterListener(this);
		super.onPause();
	}
    
	@Override
	public void onSensorChanged(SensorEvent event) {
		
		if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
			mValueLight.setText("" + Math.round(event.values[0]));
		}
	}
	
	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}
	
}
