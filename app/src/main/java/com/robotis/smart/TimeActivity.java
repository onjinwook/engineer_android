package com.robotis.smart;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class TimeActivity extends AppCompatActivity {

	TextView mTextViewDate;
	TextView mTextViewMin;
	
	String mDate = "";
	String mMin = "";
	
	boolean mRun = false;
	Handler mHandler;
	Runnable mRunnable = new Runnable()
	{
		@Override
		public void run()
		{
			Calendar calendar = Calendar.getInstance();
			
			mMin = String.format("%d mins", calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE));
			mTextViewMin.setText(mMin);
			
			SimpleDateFormat sdf = new SimpleDateFormat("( HH:mm )");
			mDate = sdf.format(calendar.getTime());
			mTextViewDate.setText(mDate);
			
			if (mRun) {
				mHandler.postDelayed(mRunnable, 1000);
			}
		}
	};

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

		mHandler = new Handler();

		LinearLayout layout = (LinearLayout) findViewById(R.id.root);
		
		mTextViewMin = new TextView(getApplicationContext());
		mTextViewMin.setTextColor(Color.WHITE);
		mTextViewMin.setGravity(Gravity.CENTER);
		mTextViewMin.setTextSize(50);
		mTextViewMin.setText(mMin);
		layout.addView(mTextViewMin);
		
		mTextViewDate = new TextView(getApplicationContext());
		mTextViewDate.setTextColor(Color.WHITE);
		mTextViewDate.setGravity(Gravity.CENTER);
		mTextViewDate.setTextSize(25);
		mTextViewDate.setText(mDate);
		layout.addView(mTextViewDate);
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
	protected void onResume()
	{
		mRun = true;
		mRunnable.run();
		
		super.onResume();
	}

	@Override
	protected void onPause()
	{
		mRun = false;
		super.onPause();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}
}
