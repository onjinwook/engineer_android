package com.robotis.smart;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.VideoView;

import com.robotis.sdk.connection.ApplicationROBOTIS;

public class PreViewActivity extends AppCompatActivity {
	VideoView mVideoView;
	RelativeLayout mLayout;

	int mMaxValue = 255;
	int mDefaultValue = 30;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.preview);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mLayout = (RelativeLayout) findViewById(R.id.rootPreview);
		mLayout.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});

		mVideoView = (VideoView) findViewById(R.id.videoPreview);
		mVideoView.setVisibility(View.GONE);

		if (MediaListActivity.MEDIA_TYPE_BG_IMAGE.equals(getIntent().getStringExtra("type"))) {
			Drawable d = BitmapDrawable.createFromPath(getIntent().getStringExtra("path"));
			mLayout.setBackgroundDrawable(d);
		} else if (MediaListActivity.MEDIA_TYPE_FG_IMAGE.equals(getIntent().getStringExtra("type"))) {
			ImageView v = new ImageView(this);
			v.setScaleType(ScaleType.CENTER_CROP);
			v.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

			// image become smaller
			// DPI �� �°� �̹��� ����
			DisplayMetrics dm = new DisplayMetrics();
			getWindowManager().getDefaultDisplay().getMetrics(dm);
			int densityDPI = dm.densityDpi;
			String path = getIntent().getStringExtra("path");

			Point size = new Point();
			getWindowManager().getDefaultDisplay().getSize(size);

			Log.i("ROBOTIS", "### etc [" + getIntent().getStringExtra("etc") + "]");
			String defaultScreenSizeStr = getIntent().getStringExtra("etc") == null ? ApplicationROBOTIS.DEFAUT_WIDTH + "/" + ApplicationROBOTIS.DEFAUT_HEIGHT : getIntent().getStringExtra("etc");
			String[] defaultScreenSizeStrArr = defaultScreenSizeStr.split("/");
			float[] defaultScreenSizeFloatArr = new float[2];
			float defaultScreenWidth = ApplicationROBOTIS.DEFAUT_WIDTH;
			if (defaultScreenSizeStrArr.length >= 2) {
				defaultScreenSizeFloatArr[0] = Float.parseFloat(defaultScreenSizeStrArr[0]);
				defaultScreenSizeFloatArr[1] = Float.parseFloat(defaultScreenSizeStrArr[1]);
				defaultScreenWidth = (defaultScreenSizeFloatArr[0] > defaultScreenSizeFloatArr[1]) ? defaultScreenSizeFloatArr[1] : defaultScreenSizeFloatArr[0];
			}

			// MediaRowModel 과 연관있음. [(float) dpi * 100) / 100;] 로 검색
			float scaleDesity = (float) Math.floor(densityDPI / (float) getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE) * 100) / 100;
//			float scaleDesity = (float) Math.floor(densityDPI / (float) getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE) * 10) / 10;
			float screenWidth = (size.x > size.y) ? size.y : size.x;
			float screenHeight = (size.x > size.y) ? size.x : size.y;
			float scaleScreenWidth = screenWidth / (defaultScreenWidth * scaleDesity);
			float scaleScreenHeight = screenHeight / (defaultScreenWidth * scaleDesity);
//			float scale = (float) Math.floor((float) getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE) / densityDPI * 10) / 10;

//			if (path.toLowerCase().indexOf(".gif") < 0) {
				if (densityDPI != getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE) || screenWidth != defaultScreenWidth) {
					Bitmap bm = BitmapFactory.decodeFile(path);
//					Bitmap scaledBm = Bitmap.createScaledBitmap(bm, (int) (bm.getWidth() * scale), (int) (bm.getHeight() * scale), true);
					if (scaleDesity == 1 && scaleScreenWidth == 1 && scaleScreenHeight == 1) {
						Bitmap scaledBm = bm.copy(Bitmap.Config.ARGB_8888,true);
						v.setImageBitmap(scaledBm);
					} else {
						Bitmap scaledBm = Bitmap.createScaledBitmap(bm, (int) (bm.getWidth() * scaleDesity * scaleScreenWidth), (int) (bm.getHeight() * scaleDesity * scaleScreenWidth), true);
						v.setImageBitmap(scaledBm);
					}

//					bm.recycle();
				} else {
					Bitmap bm = BitmapFactory.decodeFile(path);
					v.setImageBitmap(bm);
				}

				mLayout.addView(v);
