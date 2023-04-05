package com.robotis.ui.connection;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.robotis.smart.R;


public class BTConnectionDialog extends Dialog implements android.view.View.OnClickListener {

	private int MARGIN = 20;

	private String mString;
	private ProgressBar mProgress;
	private TextView mText;

	private Button mBtnRetry;
	private Button mBtnDevice;

	private LinearLayout mProgressLayout;

	public BTConnectionDialog(Context context) {
		super(context);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		super.onCreate(savedInstanceState);

		WindowManager.LayoutParams lpWindow = new WindowManager.LayoutParams();
		lpWindow.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
		lpWindow.dimAmount = 0.8f;
		getWindow().setAttributes(lpWindow);

		LinearLayout root = new LinearLayout(getContext());
		root.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
		root.setGravity(Gravity.CENTER);
		root.setOrientation(LinearLayout.VERTICAL);

		setContentView(root);

		// progressBar & text
		Point size = new Point();
		getWindow().getWindowManager().getDefaultDisplay().getSize(size);
		LayoutParams progressParams = new LayoutParams(size.x - MARGIN * 2, LayoutParams.WRAP_CONTENT);

		mProgressLayout = new LinearLayout(getContext());
		mProgressLayout.setLayoutParams(progressParams);
		mProgressLayout.setGravity(Gravity.CENTER_VERTICAL);

		mProgress = new ProgressBar(getContext());
		mProgress.setIndeterminateDrawable(getContext().getResources().getDrawable(R.drawable.custom_progress_indeterminate));
		mProgress.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);

		mText = new TextView(getContext());
		mText.setPadding(0, 0, MARGIN, 0);
		mText.setText(mString);
		mText.setTextColor(Color.BLACK);

		mProgressLayout.addView(mProgress, 0);
		mProgressLayout.addView(mText);

		// Button retry & select device
		LayoutParams buttonParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
		buttonParams.weight = 1;

		LinearLayout buttonLayout = new LinearLayout(getContext());
		buttonLayout.setPadding(0, MARGIN, 0, 0);
		buttonLayout.setBackgroundColor(Color.DKGRAY);
		buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

		mBtnRetry = new Button(getContext());
		mBtnRetry.setTextColor(Color.GRAY);
		mBtnRetry.setId(0);
		mBtnRetry.setText(getContext().getString(R.string.retry));
		mBtnRetry.setLayoutParams(buttonParams);
		mBtnRetry.setOnClickListener(this);

		mBtnDevice = new Button(getContext());
		mBtnDevice.setTextColor(Color.GRAY);
		mBtnDevice.setId(1);
		mBtnDevice.setText(getContext().getString(R.string.select_device));
		mBtnDevice.setLayoutParams(buttonParams);
		mBtnDevice.setOnClickListener(this);

		buttonLayout.addView(mBtnRetry);
		buttonLayout.addView(mBtnDevice);

		root.addView(mProgressLayout);
		root.addView(buttonLayout);
	}

	public void setMessage(String string) {
		mString = string;
		if (mText != null) {
			mText.setText(mString);
		}
	}

	public void startSpin() {
		mProgressLayout.removeViewAt(0);
		mProgress = new ProgressBar(getContext());
		mProgress.setIndeterminateDrawable(getContext().getResources().getDrawable(R.drawable.custom_progress_indeterminate));
		mProgress.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);
		mProgressLayout.addView(mProgress, 0);
	}

	public void stopSpin() {
		mProgressLayout.removeViewAt(0);
		mProgress = new ProgressBar(getContext());
		mProgress.setIndeterminateDrawable(getContext().getResources().getDrawable(R.drawable.ic_progress));
		mProgress.setPadding(MARGIN, MARGIN, MARGIN, MARGIN);
		mProgressLayout.addView(mProgress, 0);
	}

	public void setButtonsEnable(boolean enabled) {
		if (mBtnRetry != null && mBtnDevice != null) {
			mBtnRetry.setEnabled(enabled);
			mBtnDevice.setEnabled(enabled);

			if (enabled) {
				mBtnRetry.setTextColor(Color.BLACK);
				mBtnDevice.setTextColor(Color.BLACK);
			} else {
				mBtnRetry.setTextColor(Color.GRAY);
				mBtnDevice.setTextColor(Color.GRAY);
			}
		}
	}

	private OClickListener listener;
	public interface OClickListener {
		public void onRetryClick(View view);
		public void onDeviceClick(View view);
	}
	public void setOnClickListener(OClickListener listener) {
		this.listener = listener;
	}

	@Override
	public void onClick(View v) {
		if (listener != null) {
			if (v.getId() == mBtnRetry.getId()) {
				listener.onRetryClick(v);
			} else if (v.getId() == mBtnDevice.getId()) {
				listener.onDeviceClick(v);
			}
		}

	}
}
