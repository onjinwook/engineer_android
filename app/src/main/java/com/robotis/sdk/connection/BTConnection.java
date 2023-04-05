package com.robotis.sdk.connection;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.Build.VERSION;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.UUID;

public class BTConnection extends Connection {
	// not using...
	public static final int BLE_MIN_SDK_VERSION = 19;
	
	private BluetoothAdapter mAdapter;
	private BluetoothSocket mSocket;
	private InputStream mIs;
	private BluetoothDevice mDevice;
	
	private static final UUID MY_UUID_INSECURE = UUID
			.fromString("00001101-0000-1000-8000-00805F9B34FB");
	
	// BLE
	private UartService mUartService = null;

	public BTConnection(String address) throws Exception {
		if (address == null) {
			return;
		}
		
		mAdapter = BluetoothAdapter.getDefaultAdapter();
		mDevice = mAdapter.getRemoteDevice(address);
		
		/*mSocket = device
				.createInsecureRfcommSocketToServiceRecord(MY_UUID_INSECURE);*/
		
		try
		{
			mSocket = mDevice.createRfcommSocketToServiceRecord(MY_UUID_INSECURE);
			mSocket.connect();
			mIs = mSocket.getInputStream();
		} catch (Exception e)
		{
			try
			{
				Method m = mDevice.getClass().getMethod("createRfcommSocket", new Class[] {int.class});
				mSocket = (BluetoothSocket) m.invoke(mDevice, 1);
				mSocket.connect();
				mIs = mSocket.getInputStream();
			} catch (Exception e1)
			{
				mSocket = mDevice.createInsecureRfcommSocketToServiceRecord(MY_UUID_INSECURE);
				mSocket.connect();
				mIs = mSocket.getInputStream();
			}
		}
	}
	
	public BTConnection() {
		mAdapter = BluetoothAdapter.getDefaultAdapter();
	}
	
	public static boolean isEnableBluetooth() {
		try {
			if (!BluetoothAdapter.getDefaultAdapter().isEnabled()) {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
		return true;
	}
	
	@Override
	/*synchronized */public void close() throws Exception {
		if (mSocket != null) {
			try {
				mSocket.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		if (mUartService != null) { 
			try {
				mUartService.disconnect();
			} catch (Exception e) {
				e.printStackTrace();
			}
			try {
				mUartService.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	@Override
	public void setUartService(UartService uartService) {
		mUartService = uartService;
	}
	
	@Override
	/*synchronized */public void write(byte[] buffer) throws IOException {
		if (VERSION.SDK_INT >= 14) {
			if (mSocket != null && mSocket.getOutputStream() != null && mSocket.isConnected()) {
				mSocket.getOutputStream().write(buffer);
				mSocket.getOutputStream().flush();
			} else if (mUartService != null) {
//				byte[][] buffer20 = UartService.divideArray(buffer, 20);
//		    	for (int i = 0; i < buffer20.length; i++) {
//		    		mUartService.writeRXCharacteristic(buffer20[i]);
//		    	}
				
				mUartService.writeRXCharacteristic(buffer);
			}	
		} else {
			if (mSocket != null && mSocket.getOutputStream() != null) {
				mSocket.getOutputStream().write(buffer);
				mSocket.getOutputStream().flush();
			} else if (mUartService != null) {
//				byte[][] buffer20 = UartService.divideArray(buffer, 20);
//		    	for (int i = 0; i < buffer20.length; i++) {
//		    		mUartService.writeRXCharacteristic(buffer20[i]);
//		    	}
				
				mUartService.writeRXCharacteristic(buffer);
			}			
		}
	}

	@Override
	/*synchronized */public int available() throws IOException {
		if (mSocket != null && mSocket.getInputStream() != null) {
			return mSocket.getInputStream().available();
		} else if (mUartService != null) {
			return mUartService.available();
		}
		
		return 0;
	}

	ArrayList<Byte> mData;
	@Override
	/*synchronized */public int read() throws IOException {
		// kigate : Calling .getInputStream() every time takes long secs on Galaxy S series.
		if (mSocket != null /* && mSocket.getInputStream() != null*/) {
			if (mIs == null) {
				mIs = mSocket.getInputStream();
			}
//			Log.i("ROBOTIS", "mSocket.getInputStream().read() BT : " + mSocket.getInputStream().available());
			return mIs.read();
			
//			if (mData == null) {
//				mData = new ArrayList<Byte>();
//			}
//			
//			if (mData.size() > 0) {
//				int data = mData.get(0);
//				mData.remove(0);
//				return data & 0xff;
//			} else {
//				int available = mSocket.getInputStream().available();
////				Log.i("ROBOTIS", "mSocket.getInputStream().read() BT : " + available);
//				if (available > 0) {
//					if (available > 512) {
//						available = 512;
//					}
//					byte[] temp = new byte[available];
////					Log.i("ROBOTIS", "mSocket.getInputStream().read() BT : " + temp.length);
//					mSocket.getInputStream().read(temp);
////					Log.i("ROBOTIS", "mSocket.getInputStream().read() BT : ----------------------");
//					
//					for (int i = 0; i < temp.length; i++) {
//						mData.add(temp[i]);
//					}		
//					
//					int data = mData.get(0);
//					mData.remove(0);
//					return data & 0xff;
//				} else {
//					boolean timeout = true;
//	    			long startTime = System.currentTimeMillis();
//	    			while (System.currentTimeMillis() - startTime < 100) {
//	    				if (mData.size() >= 1) {
//	    					timeout = false;
//	    					break;
//	    				}
//	    			}
//
//    				if (timeout) {
//    					mData.clear();
//    					throw new IOException();
//    				}
//    			
//    				int data = mData.get(0);
//	    			mData.remove(0);
//	    			return data & 0xff;
//				}
//			}
		} else if (mUartService != null) {
//			Log.i("ROBOTIS", "mSocket.getInputStream().read() BLE : " + mUartService.available());
			return mUartService.read();
		}
		
		return 0;
	}

	@Override
	/*synchronized */public boolean isWriteAble() throws IOException {
		if ((mSocket != null && mSocket.getInputStream() != null) || mUartService != null) {
			return true;
		}
		
		return false;
	}
	
	@Override
	public String getDeviceName() {
		if (mDevice != null) {
			return mDevice.getName();
		} else if (mUartService != null) {
			return mUartService.getDeviceName();
		}
		
		return "";
	}

	@Override
	public boolean isTxBusy() {
		if (mUartService != null) {
			return mUartService.isTxBusy();
		} else {
			return false;
		}
	}
	
	@Override
	public InputStream getInputStream() throws IOException {
		return mSocket.getInputStream();
	}
	
	@Override
	public OutputStream getOutputStream() throws IOException {
		return mSocket.getOutputStream();
	}

	@Override
	public void clearData() {
		if (mSocket != null /* && mSocket.getInputStream() != null*/) {
			if (mIs != null) {
				try {
					Log.i("ROBOTIS", "### mIs.available() 1 : " + mIs.available());
					mIs.read(new byte[mIs.available()]);
					Log.i("ROBOTIS", "### mIs.available() 2 : " + mIs.available());
				} catch (IOException e) {
					e.printStackTrace();
					Log.i("ROBOTIS", "### mIs.available() " + e.toString());
				}
			}
		} else if (mUartService != null) {
			mUartService.clearData();
		}
	}
}
