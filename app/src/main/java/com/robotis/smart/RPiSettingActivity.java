package com.robotis.smart;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.wifi.ScanResult;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.smart.util.Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RPiSettingActivity extends AppCompatActivity implements View.OnClickListener {
    public static final String PREF_RPI_IP = "rpiIp";
	final String PREF_RPI_AP_SSID = "rpiApSsid";
	final String PREF_RPI_AP_PASS = "rpiApPass";

	public static final String PREF_UPDATE_CHECKED_DATE_OF_RPI = "updateCheckedDateOfRpi";
	public static final String PREF_UPDATE_CHECKED_DATE_OF_SERVER = "updateCheckedDateOfServer";

	public static final String PREF_IMG_VERSION_OF_RPI = "imgVersionOfRpi";
	public static final String PREF_PROGRAM_VERSION_OF_RPI = "programVersionOfRpi";
	public static final String PREF_IMG_VERSION_OF_SERVER = "imgVersionOfServer";
	public static final String PREF_PROGRAM_VERSION_OF_SERVER = "programVersionOfServer";

//	final int ADDRESS_RPI_IP_1 = 164;
//    final int ADDRESS_RPI_CAMERA_MODE = 170;
//	final int ADDRESS_RPI_AP_SSID = 1500;
//	final int ADDRESS_RPI_AP_PASS = 1532;
//	final int ADDRESS_RPI_AP_RESET = 1596;
//
//	final int ADDRESS_RPI_CAMERA_DIRECTION = 182;
//	final int ADDRESS_RPI_REBOOT = 189; // 0: off, 1:reboot

	final int ID_RPI = 201;
	final int ID_CM = 200;

	final int ADDRESS_RPI_IP_1 = 34;
	final int ADDRESS_RPI_CAMERA_CONNECTED = 30;
	final int ADDRESS_RPI_CAMERA_MODE = 11;
	final int ADDRESS_RPI_AP_SSID = 200;
	final int ADDRESS_RPI_AP_PASS = 232;
	final int ADDRESS_RPI_AP_RESET = 296;

	final int ADDRESS_RPI_CAMERA_DIRECTION = 46;

	LinearLayout mLayout;
	EditText mEtNetworkName;
    EditText mEtNetworkPw;
    Button mBtnConnect;
	TextView mTvCameraError;
    TextView mTvCamera;
	TextView mTvSsid;
    WebView mWvCamera;
    Button mBtnRefresh;

    Button mBtnRotate0;
	Button mBtnRotate1;
	Button mBtnRotate2;
	Button mBtnRotate3;

	Dynamixel mDxl;

	private WifiManager mWifiManager;
	MaterialStyledDialog mWifiListDialog;
	ArrayAdapter mWifiListAdapter;
	ListView mWifiListView;
	EditText mEtNetworkNameDirect;
	boolean mWaitingWifiList = true;

	String mIp = "10.168.0.1";

	private boolean mWebViewLoading = false;
	private int mWebViewErrorInt = 0;
	private boolean mWebViewErrorBoolean = false;

    private ArrayList<String> mWifiList;

	private List<ScanResult> mScanResult;

	Button mBtn1;
	Button mBtn2;
	Button mBtn3;
	Button mBtn4;
	Button mBtn5;
	Button mBtn6;
	Button mBtn7;
	Button mBtn8;

	TextView mTvInstructionPacket;
	TextView mTvStatusPacket;

	EditText mEtId;
	EditText mEtAddress;
	EditText mEtLength;
	EditText mEtValue;

	Button mBtnUpdateCheck;
	TextView mTvUpdateCheck;

//	private BroadcastReceiver mWifiScanReceiver = new BroadcastReceiver() {
//		@Override
//		public void onReceive(Context context, Intent intent) {
//			final String action = intent.getAction();
//			if(action.equals(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)){
//				getWIFIScanResult();
//				mWifiManager.startScan();
//			}else if(action.equals(WifiManager.NETWORK_STATE_CHANGED_ACTION)){
//				sendBroadcast(new Intent("wifi.ON_NETWORK_STATE_CHANGED"));
//			}
//		}
//	};

	public void getWIFIScanResult(){
		mScanResult = mWifiManager.getScanResults();

		for (int i = 0; i < mScanResult.size(); i++) {
			ScanResult result = mScanResult.get(i);
			String ssid = result.SSID.toString();

            if (!mWifiList.contains(ssid)) {
                mWifiList.add(ssid);
                Log.i("ROBOTIS", "### mWifiList.contains(ssid) : " + mWifiList.contains(ssid) + " / " + ssid);
            }
		}

		String[] wifiList = new String[mWifiList.size()];
        mWifiList.toArray(wifiList);

//		Log.i("ROBOTIS", "### getWIFIScanResult : " + mScanResult.size() + " / " + wifiArray.length);
		if (mWaitingWifiList) {
			try {
				mWifiListDialog.dismiss();

				LinearLayout root = new LinearLayout(getApplicationContext());
				root.setOrientation(LinearLayout.VERTICAL);
				root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

				mEtNetworkNameDirect = new EditText(getApplicationContext());
				mEtNetworkNameDirect.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
				mEtNetworkNameDirect.setHint(getString(R.string.network_name));
				mEtNetworkNameDirect.setText(mEtNetworkName.getText());
				root.addView(mEtNetworkNameDirect);

				mWifiListView = new ListView(getApplicationContext());
				mWifiListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
					@Override
					public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
						mEtNetworkNameDirect.setText(mWifiList.get(position));
//						mEtNetworkNameDirect.setText(mWifiListAdapter.getItem(position).toString());
					}
				});
				root.addView(mWifiListView);

				mWifiListAdapter = new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, wifiList);
				mWifiListView.setAdapter(mWifiListAdapter);

				Utils.setListViewHeightBasedOnChildren(mWifiListView, 5);

				mWifiListDialog = new MaterialStyledDialog.Builder(RPiSettingActivity.this)
						.setTitle("WiFi list")
						.setStyle(Style.HEADER_WITH_TITLE)
						.setCancelable(true)
						.setScrollable(true, 15)
						.setCustomView(root, 10, 20, 10, 0)
						.setPositiveText("ok")
						.setNegativeText("cancel")
						.onPositive(new MaterialDialog.SingleButtonCallback() {
							@Override
							public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
								mEtNetworkName.setText(mEtNetworkNameDirect.getText());
							}
						})
						.show();

				mWaitingWifiList = false;
