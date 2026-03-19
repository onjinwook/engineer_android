package com.robotis.smart;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.preference.PreferenceManager;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.sdk.connection.UartService;
import com.robotis.ui.connection.DeviceListActivity;

import java.util.HashMap;
import java.util.Iterator;

public class SmartConnection {
	final static String ACTION_ACL_READY = "ACTION_ACL_READY";
	final static String ACTION_ACL_CONNECTED = "ACTION_ACL_CONNECTED";
	final static String ACTION_ACL_NOT_CONNECTED = "ACTION_ACL_NOT_CONNECTED";

	private Activity mActivity;

//	private Handler mToastHandler = new Handler(new Callback() {
//		@Override
//		public boolean handleMessage(Message msg) {
//			Toast.makeText(mActivity, msg.obj.toString(), Toast.LENGTH_LONG).show();
//			return true;
//		}
//	});

	private Handler mToastHandler = new Handler(Looper.getMainLooper()) {
		@Override
		public void handleMessage(Message msg) {
			Toast.makeText(mActivity, msg.obj.toString(), Toast.LENGTH_LONG).show();
		}
	};

	private static SmartConnection mInstance = null;

	public static SmartConnection getInstance(Activity activity) {
		if (mInstance == null) {
			mInstance = new SmartConnection(activity);
		}

		return mInstance;
	}

	SmartConnection(Activity activity) {
		super();
		this.mActivity = activity;
		mHandler = new Handler(Looper.getMainLooper());
	}

