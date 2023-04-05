package com.robotis.smart;

import android.graphics.Color;
import android.hardware.Camera;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;
import android.widget.ToggleButton;

public class FlashActivity extends AppCompatActivity {
	
	Camera mCamera;
	CameraView mCameraView;
	
	LinearLayout mLayout;
	ToggleButton mButton;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.preview_empty);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mLayout = (LinearLayout) findViewById(R.id.root);
		

		mButton = new ToggleButton(getApplicationContext());
//		mButton.setBackgroundResource(R.drawable.gradient_white);
		mButton.setTextColor(Color.BLACK);
		mButton.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				if (mCameraView == null || !mCameraView.hasFlash()) {
					mButton.setChecked(false);
					mButton.setEnabled(false);
					Toast.makeText(getApplicationContext(),
							getString(R.string.not_support_the_device),
							Toast.LENGTH_LONG).show();
					return;
				}
				
				if (isChecked) {
					mCameraView.setFlash(true);
				} else {
					mCameraView.setFlash(false);
				}
			}
		});
		
		mLayout.addView(mButton);
		
		mCameraView = new CameraView(this, false);
		mLayout.addView(mCameraView, 0);
		mCameraView.setLayoutParams(new LayoutParams(1, 1));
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
		try
		{
			mCameraView.openCamera(0);
		} catch (Exception e)
		{
			e.printStackTrace();
			mButton.setEnabled(false);
			Toast.makeText(getApplicationContext(),
					getString(R.string.not_support_the_device),
					Toast.LENGTH_LONG).show();
		}
		
		super.onResume();
	}

	@Override
	protected void onPause() {
		super.onPause();
		
		mButton.setChecked(false);
		mCameraView.releaseCamera();
	}
}
