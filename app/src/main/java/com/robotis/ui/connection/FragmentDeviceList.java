package com.robotis.ui.connection;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.smart.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

@SuppressLint("ValidFragment")
public class FragmentDeviceList extends Fragment implements OnItemClickListener {
	private Context mContext;

	private LayoutInflater mInflater;
	private DeviceAdapter mDeviceAdapter;	
	private ListView mDevicesListView;
	
	private String mConnectedDeviceAddress;
	private String mConnectedDeviceName;
	
	private BluetoothAdapter mBtAdapter;
	
	private EditText mFilter;
	private Button mScan;
	
	private boolean mDiscoveryStarted;
	private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            
            // When discovery finds a device
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                // Get the BluetoothDevice object from the Intent
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (!device.getAddress().equals(mConnectedDeviceAddress) && !device.getAddress().toUpperCase().endsWith(mFilter.getText().toString().toUpperCase())) {
                	return;
                }
                
                // If it's already paired, skip it, because it's been listed already
                if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
                	if (device.getAddress().toUpperCase().startsWith("B8:63:BC") || device.getAddress().toUpperCase().startsWith("00:19:01") || device.getAddress().toUpperCase().startsWith("B2:10:FF")) {
                		if (device.getAddress().equals(mConnectedDeviceAddress)) {
                			if (mDeviceAdapter.getCount() > 0 && device.getAddress().equals(mDeviceAdapter.getItem(0).address)) {
                    			mDeviceAdapter.remove(mDeviceAdapter.getItem(0));	
                    		}
                    		mDeviceAdapter.insert(new DeviceModel(device.getName(), device.getAddress(), null, false), 0);
            			} else {
            				mDeviceAdapter.add(new DeviceModel(device.getName(), device.getAddress(), null, false));
            			}
                	} else {
                		int mac1 = Integer.parseInt(Character.toString(device.getAddress().charAt(0)), 16);
            			int mac2 = Integer.parseInt(Character.toString(device.getAddress().charAt(1)), 16);
            			int macMsb = (mac1 << 4) | mac2;

            			if (macMsb >= 0xC0) {
            				addBleDevice(device, "");
            			}
                	}
                }
                
                mDevicesListView.setSelection(mDeviceAdapter.getCount() - 1);
            // When discovery is finished, change the Activity title
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
//                if (mDeviceAdapter.getCount() == 0) {
//                    String noDevices = getResources().getText(R.string.none_found).toString();
//                    mDeviceAdapter.add(new DeviceModel(noDevices));
//                }
            	if (mDiscoveryStarted) {
            		Toast.makeText(mContext, getString(R.string.search_complete), Toast.LENGTH_SHORT).show();
            	}
            	mDiscoveryStarted = false;
            } else if (BluetoothAdapter.ACTION_DISCOVERY_STARTED.equals(action)) {
            	mDiscoveryStarted = true;
            }
        }
    };
    
	//BLE
    private static final long BLE_SCAN_PERIOD = 2000;
    private Handler mHandler;
    List<BluetoothDevice> mBleDeviceList;
    
//    private BluetoothAdapter.LeScanCallback mLeScanCallback = new BluetoothAdapter.LeScanCallback() {
//		@Override
//		public void onLeScan(final BluetoothDevice device, final int rssi,
//				byte[] scanRecord) {
//			
//			mHandler.post(new Runnable() {
//				@Override
//				public void run() {
//					addBleDevice(device, rssi);
//				}
//			});
//		}
//	};
	
	public FragmentDeviceList() {
		super();
	}

	private boolean hasBluetoothConnectPermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			return ActivityCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
		}
		return true;
	}

	private boolean hasBluetoothScanPermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			return ActivityCompat.checkSelfPermission(mContext, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
		}
		return true;
	}

	@Override
	public void onAttach(Activity activity) {
		mContext = activity.getApplicationContext();

		super.onAttach(activity);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		mInflater = LayoutInflater.from(mContext);
		
		mBtAdapter = BluetoothAdapter.getDefaultAdapter();

		IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
		filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
		filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			mContext.registerReceiver(mReceiver, filter, Context.RECEIVER_EXPORTED);
		} else {
			mContext.registerReceiver(mReceiver, filter);
		}
		
		mHandler = new Handler();
	}
	
	@Override
	public void onResume() {
		super.onResume();
		
		mDeviceAdapter.clear();
		
		initParedDeviceList();		
//		if (VERSION.SDK_INT >= BTConnection.BLE_MIN_SDK_VERSION) {
//    		initBleDeviceList();
//    	} else {
//    		doDiscovery();
//    	}
	}

	@Override
	public void onStop() {
		super.onStop();

		if (hasBluetoothScanPermission()) {
			mBtAdapter.cancelDiscovery();
		}
//		mBtAdapter.stopLeScan(mLeScanCallback);
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		
		try {
			mContext.unregisterReceiver(mReceiver);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.list_view_device, null);
		
		mBleDeviceList = new ArrayList<BluetoothDevice>();
		mDeviceAdapter = new DeviceAdapter(mContext, R.layout.list_view_device);
		
		mFilter = (EditText) view.findViewById(R.id.filter);
		mFilter.setText(PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_FILTER, ""));
		mFilter.addTextChangedListener(new TextWatcher() {
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				PreferenceManager.getDefaultSharedPreferences(mContext).edit().putString(DeviceListActivity.PREF_FILTER, s.toString()).commit();
			}
		});
		
		mScan = (Button) view.findViewById(R.id.button_scan);