//				Log.i("ROBOTIS", "### new dialog");
			} catch (Exception e) {
//				e.printStackTrace();
			}
		} else {
			try {
				mWifiListAdapter = new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, wifiList);
				mWifiListView.setAdapter(mWifiListAdapter);
//				Log.i("ROBOTIS", "### refresh dialog");
			} catch (Exception e) {
//				e.printStackTrace();
			}
		}
	}

	public void getWifiList(){
		mScanResult = mWifiManager.getScanResults();

		for (int i = 0; i < mScanResult.size(); i++) {
			ScanResult result = mScanResult.get(i);
			String ssid = result.SSID.toString();

			if (!mWifiList.contains(ssid)) {
				mWifiList.add(ssid);
				Log.i("ROBOTIS", "### mWifiList.contains(ssid) : " + mWifiList.contains(ssid) + " / " + ssid);
			}
		}

		if (mWifiList.size() < 1) {
			mWifiList.add("");
		}

		String[] wifiList = new String[mWifiList.size()];
		mWifiList.toArray(wifiList);

		try {
			LinearLayout root = new LinearLayout(getApplicationContext());
			root.setOrientation(LinearLayout.VERTICAL);
			root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

			mEtNetworkNameDirect = new EditText(getApplicationContext());
			mEtNetworkNameDirect.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
			mEtNetworkNameDirect.setHint(getString(R.string.network_name));
			mEtNetworkNameDirect.setText(mEtNetworkName.getText());
			root.addView(mEtNetworkNameDirect);

			mWifiListView = new ListView(getApplicationContext());
			mWifiListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
				@Override
				public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
					mEtNetworkNameDirect.setText(mWifiList.get(position));
//						mEtNetworkNameDirect.setText(mWifiListAdapter.getItem(position).toString());
				}
			});
			root.addView(mWifiListView);

			mWifiListAdapter = new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, wifiList);
			mWifiListView.setAdapter(mWifiListAdapter);

			Utils.setListViewHeightBasedOnChildren(mWifiListView, 5);

			mWifiListDialog = new MaterialStyledDialog.Builder(RPiSettingActivity.this)
					.setTitle("WiFi list")
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setCustomView(root, 10, 20, 10, 0)
					.setPositiveText("ok")
					.setNegativeText("refresh")
					.onPositive(new MaterialDialog.SingleButtonCallback() {
						@Override
						public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
							mEtNetworkName.setText(mEtNetworkNameDirect.getText());
						}
					})
					.onNegative(new MaterialDialog.SingleButtonCallback() {
						@Override
						public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
							getWifiList();
						}
					})
					.show();

			mWaitingWifiList = false;
//				Log.i("ROBOTIS", "### new dialog");
		} catch (Exception e) {
//				e.printStackTrace();
		}
	}

	public void initWIFIScan(){
		mWifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//		final IntentFilter filter = new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);
//		filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
//		registerReceiver(mWifiScanReceiver, filter);
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.rpi_setting);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

        mWifiList = new ArrayList<String>();

		initWIFIScan();

		mLayout = (LinearLayout) findViewById(R.id.root);
		mEtNetworkName = (EditText) findViewById(R.id.networkName);
        mEtNetworkPw = (EditText) findViewById(R.id.networkPw);
        mBtnConnect = (Button) findViewById(R.id.btnConnet);
		mTvCameraError = (TextView) findViewById(R.id.tvCameraError);
		mTvCamera = (TextView) findViewById(R.id.tvCamera);
		mTvSsid = (TextView) findViewById(R.id.tvSsid);
		mWvCamera = (WebView) findViewById(R.id.wvCamera);
		mBtnRefresh = (Button) findViewById(R.id.btnRefresh);
