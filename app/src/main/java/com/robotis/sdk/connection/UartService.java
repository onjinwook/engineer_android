
package com.robotis.sdk.connection;
// Add "<service android:enabled="true" android:name="com.robotis.sdk.UartService" />" to AndroidManifest.xml


import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.UUID;

/**
 * Service for managing connection and data communication with a GATT server hosted on a
 * given Bluetooth LE device.
 */
public class UartService extends Service {
    private final static String TAG = "ROBOTIS"; //UartService.class.getSimpleName();

    private BluetoothManager mBluetoothManager;
    private BluetoothAdapter mBluetoothAdapter;
    private ArrayList<BluetoothGatt> mBluetoothGattList;
    private ArrayList<BluetoothGattCharacteristic> mGattChar;
    
    private HashMap<String, ArrayList<Byte>> mReceivedMap;
    private Boolean mWritable = true;
    private String mAddress;

    public final static String ACTION_GATT_CONNECTED =
            "com.robotis.ble.ACTION_GATT_CONNECTED";
    public final static String ACTION_GATT_DISCONNECTED =
            "com.robotis.ble.ACTION_GATT_DISCONNECTED";
    public final static String ACTION_GATT_SERVICES_DISCOVERED =
            "com.robotis.ble.ACTION_GATT_SERVICES_DISCOVERED";
    public final static String ACTION_DATA_AVAILABLE =
            "com.robotis.ble.ACTION_DATA_AVAILABLE";
    public final static String EXTRA_DATA =
            "com.robotis.ble.EXTRA_DATA";
    public final static String EXTRA_ADDRESS =
            "com.robotis.ble.EXTRA_ADDRESS";
    public final static String DEVICE_DOES_NOT_SUPPORT_UART =
            "com.robotis.ble.DEVICE_DOES_NOT_SUPPORT_UART";
    
    public static final UUID TX_POWER_UUID = UUID.fromString("00001804-0000-1000-8000-00805f9b34fb");
    public static final UUID TX_POWER_LEVEL_UUID = UUID.fromString("00002a07-0000-1000-8000-00805f9b34fb");
    public static final UUID CCCD = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    public static final UUID FIRMWARE_REVISON_UUID = UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb");
    public static final UUID DIS_UUID = UUID.fromString("0000180a-0000-1000-8000-00805f9b34fb");
    public static final UUID RX_SERVICE_UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID RX_CHAR_UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e");
    public static final UUID TX_CHAR_UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e");
   
    // Implements callback methods for GATT events that the app cares about.  For example,
    // connection change and services discovered.
    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            String intentAction;
            
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                intentAction = ACTION_GATT_CONNECTED;
//                mConnectionState = STATE_CONNECTED;
                broadcastUpdate(intentAction, gatt.getDevice().getAddress());
                Log.i(TAG, "### Connected to GATT server.");
                // Attempts to discover services after successful connection.
                Log.i(TAG, "Attempting to start service discovery:" +
                		gatt.discoverServices());
                Log.i(TAG, "Address : " + gatt.getDevice().getAddress());
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                intentAction = ACTION_GATT_DISCONNECTED;
//                mConnectionState = STATE_DISCONNECTED;
                Log.i(TAG, "### Disconnected from GATT server.");
                Log.i(TAG, "### Disconnected status : " + status);
                Log.i(TAG, "Address : " + gatt.getDevice().getAddress());
                broadcastUpdate(intentAction, gatt.getDevice().getAddress());
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
//            	Log.w(TAG, "mBluetoothGatt = " + gatt );
            	
                broadcastUpdate(ACTION_GATT_SERVICES_DISCOVERED, gatt.getDevice().getAddress());
            } else {
//                Log.w(TAG, "onServicesDiscovered received: " + status);
            }
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt,
                                         BluetoothGattCharacteristic characteristic,
                                         int status) {
            Log.d("ROBOTIS", "onCharacteristicRead ");
            if (status == BluetoothGatt.GATT_SUCCESS) {
                broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic, gatt.getDevice().getAddress());
            }
        }

		@Override
		public void onCharacteristicWrite(BluetoothGatt gatt,
                                          BluetoothGattCharacteristic characteristic, int status) {
			super.onCharacteristicWrite(gatt, characteristic, status);
//			Log.d("ROBOTIS", "onCharacteristicWrite " + status + " : " + gatt.getDevice().getAddress());
			synchronized (mWritable) {
				mWritable = true;
			}
		}
        
        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt,
                                            BluetoothGattCharacteristic characteristic) {
            broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic, gatt.getDevice().getAddress());
            byte[] value = characteristic.getValue();