//		mScan.setTextColor(getResources().getColor(R.color.max_text_second_color));
		mScan.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				if (!BTConnection.isEnableBluetooth()) {
					startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
				} else {
					if (hasBluetoothScanPermission()) {
						mBtAdapter.cancelDiscovery();
					}
//					mBtAdapter.stopLeScan(mLeScanCallback);

					mDeviceAdapter.clear();

					initParedDeviceList();
//					if (VERSION.SDK_INT >= BTConnection.BLE_MIN_SDK_VERSION) {
//	            		initBleDeviceList();
//	            	} else {
						doDiscovery();
//	            	}
				}
			}
		});
		
		mDevicesListView = (ListView) view.findViewById(R.id.paired_devices);
		mDevicesListView.setAdapter(mDeviceAdapter);
		mDevicesListView.setOnItemClickListener(this);
		
		return view;
	}
	
	@Override
	public void setUserVisibleHint(boolean isVisibleToUser) {
		super.setUserVisibleHint(isVisibleToUser);

		if (this.isVisible()) {
			if (isVisibleToUser) {
				((ApplicationROBOTIS) mContext).onTerminate();
				
				mConnectedDeviceAddress = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
				mConnectedDeviceName = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_NAME, null);
				mDeviceAdapter.notifyDataSetChanged();
			}
		}
	}

	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position,
                            long id) {
		if (hasBluetoothScanPermission()) {
			mBtAdapter.cancelDiscovery();
		}
//		mBtAdapter.stopLeScan(mLeScanCallback);

//		String info = ((TextView) view).getText().toString();
		
		String name = mDeviceAdapter.getItem(position).name;
		String address = mDeviceAdapter.getItem(position).address;
//		String rssi = mDeviceAdapter.getItem(position).rssi;
		
//		RelativeLayout relativeLayout = (RelativeLayout) view;
//		for (int i = 0; i < relativeLayout.getChildCount(); i++) {
//			TextView textView = (TextView) relativeLayout.getChildAt(i);
//			if (R.id.name == textView.getId()) {
//				name = textView.getText().toString();
//			} else if (R.id.address == textView.getId()) {
//				address = textView.getText().toString();
//			} else if (R.id.rssi == textView.getId()) {
////				rssi = textView.getText().toString();
//			}
//		}
//		((RelativeLayout) view).getChildAt(0).getId();

		if (getResources().getText(R.string.none_paired).toString().equals(name))
			return; // do not proceed if we clicked the "there are no devices" message
		
		PreferenceManager.getDefaultSharedPreferences(mContext).edit().putString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, address).commit();
		PreferenceManager.getDefaultSharedPreferences(mContext).edit().putString(DeviceListActivity.PREF_EXTRA_DEVICE_NAME, name).commit();
		mConnectedDeviceAddress = address;
		
		if (mDeviceAdapter.getItem(position).rssi == null) {//TODO
			PreferenceManager.getDefaultSharedPreferences(mContext).edit().putString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20).commit();
			mDeviceAdapter.notifyDataSetChanged();
			
			((DeviceListActivity) getActivity()).connect(address);			
		} else {
			PreferenceManager.getDefaultSharedPreferences(mContext).edit().putString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_BLE).commit();
			
			mDeviceAdapter.getItem(position).check = true;
			mDeviceAdapter.notifyDataSetChanged();
			
			ArrayList<String> addressList = new ArrayList<String>();
			for (int i = 0; i < mDeviceAdapter.getCount(); i++) {
				if (mDeviceAdapter.getItem(i).check) {
					if (mConnectedDeviceAddress.equalsIgnoreCase(mDeviceAdapter.getItem(i).address)) {
						addressList.add(0, mDeviceAdapter.getItem(i).address);
					} else {
						addressList.add(mDeviceAdapter.getItem(i).address);
					}
				}
			}
			String[] addressArray = new String[addressList.size()];
			addressList.toArray(addressArray);
			
			((DeviceListActivity) getActivity()).connect(addressArray);
			
			new Handler().postDelayed(new Runnable() {
				@Override
				public void run() {
					for (int i = 0; i < mDeviceAdapter.getCount(); i++) {
						mDeviceAdapter.getItem(i).check = false;
					}
					mDeviceAdapter.notifyDataSetChanged();
				}
			}, 1000);			
		}
	}
	
	public void initParedDeviceList() {
		if (mDeviceAdapter == null) {
			return;
		}
		
//		mDeviceAdapter.clear();
		
		// If there are paired devices, add each one to the ArrayAdapter
		mConnectedDeviceAddress = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
		mConnectedDeviceName = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_NAME, null);
		
		// Get a set of currently paired devices
		if (!hasBluetoothConnectPermission()) {
			return;
		}
		Set<BluetoothDevice> pairedDevices = mBtAdapter.getBondedDevices();
		mBleDeviceList.clear();
		
		if (mConnectedDeviceName != null) {
			if (DeviceListActivity.TYPE_BT_BLE.equalsIgnoreCase(PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_BLUETOOTH_TYPE, DeviceListActivity.TYPE_BT_20))) {
				mDeviceAdapter.insert(new DeviceModel(mConnectedDeviceName, mConnectedDeviceAddress, "", false), 0);
			} else {
				mDeviceAdapter.insert(new DeviceModel(mConnectedDeviceName, mConnectedDeviceAddress, null, false), 0);
			}			
		}
		
		if (pairedDevices.size() > 0) {
			for (BluetoothDevice device : pairedDevices) {
				Log.i("ROBOTIS", "############## device.getAddress() : " + device.getAddress());
				if (device.getAddress().toUpperCase().startsWith("B8:63:BC") || device.getAddress().toUpperCase().startsWith("00:19:01") || device.getAddress().toUpperCase().startsWith("B2:10:FF")) {
					if (device.getAddress().equals(mConnectedDeviceAddress)) {
						if (mDeviceAdapter.getCount() > 0 && device.getAddress().equals(mDeviceAdapter.getItem(0).address)) {
		        			mDeviceAdapter.remove(mDeviceAdapter.getItem(0));	
		        		}
                		mDeviceAdapter.insert(new DeviceModel(device.getName(), device.getAddress(), null, false), 0);
        			} else {
        				mDeviceAdapter.add(new DeviceModel(device.getName(), device.getAddress(), null, false));
        			}
				} else {
					int mac1 = Integer.parseInt(Character.toString(device.getAddress().charAt(0)), 16);
        			int mac2 = Integer.parseInt(Character.toString(device.getAddress().charAt(1)), 16);
        			int macMsb = (mac1 << 4) | mac2;

        			if (macMsb >= 0xC0) {
        				addBleDevice(device, "");            				
        			}
				}
			}				
		} else {
//			String noDevices = getResources().getText(R.string.none_paired)
//					.toString();
//			mDeviceAdapter.add(new DeviceModel(noDevices));
		}
		
		mDeviceAdapter.notifyDataSetChanged();
	}
	
	private void doDiscovery() {
        if (!hasBluetoothScanPermission()) {
            return;
        }

        // If we're already discovering, stop it
        mBtAdapter.cancelDiscovery();
//        mBtAdapter.stopLeScan(mLeScanCallback);

        if (mFilter.getText().length() < 2) {
        	Toast.makeText(mContext, mContext.getString(R.string.input_last_2_digit_of_bluetooth_to_search), Toast.LENGTH_LONG).show();
        	InputMethodManager imm= (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
        	imm.showSoftInput(mFilter, 0);
        	return;
        } else {
        	new Timer().schedule(new TimerTask() {
    			@Override
    			public void run() {
    				InputMethodManager imm= (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
    				imm.hideSoftInputFromWindow(mFilter.getWindowToken(), 0);
    			}
    		}, 1000);
        }

        // Request discover from BluetoothAdapter
        if (!mBtAdapter.isDiscovering()) {
        	mBtAdapter.startDiscovery();
        }
    }
	
    private void initBleDeviceList() {
    	mBleDeviceList.clear();
    	mConnectedDeviceAddress = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
    	mConnectedDeviceName = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_NAME, null);
    	
		scanLeDevice(true);			
    }
    
    private void scanLeDevice(final boolean enable) {
    	if (hasBluetoothScanPermission()) {
    		mBtAdapter.cancelDiscovery();
    	}
//    	mBtAdapter.stopLeScan(mLeScanCallback);
    	
        if (enable) {
            // Stops scanning after a pre-defined scan period.
            mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
//                    mBtAdapter.stopLeScan(mLeScanCallback);
                    //kigate : error. ble cant connect if StartLeScan and startDiscovery are used together.    
                    doDiscovery();
                }
            }, BLE_SCAN_PERIOD);
            
