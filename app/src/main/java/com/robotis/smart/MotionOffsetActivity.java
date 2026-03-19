package com.robotis.smart;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnCancelListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.preference.PreferenceManager;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.sdk.connection.UartService;
import com.robotis.smart.util.Offset;
import com.robotis.ui.connection.BTConnectionDialog;
import com.robotis.ui.connection.BTConnectionDialog.OClickListener;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;

public class MotionOffsetActivity extends AppCompatActivity {
//	private Connection mConnection;
	Dynamixel mDxl;
	ImageView mIvOffset;
	ImageView mIvNext;
	ImageView mIvPrev;
	TextView mDescription;
	
	public static final String PROJECT = "project";

	String[] mOffsetImages;
	int mIndex = 0;

	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.motion_offset);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mActivity = this;
		mHandler = new Handler();
		
		mDxl = new Dynamixel();
		if (mDxl.getConnection() == null) {
			mDxl.setConnection(((ApplicationROBOTIS) getApplication()).mConnection);
		}
		
//		if (getIntent() != null) {
//			String project = getIntent().getStringExtra(PROJECT);
//			if (getString(R.string.example_15).equalsIgnoreCase(project)) {
//				mOffsetImages = EXAMPLE_15_OFFSET_RID;
//			} else if (getString(R.string.example_16).equalsIgnoreCase(project)) {
//				mOffsetImages = EXAMPLE_16_OFFSET_RID;
//			} else if (getString(R.string.example_17).equalsIgnoreCase(project)) {
//				mOffsetImages = EXAMPLE_17_OFFSET_RID;
//			} else if (getString(R.string.example_18).equalsIgnoreCase(project)) {
//				mOffsetImages = EXAMPLE_18_OFFSET_RID;
//			}
//		}

		mOffsetImages = new String[4];
		for (int i = 0; i < 4; i++) {
			File offsetFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).PROJECT_NAME + "_0" + (i + 1) + ".offset");
			if (offsetFile.exists()) {
				mOffsetImages[i] = offsetFile.getAbsolutePath();
			} else {
				break;
			}
		}

		mDescription = (TextView) findViewById(R.id.tvDescription);
		mDescription.setTextColor(Color.WHITE);
		
		if (mOffsetImages != null && mOffsetImages[mIndex] != null) {
			mIvOffset = (ImageView) findViewById(R.id.ivOffset);
			mIvOffset.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeFile(mOffsetImages[mIndex])));
			
			mIvNext = (ImageView) findViewById(R.id.ivNext);
			mIvNext.setVisibility(View.VISIBLE);
			mIvNext.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					mIndex++;
					if (mIndex >= mOffsetImages.length - 1) {
						mIvNext.setVisibility(View.GONE);
					}
					
					mIvPrev.setVisibility(View.VISIBLE);
					
					try {
						((BitmapDrawable) mIvOffset.getDrawable()).getBitmap().recycle();
					} catch (Exception e) {
						e.printStackTrace();
					}
					mIvOffset.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeFile(mOffsetImages[mIndex])));
				}
			});
			
			mIvPrev = (ImageView) findViewById(R.id.ivPrev);
			mIvPrev.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					mIndex--;
					if (mIndex <= 0) {
						mIvPrev.setVisibility(View.GONE);
					}
					
					mIvNext.setVisibility(View.VISIBLE);

					try {
						((BitmapDrawable) mIvOffset.getDrawable()).getBitmap().recycle();
					} catch (Exception e) {
						e.printStackTrace();
					}
					mIvOffset.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeFile(mOffsetImages[mIndex])));
				}
			});
		} else {
			mDescription.setText(getString(R.string.motion_offset_desc_custom));
		}
		
		Button download = (Button) findViewById(R.id.btnMotionOffsetDownload);
		download.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View arg0) {
				Toast.makeText(getApplicationContext(), R.string.motion_offset_download_start, Toast.LENGTH_SHORT).show();

				new Handler().postDelayed(new Runnable() {
					@Override
					public void run() {
						try {
							int[] data = null;
							int model = 0;

							if (mDxl.getConnection() == null) {
								mDxl.setConnection(((ApplicationROBOTIS) getApplication()).mConnection);
							}

							// check model Id
							byte[] ping_tx = { (byte)0xFF, (byte)0xFF, (byte)0xFD, (byte)0x00, (byte)0xC8, (byte)0x03, (byte)0x00, (byte)0x01, (byte)0x3B, (byte)0xFA }; // ping
							for (int index = 0; index < 2; index++) {
								mDxl.clearInputStream();
								mDxl.write(ping_tx);
								sleep();
							}

							data = mDxl.readInputStream();
							try {
								model = data[9] | (data[10] << 8);
							} catch (Exception e) {
							}
							Log.i("ROBOTIS", "model data " + Arrays.toString(data));
							Log.i("ROBOTIS", "model " + model);

							if (model == 0) {
								Toast.makeText(getApplicationContext(), R.string.motion_offset_download_error_unknown_controller, Toast.LENGTH_SHORT).show();
								exitEditMode();
								return;
							} else if (model == 370) {//CM-200
								//pass
							} else {
								Toast.makeText(getApplicationContext(), R.string.motion_offset_download_error_invalid_controller, Toast.LENGTH_SHORT).show();
								exitEditMode();
								finish();
								return;
							}

							// read present position
							int[] servoPosions = new int[8];
							for (int index = 0; index < 3; index++) {
								data = mDxl.read(200, 156, 16);
								if (data != null) {
									break;
								}
							}

							if (data == null) {
								Toast.makeText(getApplicationContext(), R.string.motion_offset_read_present_position_error, Toast.LENGTH_SHORT).show();
								exitEditMode();
								return;
							} else {
								for (int index = 0; index < servoPosions.length; index++) {
									servoPosions[index] = data[index * 2] | (data[index * 2 + 1] << 8);
								}
							}

							// into edit mode
							mDxl.clearInputStream();
							mDxl.write("vE".getBytes());
							sleep();

							data = mDxl.readInputStream();
//					getDataString(data);

							// send command "Download" + "\r" (enter)
							mDxl.clearInputStream();
							mDxl.write("Download\r".getBytes());
							sleep();

							data = mDxl.readInputStream();
//					getDataString(data);

							// write download command
							mDxl.clearInputStream();
							mDxl.write(String.format("ld 800D000 %x\r", 512).getBytes());
							sleep();

							data = mDxl.readInputStream();
							String msg = getDataString(data);
							if (msg == null) {
//						Log.i("ROBOTIS", "null 1");
								return;
							}

							// check message "Ready"
							//TODO
							if (msg.indexOf("Ready") >= 0) {
								// make offset data
								mDxl.clearInputStream();
								int[] offset26 = new int[26];
								for (int index = 0; index < servoPosions.length; index++) {
									try {
										offset26[index + 3] = servoPosions[index] - 512;
									} catch (Exception e) {
										offset26[index] = 0;
									}
								}
//						Log.i("ROBOTIS", Arrays.toString(offset26));
								byte[] params = Offset.makeOffsetStram(offset26);
								byte[] params256 = new byte[256];
								long byteSum = 0;;

								// make byteSum
								for (byte b : params) {
									byteSum += b;
								}

								// write offset data
								mDxl.setDelay(0);
								System.arraycopy(params, 0, params256, 0, 256);
								mDxl.write(params256);
								System.arraycopy(params, 256, params256, 0, 256);
								mDxl.write(params256);
								mDxl.write(new byte[] {(byte)(byteSum & 0xff)});
								mDxl.setDelay(Dynamixel.DEFAULT_DELAY);
								sleep();

								data = mDxl.readInputStream();
								msg = getDataString(data);
								if (msg == null) {
//							Log.i("ROBOTIS", "null 2");
									Toast.makeText(getApplicationContext(), R.string.motion_offset_download_error, Toast.LENGTH_SHORT).show();
									return;
								}

								// TODO if Success
								if (msg.indexOf("Success") >= 0) {
									Toast.makeText(getApplicationContext(), R.string.motion_offset_download_ok, Toast.LENGTH_SHORT).show();
								} else {
									Toast.makeText(getApplicationContext(), R.string.motion_offset_download_error, Toast.LENGTH_SHORT).show();
								}

								exitEditMode();
							} else {
								Toast.makeText(getApplicationContext(), R.string.motion_offset_ready_error, Toast.LENGTH_SHORT).show();
								exitEditMode();
								return;
							}
						} catch (Exception e) {
							Toast.makeText(getApplicationContext(), R.string.motion_offset_download_error_broken_pipe, Toast.LENGTH_SHORT).show();
							e.printStackTrace();
							finish();
						}
					}
				},500);
			}

			private void exitEditMode() throws IOException {
				// exit edit mode
				mDxl.write("go\r".getBytes());
				mDxl.write("exit\r".getBytes());
			}
			
			private void sleep() throws IOException {
//				int delay = 300;
				int delay = 1000;
				long startTime = System.currentTimeMillis();
				while (System.currentTimeMillis() - startTime < delay) {
					if (mDxl != null && mDxl.getConnection() != null) {
						if (mDxl.getConnection().available() > 0) {
							break;
						}
					}
				}
			}

			private String getDataString(int[] data) {
				byte[] dataByte = null;
						
				if (data == null) {
					Log.i("ROBOTIS", "=> " + null);
				} else {
					dataByte = new byte[data.length];
					for (int index = 0; index < dataByte.length; index++) {
						dataByte[index] = (byte) data[index];
					}
//					Log.i("ROBOTIS", "" + new String(dataByte));
					
//					String buf = "";
//				    for (int b : data) {
//				        buf += String.format("%02x", (0xFF & b)).toUpperCase() + " ";
//				    }
//				    Log.i("ROBOTIS", buf);
				}
				
				if (dataByte == null) {
					return null;
				}
				return new String(dataByte);
			}
		});
		
		String address = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
		try {
			connectToAccessory(address);
		} catch (Exception e) {
			e.printStackTrace();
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
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == DeviceListActivity.REQ_CODE) {
			String address = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
			try {
				connectToAccessory(address);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		super.onActivityResult(requestCode, resultCode, data);
	}
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
		
		try {
			((BitmapDrawable) mIvOffset.getDrawable()).getBitmap().recycle();
		} catch (Exception e) {
			e.printStackTrace();
		}		
		
		if (mDxl != null) {
			try {
				mDxl.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		((ApplicationROBOTIS) mActivity.getApplication()).unbindService();
		((ApplicationROBOTIS) mActivity.getApplication()).onTerminate();
		
		try {
			LocalBroadcastManager.getInstance(mActivity).unregisterReceiver(mUARTStatusChangeReceiver);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void connectToAccessory(String address) throws Exception {
		String typeBt = PreferenceManager.getDefaultSharedPreferences(mActivity).getString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20);
		if (typeBt.equals(DeviceListActivity.TYPE_BT_BLE)) {
			connect(new String[] {address});
		} else {
			connect(address);
		}
	}
	
	//BLE
	Activity mActivity;
	String[] mAddress = null;
	private String mTypeBT = null;
	private boolean mConnected = false;
	private HashMap<String, Boolean> mConnectionMap;
	private Handler mHandler = null;
	int mAddressIndex = 0;
	
	private ServiceConnection mServiceConnection = new ServiceConnection() {
	    public void onServiceConnected(ComponentName className, IBinder rawBinder) {
	     	((ApplicationROBOTIS) mActivity.getApplication()).mUartService = ((UartService.LocalBinder) rawBinder).getService();
	     		if (!((ApplicationROBOTIS) mActivity.getApplication()).mUartService.initialize()) {
	     			// TODO 메시지 표시 또는 종료
	// 				finish();
	             } else {
	             	((ApplicationROBOTIS) mActivity.getApplication()).mUartService.setAddress(PreferenceManager.getDefaultSharedPreferences(mActivity).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null));
	             	((ApplicationROBOTIS) mActivity.getApplication()).initService();
	             	((ApplicationROBOTIS) mActivity.getApplication()).mUartService.connect(mAddress[mAddressIndex++]);
	             	mConnectionMap = new HashMap<String, Boolean>();
	             }
	     }
	
	     public void onServiceDisconnected(ComponentName classname) {
	     	((ApplicationROBOTIS) mActivity.getApplication()).mUartService = null;
	     }
	 };
 
	 private final BroadcastReceiver mUARTStatusChangeReceiver = new BroadcastReceiver() {
	     public void onReceive(Context context, Intent intent) {
	         String action = intent.getAction();
	         final String address = intent.getStringExtra(UartService.EXTRA_ADDRESS);
	
				if (action.equals(UartService.ACTION_GATT_CONNECTED)) {
					mHandler.post(new Runnable() {
						public void run() {
							Log.d("ROBOTIS", "ACTION_GATT_CONNECTED : " + getConnectionCount());
							mConnectionMap.put(address, true);
							
							if (mAddressIndex < mAddress.length) {
								((ApplicationROBOTIS) mActivity.getApplication()).mUartService.connect(mAddress[mAddressIndex++]);
							} else {
								if (mConnectionMap.size() == mAddress.length) {
									if (getConnectionCount() > 0) {
										mConnected = true;
									}
								}
							}
						}
	         	 });
	         }
	        
	         if (action.equals(UartService.ACTION_GATT_DISCONNECTED)) {
	         	mHandler.post(new Runnable() {
	                  public void run() {
							Log.d("ROBOTIS", "ACTION_GATT_DISCONNECTED");
							mConnectionMap.put(address, false);
							((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close(address);
	
							if (mConnectionMap.size() == mAddress.length) {
								if (getConnectionCount() > 0) {
									mConnected = true;
								} else {
									mConnected = false;
								}
							}
	
							if (!mConnected) {
								((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close();
							} else {
								//TODO
	//							if (mPaused) {
	////								Log.i("ROBOTIS", "-------------------- getConnectionCount() : " + getConnectionCount() + " / " + mConnectionMap.size() + " / " + mAddress.length);
	//								Log.d("ROBOTIS", "Attempt to reconnect................");
	//								((ApplicationROBOTIS) mContext).mUartService.connect(address);
	//							}
							}
							// setUiState();
	                  }
	              });
	         }
	         
	         if (action.equals(UartService.ACTION_GATT_SERVICES_DISCOVERED)) {
	//         	Log.i("ROBOTIS", "ACTION_GATT_SERVICES_DISCOVERED");
	         	((ApplicationROBOTIS) mActivity.getApplication()).mUartService.enableTXNotification(address);
	         }
	
	         if (action.equals(UartService.ACTION_DATA_AVAILABLE)) {
	//         	Log.d("ROBOTIS", "ACTION_DATA_AVAILABLE");
	          }
	
	         if (action.equals(UartService.DEVICE_DOES_NOT_SUPPORT_UART)){
	//         	Log.i("ROBOTIS", "DEVICE_DOES_NOT_SUPPORT_UART");
	//         	mService.disconnect(address);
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
		
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
			new AsysncTaskConnect().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, "", null, null);
		else
			new AsysncTaskConnect().execute("", null, null);
	}
	
	
	private class AsysncTaskConnect extends AsyncTask<String, Void, Void>
	{
		private BTConnectionDialog dialog;
		
		@Override
		protected void onPostExecute(Void result) {
			if (dialog.isShowing() == true) {
				if (!mConnected) {
					dialog.setMessage(getString(R.string.cant_connect));
					dialog.setButtonsEnable(true);
					dialog.stopSpin();
				} else {
					getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
					try {
						dialog.dismiss();
					} catch (Exception e) {
						e.printStackTrace();
					}
					Toast.makeText(getApplicationContext(), getString(R.string.connected), Toast.LENGTH_SHORT).show();
					
//					if (mConnectionMap != null && mConnectionMap.size() > 0) {
//						int count = getConnectionCount();
//						Toast.makeText(getApplicationContext(), String.format(getString(R.string.connected_no), count), Toast.LENGTH_LONG).show();
//					} else {
//						Toast.makeText(getApplicationContext(), getString(R.string.connected), Toast.LENGTH_SHORT).show();
//					}

//					// Create the result Intent and include the MAC address
//					Intent intent = new Intent();
//					intent.putExtra(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, mAddress[0]);
//
//					// Set result and finish this Activity
//					setResult(Activity.RESULT_OK, intent);
					//TODO 연결 처리
					
//					startActivity(intent);
				}
			}
			
			// TODO 메시지 표시 또는 종료 
//			finish();
		}

		@Override
		protected void onPreExecute() {
			if (mAddress == null) {
				return;
			}
			
			mConnected = false;
			
			dialog = new BTConnectionDialog(mActivity);
			dialog.setMessage(getString(R.string.connecting));
			dialog.setCanceledOnTouchOutside(false);
			
			dialog.setOnClickListener(new OClickListener() {
				@Override
				public void onRetryClick(View view) {
					try {
						dialog.dismiss();
					} catch (Exception e) {
						e.printStackTrace();
					}
					if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
						new AsysncTaskConnect().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, "", null, null);
					else
						new AsysncTaskConnect().execute("", null, null);
				}
				
				@Override
				public void onDeviceClick(View view) {
					Intent intent = new Intent(getApplicationContext(), DeviceListActivity.class);
					MotionOffsetActivity.this.startActivityForResult(intent, DeviceListActivity.REQ_CODE);
					try {
						dialog.dismiss();
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			});
			
			dialog.setOnCancelListener(new OnCancelListener() {
				@Override
				public void onCancel(DialogInterface arg0) {
					finish();
				}
			});
			
			try {
				dialog.show();
				dialog.setButtonsEnable(false);
			} catch (Exception e) {
				e.printStackTrace();
			}
		
		}
		
		@Override
		protected Void doInBackground(String... params) {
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
						mConnectionMap.put(mAddress[0], true);
					} else {
					}
				} catch (Exception e) {
					e.printStackTrace();
				}				
			} else if (DeviceListActivity.TYPE_BT_BLE.equals(mTypeBT)) {
				((ApplicationROBOTIS) mActivity.getApplication()).mConnection = new BTConnection();
				
				sleep(5000);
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
		}
 }
	
	private void initBLEService() {
		cleanBLEService();
		
		((ApplicationROBOTIS) mActivity.getApplication()).mServiceConnection = mServiceConnection;
		((ApplicationROBOTIS) mActivity.getApplication()).bindService();

     LocalBroadcastManager.getInstance(mActivity).registerReceiver(mUARTStatusChangeReceiver, makeGattUpdateIntentFilter());
 }

	private void cleanBLEService() {
		if (((ApplicationROBOTIS) mActivity.getApplication()).mUartService != null) {
			((ApplicationROBOTIS) mActivity.getApplication()).mUartService.disconnect();
			((ApplicationROBOTIS) mActivity.getApplication()).mUartService.close();
		}
		
//		try {
//			getApplication().unbindService(mServiceConnection);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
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
