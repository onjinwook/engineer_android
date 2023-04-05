package com.robotis.ui.connection;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Build.VERSION;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v4.view.ViewPager.OnPageChangeListener;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.smart.R;
import com.robotis.smart.SmartConnection;
import com.robotis.viewpagerindicator.TabPageIndicator;

import static com.robotis.smart.HomeActivity.BT_OUT;

public class DeviceListActivity extends AppCompatActivity {
	public static final String PREF_FILTER = "filter";
	public static final String PREF_EXTRA_DEVICE_ADDRESS = "extra_device_address";
	public static final String PREF_EXTRA_DEVICE_NAME = "extra_device_name";
	public static final String PREF_BLUETOOTH_TYPE = "bluetooth_type";
	public static final int REQ_CODE = 1;

	Activity mActivity;

	FragmentDeviceList mFragmentDeviceList;
	
	FragmentAdapter mAdapter;
	ViewPager mViewPager;
	TabPageIndicator mIndicator;
	
	SharedPreferences mPref;
    boolean mIsGoClicked = false;
    String[] mAddress = null;
	
	public static final String TYPE_BT_20 = "type_bt_20";
	public static final String TYPE_BT_BLE = "type_bt_ble";

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		mActivity = this;
		
		mPref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

		setContentView(R.layout.list_view_fragment);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		Log.i("ROBOTIS", "### isNavigationBar() : " + isNavigationBar());
		if (isNavigationBar()) {
			Resources resources = getApplicationContext().getResources();
			int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
			if (resourceId > 0) {

			}
		} else {
			getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);
			getWindow().clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN); // kigate fullscreen 에서 키보드가 표시될 때 화면 전체가 밀리는 것을 방지.
		}

		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);
		
		mFragmentDeviceList = new FragmentDeviceList();
		
        mAdapter = new FragmentAdapter(getSupportFragmentManager());

        mViewPager = (ViewPager)findViewById(R.id.pager);
        mViewPager.setAdapter(mAdapter);
        
//		ImageView imageView = (ImageView) findViewById(R.id.imageView);
//		imageView.setVisibility(View.VISIBLE);
//		if (VERSION.SDK_INT >= 16) {
//			imageView.setAlpha(0.8f);	
//		} else {
//			imageView.setAlpha(200);
//		}
        
        mIndicator = (TabPageIndicator)findViewById(R.id.indicator);
        mIndicator.setViewPager(mViewPager);
        mIndicator.setOnPageChangeListener(new OnPageChangeListener() {
			@Override
			public void onPageSelected(int arg0) {
			}
			
			@Override
			public void onPageScrolled(int arg0, float arg1, int arg2) {
			}
			
			@Override
			public void onPageScrollStateChanged(int arg0) {
				if (arg0 == 0) {
					if (mViewPager.getCurrentItem() == 0) {

					} else {
						//BLE
					}
				}
			}
		});
        
		if (!BTConnection.isEnableBluetooth()) {
			startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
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
		super.onResume();
		
		((ApplicationROBOTIS) getApplication()).onTerminate();
		
		if (DeviceListActivity.TYPE_BT_BLE.equalsIgnoreCase(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20))) {
			mViewPager.setCurrentItem(0);			
		} else {
			mViewPager.setCurrentItem(0);
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
	}
	
	@Override
	protected void onSaveInstanceState(Bundle outState) {
		super.onSaveInstanceState(outState);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		
//		((ApplicationROBOTIS) getApplication()).unbindService();
//		((ApplicationROBOTIS) getApplication()).onTerminate();

		//kigate disconnection 시키면 안됨
//		cleanBLEService();
	}

	public boolean isNavigationBar() {
		int id = getResources().getIdentifier("config_showNavigationBar", "bool", "android");
		return id > 0 && getResources().getBoolean(id);
	}

	class FragmentAdapter extends FragmentPagerAdapter {
    	
        public FragmentAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public android.support.v4.app.Fragment getItem(int position) {
			switch(position) {
			case 0:
				return mFragmentDeviceList;
			}
			return null;
        }

        @Override
        public CharSequence getPageTitle(int position) {
        	switch (position) {
    			case 0:
//    				return getString(R.string.tab_bt);
    				return "Device";
    			}
    			return null;
        }

        @Override
        public int getCount() {
    		return 1;
        }
    }
	
	public void connect(String address) {
		setResult(RESULT_OK);

		if (BT_OUT) {
			connectToDevice(address);
		} else {
			finish();
		}
	}
	
	public void connect(String[] address) {
		if (VERSION.SDK_INT < 19) {
			Toast.makeText(getApplicationContext(), getString(R.string.not_supported_bt_410), Toast.LENGTH_SHORT).show();
			return;
		}
		setResult(RESULT_OK);

		if (BT_OUT) {
			connectToDevice(address[0]);
		} else {
			finish();
		}
	}

	private void connectToDevice(String address) {
		if(VERSION.SDK_INT>= Build.VERSION_CODES.HONEYCOMB) {
		    Log.i("ROBOTIS", "### connectToDevice 01 : " + address);
            new ConnectToDevice().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, address, null, null);
        } else {
            Log.i("ROBOTIS", "### connectToDevice 02 : " + address);
            new ConnectToDevice().execute(address, null, null);
        }
	}

	private class ConnectToDevice extends AsyncTask<String, Void, Void>
	{
		private boolean mConnected = false;//사용하지 않음.

		@Override
		protected void onPostExecute(Void result) {
			if (!mConnected) {

			} else {
				if (BT_OUT) {
					finish();
				}
			}
		}

		@Override
		protected void onPreExecute() {
			Log.i("ROBOTIS", "### DeviceListActivity onPreExecute : " + ((ApplicationROBOTIS) getApplicationContext()).mConnected);
			if (((ApplicationROBOTIS) getApplicationContext()).mConnected) {
				((ApplicationROBOTIS) getApplication()).onTerminate();
			}
		}

		@Override
		protected Void doInBackground(String... params) {
			for (int i = 0; i < 100; i++) {
				if (!((ApplicationROBOTIS) getApplicationContext()).mConnected) {
					break;
				}

				try {
					Thread.sleep(50);
				} catch (Exception e) {

				}
			}

			mConnected = SmartConnection.getInstance(mActivity).start(params[0]);
			Log.i("ROBOTIS", "### DeviceListActivity doInBackground : " + mConnected);
			return null;
		}
	}
}
