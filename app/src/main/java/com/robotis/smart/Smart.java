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
import android.os.Handler.Callback;
import android.os.IBinder;
import android.os.Message;
import android.preference.PreferenceManager;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.sdk.connection.Dynamixel.PKT;
import com.robotis.sdk.connection.UartService;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.ControlTable.Data;
import com.robotis.smart.util.DynamixelSmart;
import com.robotis.ui.connection.DeviceListActivity;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;

public class Smart implements Runnable {
	final static int INS_READ = 2;
	final static int INS_WRITE = 3;
	
	private Activity mActivity;
	
	private ControlTable mTable;
	private Handler mWriteHandlerMain;
	private Handler mReadHandlerMain;
	private Handler mWriteHandlerLooper;
	private Handler mReadHandlerLooper;
	private Thread mThread;

	private long mRecvPacketTime = 0;

	private Handler mToastHandler = new Handler(new Callback() {
		@Override
		public boolean handleMessage(Message msg) {
			Toast.makeText(mActivity, msg.obj.toString(), Toast.LENGTH_LONG).show();
			return true;
		}
	});
	
	private boolean ready = false;
	private boolean run = true;

	public static int tempCount = 0;

	private static Smart mInstance = null;

	public static Smart getInstance(Activity activity) {
		if (mInstance == null) {
			mInstance = new Smart(activity);
		}

		return mInstance;
	}

	public Smart(Activity activity) {
		super();
		mRecvPacketTime = 0;
		this.mActivity = activity;
		mTable = new ControlTable(mActivity);
		mHandler = new Handler();
	}

	public long getRecvPacketTime() {
		return  mRecvPacketTime;
	}
	
	public void setWriteHandlerMain(Handler handler) {
		mWriteHandlerMain = handler;
	}
	
	public void setReadHandlerMain(Handler handler) {
		mReadHandlerMain = handler;
	}
	
	public void setWriteHandlerLooper(Handler handler) {
		mWriteHandlerLooper = handler;
	}
	
	public void setReadHandlerLooper(Handler handler) {
		mReadHandlerLooper = handler;
	}
	
	public boolean isReady() {
		return ready;
	}

	public void setReady(boolean ready) {
		this.ready = ready;
	}