//        mBtnRefresh.setEnabled(false);
//		mBtnRefresh.setTextColor(Color.parseColor("#777777"));
		mBtnRefresh.setTextColor(Color.BLACK);

		mBtn1 = findViewById(R.id.btn1);	//reset ssid
		mBtn2 = findViewById(R.id.btn2);	//w ssid
		mBtn3 = findViewById(R.id.btn3);	//w pw
		mBtn4 = findViewById(R.id.btn4);	//r IP
		mBtn5 = findViewById(R.id.btn5);	//r ssid
		mBtn6 = findViewById(R.id.btn6);	//r camera
		mBtn7 = findViewById(R.id.btn7);	//w stream
		mBtn8 = findViewById(R.id.btn8);	//refresh

		mBtn1.setVisibility(View.GONE);
		mBtn2.setVisibility(View.GONE);
		mBtn3.setVisibility(View.GONE);
		mBtn4.setVisibility(View.GONE);
		mBtn5.setVisibility(View.GONE);
		mBtn6.setVisibility(View.GONE);
		mBtn7.setVisibility(View.GONE);
		mBtn8.setVisibility(View.GONE);

		Button btnW = (Button) findViewById(R.id.btn_w);
		Button btnR = (Button) findViewById(R.id.btn_r);
		btnW.setOnClickListener(this);
		btnR.setOnClickListener(this);

		mTvInstructionPacket = (TextView) findViewById(R.id.tv_instruction_packet);
		mTvStatusPacket = (TextView) findViewById(R.id.tv_status_packet);
		mEtId = (EditText) findViewById(R.id.et_id);
		mEtAddress = (EditText) findViewById(R.id.et_address);
		mEtLength = (EditText) findViewById(R.id.et_length);
		mEtValue = (EditText) findViewById(R.id.et_value);

		mBtnUpdateCheck = (Button) findViewById(R.id.btn_update_check);
		mBtnUpdateCheck.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

					@Override
					protected String doInBackground(String... strings) {
						updateProgramOfRPi();
						return null;
					}
				};

				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
					asyncTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ApplicationROBOTIS.PRODUCT_NAME, null, null);
				else
					asyncTask.execute(ApplicationROBOTIS.PRODUCT_NAME, null, null);
			}
		});

		mTvUpdateCheck = (TextView) findViewById(R.id.tv_update_check);

		int imgVersionOfServer = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(RPiSettingActivity.PREF_IMG_VERSION_OF_SERVER, 1);
		int programVersionOfServer = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_SERVER, 1);
		int imgVersionOfRpi = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(RPiSettingActivity.PREF_IMG_VERSION_OF_RPI, 1);
		int programVersionOfRpi = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_RPI, 1);
		if ((imgVersionOfServer == imgVersionOfRpi && programVersionOfServer > programVersionOfRpi)) {
			mBtnUpdateCheck.setEnabled(true);
			mBtnUpdateCheck.setTextColor(Color.parseColor("#000000"));
			displayUpdateLog(getString(R.string.update_info_can_update));
		} else if (imgVersionOfServer > imgVersionOfRpi) {
			mBtnUpdateCheck.setEnabled(false);
			mBtnUpdateCheck.setTextColor(Color.parseColor("#777777"));
			displayUpdateLog(getString(R.string.update_info_new_image_emanual));
		} else {
			mBtnUpdateCheck.setEnabled(false);
			mBtnUpdateCheck.setTextColor(Color.parseColor("#777777"));
			displayUpdateLog(getString(R.string.update_info_newest));
		}

		ClickableSpan clickableSpan = new ClickableSpan() {
			@Override
			public void onClick(View textView) {
				Toast.makeText(getApplicationContext(), "C", Toast.LENGTH_SHORT).show();
			}
		};
		mTvUpdateCheck.setMovementMethod(LinkMovementMethod.getInstance());

		mBtnUpdateCheck.setEnabled(true);

		mBtn1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_AP_RESET, 1); // 이름 리셋
				} catch (Exception e) {

				}
			}
		});
		mBtn2.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				byte[] networkName = mEtNetworkName.getText().toString().trim().getBytes();
				byte[] nameData = new byte[32];
				Arrays.fill(nameData, (byte) 0);
				for (int i = 0; i < networkName.length; i++) {
					nameData[i] = networkName[i];
				}

				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_AP_SSID, nameData); // 이름. 32바이트여야 함. 종료는 int 값 0 이어야 함. 예) abcd\00....0 해서 32바이트를 다 채워야 함
				} catch (Exception e) {

				}
			}
		});
		mBtn3.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				byte[] networkPw = mEtNetworkPw.getText().toString().trim().getBytes();
				byte[] pwData = new byte[64];
				Arrays.fill(pwData, (byte) 0);
				for (int i = 0; i < networkPw.length; i++) {
					pwData[i] = networkPw[i];
				}

				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_AP_PASS, pwData); // 비밀번호. 64바이트여야 함
				} catch (Exception e) {

				}
			}
		});
		mBtn4.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				try {
					int[] ipData = mDxl.read(ID_RPI, ADDRESS_RPI_IP_1, 4);
					mIp = ipData[0] + "." + ipData[1] + "." + ipData[2] + "." + ipData[3];
					if (!"0.0.0.0".equals(mIp)) {
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_RPI_IP, mIp).commit();
					}
					Toast.makeText(getApplicationContext(), "### RPi mIp : " + mIp, Toast.LENGTH_SHORT).show();;
				} catch (Exception e) {
					Toast.makeText(getApplicationContext(), "### RPi mIp : " + e.toString(), Toast.LENGTH_SHORT).show();
				}
			}
		});
		mBtn5.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String ssidStr = "";
				try {
					// SSID 를 읽음
					int[] ssidIntArray = mDxl.read(ID_RPI, ADDRESS_RPI_AP_SSID, 32);
					if (ssidIntArray != null) {
						byte[] ssidByteArray = null;

						if (ssidIntArray != null && ssidIntArray[0] != 0) {
							for (int i = 0; i < ssidIntArray.length; i++) {
								if (ssidIntArray[i] == 0) {
									ssidByteArray = new byte[i];
									break;
								}
							}

							for (int i = 0; i < ssidByteArray.length; i++) {
								ssidByteArray[i] = (byte) ssidIntArray[i];
							}
						}

						if (ssidByteArray != null) {
//					mEtNetworkName.setText(new String(ssidByteArray));
							ssidStr = new String(ssidByteArray);
							Toast.makeText(getApplicationContext(), "### ssid is not null : [" + ssidStr + "]", Toast.LENGTH_SHORT).show();
						} else {
							Toast.makeText(getApplicationContext(), "### ssid is NULL 1", Toast.LENGTH_SHORT).show();
						}
					} else {
						Toast.makeText(getApplicationContext(), "### ssid is NULL 2", Toast.LENGTH_SHORT).show();
					}
				} catch (Exception e) {
					Log.i("ROBOTIS", "### exception : " + e.toString());
				}
			}
		});
		mBtn6.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {

				try {
					int isCameraConnected = mDxl.readByte(ID_RPI, ADDRESS_RPI_CAMERA_CONNECTED);
					Toast.makeText(getApplicationContext(), "### isCameraConnected : " + isCameraConnected, Toast.LENGTH_SHORT).show();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		mBtn7.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_CAMERA_MODE, 3); // Stream Mode
					Toast.makeText(getApplicationContext(), "Set Stream Mode", Toast.LENGTH_SHORT).show();
				} catch (IOException e) {
					e.printStackTrace();
					Toast.makeText(getApplicationContext(), "### can't start stream mode. 02", Toast.LENGTH_SHORT).show();
				}
			}
		});
		mBtn8.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