//            Log.d("ROBOTIS", "### onCharacteristicChanged " + value.length);
            synchronized (mReceivedMap) {
            	if (!mReceivedMap.containsKey(gatt.getDevice().getAddress())) {
            		mReceivedMap.put(gatt.getDevice().getAddress(), new ArrayList<Byte>());
            	}
            	
            	for (int i = 0; i < value.length; i++) {
        			mReceivedMap.get(gatt.getDevice().getAddress()).add(value[i]);       
    			}
			}
//            Log.i("ROBOTIS", "------------- " + gatt.getDevice().getAddress());
//            log(value);
        }
    };
    
	private void log (byte[] buffer) {
		String buf = "";
	    for (int b : buffer) {
	        buf += String.format("%02x", (0xFF & b)).toUpperCase() + " ";
	    }
	    Log.i("ROBOTIS", "### " + buf);
//	    Log.i("ROBOTIS", "" + Arrays.toString(buffer));
	    
//	    int[] bufferInt = new int[buffer.length];
//	    for (int index = 0; index <  buffer.length; index++) {
//	    	bufferInt[index] = buffer[index] & 0xff;
//	    }
//	    Log.i("ROBOTIS", "" + Arrays.toString(bufferInt));
	}
    
    private void broadcastUpdate(final String action, final String address) {
        final Intent intent = new Intent(action);
        intent.putExtra(EXTRA_ADDRESS, address);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private void broadcastUpdate(final String action,
                                 final BluetoothGattCharacteristic characteristic, final String address) {
        final Intent intent = new Intent(action);

        // This is special handling for the Heart Rate Measurement profile.  Data parsing is
        // carried out as per profile specifications:
        // http://developer.bluetooth.org/gatt/characteristics/Pages/CharacteristicViewer.aspx?u=org.bluetooth.characteristic.heart_rate_measurement.xml
        if (TX_CHAR_UUID.equals(characteristic.getUuid())) {
        	
           // Log.d(TAG, String.format("Received TX: %d",characteristic.getValue() ));
            intent.putExtra(EXTRA_DATA, characteristic.getValue());
            intent.putExtra(EXTRA_ADDRESS, address);
        } else {
        	
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    public void clearData() {
	    if (mReceivedMap != null) {
            mReceivedMap.clear();
        }
    }

    public class LocalBinder extends Binder {
        public UartService getService() {
            return UartService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }
    
    @Override
	public void onCreate() {
		super.onCreate();
		
		mReceivedMap = new HashMap<String, ArrayList<Byte>>();
	}

	@Override
    public boolean onUnbind(Intent intent) {
        // After using a given device, you should make sure that BluetoothGatt.close() is called
        // such that resources are cleaned up properly.  In this particular example, close() is
        // invoked when the UI is disconnected from the Service.
        close();
        mReceivedMap.clear();
        
        Log.i("ROBOTIS", "UartService is unbinded......................");
        return super.onUnbind(intent);
    }

    private final IBinder mBinder = new LocalBinder();

    /**
     * Initializes a reference to the local Bluetooth adapter.
     *
     * @return Return true if the initialization is successful.
     */
    public boolean initialize() {
    	mBluetoothGattList = new ArrayList<BluetoothGatt>();
    	
        // For API level 18 and above, get a reference to BluetoothAdapter through
        // BluetoothManager.
        if (mBluetoothManager == null) {
            mBluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
            if (mBluetoothManager == null) {
//                Log.e(TAG, "Unable to initialize BluetoothManager.");
                return false;
            }
        }

        mBluetoothAdapter = mBluetoothManager.getAdapter();
        if (mBluetoothAdapter == null) {
//            Log.e(TAG, "Unable to obtain a BluetoothAdapter.");
            return false;
        }

        return true;
    }

    /**
     * Connects to the GATT server hosted on the Bluetooth LE device.
     *
     * @param address The device address of the destination device.
     *
     * @return Return true if the connection is initiated successfully. The connection result
     *         is reported asynchronously through the
     *         {@code BluetoothGattCallback#onConnectionStateChange(android.bluetooth.BluetoothGatt, int, int)}
     *         callback.
     */
    public boolean connect(final String address) {
        if (mBluetoothAdapter == null || address == null) {
//            Log.w(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }
        
        final BluetoothDevice device = mBluetoothAdapter.getRemoteDevice(address);
        if (device == null) {
//            Log.w(TAG, "Device not found.  Unable to connect.");
            return false;
        }
        
        if (mBluetoothManager.getConnectionState(device, BluetoothProfile.GATT) == BluetoothProfile.STATE_CONNECTED)
        	return false;
        
        // We want to directly connect to the device, so we are setting the autoConnect
        // parameter to false.
        
        boolean found = false;
        for (BluetoothGatt gatt : mBluetoothGattList) {
        	if (address.equalsIgnoreCase(gatt.getDevice().getAddress())) {
        		found = true;
        		break;
        	}
        }
        
        if (!found) {
        	mBluetoothGattList.add(device.connectGatt(this, false, mGattCallback));        	
        }
//        Log.d(TAG, "Trying to create a new connection. " + address);
        return true;
    }
    
    /**
     * Disconnects an existing connection or cancel a pending connection. The disconnection result
     * is reported asynchronously through the
     * {@code BluetoothGattCallback#onConnectionStateChange(android.bluetooth.BluetoothGatt, int, int)}
     * callback.
     */
    public void disconnect() {
        if (mBluetoothAdapter == null || mBluetoothGattList == null) {
//            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        
        // FIXME 10-02 20:35:24.996: E/AndroidRuntime(13333): 	at com.robotis.sdk.UartService.disconnect(UartService.java:274)
        for (BluetoothGatt gatt : mBluetoothGattList) {
            if (gatt != null) {
                gatt.disconnect();
            }
        }
    }
    
    public void disconnect(String address) {
        if (mBluetoothAdapter == null || mBluetoothGattList == null) {
            Log.i(TAG, "BluetoothAdapter not initialized");
            return;
        }
        
        for (int i = 0; i < mBluetoothGattList.size(); i++) {
        	if (address.equals(mBluetoothGattList.get(i).getDevice().getAddress())) {
        		mBluetoothGattList.get(i).disconnect();
        		break;
        	}        	
        }
    }

    /**
     * After using a given BLE device, the app must call this method to ensure resources are
     * released properly.
     */
    public void close() {
        if (mBluetoothGattList == null) {
            return;
        }
        Log.i(TAG, "mBluetoothGatt closed : " + mBluetoothGattList.size());
        
        for (BluetoothGatt gatt : mBluetoothGattList) {
        	if (gatt != null) {
        		gatt.close();	
        	}
        	gatt = null;
        }
        
        mBluetoothGattList.clear();
    }
    
    public void close(String address) {
    	if (mBluetoothGattList == null) {
            return;
        }
        Log.i(TAG, "mBluetoothGatt closed" + " : " + address);
        
        for (BluetoothGatt gatt : mBluetoothGattList) {
        	try {
				if (address.equalsIgnoreCase(gatt.getDevice().getAddress())) {
					if (gatt != null) {
						gatt.close();
						gatt = null;
						break;						
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
        }
        
        for (int i = 0; i < mBluetoothGattList.size(); i++) {
        	try {
				if (address.equals(mBluetoothGattList.get(i).getDevice().getAddress())) {
					mBluetoothGattList.remove(i);
					break;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}        	
        }
    }

    /**
     * Request a read on a given {@code BluetoothGattCharacteristic}. The read result is reported
     * asynchronously through the {@code BluetoothGattCallback#onCharacteristicRead(android.bluetooth.BluetoothGatt, android.bluetooth.BluetoothGattCharacteristic, int)}
     * callback.
     *
     * @param characteristic The characteristic to read from.
     */
    /*public void readCharacteristic(BluetoothGattCharacteristic characteristic) {
        if (mBluetoothAdapter == null || mBluetoothGattList == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        mBluetoothGatt.readCharacteristic(characteristic);
    }*/

    /**
     * Enables or disables notification on a give characteristic.
     *
     * @param characteristic Characteristic to act on.
     * @param enabled If true, enable notification.  False otherwise.
     */
    /*
    public void setCharacteristicNotification(BluetoothGattCharacteristic characteristic,
                                              boolean enabled) {
        if (mBluetoothAdapter == null || mBluetoothGatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        mBluetoothGatt.setCharacteristicNotification(characteristic, enabled);

                
        if (UUID_HEART_RATE_MEASUREMENT.equals(characteristic.getUuid())) {
            BluetoothGattDescriptor descriptor = characteristic.getDescriptor(
                    UUID.fromString(SampleGattAttributes.CLIENT_CHARACTERISTIC_CONFIG));
            descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            mBluetoothGatt.writeDescriptor(descriptor);
        }
    }*/
    
    /**
     * Enable TXNotification
     *
     * @return 
     */
    public void enableTXNotification(String address)
    { 
    	BluetoothGatt gatt = null;

    	for (BluetoothGatt btg : mBluetoothGattList) {
    		  if (address.equals(btg.getDevice().getAddress())) {
    			  gatt = btg;
    			  break;
    		  }
    	}
    	
    	if (gatt == null) {
    		return;
    	}
    	
    	BluetoothGattService RxService = gatt.getService(RX_SERVICE_UUID);
    	if (RxService == null) {
            showMessage("Rx service not found! enableTXNotification " + gatt.getDevice().getAddress());
            broadcastUpdate(DEVICE_DOES_NOT_SUPPORT_UART, address);
            return;
        }
    	BluetoothGattCharacteristic TxChar = RxService.getCharacteristic(TX_CHAR_UUID);
        if (TxChar == null) {
            showMessage("Tx charateristic not found!");
            broadcastUpdate(DEVICE_DOES_NOT_SUPPORT_UART, address);
            return;
        }
        gatt.setCharacteristicNotification(TxChar,true);
        
        BluetoothGattDescriptor descriptor = TxChar.getDescriptor(CCCD);
        descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
        gatt.writeDescriptor(descriptor);
    	
    }
    
    public void writeRXCharacteristic(byte[] value)
    {
//    	if (!mWritable) {
//			return;
//		}
    	
//    	ArrayList<byte[]> buffer20 = divideArray(value, 20);
//
//    	for (BluetoothGatt gatt : mBluetoothGattList) {
//        	BluetoothGattService RxService = gatt.getService(RX_SERVICE_UUID);
////        	showMessage("mBluetoothGatt null "+ gatt);
//        	if (RxService == null) {
//                showMessage("Rx service not found! writeRXCharacteristic " + gatt.getDevice().getAddress());
//                broadcastUpdate(DEVICE_DOES_NOT_SUPPORT_UART, gatt.getDevice().getAddress());
//                continue;
//            }
//        	BluetoothGattCharacteristic RxChar = RxService.getCharacteristic(RX_CHAR_UUID);
//            if (RxChar == null) {
//                showMessage("Rx charateristic not found!");
//                broadcastUpdate(DEVICE_DOES_NOT_SUPPORT_UART, gatt.getDevice().getAddress());
//                continue;
//            }
//
////            RxChar.setValue(value);
////        	boolean status = gatt.writeCharacteristic(RxChar);
////            Log.d(TAG, "write TXchar - status=" + status);
//
//			for (int i = 0; i < buffer20.size(); i++) {
//				synchronized (mWritable) {
////					if (!mWritable) {
////						return;
////					}
//					mWritable = false;
//				}
//
//				RxChar.setValue(buffer20.get(i));
////				RxChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
//				gatt.writeCharacteristic(RxChar);
//
//				boolean isFlushed = isFlushed(100);
//
////				Log.d(TAG, "write TXchar - status=" + isFlushed + " : " + gatt.getDevice().getAddress());
////				log(buffer20[i]);
//				if(!isFlushed) {
//					break;
//				}
//			}
//
////			log(value);
//    	}

        ArrayList<byte[]> buffer20 = divideArray(value, 20);

        if (mGattChar == null || mGattChar.size() < 1) {
            mGattChar = new ArrayList<>();

            for (int indexGatt = 0; indexGatt < mBluetoothGattList.size(); indexGatt++) {
                BluetoothGatt gatt = mBluetoothGattList.get(indexGatt);
                BluetoothGattService RxService = gatt.getService(RX_SERVICE_UUID);
                if (RxService != null) {
                    BluetoothGattCharacteristic RxChar = RxService.getCharacteristic(RX_CHAR_UUID);
                    if (RxChar != null) {
                        mGattChar.add(RxChar);
                    } else {
                    }
                } else {
                }
            }
        }

        if (mBluetoothGattList.size() != mGattChar.size()) {
            mGattChar.clear();
            return;
        }

        for (int indexGatt = 0; indexGatt < mBluetoothGattList.size(); indexGatt++) {
            for (int i = 0; i < buffer20.size(); i++) {
                synchronized (mWritable) {
                    mWritable = false;
                }

                mGattChar.get(indexGatt).setValue(buffer20.get(i));
                mBluetoothGattList.get(indexGatt).writeCharacteristic(mGattChar.get(indexGatt));

                boolean isFlushed = isFlushed(100);

//				log(buffer20[i]);
//                log(buffer20.get(i));
                if(!isFlushed) {
                    break;
                }
            }

//			log(value);
        }
    }
    
    private boolean isFlushed(int delay) {
    	// kigate 콜백이 들어오기 전에 write 하면 무시됨. 매우 중요
		// RxChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE); 으로 안됨
		// http://www.cnblogs.com/savagemorgan/p/3781865.html
    	
		long startTime = System.currentTimeMillis();
		while (System.currentTimeMillis() - startTime < delay) {
			if (mWritable) {
				return true;
			}
		}
		
		mWritable = true;
		return false;
    }
    
    private void showMessage(String msg) {
        Log.e(TAG, msg);
    }
//    /**
//     * Retrieves a list of supported GATT services on the connected device. This should be
//     * invoked only after {@code BluetoothGatt#discoverServices()} completes successfully.
//     *
//     * @return A {@code List} of supported services.
//     */
//    public List<BluetoothGattService> getSupportedGattServices() {
//        if (mBluetoothGattList == null) return null;
//
//        return mBluetoothGatt.getServices();
//    }
    
    public int available() {
    	int count = 0;
//    	synchronized (mReceivedMap) {
    		if (mAddress == null) {
    			Iterator<String> iterator = mReceivedMap.keySet().iterator();
        		if (iterator.hasNext()) {
        			mAddress = iterator.next();
        		}    			
    		}

    		if (mReceivedMap.get(mAddress) != null) {
    			count = mReceivedMap.get(mAddress).size();    			
    		}
//    	}
    	return count;
    }
    
    public int read() throws IOException {
    	byte data = -1;
    	
    	if (mReceivedMap == null || mReceivedMap.size() < 1) {
    		throw new IOException();
    	}
    	
    	//FIXED 09-30 09:54:56.321: E/AndroidRuntime(5056): java.util.ConcurrentModificationException
//    	Log.i("ROBOTIS", "============= " + mReceivedData);
    	
    	//FIXED 09-30 09:57:57.626: E/AndroidRuntime(5397): java.lang.NullPointerException
    	
    	//mReceivedData 를 동기화 시키니 상기 에러가 해결 됨
//    	synchronized (mReceivedMap) {
    		if (mAddress == null) {
    			Iterator<String> iterator = mReceivedMap.keySet().iterator();
        		if (iterator.hasNext()) {
        			mAddress = iterator.next();
        		}    			
    		}
    		
    		if (mReceivedMap.get(mAddress) != null) {
//    			if (mReceivedMap.get(mAddress).size() < 1) {
//    				throw new IOException();
//    			}
//	    		data = mReceivedMap.get(mAddress).get(0);
//				mReceivedMap.get(mAddress).remove(0);
    			
    			boolean timeout = true;
    			long startTime = System.currentTimeMillis();
    			while (System.currentTimeMillis() - startTime < 100) {
    				if (mReceivedMap.get(mAddress).size() >= 1) {
    					timeout = false;
    					break;
    				}
    			}

    			synchronized (mReceivedMap) {
    				if (timeout) {
//                        Log.i("ROBOTIS", "### timeout !!!!!!!!!!!!!!!");
    					mReceivedMap.get(mAddress).clear();
    					throw new IOException();
    				}
    			
	    			data = mReceivedMap.get(mAddress).get(0);
	    			mReceivedMap.get(mAddress).remove(0);
	    		}
    		}
//		}
    	
    	return data & 0xff;
    }

	@Override
	public void onDestroy() {
		super.onDestroy();
		Log.i("ROBOTIS", "UartService is destroied......................");
	}

	public void setAddress(String address) {
		this.mAddress = address;
	}
	
	public static ArrayList<byte[]> divideArray(byte[] source, int chunksize) {
		ArrayList<byte[]> ret = new ArrayList<byte[]>();
		int share = (int) Math.ceil(source.length / (double)chunksize);
		
		if (share <= 1) {
			ret.add(source);
		} else {
			int start = 0;
			for (int i = 0; i < share; i++) {
				if (i >= share - 1) {
					int end = start + (source.length % chunksize);
					if (source.length % chunksize == 0) {
						end = end + chunksize;
					}
					
					byte[] part = Arrays.copyOfRange(source, start, end);
					ret.add(part);
				} else {
					int end = start + chunksize;
					byte[] part = Arrays.copyOfRange(source, start, end);
					start += chunksize ;
					ret.add(part);
				}
			}
		}
		
//        byte[][] ret = new byte[(int)Math.ceil(source.length / (double)chunksize)][chunksize];
//
//        int start = 0;
//
//        for(int i = 0; i < ret.length; i++) {
//            ret[i] = Arrays.copyOfRange(source, start, start + chunksize);
//            start += chunksize ;
//        }

        return ret;
    }
	
	public String getDeviceName() {
		if (mBluetoothGattList != null && mBluetoothGattList.size() > 0) {
			return mBluetoothGattList.get(0).getDevice().getName();
		}
		
		return null;
	}
	
	public boolean isTxBusy() {
		return !mWritable;			
	}
}
