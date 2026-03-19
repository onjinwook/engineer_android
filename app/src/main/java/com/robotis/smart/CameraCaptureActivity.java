package com.robotis.smart;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Point;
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

public class CameraCaptureActivity extends AppCompatActivity {

	Activity mActivity;

	Camera mCamera;
	SurfaceHolder mHolder;
	
	LinearLayout mLayout;
	int mCameraId = 0;
	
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
		if (!mCameraView.openCamera(CameraInfo.CAMERA_FACING_BACK)) {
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
		btnStart.setText("CAPTURE");
		btnStart.getBackground().setAlpha(200);
		btnStart.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				if (!getIntent().getBooleanExtra("startActivityForResult", false)) {
					mCameraView.capture(true);
				} else {
					Toast.makeText(getApplicationContext(), getString(R.string.completing_task_wait), Toast.LENGTH_SHORT).show();
					v.setEnabled(false);
					
					mCameraView.capture(false, true);
					/*new Thread(new Runnable() {
						@Override
						public void run() {
							while(mCameraView.mSavedfilePath == null) {
								try {
									Thread.sleep(200);
								} catch (Exception e) {
									e.printStackTrace();
								}
							}
							
							Intent intent = new Intent();
							intent.putExtra("savedFilePath", mCameraView.mSavedfilePath);
							setResult(RESULT_OK, intent);
							finish();
						}
					}).start();*/
					
					// kigate : 占쏙옙占쏙옙占쏙옙S2, CropImage 占쏙옙占쏙옙 占쌉울옙占쏙옙 占쏙옙占쏙옙占쏙옙 占싸듸옙占쏙옙占쏙옙 占쏙옙占쏙옙. 占쏙옙占쏙옙 占쏙옙占쏙옙 bitmap 占쏙옙 占쏙옙占쌘듸옙 占쏙옙占쏙옙占쏙옙 占쏙옙占쏙옙占쏙옙 占쏙옙摸占� 占쏙옙, 占쏙옙占쏙옙占신�. (占쏙옙 5占쏙옙占쏙옙占쏙옙 占쏙옙占�)
					new Thread(new Runnable() {
//						boolean runThread = true;
						
						@Override
						public void run() {
//							while(runThread) {
							for (int index = 0; index < 25; index++) {
								try {
									Thread.sleep(200);
								} catch (Exception e) {
									e.printStackTrace();
								}
								
								if (mCameraView.mSavedfilePath != null) {
									// First decode with inJustDecodeBounds=true to check dimensions
							        final BitmapFactory.Options options = new BitmapFactory.Options();
							        options.inJustDecodeBounds = true;
							        BitmapFactory.decodeFile(mCameraView.mSavedfilePath, options);

							        // Calculate inSampleSize
									Point size = new Point();
									getWindowManager().getDefaultDisplay().getSize(size);
							        options.inSampleSize = calculateInSampleSize(options, size.x, size.y);
							        if (options.inSampleSize > 1) options.inSampleSize = options.inSampleSize - 1;

							        // Decode bitmap with inSampleSize set
							        options.inJustDecodeBounds = false;
							        Bitmap bitmap = BitmapFactory.decodeFile(mCameraView.mSavedfilePath, options);
									if (bitmap != null) {
										bitmap.recycle();
//										runThread = false;
										break;
									}
								}
							}
							
							Intent intent = new Intent();
							intent.putExtra("savedFilePath", mCameraView.mSavedfilePath);
							setResult(RESULT_OK, intent);
							finish();
						}
					}).start();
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
		
		if (!getIntent().getBooleanExtra("startActivityForResult", false)) {
			
			Toast.makeText(getApplicationContext(), getString(R.string.camera_capture_description), Toast.LENGTH_LONG).show();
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
	
	public int calculateInSampleSize(BitmapFactory.Options options,
			int reqWidth, int reqHeight) {
		// Raw height and width of image
		final int height = options.outHeight;
		final int width = options.outWidth;
		int inSampleSize = 1;

		if (height > reqHeight || width > reqWidth) {

			// Calculate ratios of height and width to requested height and
			// width
			final int heightRatio = Math.round((float) height / (float) reqHeight);
			final int widthRatio = Math.round((float) width / (float) reqWidth);

			// Choose the smallest ratio as inSampleSize value, this will
			// guarantee
			// a final image with both dimensions larger than or equal to the
			// requested height and width.
			inSampleSize = heightRatio < widthRatio ? heightRatio : widthRatio;
		}

		return inSampleSize;
	}
}
