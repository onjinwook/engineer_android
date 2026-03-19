package com.robotis.smart;

import android.graphics.Color;
import android.hardware.Camera.CameraInfo;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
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

import com.robotis.smart.db.ControlTable;

public class VisionLineFollowertActivity extends AppCompatActivity {
	
	LinearLayout mLayout;
	int mCameraId = 0;
	int mColorIndex = ControlTable.COLORS.BLACK.index;
	
	CameraView mCameraView;
	
	Button mBlack;
	Button mRed;
	Button mGreen;
	Button mBlue;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		if (savedInstanceState != null) {
			mCameraId = savedInstanceState.getInt(CameraView.PREF_CAMERA_ID, 0);
			mColorIndex = savedInstanceState.getInt("colorIndex");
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
		
		mCameraView = new CameraView(this, mColorIndex, false);
		if (!mCameraView.openCamera(mCameraId == CameraInfo.CAMERA_FACING_FRONT ? CameraInfo.CAMERA_FACING_FRONT : CameraInfo.CAMERA_FACING_BACK)) {
			finish();
		}
		
		CameraDataView cameraDataView = new CameraDataView(getApplicationContext(), null, true);
		CameraDataView.setFunction(CameraDataView.FUNCTION_LINE_DETECT);
		
		final TextView curValue = new TextView(getApplicationContext());
		curValue.setText(String.format(getString(R.string.zoom_description), 0));
		curValue.setGravity(Gravity.CENTER);
		curValue.setTextColor(Color.WHITE);
		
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
		minValue.setTextColor(Color.WHITE);
		
		final TextView maxValue = new TextView(getApplicationContext());
		maxValue.setLayoutParams(params);
		maxValue.setText("" + mCameraView.getMaxZoom());
		maxValue.setGravity(Gravity.RIGHT);
		maxValue.setTextColor(Color.WHITE);
		
		LinearLayout linearLayout = new LinearLayout(getApplicationContext());
		linearLayout.setPadding(20, 0, 20, 0);
		linearLayout.addView(minValue);
		linearLayout.addView(maxValue);
		
		LinearLayout zoomLayout = new LinearLayout(getApplicationContext());
		zoomLayout.setOrientation(LinearLayout.VERTICAL);
		zoomLayout.setGravity(Gravity.BOTTOM| Gravity.CENTER_HORIZONTAL);
		zoomLayout.addView(curValue);
		zoomLayout.addView(seekbar);
		zoomLayout.addView(linearLayout);
		
		mBlack = new Button(getApplicationContext());
		mBlack.setTextColor(Color.WHITE);
//		mBlack.setBackgroundResource(R.drawable.gradient_white);
		mBlack.setText("BLACK");
		mBlack.getBackground().setAlpha(200);
		mBlack.setLayoutParams(params);
		mBlack.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mColorIndex = ControlTable.COLORS.BLACK.index;
				mCameraView.setColorIndex(mColorIndex);
				setButtonTextColorOn(Color.BLACK);
			}
		});
		mRed = new Button(getApplicationContext());
		mRed.setTextColor(Color.BLACK);
//		mRed.setBackgroundResource(R.drawable.gradient_white);
		mRed.setText("RED");
		mRed.getBackground().setAlpha(200);
		mRed.setLayoutParams(params);
		mRed.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mColorIndex = ControlTable.COLORS.RED.index;
				mCameraView.setColorIndex(mColorIndex);
				setButtonTextColorOn(Color.RED);
			}
		});
		mGreen = new Button(getApplicationContext());
		mGreen.setTextColor(Color.BLACK);
//		mGreen.setBackgroundResource(R.drawable.gradient_white);
		mGreen.setText("GREEN");
		mGreen.getBackground().setAlpha(200);
		mGreen.setLayoutParams(params);
		mGreen.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mColorIndex = ControlTable.COLORS.GREEN.index;
				mCameraView.setColorIndex(mColorIndex);
				setButtonTextColorOn(Color.GREEN);
			}
		});
		mBlue = new Button(getApplicationContext());
		mBlue.setTextColor(Color.BLACK);
//		mBlue.setBackgroundResource(R.drawable.gradient_white);
		mBlue.setText("BLUE");
		mBlue.getBackground().setAlpha(200);
		mBlue.setLayoutParams(params);
		mBlue.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mColorIndex = ControlTable.COLORS.BLUE.index;
				mCameraView.setColorIndex(mColorIndex);
				setButtonTextColorOn(Color.BLUE);
			}
		});
		
		LinearLayout colorLayout = new LinearLayout(getApplicationContext());
		colorLayout.setGravity(Gravity.BOTTOM| Gravity.CENTER_HORIZONTAL);
		colorLayout.addView(mBlack);
		colorLayout.addView(mRed);
		colorLayout.addView(mGreen);
		colorLayout.addView(mBlue);
		
		LinearLayout bottomLayout = new LinearLayout(getApplicationContext());
		bottomLayout.setOrientation(LinearLayout.VERTICAL);
		bottomLayout.setGravity(Gravity.BOTTOM| Gravity.CENTER_HORIZONTAL);
		bottomLayout.addView(zoomLayout);
		bottomLayout.addView(colorLayout);
		
		ImageView change = new ImageView(getApplicationContext());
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

		FrameLayout frame = new FrameLayout(getApplicationContext());
		frame.setLayoutParams(new LayoutParams(android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT));
		frame.addView(mCameraView);
		frame.addView(cameraDataView);
		frame.addView(btnLayout);
		frame.addView(bottomLayout);
		
		mLayout.addView(frame);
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
		if (!mCameraView.openCamera(mCameraId == CameraInfo.CAMERA_FACING_FRONT ? CameraInfo.CAMERA_FACING_FRONT : CameraInfo.CAMERA_FACING_BACK)) {
			finish();
		}
		mCameraView.setColorIndex(mColorIndex);
		
		if (mColorIndex == ControlTable.COLORS.BLACK.index) {
			setButtonTextColorOn(Color.BLACK);
		} else if (mColorIndex == ControlTable.COLORS.RED.index) {
			setButtonTextColorOn(Color.RED);
		} else if (mColorIndex == ControlTable.COLORS.GREEN.index) {
			setButtonTextColorOn(Color.GREEN);
		} else if (mColorIndex == ControlTable.COLORS.BLUE.index) {
			setButtonTextColorOn(Color.BLUE);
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
		outState.putInt("colorIndex", mColorIndex);
		super.onSaveInstanceState(outState);
	}
	
	void setButtonTextColorOn(int color) {
		mBlack.setTextColor(Color.BLACK);
		mRed.setTextColor(Color.BLACK);
		mGreen.setTextColor(Color.BLACK);
		mBlue.setTextColor(Color.BLACK);
		
		if (Color.BLACK == color) {
			mBlack.setTextColor(Color.WHITE);
		} else if (Color.RED == color) {
			mRed.setTextColor(Color.WHITE);
		} else if (Color.GREEN == color) {
			mGreen.setTextColor(Color.WHITE);
		} else if (Color.BLUE == color) {
			mBlue.setTextColor(Color.WHITE);
		}
	}
}