//            mBtAdapter.startLeScan(mLeScanCallback);
        }
    }
    
    private void addBleDevice(BluetoothDevice device, int rssi) {
    	addBleDevice(device, Integer.toString(rssi));
    }
    
    private void addBleDevice(BluetoothDevice device, String rssi) {
    	if (this.getView() == null) {
    		return;
    	}
    	
    	boolean deviceFound = false;

        for (BluetoothDevice listDev : mBleDeviceList) {
            if (listDev.getAddress().equals(device.getAddress())) {
                deviceFound = true;
                break;
            }
        }
    	
        if (!deviceFound) {
        	mBleDeviceList.add(0, device);
        	
        	if (device.getAddress().equals(mConnectedDeviceAddress)) {
        		if (mDeviceAdapter.getCount() > 0 && device.getAddress().equals(mDeviceAdapter.getItem(0).address)) {
        			mDeviceAdapter.remove(mDeviceAdapter.getItem(0));	
        		}
        		mDeviceAdapter.insert(new DeviceModel(device.getName(), device.getAddress(), rssi, false), 0);
			} else {
				mDeviceAdapter.add(new DeviceModel(device.getName(), device.getAddress(), rssi, false));
			}
        	
        	mDeviceAdapter.notifyDataSetChanged();        	
        }
    }

	class DeviceAdapter extends ArrayAdapter<DeviceModel> implements OnCheckedChangeListener {
		public DeviceAdapter(Context context, int resource) {
			super(context, resource);
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			ViewHolder holder;
			
			if (convertView == null) {
	            convertView = mInflater.inflate(R.layout.list_item_device_info, parent, false);
	            holder = new ViewHolder();
	            holder.name = (TextView) convertView.findViewById(R.id.name);
				holder.name.setTextColor(getResources().getColor(R.color.max_text_second_color));
	            holder.address = (TextView) convertView.findViewById(R.id.address);
				holder.address.setTextColor(getResources().getColor(R.color.max_text_second_color));
	            holder.rssi = (TextView) convertView.findViewById(R.id.rssi);
				holder.rssi.setTextColor(getResources().getColor(R.color.max_text_second_color));
	            holder.checkBox = (CheckBox) convertView.findViewById(R.id.checkBox);
				holder.checkBox.setButtonDrawable(R.drawable.checkbox_white);
				holder.checkBox.setTextColor(getResources().getColor(R.color.max_text_second_color));

//	            holder.checkBox.setOnCheckedChangeListener(this);
	            convertView.setTag(holder);
	        } else {
	            holder = (ViewHolder)convertView.getTag();
	        }
			holder.checkBox.setTag(position);
			
			if (mConnectedDeviceAddress != null && mDeviceAdapter.getItem(position).address.equalsIgnoreCase(mConnectedDeviceAddress)) {
				holder.name.setTextColor(getResources().getColor(R.color.max_text_first_color));
				holder.address.setTextColor(getResources().getColor(R.color.max_text_first_color));
			} else {
				holder.name.setTextColor(getResources().getColor(R.color.max_text_second_color));
				holder.address.setTextColor(getResources().getColor(R.color.max_text_second_color));
			}
			
			holder.name.setText(mDeviceAdapter.getItem(position).name);
			holder.address.setText(mDeviceAdapter.getItem(position).address);
			holder.rssi.setText(mDeviceAdapter.getItem(position).rssi);
			
			holder.checkBox.setWidth(1);
			holder.checkBox.setHeight(1);
			holder.checkBox.setVisibility(View.INVISIBLE);
//			if (holder.address.length() < 1) {
//				holder.checkBox.setVisibility(View.GONE);
//			} else {
//				holder.checkBox.setVisibility(View.VISIBLE);
//			}
			holder.checkBox.setChecked(mDeviceAdapter.getItem(position).check);
			
			return convertView;
		}
		
		public void remove(String name) {
			for (int i = mDeviceAdapter.getCount() - 1; i >= 0; i--) {
				if (name.equalsIgnoreCase(mDeviceAdapter.getItem(i).name)) {
					mDeviceAdapter.remove(mDeviceAdapter.getItem(i));
				}
			}
		}

		@Override
		public void onCheckedChanged(CompoundButton buttonView,
				boolean isChecked) {
			mDeviceAdapter.getItem((Integer) buttonView.getTag()).check = isChecked;
		}
	}
	
	public class DeviceModel {
		String name;
		String address;
		String rssi;
		boolean check;
		
		DeviceModel(String name, String address, String rssi, boolean check) {
			this.name = name;
			this.address = address;
			this.rssi = rssi;
			this.check = check;
		}
		
		DeviceModel(String name) {
			this.name = name;
			this.address = "";
			this.rssi = "";
			this.check = false;
		}
	}
	
    protected class ViewHolder {
        public TextView name;
        public TextView address;
        public TextView rssi;
        public CheckBox checkBox;
    }
}