//		String mIp = "192.168.70.250";
				String port = ":8090";
				final String webViewData =
						"<html>\n" +
								"<head>\n" +
								"</head>\n" +
								"<body>\n" +
								"<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
								"<img style=\"-webkit-user-select: none;\" src=\"http://"+ mIp + port + "/?action=stream\" width=\"100%\" height=\"100%\">\n" +
//								"<img style=\"-webkit-user-select: none;\" src=\"http://"+ mIp + port + "/?action=snapshot\" width=\"100%\" height=\"100%\">\n" +
								"</body>\n" +
								"</body>\n" +
								"</html>";

				new Handler().postDelayed(new Runnable() {
					@Override
					public void run() {
						mWvCamera.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);
					}
				}, 0);
			}
		});

		mWvCamera.setBackgroundColor(Color.LTGRAY);
//		mWvCamera.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        mWvCamera.getSettings().setJavaScriptEnabled(true);
////		mWvCamera.getSettings().setRenderPriority(WebSettings.RenderPriority.HIGH);
//		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
//			// chromium, enable hardware acceleration
//			mWvCamera.setLayerType(View.LAYER_TYPE_HARDWARE, null);
//		} else {
//			// older android version, disable hardware acceleration
//			mWvCamera.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
//		}

        mWvCamera.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
				Log.i("ROBOTIS", "### onPageFinished mWebViewErrorBoolean : " + mWebViewErrorBoolean + " / " + url);
				if (!mWebViewErrorBoolean) {
					mWebViewErrorInt = 0;
					mWebViewLoading = false;
					mWebViewErrorBoolean = false;

//					new Handler().postDelayed(new Runnable() {
//						@Override
//						public void run() {
//							mWvCamera.reload();
//						}
//					}, 2000);

				} else {
					mWebViewErrorInt++;
					mWebViewLoading = true;
					mWebViewErrorBoolean = false;

					if (mWebViewErrorInt >= 5) {
					} else {
                        if (!"0.0.0.0".equals(mIp)) {
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    loadRpiCameraView();
                                }
                            }, 1000);
                        }
					}
				}
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
				mWebViewErrorBoolean = true;
                Log.i("ROBOTIS", "### onReceivedError : ");
            }
        });

		mBtnRotate0 = (Button) findViewById(R.id.btnRotate0);
		mBtnRotate1 = (Button) findViewById(R.id.btnRotate1);
		mBtnRotate2 = (Button) findViewById(R.id.btnRotate2);
		mBtnRotate3 = (Button) findViewById(R.id.btnRotate3);

		mBtnRotate0.setEnabled(false);
		mBtnRotate0.setTextColor(Color.parseColor("#777777"));
		mBtnRotate1.setEnabled(false);
		mBtnRotate1.setTextColor(Color.parseColor("#777777"));
		mBtnRotate2.setEnabled(false);
		mBtnRotate2.setTextColor(Color.parseColor("#777777"));
		mBtnRotate3.setEnabled(false);
		mBtnRotate3.setTextColor(Color.parseColor("#777777"));

		WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
		WifiInfo wifiInfo = wifiManager.getConnectionInfo();
		String ssid = "";
		if (wifiInfo.getSupplicantState() == SupplicantState.COMPLETED) {
			ssid = wifiInfo.getSSID();
			ssid = ssid.replaceAll("\"","");
		}

		mEtNetworkName.setText(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_RPI_AP_SSID, ssid));
		mEtNetworkPw.setText(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_RPI_AP_PASS, ""));

		mDxl = new Dynamixel(((ApplicationROBOTIS) getApplication()).mConnection);
		try {
			// 태스크를 정지시킴
//			mDxl.writeByte(ID_CM, 21, 0);
			// 매니지모드 진입
			mDxl.writeByte(ID_CM, 21, 2);

//			for (int i = 0; i < 5; i++) {
//				// into the manage mode
//				try {
//					mDxl.writeByte(ID_CM, 21, 2);
//					Thread.sleep(100);
//				} catch (InterruptedException e) {
//					e.printStackTrace();
//				}
//			}
		} catch (Exception e) {

		}
//        try {
//            // 태스크를 정지시킴
//            mDxl.writeByte(200, 21, 0);
//            // SSID 를 읽음
//            int[] ssidIntArray = mDxl.read(200, 1500, 32);
//            if (ssidIntArray != null) {
//                byte[] ssidByteArray = new byte[ssidIntArray.length];
//                boolean checkNone = true;
//                for (int i = 0; i < ssidIntArray.length; i++) {
//                    ssidByteArray[i] = (byte) ssidIntArray[i];
//                    if (ssidIntArray[i] != 0) {
//                    	checkNone = false;
//					}
//                }
//
//                if (!checkNone) {
//					mEtNetworkName.setText(new String(ssidByteArray));
//					Log.i("ROBOTIS", "### ssid is not null : [" + new String(ssidByteArray) + "]");
//				} else {
//					Log.i("ROBOTIS", "### ssid is NONE.");
//				}
//            } else {
//                Log.i("ROBOTIS", "### ssid is NULL.");
//            }
//        } catch (Exception e) {
//			Log.i("ROBOTIS", "### ssid Exception : " + e.toString());
//            e.printStackTrace();
//        }

//		mTvCamera.setText(String.format(getString(R.string.rpi_camera), ""));
//		mTvSsid.setText(String.format(getString(R.string.rpi_ssid), ""));

		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				loadWebview(false);
//				mBtnConnect.setEnabled(true);
//				mBtnConnect.setTextColor(Color.BLACK);
			}
		},5000);

		mEtNetworkName.setOnTouchListener(new View.OnTouchListener() {
			@Override
			public boolean onTouch(View v, MotionEvent event) {
				if(event.getAction() == MotionEvent.ACTION_DOWN){
//					mWaitingWifiList = true;
//
//					mWifiManager.startScan(); //API 29 deprecated
//					mWifiListDialog = new MaterialStyledDialog.Builder(RPiSettingActivity.this)
//							.setTitle("WiFi list")
//							.setDescription("Loading......")
//							.setCustomView(new LinearLayout(getApplicationContext()), 10, 20, 10, 0)
//							.setStyle(Style.HEADER_WITH_TITLE)
//							.setCancelable(true)
//							.setScrollable(true, 15)
//							.show();

					mWaitingWifiList = false;
					mWifiList.clear();
					getWifiList();
				}
				return false;
			}
		});

