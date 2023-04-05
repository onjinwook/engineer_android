package com.robotis.smart;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.support.v4.app.ActivityCompat;
import android.widget.ImageView;
import android.widget.Toast;

public class SplashActivity extends Activity {
	ImageView mImageView;

	Handler mHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			startActivity(new Intent(SplashActivity.this, HomeActivity.class));
			finish();
		}
	};

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

//		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
//			requestBtPermissionForAboveS();
//			return;
//		}

		setContentView(R.layout.splash);
		mImageView = (ImageView) findViewById(R.id.lodingPage);
		mImageView.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.loading_page)));

		// kigate : �Ʒ��� ���� ȣ���� ��� recycle �Ǿ� (�ٷ�) ������ ������ �߻� 
//		mImageView.setImageResource(R.drawable.loading_page);

//		boolean display = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean(getString(R.string.setting_image_display_in_gallery), false);
//		SettingActivity.doImageDisplayInGallery(new File(ApplicationROBOTIS.SMART_DIR), display);
//		new CustomMediaScanner(getApplicationContext(), 30000).scan(new File(ApplicationROBOTIS.SMART_DIR));

		initialize();

		BluetoothAdapter.getDefaultAdapter().startDiscovery();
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

//		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
//			requestBtPermissionForAboveS();
//			super.onDestroy();
//			return;
//		}
		BluetoothAdapter.getDefaultAdapter().cancelDiscovery();
		((BitmapDrawable) mImageView.getDrawable()).getBitmap().recycle();
		super.onDestroy();
	}

	private void requestBtPermissionForAboveS() {
//		if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//			requestPermissions(new String[] {
//					Manifest.permission.BLUETOOTH,
//					Manifest.permission.BLUETOOTH_SCAN,
//			}, 1);
//		}
	}
}
