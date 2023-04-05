package com.robotis.smart;

import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

public class TimerActivity extends AppCompatActivity {
	
	private static final int MAX_VALUE = 64800;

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
		
		LinearLayout layout = (LinearLayout) findViewById(R.id.root);
		
		final TextView curValue = new TextView(getApplicationContext());
		curValue.setTextColor(Color.WHITE);
		curValue.setText(String.format(getString(R.string.timer_description), 0, 0, 0, 0));
		curValue.setGravity(Gravity.CENTER);
		
		final SeekBar seekbar = new SeekBar(getApplicationContext());
		seekbar.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
		seekbar.setMax(MAX_VALUE);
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
				int time = progress / (60 * 60); // 1�ð� 10�� 2�� (1 * 60 * 60 + 10 * 60 + 2) = 4202
				int sec = progress % 60;
				int min = (progress - (time * 60 * 60) - sec) / 60;
				
				curValue.setText(String.format(getString(R.string.timer_description), progress, time, min, sec));
			}
		});
		
		LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
		params.weight = 1;
		
		TextView minValue = new TextView(getApplicationContext());
		minValue.setTextColor(Color.WHITE);
		minValue.setLayoutParams(params);
		minValue.setText("0");
		minValue.setGravity(Gravity.LEFT);
		
		TextView maxValue = new TextView(getApplicationContext());
		maxValue.setTextColor(Color.WHITE);
		maxValue.setLayoutParams(params);
		maxValue.setText("" + MAX_VALUE);
		maxValue.setGravity(Gravity.RIGHT);
		
		LinearLayout linearLayout = new LinearLayout(getApplicationContext());
		linearLayout.setPadding(20, 0, 20, 0);
		linearLayout.addView(minValue);
		linearLayout.addView(maxValue);
		
		Button prevSec = new Button(getApplicationContext());
//		prevSec.setBackgroundResource(R.drawable.gradient_white);
		prevSec.setTextColor(Color.BLACK);
		prevSec.setText("-1");
		prevSec.setLayoutParams(params);
		prevSec.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				seekbar.setProgress(seekbar.getProgress() - 1);
			}
		});
		
		Button nextSec = new Button(getApplicationContext());
//		nextSec.setBackgroundResource(R.drawable.gradient_white);
		nextSec.setTextColor(Color.BLACK);
		nextSec.setText("+1");
		nextSec.setLayoutParams(params);
		nextSec.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				seekbar.setProgress(seekbar.getProgress() + 1);
			}
		});
		
		Button prevSec10 = new Button(getApplicationContext());
//		prevSec10.setBackgroundResource(R.drawable.gradient_white);
		prevSec10.setTextColor(Color.BLACK);
		prevSec10.setText("-10");
		prevSec10.setLayoutParams(params);
		prevSec10.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				seekbar.setProgress(seekbar.getProgress() - 10);
			}
		});
		
		Button nextSec10 = new Button(getApplicationContext());
//		nextSec10.setBackgroundResource(R.drawable.gradient_white);
		nextSec10.setTextColor(Color.BLACK);
		nextSec10.setText("+10");
		nextSec10.setLayoutParams(params);
		nextSec10.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				seekbar.setProgress(seekbar.getProgress() + 10);
			}
		});
		
		LinearLayout buttonLayout = new LinearLayout(getApplicationContext());
		buttonLayout.setPadding(20, 0, 20, 0);
		buttonLayout.addView(prevSec10);
		buttonLayout.addView(prevSec);
		buttonLayout.addView(nextSec);
		buttonLayout.addView(nextSec10);
		
		layout.addView(curValue);
		layout.addView(seekbar);
		layout.addView(linearLayout);
		layout.addView(buttonLayout);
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
}