//		mEtNetworkName.setOnClickListener(new View.OnClickListener() {
//			@Override
//			public void onClick(View view) {
//				mWaitingWifiList = true;
//
//				mWifiManager.startScan();
//				mWifiListDialog = new MaterialStyledDialog.Builder(RPiSettingActivity.this)
//						.setTitle("WiFi list")
//						.setDescription("Loading......")
//						.setCustomView(new LinearLayout(getApplicationContext()), 10, 20, 10, 0)
//						.setStyle(Style.HEADER_WITH_TITLE)
//						.setCancelable(true)
//						.setScrollable(true, 15)
//						.show();
//			}
//		});

		mBtnConnect.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				try {
					mWebViewErrorInt = 0;

					byte[] networkName = mEtNetworkName.getText().toString().trim().getBytes();
					if (networkName.length > 0) {
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_RPI_AP_SSID, mEtNetworkName.getText().toString().trim()).commit();
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_RPI_AP_PASS, mEtNetworkPw.getText().toString().trim()).commit();

						mDxl.write(ID_RPI, ADDRESS_RPI_AP_RESET, 1); // 이름 리셋

						byte[] nameData = new byte[32];
						Arrays.fill(nameData, (byte) 0);
						for (int i = 0; i < networkName.length; i++) {
							nameData[i] = networkName[i];
						}

						mDxl.write(ID_RPI, ADDRESS_RPI_AP_SSID, nameData); // 이름. 32바이트여야 함. 종료는 int 값 0 이어야 함. 예) abcd\00....0 해서 32바이트를 다 채워야 함

						byte[] networkPw = mEtNetworkPw.getText().toString().trim().getBytes();
						byte[] pwData = new byte[64];
						Arrays.fill(pwData, (byte) 0);
						for (int i = 0; i < networkPw.length; i++) {
							pwData[i] = networkPw[i];
						}

						mDxl.write(ID_RPI, ADDRESS_RPI_AP_PASS, pwData); // 비밀번호. 64바이트여야 함

//                        mBtnConnect.setEnabled(false);
//                        mBtnConnect.setTextColor(Color.parseColor("#777777"));
                        Toast.makeText(getApplicationContext(), R.string.msg_save, Toast.LENGTH_SHORT).show();

//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
//                                loadWebview(true);
//                                mBtnConnect.setEnabled(true);
//                                mBtnConnect.setTextColor(Color.BLACK);
//                            }
//                        },10000);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});

		mBtnRefresh.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				mWebViewErrorInt = 0;
                loadWebview(false);
			}
		});

		mBtnRotate0.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				rotateCamera(0);
			}
		});
		mBtnRotate1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				rotateCamera(1);
			}
		});
		mBtnRotate2.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				rotateCamera(2);
			}
		});
		mBtnRotate3.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				rotateCamera(3);
			}
		});
	}

	private void rotateCamera(final int value) {
		mBtnRefresh.setTextColor(Color.parseColor("#777777"));
		mBtnRotate0.setEnabled(false);
		mBtnRotate0.setTextColor(Color.parseColor("#777777"));
		mBtnRotate1.setEnabled(false);
		mBtnRotate1.setTextColor(Color.parseColor("#777777"));
		mBtnRotate2.setEnabled(false);
		mBtnRotate2.setTextColor(Color.parseColor("#777777"));
		mBtnRotate3.setEnabled(false);
		mBtnRotate3.setTextColor(Color.parseColor("#777777"));

//			mDxl.write(200, ADDRESS_RPI_CAMERA_MODE, 0); // Stream Mode
//			mDxl.write(200, ADDRESS_RPI_CAMERA_DIRECTION, value); // Stream Mode
//			mDxl.write(200, ADDRESS_RPI_CAMERA_MODE, 3); // Stream Mode

//		final String webViewData =
//				"<html>\n" +
//						"<head>\n" +
//						"</head>\n" +
//						"<body>\n" +
//						"<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
////						"<img style=\"-webkit-user-select: none;\" src=\"\" width=\"100%\" height=\"100%\">\n" +
//						"<img style=\"-webkit-user-select: none;\" src=\"http://"+ mIp + ":8090" + "/?action=snapshot\" width=\"100%\" height=\"100%\">\n" +
//						"</body>\n" +
//						"</body>\n" +
//						"</html>";
//
////		mWvCamera.loadData(webViewData, "text/html", "UTF-8");
//		mWvCamera.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);

		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_CAMERA_MODE, 0); // Idle Mode
				} catch (IOException e) {
					e.printStackTrace();
					Log.i("ROBOTIS", "### can't stop stream mode.");
				}
			}
		},0);

		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				try {
					mDxl.write(ID_RPI, ADDRESS_RPI_CAMERA_DIRECTION, value); // Stream Mode
				} catch (IOException e) {
					e.printStackTrace();
					Log.i("ROBOTIS", "### can't start stream mode. 01");
				}

				loadWebview(false);
			}
		},5000);
	}

	private void loadWebview(final boolean showToast) {
		mBtnRefresh.setEnabled(false);
		mBtnRefresh.setTextColor(Color.parseColor("#777777"));

	    try {
//            int[] ipData = mDxl.read(ID_RPI, ADDRESS_RPI_IP_1, 4);
//            mIp = ipData[0] + "." + ipData[1] + "." + ipData[2] + "." + ipData[3];
			mIp = "10.168.0.1";
            if (!"0.0.0.0".equals(mIp)) {
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_RPI_IP, mIp).commit();
            }
			Log.i("ROBOTIS", "### RPi mIp : " + mIp);
        } catch (Exception e) {
			Log.i("ROBOTIS", "### RPi mIp : " + e.toString());
//            mBtnRefresh.setEnabled(false);
//            mBtnRefresh.setTextColor(Color.parseColor("#777777"));
			mBtnRotate0.setEnabled(false);
			mBtnRotate0.setTextColor(Color.parseColor("#777777"));
			mBtnRotate1.setEnabled(false);
			mBtnRotate1.setTextColor(Color.parseColor("#777777"));
			mBtnRotate2.setEnabled(false);
			mBtnRotate2.setTextColor(Color.parseColor("#777777"));
			mBtnRotate3.setEnabled(false);
			mBtnRotate3.setTextColor(Color.parseColor("#777777"));
			if (showToast) {
				Toast.makeText(getApplicationContext(), R.string.unable_to_connect, Toast.LENGTH_SHORT).show();
			}
        }

