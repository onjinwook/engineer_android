package com.robotis.smart;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import androidx.core.app.ActivityCompat;
import android.widget.ImageView;

public class SplashActivity extends Activity {
	ImageView mImageView;

	Handler mHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			startActivity(new android.content.Intent(SplashActivity.this, HomeActivity.class));
			finish();
		}
	};

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.splash);
		mImageView = (ImageView) findViewById(R.id.lodingPage);
		mImageView.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.loading_page)));

		initialize();

		// Android 12 (API 31) 이상에서는 BLUETOOTH_SCAN 권한 체크 필요
		if (hasBluetoothScanPermission()) {
			BluetoothAdapter.getDefaultAdapter().startDiscovery();
		}
	}

	private void initialize() {
		mHandler.sendEmptyMessageDelayed(0, 1000);
	}

	@Override
	public void onBackPressed() {
		mHandler.sendEmptyMessage(0);
	}

	@Override
	protected void onDestroy() {
		// Android 12 (API 31) 이상에서는 BLUETOOTH_SCAN 권한 체크 필요
		if (hasBluetoothScanPermission()) {
			BluetoothAdapter.getDefaultAdapter().cancelDiscovery();
		}
		((BitmapDrawable) mImageView.getDrawable()).getBitmap().recycle();
		super.onDestroy();
	}

	private boolean hasBluetoothScanPermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			return ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
		}
		return true;
	}
}
