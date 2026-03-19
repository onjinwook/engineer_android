package com.robotis.smart;

import android.app.Activity;
import android.graphics.Color;
import android.hardware.Camera;
import android.hardware.Camera.CameraInfo;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

public class CameraRecordActivity extends AppCompatActivity {

	Activity mActivity;

	Camera mCamera;
	SurfaceHolder mHolder;
	
	LinearLayout mLayout;
	int mCameraId = 0;
	boolean mRecord = false;
	
	CameraView mCameraView;
	
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		mActivity = this;
		
		if (savedInstanceState != null) {
			mCameraId = savedInstanceState.getInt(CameraView.PREF_CAMERA_ID, 0);
		}

		setContentView(R.layout.preview_empty);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mLayout = (LinearLayout) findViewById(R.id.root);
		
		mCameraView = new CameraView(mActivity, false);
		if(!mCameraView.openCamera(CameraInfo.CAMERA_FACING_BACK)) {
			finish();
		}
		
		final TextView curValue = new TextView(getApplicationContext());
		curValue.setText(String.format(getString(R.string.zoom_description), 0));
		curValue.setGravity(Gravity.CENTER);
		
		final SeekBar seekbar = new SeekBar(getApplicationContext());
		seekbar.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
		seekbar.setMax(mCameraView.getMaxZoom());
		seekbar.setPadding(20, 0, 20, 0);
		seekbar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
			}
			
			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {
			}
			
			@Override
			public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
				curValue.setText(String.format(getString(R.string.zoom_description), progress));
				mCameraView.setZoom(progress);
			}
		});
		
		LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		params.weight = 1;
		
		TextView minValue = new TextView(getApplicationContext());
		minValue.setLayoutParams(params);
		minValue.setText("0");
		minValue.setGravity(Gravity.LEFT);
		
		final TextView maxValue = new TextView(getApplicationContext());
		maxValue.setLayoutParams(params);
		maxValue.setText("" + mCameraView.getMaxZoom());
		maxValue.setGravity(Gravity.RIGHT);
		
		final ImageView change = new ImageView(getApplicationContext());
		change.setImageResource(R.drawable.camera_mode);
		change.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
		change.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				seekbar.setProgress(0);
				
				if (mCameraId != CameraInfo.CAMERA_FACING_BACK) {
					mCameraView.openCamera(CameraInfo.CAMERA_FACING_BACK);
					mCameraId = CameraInfo.CAMERA_FACING_BACK;
				} else {
					mCameraView.openCamera(CameraInfo.CAMERA_FACING_FRONT);
					mCameraId = CameraInfo.CAMERA_FACING_FRONT;
				}
				
				maxValue.setText("" + mCameraView.getMaxZoom());
				seekbar.setMax(mCameraView.getMaxZoom());
			}
		});
		
		LinearLayout btnLayout = new LinearLayout(getApplicationContext());
		btnLayout.setGravity(Gravity.CENTER_HORIZONTAL);
		btnLayout.addView(change);
		btnLayout.setWeightSum(1);
		
		LinearLayout linearLayout = new LinearLayout(getApplicationContext());
		linearLayout.setPadding(20, 0, 20, 0);
		linearLayout.addView(minValue);
		linearLayout.addView(maxValue);
		
		Button btnStart = new Button(getApplicationContext());
//		btnStart.setBackgroundResource(R.drawable.gradient_white);
		btnStart.setTextColor(Color.BLACK);
		btnStart.setText("START");
		btnStart.getBackground().setAlpha(200);
		btnStart.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mRecord = !mRecord;
				mCameraView.record(mRecord);
				if (mRecord) {
					change.setVisibility(View.INVISIBLE);
					((Button) v).setText("STOP");
				} else {
					change.setVisibility(View.VISIBLE);
					((Button) v).setText("START");
				}
			}
		});

		LinearLayout actionLayout = new LinearLayout(getApplicationContext());
		actionLayout.setOrientation(LinearLayout.VERTICAL);
		actionLayout.setGravity(Gravity.BOTTOM/ Gravity.CENTER_HORIZONTAL);
		actionLayout.addView(curValue);
		actionLayout.addView(seekbar);
		actionLayout.addView(linearLayout);
		actionLayout.addView(btnStart);

		FrameLayout frame = new FrameLayout(getApplicationContext());
		frame.setLayoutParams(new LayoutParams(android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT));
		frame.addView(mCameraView);
		
		frame.addView(btnLayout);
		frame.addView(actionLayout);

		mLayout.addView(frame);
		
		Toast.makeText(getApplicationContext(), getString(R.string.camera_record_description), Toast.LENGTH_LONG).show();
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
		if(!mCameraView.openCamera(mCameraId == CameraInfo.CAMERA_FACING_FRONT ? CameraInfo.CAMERA_FACING_FRONT : CameraInfo.CAMERA_FACING_BACK)) {
			finish();
		}
		super.onResume();
	}

	@Override
	protected void onPause() {
		mCameraView.releaseCamera();
		super.onPause();
	}

	@Override
	protected void onSaveInstanceState(Bundle outState) {
		outState.putInt(CameraView.PREF_CAMERA_ID, mCameraId);
		super.onSaveInstanceState(outState);
	}
}