//		String ssidStr = "";
//		try {
//			// SSID 를 읽음
//			int[] ssidIntArray = mDxl.read(ID_RPI, ADDRESS_RPI_AP_SSID, 32);
//			if (ssidIntArray != null) {
//				byte[] ssidByteArray = null;
//
//				if (ssidIntArray != null && ssidIntArray[0] != 0) {
//					for (int i = 0; i < ssidIntArray.length; i++) {
//						if (ssidIntArray[i] == 0) {
//							ssidByteArray = new byte[i];
//							break;
//						}
//					}
//
//					for (int i = 0; i < ssidByteArray.length; i++) {
//						ssidByteArray[i] = (byte) ssidIntArray[i];
//					}
//				}
//
//				if (ssidByteArray != null) {
////					mEtNetworkName.setText(new String(ssidByteArray));
//					ssidStr = new String(ssidByteArray);
//					Log.i("ROBOTIS", "### ssid is not null : [" + ssidStr + "]");
//				} else {
//					Log.i("ROBOTIS", "### ssid is NULL 1");
//				}
//			} else {
//				Log.i("ROBOTIS", "### ssid is NULL 2");
//			}
//		} catch (Exception e) {
//			Log.i("ROBOTIS", "### exception : " + e.toString());
//		}
//
//		WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//		WifiInfo wifiInfo = wifiManager.getConnectionInfo();
//		String ssid = "";
//		if (wifiInfo.getSupplicantState() == SupplicantState.COMPLETED) {
//			ssid = wifiInfo.getSSID();
//			ssid = ssid.replaceAll("\"","");
//		}

		try {
			int isCameraConnected = mDxl.readByte(ID_RPI, ADDRESS_RPI_CAMERA_CONNECTED);
			if (isCameraConnected == 1) {
//				if (!"".equals(ssid) && !"".equals(ssidStr) && !ssid.equalsIgnoreCase(ssidStr)) {
//					Log.i("ROBOTIS", "### ssid : " + "[" + ssid + "]" + " [" + ssidStr + "]");
//					mTvCameraError.setText(R.string.rpi_camera_ssid_diffrent);
//					mTvCameraError.setVisibility(View.VISIBLE);
//				} else {
//					mTvCameraError.setVisibility(View.INVISIBLE);
//				}
			} else {
//				mTvCameraError.setText(R.string.rpi_camera_error);
//				mTvCameraError.setVisibility(View.VISIBLE);
			}
			Log.i("ROBOTIS", "### isCameraConnected : " + isCameraConnected);
		} catch (Exception e) {
			e.printStackTrace();
		}

        try {
            mDxl.write(ID_RPI, ADDRESS_RPI_CAMERA_MODE, 3); // Stream Mode
        } catch (IOException e) {
            e.printStackTrace();
            Log.i("ROBOTIS", "### can't start stream mode. 02");
        }

        //		String mIp = "192.168.70.250";
		String port = ":8090";
//		mTvCamera.setText(String.format(getString(R.string.rpi_camera), mIp + port));
//		mTvSsid.setText(String.format(getString(R.string.rpi_ssid), ssidStr));

		final String webViewData =
				"<html>\n" +
						"<head>\n" +
//							"<script>\n" +
//								"setTimeout(function(){\n" +
//									"location.reload();\n" +
//								"},3000); // 3000밀리초 = 3초\n" +
//							"</script>\n" +
						"</head>\n" +
						"<body>\n" +
						"<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
						"<img style=\"-webkit-user-select: none;\" src=\"http://"+ mIp + port + "/?action=stream\" width=\"100%\" height=\"100%\">\n" +
//						"<img style=\"-webkit-user-select: none;\" src=\"http://"+ mIp + port + "/?action=snapshot\" width=\"100%\" height=\"100%\">\n" +
						"</body>\n" +
						"</body>\n" +
						"</html>";

//		mWvCamera.loadData(webViewData, "text/html", "UTF-8");
//		mWvCamera.loadUrl("http://"+ mIp + port + "/?action=stream");
		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
//				mWvCamera.loadData(webViewData, "text/html", "UTF-8");
				mWvCamera.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);