//			} else {
//				byte[] bArData = null;
//				try {
//					FileInputStream oInputStream = new FileInputStream(path);
//					int nCount = oInputStream.available();
//					if(nCount > 0)
//					{
//						bArData = new byte[nCount];
//						oInputStream.read(bArData);
//					}
//
//					if(oInputStream != null)
//					{
//						oInputStream.close();
//					}
//
//					Bitmap bm = BitmapFactory.decodeFile(path);
//					float scale = 1;
//
//					if (densityDPI != getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE)) {
//						scale = (float) Math.floor(densityDPI / (float) getIntent().getIntExtra("dpi", ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE) * 10) / 10;
//					}
//
//					if (bArData != null) {
//						v.setLayoutParams(new LayoutParams((int) (bm.getWidth() * scale), (int) (bm.getHeight() * scale)));
//						Glide.with(this).load(bArData).into(v);
//					}
//				} catch (FileNotFoundException e) {
//					e.printStackTrace();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//
//				mLayout.addView(v);
//				Log.i("ROBOTIS", "### image path : " + path);
//			}
		} else if (MediaListActivity.MEDIA_TYPE_VIDEO.equals(getIntent().getStringExtra("type"))) {
			mVideoView.setVisibility(View.VISIBLE);
			mVideoView.setVideoPath(getIntent().getStringExtra("path"));
			mVideoView.start();
		} else if (TextListActivity.TEXT_TYPE.equals(getIntent().getStringExtra("type"))) {
			final TextView v = new TextView(this);
			LayoutParams params = new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT);
			v.setMaxLines(1);
			v.setGravity(Gravity.CENTER);
			v.setLayoutParams(params);
			String text = getIntent().getStringExtra("text");
			v.setText(text);
			v.setTextSize(TypedValue.COMPLEX_UNIT_PX, mDefaultValue);
			v.setTextColor(Color.WHITE);
			mLayout.addView(v);

			addSeekbar(mMaxValue, mDefaultValue, v);
		} else if (ShapeListActivity.SHAPE_TYPE.equals(getIntent().getStringExtra("type"))) {
			ShapeView v = new ShapeView(this, getIntent().getStringExtra(ShapeListActivity.SHAPE_TYPE));
			v.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
			mLayout.addView(v);

			addSeekbar(mMaxValue, mDefaultValue, v);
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

	private void addSeekbar(int maxValue, int defaultValue, final View v) {
		// ũ�� ������ ���� seekbar �߰�
		final TextView tvCurValue = new TextView(getApplicationContext());
		tvCurValue.setText(String.format(getString(R.string.size_description), defaultValue));
		tvCurValue.setGravity(Gravity.CENTER);
		tvCurValue.setTextColor(Color.WHITE);

		TextView tvMinValue = new TextView(getApplicationContext());
		tvMinValue.setText("0");
		tvMinValue.setGravity(Gravity.LEFT);
		tvMinValue.setTextColor(Color.WHITE);

		LayoutParams paramsMaxValue = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		paramsMaxValue.weight = 1;
		TextView tvMaxValue = new TextView(getApplicationContext());
		tvMaxValue.setLayoutParams(paramsMaxValue);
		tvMaxValue.setText("" + maxValue);
		tvMaxValue.setGravity(Gravity.RIGHT);
		tvMaxValue.setTextColor(Color.WHITE);

		LinearLayout linearLayout = new LinearLayout(getApplicationContext());
		linearLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.WRAP_CONTENT));
		linearLayout.setPadding(20, 0, 20, 0);
		linearLayout.addView(tvMinValue);
		linearLayout.addView(tvMaxValue);

		final SeekBar seekbar = new SeekBar(getApplicationContext());
		seekbar.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
		seekbar.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.WRAP_CONTENT));
		seekbar.setProgress(defaultValue);
		seekbar.setMax(maxValue);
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
				tvCurValue.setText(String.format(getString(R.string.size_description), progress));
				if (v instanceof TextView) {
					((TextView) v).setTextSize(TypedValue.COMPLEX_UNIT_PX, progress);
				} else if (v instanceof ShapeView) {
					mDefaultValue = progress;
					v.invalidate();
				}
			}
		});

		LinearLayout seekbarLayout = new LinearLayout(getApplicationContext());
		seekbarLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
		seekbarLayout.setOrientation(LinearLayout.VERTICAL);
		seekbarLayout.setGravity(Gravity.BOTTOM| Gravity.CENTER_HORIZONTAL);
		seekbarLayout.addView(tvCurValue);
		seekbarLayout.addView(seekbar);
		seekbarLayout.addView(linearLayout);

		mLayout.addView(seekbarLayout);
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);

		Rect rect = new Rect();
		Window window = getWindow();
	    window.getDecorView().getWindowVisibleDisplayFrame(rect);

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);

		int width = size.x;
