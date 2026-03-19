package com.robotis.smart;

import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;

public class TouchActivity extends AppCompatActivity implements OnTouchListener {
	
	LinearLayout mLayout;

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
		
		int position = 1;
		for (int indexX = 0; indexX < 5; indexX++) {
			LinearLayout linearLayout = new LinearLayout(getApplicationContext());
			LayoutParams param = new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT);
			param.weight = 1;
			linearLayout.setLayoutParams(param);
			linearLayout.setOrientation(LinearLayout.HORIZONTAL);
			
			for (int indexY = 0; indexY < 5; indexY++) {
				TextView textView = new TextView(getApplicationContext());
				textView.setTextColor(Color.WHITE);
				textView.setLayoutParams(param);
				textView.setGravity(Gravity.CENTER);
				textView.setText("" + (position++));
				textView.setBackgroundResource(R.drawable.border_white);
				textView.setTag(new Point(indexX + 1, indexY + 1));
				textView.setOnTouchListener(this);
				
				linearLayout.addView(textView);
			}
			mLayout.addView(linearLayout);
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
	public boolean onTouch(View v, MotionEvent event) {
		switch (event.getAction()) {
			case MotionEvent.ACTION_DOWN:
				for (int indexX = 0; indexX < 5; indexX++) {
					LinearLayout linearLayout =  (LinearLayout) mLayout.getChildAt(indexX);
					for (int indexY = 0; indexY < 5; indexY++) {
						TextView textView = (TextView) linearLayout.getChildAt(indexY);
						textView.setBackgroundResource(R.drawable.border_white);
					}
				}
				((TextView) v).setBackgroundResource(R.drawable.border_yellow);
				break;
			case MotionEvent.ACTION_UP:
				((TextView) v).setBackgroundResource(R.drawable.border_white);
				break;
			default:
				break;
		}

		return false;
	}
}