//				mWvCamera.loadUrl("http://"+ mIp + ":8090" + "/?action=stream");

				if ("0.0.0.0".equals(mIp)) {
//					mBtnRefresh.setEnabled(false);
//					mBtnRefresh.setTextColor(Color.parseColor("#777777"));
					mBtnRotate0.setEnabled(false);
					mBtnRotate0.setTextColor(Color.parseColor("#777777"));
					mBtnRotate1.setEnabled(false);
					mBtnRotate1.setTextColor(Color.parseColor("#777777"));
					mBtnRotate2.setEnabled(false);
					mBtnRotate2.setTextColor(Color.parseColor("#777777"));
					mBtnRotate3.setEnabled(false);
					mBtnRotate3.setTextColor(Color.parseColor("#777777"));
					if (showToast) {
						Toast.makeText(getApplicationContext(), R.string.unable_to_connect, Toast.LENGTH_SHORT).show();
					}
				} else {
//					mBtnRefresh.setEnabled(true);
//					mBtnRefresh.setTextColor(Color.BLACK);
					mBtnRotate0.setEnabled(true);
					mBtnRotate0.setTextColor(Color.BLACK);
					mBtnRotate1.setEnabled(true);
					mBtnRotate1.setTextColor(Color.BLACK);
					mBtnRotate2.setEnabled(true);
					mBtnRotate2.setTextColor(Color.BLACK);
					mBtnRotate3.setEnabled(true);
					mBtnRotate3.setTextColor(Color.BLACK);
					if (showToast) {
						Toast.makeText(getApplicationContext(), R.string.connected, Toast.LENGTH_SHORT).show();
					}
				}

				mBtnRefresh.setEnabled(true);
				mBtnRefresh.setTextColor(Color.BLACK);
			}
		}, 3000);
	}

	private void loadRpiCameraView() {
//		final String ip = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_RPI_IP, "");
//		final String webViewData =
//				"<html>\n" +
//						"<head>\n" +
//						"</head>\n" +
//						"<body>\n" +
//						"<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
//						"<img style=\"-webkit-user-select: none;\" src=\"http://" + ip + ":8090/?action=stream\" width=\"100%\" height=\"100%\">\n" +
//						"</body>\n" +
//						"</body>\n" +
//						"</html>";
//		runOnUiThread(new Runnable() {
//			@Override
//			public void run() {
////				mWvCamera.loadData(webViewData, "text/html", "UTF-8");
//				mWvCamera.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);
////				Log.i("ROBOTIS", "### mWebView.loadData ip : " + ip);
//			}
//		});

        final String webViewData =
                "<html>\n" +
                        "<head>\n" +
                        "</head>\n" +
                        "<body>\n" +
                        "<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
                        "<img style=\"-webkit-user-select: none;\" src=\"http://" + mIp + ":8090/?action=stream\" width=\"100%\" height=\"100%\">\n" +
                        "</body>\n" +
                        "</body>\n" +
                        "</html>";

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
//				mWvCamera.loadData(webViewData, "text/html", "UTF-8");
                mWvCamera.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);
