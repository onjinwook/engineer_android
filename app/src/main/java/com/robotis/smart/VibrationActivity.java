package com.robotis.smart;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Vibrator;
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

public class VibrationActivity extends AppCompatActivity {
	
	private static final int MAX_VALUE = 255;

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
		curValue.setText(String.format(getString(R.string.vibration_description), 0));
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
				curValue.setText(String.format(getString(R.string.vibration_description), progress));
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
		
		Button button = new Button(getApplicationContext());
//		button.setBackgroundResource(R.drawable.gradient_white);
		button.setTextColor(Color.BLACK);
		button.setText(R.string.preview);
		button.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				int value = 0;
				try {
					value = seekbar.getProgress();
					Vibrator viberator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
					viberator.vibrate(value * 10);
				} catch (NumberFormatException e) {
				}
			}
		});
		
		layout.addView(curValue);
		layout.addView(seekbar);
		layout.addView(linearLayout);
		layout.addView(button);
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
