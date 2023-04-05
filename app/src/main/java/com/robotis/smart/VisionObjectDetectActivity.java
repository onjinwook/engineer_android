package com.robotis.smart;

import android.hardware.Camera.CameraInfo;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;

import java.io.File;

public class VisionObjectDetectActivity extends AppCompatActivity {
	LinearLayout mLayout;
	int mCameraId = 0;
	int mColorIndex = ControlTable.COLORS.RGB.index;

	CameraView mCameraView;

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

		CameraDataView cameraDataView = null;

		File modelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OD_MODEL);
		File labelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OD_LABEL);

		if (modelFile.exists() && labelFile.exists()) {
			// 사용자 모델 사용
			cameraDataView = new CameraDataView(getApplicationContext(), ((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OD, true);
		} else {
			cameraDataView = new CameraDataView(getApplicationContext(), null, true);
		}

		CameraDataView.setFunction(CameraDataView.FUNCTION_OBJECT_DETECT);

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

		LinearLayout bottomLayout = new LinearLayout(getApplicationContext());
		bottomLayout.setOrientation(LinearLayout.VERTICAL);
		bottomLayout.setGravity(Gravity.BOTTOM| Gravity.CENTER_HORIZONTAL);
		bottomLayout.addView(zoomLayout);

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
		frame.setLayoutParams(new LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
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
		if(!mCameraView.openCamera(mCameraId == CameraInfo.CAMERA_FACING_FRONT ? CameraInfo.CAMERA_FACING_FRONT : CameraInfo.CAMERA_FACING_BACK)) {
			finish();
		}
		mCameraView.setColorIndex(mColorIndex);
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
}