//				Log.i("ROBOTIS", "### mWebView.loadData ip : " + ip);
            }
        });
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				destroy();
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	public void onBackPressed() {
		destroy();
		super.onBackPressed();
	}

	@Override
	protected void onStop() {
		super.onStop();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}

	public void destroy() {
//		try {
//			unregisterReceiver(mWifiScanReceiver);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}

		try {
			Log.i("ROBOTIS", "### RPi Setting destroy");
			mDxl.write(ID_RPI, ADDRESS_RPI_CAMERA_MODE, 0); // Idle Mode
		} catch (IOException e) {
			e.printStackTrace();
			Log.i("ROBOTIS", "### RPi Setting destroy : " + e.toString());
		}

		finish();
	}

	@Override
	public void onClick(View v) {
		byte[] packet = null;
		int id = 200;
		int address = 0;
		int length = 1;
		int value = 0;

		try {
			id = Integer.parseInt(mEtId.getText().toString().trim());
		} catch (Exception e) {

		}

		try {
			length = Integer.parseInt(mEtLength.getText().toString().trim());
		} catch (Exception e) {

		}

		try {
			address = Integer.parseInt(mEtAddress.getText().toString().trim());
		} catch (Exception e) {

		}

		try {
			value = Integer.parseInt(mEtValue.getText().toString().trim());
		} catch (Exception e) {

		}

		mTvInstructionPacket.setText("");
		mTvStatusPacket.setText("");

		switch (v.getId()) {
			// See OLLOBOT.java for details.
			// See OLLOBOT.java for details.
			// See OLLOBOT.java for details.
			case R.id.btn_w:
				if (address > 0) {
					if (length == 1) {
						packet = Dynamixel.writeBytePacket(id, address, value);
					} else if (length == 2) {
						packet = Dynamixel.writeWordPacket(id, address, value);
					} else if (length == 4) {
						packet = Dynamixel.writeDWordPacket(id, address, value);
					}
				}
				break;
			case R.id.btn_r:
				packet = Dynamixel.readPacket(id, address, length);
				break;
		}

		if (packet != null) {
			try {
				mTvInstructionPacket.setText(Dynamixel.packetToString(packet));

				switch (v.getId()) {
					case R.id.btn_w:
						mDxl.write(packet);
						break;
					case R.id.btn_r:
						int[] data = mDxl.read(id, address, length);
						mTvStatusPacket.setText(Dynamixel.packetToString(data));
						break;
				}
			} catch (Exception e) {
				mTvInstructionPacket.setText("");
				mTvStatusPacket.setText(e.toString());
			}
		}
	}

	private void displayUpdateLog(final String text, final ClickableSpan clickableSpan) {
		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				if (text == null || "".equals(text.toString().trim())) {
					mTvUpdateCheck.setText("");
				} else if ("".equals(mTvUpdateCheck.getText().toString())) {
					SpannableString ss = new SpannableString(text);
					ss.setSpan(clickableSpan, 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
					ss.setSpan(new ForegroundColorSpan(Color.parseColor("#3B6EB6")),0, ss.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

					mTvUpdateCheck.setText(ss);
				} else {
					SpannableString ss = new SpannableString(mTvUpdateCheck.getText() + "\n" + text);
					int start = (mTvUpdateCheck.getText() + "\n").length();
					int end = start + text.length();
					ss.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
					ss.setSpan(new ForegroundColorSpan(Color.parseColor("#3B6EB6")),start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

					mTvUpdateCheck.setText(ss);
				}
			}
		});
	}

	private void displayUpdateLog(final String text) {
//		new Handler().post(new Runnable() {
//			@Override
//			public void run() {
//				if (text == null || "".equals(text.trim())) {
//					mTvUpdateCheck.setText("");
//				} else if ("".equals(mTvUpdateCheck.getText())) {
//					mTvUpdateCheck.setText(text + "\n");
//				} else {
//					mTvUpdateCheck.setText(mTvUpdateCheck.getText() + text + "\n");
//				}
//			}
//		});

		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				if (text == null || "".equals(text.trim())) {
					mTvUpdateCheck.setText("");
				} else if ("".equals(mTvUpdateCheck.getText().toString())) {
					mTvUpdateCheck.setText(text);
				} else {
					mTvUpdateCheck.setText(mTvUpdateCheck.getText() + "\n" + text);
				}
			}
		});
	}

	private boolean updateProgramOfRPi() {
		displayUpdateLog("");

		if (mDxl == null) {
			mDxl = new Dynamixel(((ApplicationROBOTIS) getApplication()).mConnection);
		}

		try {
//				mDxl.writeByte(200, 21, 0); // IDLE MODE
//				Thread.sleep(100);
//				mDxl.writeByte(200, 21, 0); // IDLE MODE
//				Thread.sleep(100);
			mDxl.writeByte(200, 21, 2); // MANAGE MODE, 태스크가 돌고 있으면 멈추기 위해 두번 전송
			Thread.sleep(100);
			mDxl.writeByte(200, 21, 2); // MANAGE MODE
			Thread.sleep(100);
			mDxl.writeByte(201, 11, 0); // STANDBY MODE
			Thread.sleep(100);

			final int programVersion = mDxl.readByte(201, 6); // programVersion version
			Thread.sleep(100);
			int id = mDxl.readByte(201, 7); // ID
			Thread.sleep(100);
			final int imgVersion = mDxl.readByte(201, 9); // Image version
			Thread.sleep(100);
			displayUpdateLog(getString(R.string.update_info_img_prg_version) + imgVersion + " / " + programVersion);
//				Log.i("ROBOTIS", "+++ fw, id, img : " + programVersion + ", " + id + ", " + imgVersion);

			if ((programVersion >=0 && id >= 0 && imgVersion >= 0)) {
				PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(RPiSettingActivity.PREF_IMG_VERSION_OF_RPI, imgVersion).commit();
				PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_RPI, programVersion).commit();


				int ipStatus = mDxl.readByte(201, 34);
				displayUpdateLog(getString(R.string.update_info_ip_status) + (ipStatus > 0 ? getString(R.string.update_info_yes) : getString(R.string.update_info_no)));

				if (ipStatus >= 0) {
					mDxl.writeByte(201, 38, 1);
					Thread.sleep(1000);

					int internetStatus = mDxl.readByte(201, 38);
					Thread.sleep(100);
					displayUpdateLog(getString(R.string.update_info_internet_status) + (internetStatus == 1 ? getString(R.string.update_info_yes) : getString(R.string.update_info_no) + ". " + getString(R.string.update_info_check_internet)));

					if (internetStatus > 0) {
						mDxl.setDelay(2000);
						mDxl.writeByte(201, 26, 1); // 서버 버전 확인
						Thread.sleep(1000);

						mDxl.setDelay(Dynamixel.DEFAULT_DELAY);
						int imgVersionOnServer = mDxl.readByte(201, 25);
						displayUpdateLog(getString(R.string.update_info_img_version_server) + imgVersionOnServer);

						if (imgVersionOnServer >= 0 ) {
							if (imgVersionOnServer > imgVersion) {
								displayUpdateLog(getString(R.string.update_info_new_image_emanual));
							} else { // 이미지 업데이트가 필요하지 않다면
								final int programVersionOnServer = mDxl.readByte(201, 27);
								displayUpdateLog(getString(R.string.update_info_prg_version_server) + programVersionOnServer);

								if (programVersionOnServer >= 0 && programVersionOnServer > programVersion) {
//								if (programVersionOnServer > 0) {
									ClickableSpan clickableSpan = new ClickableSpan() {
										@Override
										public void onClick(View textView) {
											AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

												@Override
												protected String doInBackground(String... strings) {
													try {
														displayUpdateLog(getString(R.string.update_info_updating));
														mDxl.writeByte(201, 20, 1); // programVersion 업데이트 진행

														for (int index = 0; index < 5; index++) {
															int success = mDxl.readByte(201, 21);

															if (success == 1) {
																displayUpdateLog(getString(R.string.update_info_update_success));

																// RPi 재부팅 패킷.
//														mDxl.writeByte(201, 10, 1);
																// RPi 만 재부팅하면 상태를 알기 힘들어서 수동으로 제어기를 껐다 키라고 표시함.
																displayUpdateLog(getString(R.string.update_info_rpi_reboot));

																PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_RPI, programVersionOnServer).commit();
																break;
															} else {
																displayUpdateLog(getString(R.string.update_info_update_failure));
															}
															Thread.sleep(1000);
														}
													} catch (Exception e) {
														e.printStackTrace();
													}
													return null;
												}
											};

											if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
												asyncTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ApplicationROBOTIS.PRODUCT_NAME, null, null);
											else
												asyncTask.execute(ApplicationROBOTIS.PRODUCT_NAME, null, null);
										}
									};
									displayUpdateLog(getString(R.string.update_info_click_to_update), clickableSpan);
								} else {
									displayUpdateLog(getString(R.string.update_info_update_failure));
								}
							}
						} else { // 서버의 이미지 정보를 가져오지 못하면
							displayUpdateLog(getString(R.string.update_info_rpi_cant_check_img_version_server));
						}
					} else { // 인터넷이 연결되어 있지 않으면
					}
				} else { //ip 가 부여되지 않았으면
				}
			} else { // RPi f/w, image 정보를 가져오지 못하면
				displayUpdateLog(getString(R.string.update_info_cant_check_img_prg_version));
			}
		} catch (Exception e) {
//				Log.i("ROBOTIS", "+++ e : " + e.toString());
			displayUpdateLog(getString(R.string.update_info_error) + e.toString());
			e.printStackTrace();
		}

		return false;
	}
}