//		int height = getWindowManager().getDefaultDisplay().getHeight() - PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_TITLEBAR_HEIGHT, HomeActivity.TITLEBAR_HEIGHT_VALUE) - rect.top;
		int height = size.y - PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_TITLEBAR_HEIGHT, HomeActivity.TITLEBAR_HEIGHT_VALUE);
		Log.i("ROBOTIS", "### rect : " + width + " / " + height);

		// <kigate> ȭ�� ȸ���� ���� VideoView ũ�� ����
		// root ����� ���� ������� �ʾұ⶧���� ���� ���� ����� �������� �ʴ� �� ����. ���� ��Ʈ�� ���� ����.
		// configChange �� orientation �� �ƴ� ��쿡�� ��� ���� ��
		mLayout.setLayoutParams(new LinearLayout.LayoutParams(width, height));
//		mLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

		mVideoView.getHolder().setFixedSize(width, height);
		mVideoView.requestLayout();
	}

	class ShapeView extends View {
		String mShapeType;

		public ShapeView(Context context) {
			super(context);
			mShapeType = ShapeListActivity.SHAPE_TYPE_CIRCLE;
		}

		public ShapeView(Context context, String shapeType) {
			super(context);
			if (shapeType == null) {
				shapeType = ShapeListActivity.SHAPE_TYPE_CIRCLE;
			}
			mShapeType = shapeType;
		}

		@Override
		protected void onDraw(Canvas canvas) {
			RelativeLayout layout = (RelativeLayout) getParent();
			Paint paint = new Paint();
			paint.setColor(Color.WHITE);

			int width = layout.getWidth() / 2;
			int height = layout.getHeight() / 2;

			// ���׸���
			if (ShapeListActivity.SHAPE_TYPE_CIRCLE.equals(mShapeType)) {
				canvas.drawCircle(width, height, mDefaultValue, paint);
			}

			// �簢
			if (ShapeListActivity.SHAPE_TYPE_RECTANGLE.equals(mShapeType)) {
				canvas.drawRect(width - mDefaultValue, height - mDefaultValue, width + mDefaultValue, height + mDefaultValue, paint);
			}

			// �ﰢ
			if (ShapeListActivity.SHAPE_TYPE_TRIANGLE.equals(mShapeType)) {
				float [] points  = new float[8];
				Point[] point = {new Point(width, height - mDefaultValue), new Point(width - mDefaultValue, height + mDefaultValue/2), new Point(width + mDefaultValue, height + mDefaultValue/2)};
				points[0] = point[0].x;
				points[1] = point[0].y;
				points[2] = point[1].x;
				points[3] = point[1].y;
				points[4] = point[2].x;
				points[5] = point[2].y;
				points[6] = point[0].x;
				points[7] = point[0].y;

				canvas.drawVertices(Canvas.VertexMode.TRIANGLES, points.length, points, 0, null, 0, null, 0, null, 0, 0, paint);
				Path path = new Path();
				path.moveTo(point[0].x , point[0].y);
				path.lineTo(point[1].x,point[1].y);
				path.lineTo(point[2].x,point[2].y);
				canvas.drawPath(path,paint);
			}

			super.onDraw(canvas);
		}
	}
}