	Object mObject = new Object();
	public boolean start(String address) {
		if (address == null) {
			return false;
		}
		
        try {
			connectToAccessory(address);
			//TODO
			synchronized (mObject) {
				mObject.wait();
				
				if (!mConnected) {
					stop();
				}
				
				return mConnected;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public void allowCommunication() {
		mThread = new Thread(null, this, mActivity.getString(R.string.app_name));
		run = true;
//		mThread.setPriority(Thread.NORM_PRIORITY);
		mThread.start();
	}
	
	public void stop() {
		((ApplicationROBOTIS) mActivity.getApplication()).unbindService();
		((ApplicationROBOTIS) mActivity.getApplication()).onTerminate();
		
		try {
			run = false;
			if (mThread != null) {
				mThread.interrupt();
			}
		} catch (Exception e) {
			e.printStackTrace();
			Log.i("ROBOTIS", e.toString());
		}
		
		try {
			LocalBroadcastManager.getInstance(mActivity).unregisterReceiver(mUARTStatusChangeReceiver);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private void connectToAccessory(String address) throws Exception {
		String typeBt = PreferenceManager.getDefaultSharedPreferences(mActivity).getString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20);
		if (typeBt.equals(DeviceListActivity.TYPE_BT_BLE)) {
			if (android.os.Build.VERSION.SDK_INT  >= 19) {
				connect(new String[] {address});
			} else {
				Message msg = new Message();
				msg.obj = android.os.Build.VERSION.SDK_INT + " : " + mActivity.getString(R.string.not_supported_bt_410);
				mToastHandler.sendMessage(msg);
				throw new Exception();
			}
		} else {
			connect(address);
		}

		// Event ó�� �߿��� ������ ���� �ʿ�� �ּ� ���� �� ��
//		DynamixelPacket mDxl = new DynamixelPacket();
//		mDxl.setConnection(mConnection);
//		int verFW = mDxl.readByte(200, 6);
//		Message msg = new Message();
//		msg.obj = "version of Firmware " + verFW;
//		mToastHandler.sendMessage(msg);
	}

	long recvTime = 0;
	
	public void run() {
		ProtocolHandler ph = new ProtocolHandler();
		mRecvPacketTime = 0;
		tempCount = 0;

		Log.i("ROBOTIS", "### start smart run");
		while (run) {
			if (ready) {
				try {
					int[] tempBuffer = new int[PKT.LENGTH_H.idx + 1];
					tempBuffer[PKT.HEADER0.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//					Dynamixel.log(new int[] {tempBuffer[PKT.HEADER0.idx]});
					
					if (tempBuffer[PKT.HEADER0.idx] == 0xff) {
						tempBuffer[PKT.HEADER1.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//						Dynamixel.log(new int[] {tempBuffer[PKT.HEADER1.idx]});
						
						if (tempBuffer[PKT.HEADER1.idx] == 0xff) {
							tempBuffer[PKT.HEADER2.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//							Dynamixel.log(new int[] {tempBuffer[PKT.HEADER2.idx]});
							
							if (tempBuffer[PKT.HEADER2.idx] == 0xfd) {
								tempBuffer[PKT.RESERVED.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//								Dynamixel.log(new int[] {tempBuffer[PKT.RESERVED.idx]});
								tempBuffer[PKT.ID.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//								Dynamixel.log(new int[] {tempBuffer[PKT.ID.idx]});
								
								if (tempBuffer[PKT.ID.idx] == ControlTable.DEVICE_ID) {
									tempBuffer[PKT.LENGTH_L.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//									Dynamixel.log(new int[] {tempBuffer[PKT.LENGTH_L.idx]});
									tempBuffer[PKT.LENGTH_H.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//									Dynamixel.log(new int[] {tempBuffer[PKT.LENGTH_H.idx]});
									int len = tempBuffer[PKT.LENGTH_L.idx] | (tempBuffer[PKT.LENGTH_H.idx] << 8);
									int[] buffer = new int[tempBuffer.length + len];
									
									System.arraycopy(tempBuffer, 0, buffer, 0, tempBuffer.length);
									
									for (int index = PKT.INSTRUCTION.idx; index < buffer.length; index++) {
										buffer[index] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
//										Dynamixel.log(new int[] {buffer[index]});
									}
									
//									Log.i("ROBOTIS", "### packet success...........................................");
									tempCount++;
									
									try {
										mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//										Log.i("ROBOTIS", "### mRecvTime..........................................." + mRecvPacketTime);

										int address = buffer[PKT.PARAMETER.idx] | (buffer[PKT.PARAMETER.idx + 1] << 8);
//										if (address == ControlTable.CT_DISPLAY_POSITION_X || address == ControlTable.CT_DISPLAY_NUMBER_ITEM) {
//											Log.i("ROBOTIS", "### address : " + address + " / " + buffer[PKT.INSTRUCTION.idx]);
//										}
										if (address != ControlTable.CT_HEART_BEAT) {
											if (buffer[PKT.INSTRUCTION.idx] == INS_READ) {
												switch (address) {
													case ControlTable.CT_DEBUG:
													case ControlTable.CT_DISPLAY_BG:
													case ControlTable.CT_DISPLAY_FG_ITEM:
													case ControlTable.CT_DISPLAY_FG_AUTO:
													case ControlTable.CT_DISPLAY_TEXT_ITEM:
													case ControlTable.CT_DISPLAY_NUMBER_ITEM:
													case ControlTable.CT_DISPLAY_SHAPE_ITEM:
													case ControlTable.CT_PLAY_VIDEO:
													case ControlTable.CT_PLAY_VIDEO_PAUSE:
													case ControlTable.CT_VOICE_INPUT:
													case ControlTable.CT_CAMERA_DIRECTION:
//														ph.processReply(mReadHandlerMain, buffer);
														mPacketListener.onReadPacket(buffer);
														break;
													default:
//														ph.processReply(mReadHandlerLooper, buffer);
														mPacketListener.onReadPacket(buffer);
														break;
												}
											} else if (buffer[PKT.INSTRUCTION.idx] == INS_WRITE) {
												switch (address) {
													case ControlTable.CT_DEBUG:
													case ControlTable.CT_DISPLAY_BG:
													case ControlTable.CT_DISPLAY_FG_ITEM:
													case ControlTable.CT_DISPLAY_FG_AUTO:
													case ControlTable.CT_DISPLAY_TEXT_ITEM:
													case ControlTable.CT_DISPLAY_NUMBER_ITEM:
													case ControlTable.CT_DISPLAY_SHAPE_ITEM:
													case ControlTable.CT_PLAY_VIDEO:
													case ControlTable.CT_PLAY_VIDEO_PAUSE:
													case ControlTable.CT_VOICE_INPUT:
													case ControlTable.CT_CAMERA_DIRECTION:
//														ph.processReply(mWriteHandlerMain, buffer);
														mPacketListener.onWritePacket(buffer);
														break;
													default:
//														ph.processReply(mWriteHandlerLooper, buffer);
														mPacketListener.onWritePacket(buffer);
														break;
												}
											}
										}
									} catch (Exception e) {
//										Log.i("ROBOTIS", "### packet error.....end Exception");
//										Log.i("ROBOTIS", "### Exception : " + e.toString());
									}
								} else {
//									Log.i("ROBOTIS", "### packet error.....1");
								}
							} else {
//								Log.i("ROBOTIS", "### packet error.....2");
							}
						} else {
//							Log.i("ROBOTIS", "### packet error.....3");
						}
					} else {
//						Log.i("ROBOTIS", "### packet error.....4");
					}
				} catch (Exception e) {
//					Log.i("ROBOTIS",  "### packet error.....start Exception" + " and " + e.toString());
				}
			} else {
			}
		}
	}
	
	private static class ProtocolHandler {
		public ProtocolHandler() {
		}

		private void processReply(Handler handler, int[] buffer) {
			Message msg = handler.obtainMessage(buffer[PKT.INSTRUCTION.idx], 0, 0,
					buffer);
			handler.sendMessage(msg);
		}
	}
	
	public int getAddress(int[] buffer) {
		return buffer[PKT.PARAMETER.idx] | (buffer[PKT.PARAMETER.idx + 1] << 8);
	}
	
	public int getLength(int[] buffer) {
		return buffer[PKT.PARAMETER.idx + 2];
	}
	
	public Data getData(int address) {
		return mTable.getData(address);
	}
	
	public void setValue (int address, int value) {
		mTable.setValue(address, value);
	}
	
	public void resetValue (int address) {
		mTable.resetValue(address);
	}
	
	public void sendStatusPacket(int address, int length, ControlTable.Data data, boolean reset) {
		byte[] buffer = DynamixelSmart.readStatusPacket(ControlTable.DEVICE_ID, address, mTable, length, 0);
		
		if (buffer == null) {
			return;
		}

		if (reset) {
			for (int index = 0; index < length; index++) {
				mTable.resetValue(address + index);
			}
		}

		try {
//			Log.i("ROBOTIS", "### return packet .......");
//			Dynamixel.log(buffer);
			((ApplicationROBOTIS) mActivity.getApplication()).mConnection.write(buffer);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void sendWritePacket(int address, int value) {
		byte[] writeBuffer = null;

		if (value <= 255) {
			writeBuffer = Dynamixel.writeBytePacket(200, address, value);
		} else if (value <= 65535) {
			writeBuffer = Dynamixel.writeWordPacket(200, address, value);
		} else {
			writeBuffer = Dynamixel.writeDWordPacket(200, address, value);
		}
		
		if (writeBuffer == null) {
			return;
		}

		try {
			((ApplicationROBOTIS) mActivity.getApplication()).mConnection.write(writeBuffer);
		} catch (Exception e) {
			e.printStackTrace();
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
        	((ApplicationROBOTIS) mActivity.getApplication()).mUartService = null;
        }
    };
    
    private final BroadcastReceiver mUARTStatusChangeReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            final String address = intent.getStringExtra(UartService.EXTRA_ADDRESS);
            
            if (mConnectionMap == null) {
            	mConnectionMap = new HashMap<String, Boolean>();
            }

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
//			if (dialog.isShowingCustom() == true) {
//				if (!mConnected) {
//					dialog.stopSpin();
//					dialog.dismiss();
//					Toast.makeText(mActivity, mActivity.getString(R.string.cant_connect_to_the_device), Toast.LENGTH_SHORT).show();
//				} else {
//					dialog.dismiss();
//					
////					if (mConnectionMap != null && mConnectionMap.size() > 0) {
////						int count = getConnectionCount();
////						Toast.makeText(getApplicationContext(), String.format(getString(R.string.connected_no), count), Toast.LENGTH_LONG).show();
////					} else {
////						Toast.makeText(getApplicationContext(), getString(R.string.connected), Toast.LENGTH_SHORT).show();
////					}
//
////					// Create the result Intent and include the MAC address
////					Intent intent = new Intent();
////					intent.putExtra(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, mAddress[0]);
////
////					// Set result and finish this Activity
////					setResult(Activity.RESULT_OK, intent);
//					//TODO 연결 처리
//					
////					startActivity(intent);
//				}
//			}
			synchronized (mObject) {
				mObject.notify();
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
			
//			dialog = new BTConnectionDialog(mActivity);
//			dialog.setMessage(mActivity.getString(R.string.title_connecting));
//			dialog.setCanceledOnTouchOutside(false);
//			dialog.setOnCancelListener(new OnCancelListener() {
//				@Override
//				public void onCancel(DialogInterface dialog) {
//					((ApplicationROBOTIS) mActivity.getApplication()).onTerminate();				
//					cancel(true);
//				}
//			});
//			
//			try {
//				dialog.show();
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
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

	public interface OnPacketListener {
		public void onWritePacket(int[] buffer);
		public void onReadPacket(int[] buffer);
	}
	private OnPacketListener mPacketListener;
	public void setOnWritePacketListener(OnPacketListener listener) {
		mPacketListener = listener;
	}
}