	Object mObject = new Object();
	public boolean start(String address) {
		if (address == null) {
			return false;
		}

        try {
			connectToAccessory(address);
			//TODO
			Log.i("ROBOTIS", "### connectToAccessory then start 0");
			synchronized (mObject) {
				Log.i("ROBOTIS", "### connectToAccessory then start 1");
				mObject.wait();
				Log.i("ROBOTIS", "### connectToAccessory then start 2 mConnected : " + mConnected);
				if (!mConnected) {
					Log.i("ROBOTIS", "### connectToAccessory then start 3");
					stop();
					Log.i("ROBOTIS", "### connectToAccessory then start 4");
				}
				Log.i("ROBOTIS", "### connectToAccessory then start 5");

				if (!mConnected) {
					Message msg = new Message();
					msg.obj = mActivity.getString(R.string.cant_connect_to_the_device);
					mToastHandler.sendMessage(msg);
				}

				return mConnected;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public void stop() {
		((ApplicationROBOTIS) mActivity.getApplication()).unbindService();
		((ApplicationROBOTIS) mActivity.getApplication()).onTerminate();

		try {
			LocalBroadcastManager.getInstance(mActivity).unregisterReceiver(mUARTStatusChangeReceiver);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void connectToAccessory(String address) throws Exception {
//	    Log.i("ROBOTIS", "### connectToAccessory address : " + address);
		String typeBt = PreferenceManager.getDefaultSharedPreferences(mActivity).getString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20);
		if (typeBt.equals(DeviceListActivity.TYPE_BT_BLE)) {
			if (Build.VERSION.SDK_INT  >= 19) {
				connect(new String[] {address});
			} else {
				Message msg = new Message();
				msg.obj = Build.VERSION.SDK_INT + " : " + mActivity.getString(R.string.not_supported_bt_410);
				mToastHandler.sendMessage(msg);
				throw new Exception();
			}
		} else {
			connect(address);
		}

	}

	// BLE
	String[] mAddress = null;
	private String mTypeBT = null;
	private boolean mConnected = false;
	private HashMap<String, Boolean> mConnectionMap;
	private Handler mHandler = null;
	int mAddressIndex = 0;
	
	private ServiceConnection mServiceConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder rawBinder) {
			Log.i("ROBOTIS", "### ServiceConnection onServiceConnected");
        	((ApplicationROBOTIS) mActivity.getApplication()).mUartService = ((UartService.LocalBinder) rawBinder).getService();
			if (!((ApplicationROBOTIS) mActivity.getApplication()).mUartService.initialize()) {
				// TODO 메시지 표시 또는 종료
				Log.i("ROBOTIS", "### not UartService initialize");
//    				finish();
			} else {
				((ApplicationROBOTIS) mActivity.getApplication()).mUartService.setAddress(PreferenceManager.getDefaultSharedPreferences(mActivity).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null));
				((ApplicationROBOTIS) mActivity.getApplication()).initService();
				((ApplicationROBOTIS) mActivity.getApplication()).mUartService.connect(mAddress[mAddressIndex++]);
				mConnectionMap = new HashMap<String, Boolean>();
				Log.i("ROBOTIS", "### UartService initialize");
			}
        }

        public void onServiceDisconnected(ComponentName classname) {
			Log.i("ROBOTIS", "### ServiceConnection onServiceDisconnected");
        	((ApplicationROBOTIS) mActivity.getApplication()).mUartService = null;
        }
    };
    
    private final BroadcastReceiver mUARTStatusChangeReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
//			Log.d("ROBOTIS", "################## mUARTStatusChangeReceiver onReceive. : " + intent.getAction());
            String action = intent.getAction();
            final String address = intent.getStringExtra(UartService.EXTRA_ADDRESS);
            
            if (mConnectionMap == null) {
            	mConnectionMap = new HashMap<String, Boolean>();
            }

			if (action.equals(UartService.ACTION_GATT_CONNECTED)) {
				Message msg = new Message();
				msg.obj = mActivity.getString(R.string.connected);
				mToastHandler.sendMessage(msg);

				mHandler.post(new Runnable() {
					public void run() {
						Log.d("ROBOTIS", "### ACTION_GATT_CONNECTED : " + getConnectionCount());
						mConnectionMap.put(address, true);
						
						if (mAddressIndex < mAddress.length) {
							((ApplicationROBOTIS) mActivity.getApplication()).mUartService.connect(mAddress[mAddressIndex++]);
						} else {
							if (mConnectionMap.size() == mAddress.length) {
								if (getConnectionCount() > 0) {
									mConnected = true;
									((ApplicationROBOTIS) mActivity.getApplication()).mConnected = true;
								}
							}
						}
					}
		            	 });
            }
           
            if (action.equals(UartService.ACTION_GATT_DISCONNECTED)) {
				Message msg = new Message();
				msg.obj = mActivity.getString(R.string.disconnected);
				mToastHandler.sendMessage(msg);

            	mHandler.post(new Runnable() {
                     public void run() {
						Log.d("ROBOTIS", "### ACTION_GATT_DISCONNECTED");
						mConnectionMap.put(address, false);
						((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close(address);

						if (mConnectionMap.size() == mAddress.length) {
							if (getConnectionCount() > 0) {
								mConnected = true;
								((ApplicationROBOTIS) mActivity.getApplication()).mConnected = true;
							} else {
								mConnected = false;
								((ApplicationROBOTIS) mActivity.getApplication()).mConnected = false;
							}
						}

						if (!mConnected) {
							((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close();
						} else {
							//TODO
						}
						// setUiState();
                     }
                 });
            }
            
            if (action.equals(UartService.ACTION_GATT_SERVICES_DISCOVERED)) {
//            	Log.i("ROBOTIS", "ACTION_GATT_SERVICES_DISCOVERED");
            	((ApplicationROBOTIS) mActivity.getApplication()).mUartService.enableTXNotification(address);
            }

            if (action.equals(UartService.ACTION_DATA_AVAILABLE)) {
//            	Log.d("ROBOTIS", "ACTION_DATA_AVAILABLE");
             }

            if (action.equals(UartService.DEVICE_DOES_NOT_SUPPORT_UART)){
//            	Log.i("ROBOTIS", "DEVICE_DOES_NOT_SUPPORT_UART");
//            	mService.disconnect(address);
            }
        }
    };
    
    private int getConnectionCount() {
		int count = 0;
		
		if (mConnectionMap == null) {
			return count;
		}
		
		Iterator<String> keys = mConnectionMap.keySet().iterator();
        while(keys.hasNext()){
            String key = keys.next();
            if (mConnectionMap.get(key)) {
            	count++;
            }
        }
		
		return count;
	}
    
    public void connect(String address) {
		mTypeBT = DeviceListActivity.TYPE_BT_20;
		
		mAddress = new String[] {address};

		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
			new AsysncTaskConnect().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, "", null, null);
		else
			new AsysncTaskConnect().execute("", null, null);
	}
	
	public void connect(String[] address) {
		mTypeBT = DeviceListActivity.TYPE_BT_BLE;
		
		mAddressIndex = 0;
		mAddress = address;
		
		initBLEService();
		Log.i("ROBOTIS", "### initBLEService");

		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
			new AsysncTaskConnect().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, "", null, null);
		else
			new AsysncTaskConnect().execute("", null, null);
	}

	private class AsysncTaskConnect extends AsyncTask<String, Void, Void>
	{
//		private BTConnectionDialog dialog;
		@Override
		protected void onPostExecute(Void result) {
			Log.i("ROBOTIS", "### AsysncTaskConnect onPostExecute");
			// TODO 메시지 표시 또는 종료
//			finish();
			if (((ApplicationROBOTIS) mActivity.getApplication()).mConnected == true) {
				mActivity.sendBroadcast(new Intent(ACTION_ACL_CONNECTED));
			} else if (((ApplicationROBOTIS) mActivity.getApplication()).mConnected == false) {
				mActivity.sendBroadcast(new Intent(ACTION_ACL_NOT_CONNECTED));
			}
		}

		@Override
		protected void onPreExecute() {
			Log.i("ROBOTIS", "### AsysncTaskConnect onPreExecute");
			if (mAddress == null) {
				return;
			}
			
			mConnected = false;
			((ApplicationROBOTIS) mActivity.getApplication()).mConnected = false;
		}
		
		@Override
		protected Void doInBackground(String... params) {
			Log.i("ROBOTIS", "### AsysncTaskConnect doInBackground");
			if (((ApplicationROBOTIS) mActivity.getApplication()).mConnection != null) {
				try
				{
					((ApplicationROBOTIS) mActivity.getApplication()).onTerminate();
				} catch (Exception e)
				{
					e.printStackTrace();
				}
			}
			((ApplicationROBOTIS) mActivity.getApplication()).mConnection = null;

			if (DeviceListActivity.TYPE_BT_20.equals(mTypeBT)) {
				try
				{
					mConnectionMap = new HashMap<String, Boolean>();

					((ApplicationROBOTIS) mActivity.getApplication()).mConnection = new BTConnection(mAddress[0]);
					if (((ApplicationROBOTIS) mActivity.getApplication()).mConnection != null) {
						mConnected = true;
						((ApplicationROBOTIS) mActivity.getApplication()).mConnected = true;
						mConnectionMap.put(mAddress[0], true);

						Message msg = new Message();
						msg.obj = mActivity.getString(R.string.connected);
						mToastHandler.sendMessage(msg);
					} else {
					}
				} catch (Exception e) {
					e.printStackTrace();
				}				
			} else if (DeviceListActivity.TYPE_BT_BLE.equals(mTypeBT)) {
				Log.i("ROBOTIS", "### AsysncTaskConn### ServiceConnection onServiceConnectedect doInBackground 0");
				((ApplicationROBOTIS) mActivity.getApplication()).mConnection = new BTConnection();
				Log.i("ROBOTIS", "### AsysncTaskConnect doInBackground 1");
				
				sleep(5000);
				Log.i("ROBOTIS", "### AsysncTaskConnect doInBackground 2 : " + mConnected);
			}

			synchronized (mObject) {
				mObject.notify();
			}
			
			return null;
		}
	}
	
    private void sleep(int delay) {
		long startTime = System.currentTimeMillis();
		while (System.currentTimeMillis() - startTime < delay) {
			if (mConnected) {
				break;
			}

			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
    }
	
	private void initBLEService() {
		cleanBLEService();

		((ApplicationROBOTIS) mActivity.getApplication()).mServiceConnection = mServiceConnection;
		((ApplicationROBOTIS) mActivity.getApplication()).bindService();
  
        LocalBroadcastManager.getInstance(mActivity).registerReceiver(mUARTStatusChangeReceiver, makeGattUpdateIntentFilter());
		Log.d("ROBOTIS", "### mUARTStatusChangeReceiver registerReceiver.");
    }

	private void cleanBLEService() {
		if (((ApplicationROBOTIS) mActivity.getApplication()).mUartService != null) {
			((ApplicationROBOTIS) mActivity.getApplication()).mUartService.disconnect();
			((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close();
		}

		((ApplicationROBOTIS) mActivity.getApplication()).unbindService();
		
		try {
			LocalBroadcastManager.getInstance(mActivity).unregisterReceiver(mUARTStatusChangeReceiver);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static IntentFilter makeGattUpdateIntentFilter() {
        final IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UartService.ACTION_GATT_CONNECTED);
        intentFilter.addAction(UartService.ACTION_GATT_DISCONNECTED);
        intentFilter.addAction(UartService.ACTION_GATT_SERVICES_DISCOVERED);
        intentFilter.addAction(UartService.ACTION_DATA_AVAILABLE);
        intentFilter.addAction(UartService.DEVICE_DOES_NOT_SUPPORT_UART);
        return intentFilter;
    }
}
