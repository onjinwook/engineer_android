package com.robotis.smart;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Vibrator;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

public class SensorShakeActivity extends AppCompatActivity implements SensorEventListener {

	private SensorManager mSensorManager;
	private Sensor mAccelerometer;
	
	private TextView mValueShake;
	private SeekBar mSeekbar;
	private CheckBox mFixOrientation;
	
	private static final int MAX_VALUE = 255;
	private final int DEFAULT_VALUE = 80;
	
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
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);

	    mFixOrientation = new CheckBox(getApplicationContext());
		mFixOrientation.setButtonDrawable(R.drawable.checkbox_white);
		mFixOrientation.setTextColor(Color.WHITE);
	    mFixOrientation.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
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
	    
	    final TextView curSetValue = new TextView(getApplicationContext());
	    curSetValue.setText(String.format(getString(R.string.volume_description), 0));
	    curSetValue.setGravity(Gravity.CENTER);
	    curSetValue.setText(String.format(getString(R.string.shake_description), DEFAULT_VALUE));
		curSetValue.setTextColor(Color.WHITE);
		
		mSeekbar = new SeekBar(getApplicationContext());
		mSeekbar.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
		mSeekbar.setMax(MAX_VALUE);
		mSeekbar.setPadding(20, 0, 20, 0);
		mSeekbar.setProgress(DEFAULT_VALUE);
		
		mSeekbar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
			}
			
			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {
			}
			
			@Override
			public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
				curSetValue.setText(String.format(getString(R.string.shake_description), progress));
			}
		});
		
		LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		params.weight = 1;
		
		TextView minValue = new TextView(getApplicationContext());
		minValue.setLayoutParams(params);
		minValue.setText("0");
		minValue.setGravity(Gravity.LEFT);
		minValue.setTextColor(Color.WHITE);
		
		TextView maxValue = new TextView(getApplicationContext());
		maxValue.setLayoutParams(params);
		maxValue.setText("" + MAX_VALUE);
		maxValue.setGravity(Gravity.RIGHT);
		maxValue.setTextColor(Color.WHITE);
		
		LinearLayout linearLayout = new LinearLayout(getApplicationContext());
		linearLayout.setPadding(20, 0, 20, 0);
		linearLayout.addView(minValue);
		linearLayout.addView(maxValue);
	    
	    LinearLayout valueLayout = new LinearLayout(getApplicationContext());
	    valueLayout.setLayoutParams(params);
	    valueLayout.setGravity(Gravity.CENTER);
	    valueLayout.setOrientation(LinearLayout.VERTICAL);
	    
	    TextView labelShake = new TextView(getApplicationContext());
		labelShake.setTextColor(Color.WHITE);
	    labelShake.setGravity(Gravity.CENTER);
	    labelShake.setText(R.string.label_shake_cur_value);
	    
	    mValueShake = new TextView(getApplicationContext());
		mValueShake.setTextColor(Color.WHITE);
	    mValueShake.setGravity(Gravity.CENTER);
	    mValueShake.setTextSize(25);
	    
	    valueLayout.addView(labelShake);
	    valueLayout.addView(mValueShake);
	    
	    layout.addView(mFixOrientation);
	    layout.addView(valueLayout);
	    layout.addView(curSetValue);
		layout.addView(mSeekbar);
		layout.addView(linearLayout);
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
		super.onResume();
	}

	@Override
	protected void onPause() {
		mSensorManager.unregisterListener(this);
		super.onPause();
	}
    
	private long mLastTime;
    private float[] mSpeeds = new float[5];
    private float mSpeed;
    private float mLastX;
    private float mLastY;
    private float mLastZ;
   
    private int count = 0;
    
	@Override
	public void onSensorChanged(SensorEvent event) {
		
		if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
			long currentTime = System.currentTimeMillis();
            long gabOfTime = (currentTime - mLastTime);
            
            float x, y, z;
   
            if (gabOfTime > 50) {
            	mLastTime = currentTime;
            	
            	count++;
            	if (count >= mSpeeds.length) {
            		count = 0;
            	}
            	
                x = event.values[SensorManager.DATA_X];
                y = event.values[SensorManager.DATA_Y];
                z = event.values[SensorManager.DATA_Z];
   
                mSpeeds[count] = Math.round(Math.abs(x + y + z - mLastX - mLastY - mLastZ) /
                        gabOfTime * 500);
                
                mLastX = event.values[SensorManager.DATA_X];
                mLastY = event.values[SensorManager.DATA_Y];
                mLastZ = event.values[SensorManager.DATA_Z];
            }
			
            mSpeed = 0;
            for (int index = 0; index < mSpeeds.length; index++) {
            	mSpeed = mSpeed + mSpeeds[index];
            }
            mSpeed = mSpeed / mSpeeds.length;
            if (mSpeed > 255) mSpeed = 255;
            
            if (mSpeed > mSeekbar.getProgress()) {
        		Vibrator viberator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
				viberator.vibrate(100);	
            }
            
			mValueShake.setText("" + Math.round(mSpeed));
		}
	}
	
	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}
	
}
