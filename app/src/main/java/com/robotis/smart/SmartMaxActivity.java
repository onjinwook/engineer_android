package com.robotis.smart;

import android.app.Activity;
import android.app.ActivityManager;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.hardware.Camera.CameraInfo;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaRecorder;
import android.media.PlaybackParams;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.Engine;
import android.speech.tts.TextToSpeech.OnInitListener;
import android.speech.tts.TextToSpeech.OnUtteranceCompletedListener;
import androidx.annotation.NonNull;
import androidx.core.view.MotionEventCompat;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.gestures.IGestureRecognitionListener;
import com.robotis.gestures.IGestureRecognitionService;
import com.robotis.gestures.classifier.Distribution;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.Dynamixel.PKT;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.Mail;
import com.robotis.smart.util.MicrophoneInput;
import com.robotis.smart.util.MicrophoneInputListener;
import com.robotis.smart.util.MidiMaker;
import com.robotis.smart.util.Utils;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static com.robotis.audioRecorder.AudioRecorderActivity.VOICE_FILE_DRR;
import static com.robotis.audioRecorder.AudioRecorderActivity.getValueForMediaplayer;
import static com.robotis.sdk.connection.ApplicationROBOTIS.SUPPORT_HEART_BEAT_PRODUCT;
import static com.robotis.sdk.connection.ApplicationROBOTIS.TRAINING_SET;
import static com.robotis.smart.DrrFaceActivity.DRR_FACE_FILE;
import static com.robotis.smart.SmartConnection.ACTION_ACL_READY;
import static com.robotis.smart.db.ControlTable.CT_DISPLAY_POSITION_X;
import static com.robotis.smart.db.ControlTable.CT_DISPLAY_POSITION_Y;
import static com.robotis.smart.db.ControlTable.CT_PHONE_ORIENTATION;
import static com.robotis.smart.db.ControlTable.CT_SCREEN_HEIGHT;
import static com.robotis.smart.db.ControlTable.CT_SCREEN_WIDTH;
import static com.robotis.smart.db.ControlTable.CT_USER_DATA;
import static com.robotis.smart.db.ControlTable.MAX_CUSTOM_NUMBER;

public class SmartMaxActivity extends AppCompatActivity implements OnTouchListener, SensorEventListener, MicrophoneInputListener, Callback {
	private Activity mActivity;

	private Handler mMainHandler;
	private Handler mGmailHandler;

	//TODO 하트빗 CM-550 일때만 적용.
	private Handler mHeartBeat;
	private int mHeartBeatDelay = 1000;
	private int mHeartBeatDelayLimit = 10000;

	private String mGmailAttachedFilePath = "";
	private ProcessGmailTask mProcessGmailTask;
	private ArrayList<ProcessGmailTask> mProcessGmailTaskList;

	private SmartHandler mSmartHandler;

	private int mScreenWidth;
	private int mScreenHeight;
	private boolean mIsVisibleNavigationBar = false;

	private ArrayList<MediaRowModel> mBgList;
	private ArrayList<MediaRowModel> mFgList;
	private ArrayList<MediaRowModel> mAudioList;
	private ArrayList<MediaRowModel> mVideoList;
	private ArrayList<TextRowModel> mTextList;
	private ArrayList<TextRowModel> mPhoneNumberList;
	private ArrayList<AppRowModel> mAppList;
	private ArrayList<TextRowModel> mUserDataList;

	private LinearLayout mDebugLayout;

	private TextView mDebugView;
	private BitSet mBitSet;

	private ScrollView mPrintScrollView;
	private TextView mPrintView;
	private String mPrintValue;
	private String mPrintValuePrev;
	private boolean mCanScroll = true;

	private RelativeLayout mRootLayout;
	private Bitmap mFgAuto;
	private Bitmap mBackgroundBitmap;
	private int mBackgroundItemNo = 0;
	private Bitmap mCustomBitmap;
	private WebView mWebView;
	private boolean mWebViewUse = false;
	private MaterialStyledDialog mWebViewUsedialog;
	private boolean mWebViewLoading = false;
	private int mWebViewErrorInt = 0;
	private boolean mWebViewErrorBoolean = false;
	private DisplayView mDisplayView;
	private VideoView mVideoView;
	private float mPlayerAudio1Pitch = 1.0f;
	private float mPlayerAudio1Speed = 1.0f;
	private float mPlayerAudio2Pitch = 1.0f;
	private float mPlayerAudio2Speed = 1.0f;
	private MediaPlayer mPlayerAudio1;
	private MediaPlayer mPlayerAudio2;
	private MediaPlayer mPlayerDrr;
	private MediaPlayer mPlayerMusicalInstrument;
	private TextToSpeech mTts;
	private HashMap<String, String> mTtsParams;
	private Vibrator mViberator;
	private boolean mCanCamera = true;
	private boolean mCanFlashOn = false;
	private Calendar mTimer;
	private CustomRecognizerDialog mRecognizerDialog;

	private CameraView mCameraView;
	private int mCameraColorIndex = ControlTable.COLORS.UNKNOWN.index;
	private int mCameraFacingBackId = 0;
	private int mCameraFacingFrontId = 1;

	private SensorManager mSensorManager;
	private Sensor mSensorAccelerometer;
	private Sensor mSensorMagnetometer;
	private Sensor mSensorLight;
	private MicrophoneInput mSoundMeter;
	private boolean mSoundMeterStopped = false;

	private BroadcastReceiver mBluetoothReceiver;
	private boolean mIsDisconnected = false;

	private MaterialStyledDialog mBTconnectionDialog;
	private Handler mHandlerLoading = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			if (mBTconnectionDialog.isShowingCustom()) {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						TextView descriptionView = mBTconnectionDialog.getDescriptionView();
						String text = descriptionView.getText().toString();

						if (descriptionView != null) {
							if (text.equalsIgnoreCase(getString(R.string.connecting) + "..")) {
								descriptionView.setText(R.string.connecting);
								mHandlerLoading.sendEmptyMessageDelayed(0, 300);
							} else if (text.equalsIgnoreCase(getString(R.string.connecting) + ".")) {
								descriptionView.setText(text + ".");
								mHandlerLoading.sendEmptyMessageDelayed(0, 300);
							} else if (text.equalsIgnoreCase(getString(R.string.connecting))) {
								descriptionView.setText(text + ".");
								mHandlerLoading.sendEmptyMessageDelayed(0, 300);
							}
						}
					}
				});
			}
		}
	};

	IGestureRecognitionService recognitionService;
	private final ServiceConnection serviceConnection = new ServiceConnection() {
		@Override
		public void onServiceConnected(ComponentName className, IBinder service) {
			recognitionService = IGestureRecognitionService.Stub.asInterface(service);
			try {
				recognitionService.setActiveDir(((ApplicationROBOTIS) getApplicationContext()).DB_DIR);

				recognitionService.startClassificationMode(TRAINING_SET);
				recognitionService.registerListener(IGestureRecognitionListener.Stub.asInterface(gestureListenerStub));
			} catch (RemoteException e1) {
				e1.printStackTrace();
			}
		}

		@Override
		public void onServiceDisconnected(ComponentName className) {
			recognitionService = null;
		}
	};

	IBinder gestureListenerStub = new IGestureRecognitionListener.Stub() {

		@Override
		public void onGestureLearned(String gestureName) throws RemoteException {
		}

		@Override
		public void onTrainingSetDeleted(String trainingSet) throws RemoteException {
		}

		@Override
		public void onGestureRecognized(final Distribution distribution) throws RemoteException {
			runOnUiThread(new Runnable() {
				@Override
				public void run() {
					if ((int)distribution.getBestDistance() <= PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_gesture_distance), SettingActivity.DEFAULT_GESTURE_DISTANCE)) {
						mSmartHandler.setValue(ControlTable.CT_GESTURE, Integer.parseInt(distribution.getBestIdentifier()));
					}
				}
			});
		}
	};

	private int WRITE_BYTE_LENGTH = 13;
	private int WRITE_WORD_LENGTH = 14;
	private long mMemSize = 0;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		Log.i("ROBOTIS", "### SmartMaxActivity");
		super.onCreate(savedInstanceState);

		mActivity = this;

		mSmartHandler = SmartHandler.getInstance(this);
		mSmartHandler.resetControlTable();
		mSmartHandler.clearData();

		setContentView(R.layout.smart);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

		mRootLayout = (RelativeLayout) findViewById(R.id.root);

		ActivityManager.MemoryInfo memInfo = getAvailableMemory();
		mMemSize = memInfo.totalMem;

		mMainHandler = new Handler(this);

//		Log.i("ROBOTIS", "*** setScreenWidthHeight 01");
		setScreenWidthHeight();

		SmartHandler.OnPacketListener wpl = new SmartHandler.OnPacketListener() {
			@Override
			public void onWritePacket(int[] buffer) {
				handleWriteInstruction(buffer);
			}

			@Override
			public void onReadPacket(int[] buffer) {
				handleReadInstruction(buffer);
			}
		};
		mSmartHandler.setOnWritePacketListener(wpl);

		mGmailHandler = new Handler(this);

		mHeartBeat = new Handler() {
			@Override
			public void handleMessage(Message msg) {
				super.handleMessage(msg);

				long recvPacketTime = mSmartHandler.getRecvPacketTime();
				long curTime = Calendar.getInstance().getTimeInMillis();

				String recvPacketTimeString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(recvPacketTime));
				String curTimeString = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(curTime));
//				Log.i("ROBOTIS", "### heartBeat : " + recvPacketTimeString + " : " + recvPacketTime + " / " + curTimeString + " : " + curTime);

				if (mSmartHandler.getRecvPacketTime() > 0 && Calendar.getInstance().getTimeInMillis() - mSmartHandler.getRecvPacketTime() > mHeartBeatDelayLimit) {
//					Toast.makeText(getApplicationContext(), "Dead?", Toast.LENGTH_LONG).show();
					MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SmartMaxActivity.this)
							.setTitle(R.string.notice)
//							.setDescription(getString(R.string.task_terminated))
							.setDescription(getString(R.string.task_terminated) + "\nLast : " + recvPacketTimeString + "\nCurr : " + curTimeString)
							.setStyle(Style.HEADER_WITH_TITLE)
							.setCancelable(true)
							.setPositiveText("Ok")
							.show();
				} else {
					mHeartBeat.sendEmptyMessageDelayed(0, mHeartBeatDelay);
				}
			}
		};

		// init audio
		mPlayerAudio1 = new MediaPlayer();
		mPlayerAudio1.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				mSmartHandler.resetValue(ControlTable.CT_PLAY_AUDIO_1);
			}
		});

		mPlayerAudio2 = new MediaPlayer();
		mPlayerAudio2.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				mSmartHandler.resetValue(ControlTable.CT_PLAY_AUDIO_2);
			}
		});

		// init musical instrument
		mPlayerMusicalInstrument = new MediaPlayer();
		mPlayerMusicalInstrument.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_SCALE);
				mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_OCTAVE);
				mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_ITEM);
			}
		});

		// init tts
		mTtsParams = new HashMap<String, String>();
		mTtsParams.put(Engine.KEY_PARAM_UTTERANCE_ID, "1");

		mTts = new TextToSpeech(getApplicationContext(), new OnInitListener() {
			@Override
			public void onInit(int status) {
//				if (status == TextToSpeech.SUCCESS) {
//					mTts.setOnUtteranceCompletedListener(new OnUtteranceCompletedListener() {
//						@Override
//						public void onUtteranceCompleted(String utteranceId) {
//							mSmartHandler.resetValue(ControlTable.CT_TTS);
//						}
//					});
//
//					int result = mTts.setLanguage(Locale.getDefault());
//
//					// use English if device doen't support local language setting.
//					if (result == TextToSpeech.LANG_MISSING_DATA ||
//							result == TextToSpeech.LANG_NOT_SUPPORTED) {
//						result = mTts.setLanguage(Locale.US);
//					}
//
//					mSmartHandler.setReady(true);
//				} else {
//					Toast.makeText(getApplicationContext(), getString(R.string.tts_not_supported), Toast.LENGTH_SHORT).show();
//				}

				if (status == TextToSpeech.SUCCESS) {
					mTts.setOnUtteranceCompletedListener(new OnUtteranceCompletedListener() {
						@Override
						public void onUtteranceCompleted(String utteranceId) {
							mSmartHandler.resetValue(ControlTable.CT_TTS);
						}
					});

					//ko_KR
					int result = 0;
					String language = "";
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
						language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
					} else {
						language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
					}
					Log.i("ROBOTIS", "### language : " + language);
					if ("ko".equalsIgnoreCase(language)) {
						result = mTts.setLanguage(Locale.KOREAN);
					} else {
						result = mTts.setLanguage(Locale.ENGLISH);
					}

					if (result == TextToSpeech.LANG_MISSING_DATA ||
							result == TextToSpeech.LANG_NOT_SUPPORTED) {
						Log.i("ROBOTIS", "### result 1 : " + result);
						result = mTts.setLanguage(Locale.US);
					}
					Log.i("ROBOTIS", "### result 2 : " + result);
				} else {
					Toast.makeText(getApplicationContext(), getString(R.string.tts_not_supported), Toast.LENGTH_SHORT).show();
				}

				mSmartHandler.setReady(true);
			}
		});

		// init vibrator
		mViberator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

		// init bluetooth disconnection receiver
		IntentFilter bluetootnFilter = new IntentFilter();
		bluetootnFilter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
		bluetootnFilter.addAction(SmartConnection.ACTION_ACL_CONNECTED);
		bluetootnFilter.addAction(SmartConnection.ACTION_ACL_NOT_CONNECTED);
		bluetootnFilter.addAction(SmartConnection.ACTION_ACL_READY);
		mBluetoothReceiver = new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {
				if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equalsIgnoreCase(intent
						.getAction())) {
//					Toast.makeText(getApplicationContext(), R.string.disconnected, Toast.LENGTH_LONG).show();
					if (mBTconnectionDialog == null) {

						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								mBTconnectionDialog = new MaterialStyledDialog.Builder(SmartMaxActivity.this)
										.setTitle(R.string.notice)
//							.setDescription(getString(R.string.task_terminated))
										.setDescription(getString(R.string.disconnected))
										.setStyle(Style.HEADER_WITH_TITLE)
										.setCancelable(false)
										.setPositiveText("Ok")
										.setNegativeText("RECONNECT")
										.onNegative(new MaterialDialog.SingleButtonCallback() {
											@Override
											public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
												mBTconnectionDialog.dismiss();
												doAutoConnection(true);
											}
										})
										.onPositive(new MaterialDialog.SingleButtonCallback() {
											@Override
											public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
												mBTconnectionDialog.dismiss();
											}
										})
										.show();
							}
						});
					} else {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								if (mBTconnectionDialog.getDescriptionView() != null) {
									mBTconnectionDialog.getDescriptionView().setText(R.string.disconnected);
									mBTconnectionDialog.setActionButton(DialogAction.NEGATIVE, "RECONNECT");
								}

								mBTconnectionDialog.show();
							}
						});
					}
					mIsDisconnected = true;
					((ApplicationROBOTIS) getApplication()).mConnected = false;
				} else if (SmartConnection.ACTION_ACL_CONNECTED.equalsIgnoreCase(intent
						.getAction())) {
					((ApplicationROBOTIS) getApplication()).mConnected = true;
					if (mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								mBTconnectionDialog.dismiss();
							}
						});
					}
				} else if (SmartConnection.ACTION_ACL_NOT_CONNECTED.equalsIgnoreCase(intent
						.getAction())) {
					((ApplicationROBOTIS) getApplication()).mConnected = false;

					if (mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
//								mBTconnectionDialog.dismiss();
								if (mBTconnectionDialog.getDescriptionView() != null)
									runOnUiThread(new Runnable() {
										@Override
										public void run() {
											mBTconnectionDialog.getDescriptionView().setText(R.string.unable_to_connect);
											mBTconnectionDialog.setActionButton(DialogAction.NEGATIVE, "Retry");
										}
									});
							}
						});
					}
				} else if (ACTION_ACL_READY.equalsIgnoreCase(intent
						.getAction())) {
					if (!mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								if (mBTconnectionDialog.getDescriptionView() != null) {
									mBTconnectionDialog.getDescriptionView().setText(R.string.connecting);
									mBTconnectionDialog.setActionButton(DialogAction.NEGATIVE, null);
								}
								mBTconnectionDialog.show();
								mHandlerLoading.sendEmptyMessage(0);
							}
						});
					}
				}
			}
		};
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			registerReceiver(mBluetoothReceiver, bluetootnFilter, Context.RECEIVER_NOT_EXPORTED);
		} else {
			registerReceiver(mBluetoothReceiver, bluetootnFilter);
		}

		mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

		// init accelerometer sensor
		mSensorAccelerometer = mSensorManager
				.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
		mSensorMagnetometer = mSensorManager
				.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
		mSensorLight = mSensorManager
				.getDefaultSensor(Sensor.TYPE_LIGHT);

		// init sound meter
		mSoundMeter = new MicrophoneInput(this);
		mSoundMeter.setSampleRate(mSampleRate);
		mSoundMeter.setAudioSource(mAudioSource);

		// init gesture
		Intent bindIntent = new Intent("com.robotis.smart.gestures.GESTURE_RECOGNIZER");
		bindIntent.setPackage(getPackageName());
		bindService(bindIntent, serviceConnection, Context.BIND_AUTO_CREATE);

		// init resource list
		mBgList = new ArrayList<MediaRowModel>();
		mFgList = new ArrayList<MediaRowModel>();
		mAudioList = new ArrayList<MediaRowModel>();
		mVideoList = new ArrayList<MediaRowModel>();
		mTextList = new ArrayList<TextRowModel>();
		mPhoneNumberList = new ArrayList<TextRowModel>();
		mAppList = new ArrayList<AppRowModel>();
		mUserDataList = new ArrayList<TextRowModel>();

		initMediaRowModelList(mBgList, MediaListActivity.MEDIA_TYPE_BG_IMAGE);
		initMediaRowModelList(mFgList, MediaListActivity.MEDIA_TYPE_FG_IMAGE);
		initMediaRowModelList(mAudioList, MediaListActivity.MEDIA_TYPE_AUDIO);
		initMediaRowModelList(mVideoList, MediaListActivity.MEDIA_TYPE_VIDEO);
		initTextRowModelList(mTextList, DB.TextTable.TABLE_NAME);
		initTextRowModelList(mPhoneNumberList, DB.PhoneTable.TABLE_NAME);
		initAppRowModelList(mAppList, DB.AppTable.TABLE_NAME);
		initUserDataRowModelList(mUserDataList, DB.UserDataTable.TABLE_NAME);

		for (int i = 0; i < mUserDataList.size(); i++) {
			try {
				mSmartHandler.setValue(mUserDataList.get(i).itemNo + (CT_USER_DATA - 1), Integer.parseInt(mUserDataList.get(i).text));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
		params.gravity = Gravity.CENTER;

		// init video view
		mVideoView = (VideoView) findViewById(R.id.video);
		mVideoView.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				mVideoView.stopPlayback();
				mVideoView.setVisibility(View.GONE);

				mSmartHandler.resetValue(ControlTable.CT_PLAY_VIDEO);
				if (mCanCamera) {
					mCameraView.setVisibility(View.VISIBLE);
				}
			}
		});

		mWebView = new WebView(getApplicationContext());
		mWebView.setWebViewClient(new WebViewClient() {
			@Override
			public void onPageFinished(WebView view, String url) {
				super.onPageFinished(view, url);
				Log.i("ROBOTIS", "### onPageFinished mWebViewErrorBoolean : " + mWebViewErrorBoolean);
				if (!mWebViewErrorBoolean) {
					mSmartHandler.setValue(ControlTable.CT_RPI_CAMERA, 1);
					mWebViewErrorInt = 0;
					mWebViewLoading = false;
					mWebViewErrorBoolean = false;
				} else {
					mWebViewErrorInt++;
					mWebViewLoading = true;
					mWebViewErrorBoolean = false;

					if (mWebViewErrorInt >= 5) {
						if (mWebViewUse && mWebViewUsedialog != null && !mWebViewUsedialog.isShowingCustom()) {
							mWebViewUsedialog.show();
							mWebViewUsedialog = null;
							mSmartHandler.setValue(ControlTable.CT_RPI_CAMERA, 0);
						}
					} else {
						new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								loadRpiCameraView();
							}
						},1000);
					}
				}
			}

			@Override
			public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
				super.onReceivedError(view, request, error);
				mWebViewErrorBoolean = true;
				Log.i("ROBOTIS", "### mUseWebview Error : " + mWebViewErrorBoolean);
			}
		});

		mWebView.setLayoutParams(params);
		mWebViewUsedialog = new MaterialStyledDialog.Builder(SmartMaxActivity.this)
				.setTitle("RPi Camera")
//							.setDescription(getString(R.string.task_terminated))
				.setDescription(getString(R.string.unable_to_connect))
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setPositiveText("ok")
				.setNegativeText(R.string.rpi_setting)
				.onNegative(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						Intent intent = new Intent(getApplicationContext(), RPiSettingActivity.class);
						startActivity(intent);
						finish();
					}
				})
				.build();
//		mWvCamera.loadUrl("http://192.168.3.225:8090/?action=stream");
//		mWvCamera.loadUrl("file:///android_asset/www/rip_camera.html");

//		int[] ipData = mDxl.read(200, ADDRESS_RPI_IP_1, 4);
//		mIp = ipData[0] + "." + ipData[1] + "." + ipData[2] + "." + ipData[3];

//		String ip = "192.168.70.250";
//		String ip = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_RPI_IP, "");
//        String webViewData =
//                "<html>\n" +
//                "<head>\n" +
//                "    <head>\n" +
//                "<body>\n" +
//                "<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
//                "<img style=\"-webkit-user-select: none;\" src=\"http://"+ ip +":8090/?action=stream\" width=\"100%\" height=\"100%\">\n" +
//                "</body>\n" +
//                "</body>\n" +
//                "</html>";
//        mWebView.loadData(webViewData, "text/html", "UTF-8");
		mRootLayout.addView(mWebView, 0);
		mWebView.setVisibility(View.INVISIBLE);

		// init display view (for fg, text, shape and etc...)
		mDisplayView = new DisplayView(getApplicationContext());
		mDisplayView.setLayoutParams(params);
		mRootLayout.addView(mDisplayView);
//		mDisplayView.setBackgroundColor(Color.GREEN);

		// init debug layout
		mDebugLayout = new LinearLayout(getApplicationContext());
		mDebugLayout.setLayoutParams(new LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
		mDebugLayout.setOrientation(LinearLayout.VERTICAL);
		mRootLayout.addView(mDebugLayout);

		// init debug view
		mDebugView = new TextView(getApplicationContext());
		mDebugView.setLayoutParams(new LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT));
		mDebugView.setBackgroundColor(Color.TRANSPARENT);
		mDebugView.setTextColor(Color.rgb(0xBB, 0x45, 0x13));
		mDebugLayout.addView(mDebugView);

		// init print out view
		mPrintValue = "";
		mPrintValuePrev = "";

		mPrintView = new TextView(getApplicationContext());
		mPrintView.setLayoutParams(new LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT));
		mPrintView.setBackgroundColor(Color.TRANSPARENT);
		mPrintView.setTextColor(Color.LTGRAY);

		mPrintScrollView = new ScrollView(getApplicationContext());
		mPrintScrollView.setLayoutParams(new LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT));
		mPrintScrollView.setBackgroundColor(Color.TRANSPARENT);
		mPrintScrollView.setVerticalScrollBarEnabled(false);
		mPrintScrollView.addView(mPrintView);

		mDebugLayout.addView(mPrintScrollView);

		// init touch view
		LinearLayout mTouchView = new LinearLayout(getApplicationContext());
		mTouchView.setLayoutParams(params);
		mTouchView.setOrientation(LinearLayout.VERTICAL);
		mTouchView.setBackgroundColor(Color.TRANSPARENT);

		mTouchView.setOnTouchListener(this);
		mRootLayout.addView(mTouchView);

		// init custom voice input
		mRecognizerDialog = new CustomRecognizerDialog(this);
		mRecognizerDialog.setOnDismissListener(new OnDismissListener() {

			@Override
			public void onDismiss(DialogInterface dialog) {
				ArrayList<String> results = mRecognizerDialog.getResultList();
				boolean found = false;

				// �켱 �ؽ�Ʈ�� ��
				for (String result : results) {
					for (int index = 0; index < mTextList.size(); index++) {
						if (result.trim().replace(" ", "").equalsIgnoreCase(mTextList.get(index).text.trim().replace(" ", ""))) {
							mSmartHandler.setValue(ControlTable.CT_VOICE_INPUT_RESULT, mTextList.get(index).itemNo);
							Log.i("ROBOTIS", "### CT_VOICE_INPUT_RESULT found 1 : " + mTextList.get(index).itemNo);
							found = true;
							break;
						}
					}
					if (found) {
						break;
					}
				}

				// �� ã�� ��� .etc ���� ",���," ���·� ��ȯ�Ͽ� ��
				if (!found) {
					for (String result : results) {
						for (int index = 0; index < mTextList.size(); index++) {
							if (mTextList.get(index).etc != null) {
								if (("," + mTextList.get(index).etc.trim().replace(" ", "") + ",").indexOf(("," + result.trim().replace(" ", "") + ",")) >= 0) {
									mSmartHandler.setValue(ControlTable.CT_VOICE_INPUT_RESULT, mTextList.get(index).itemNo);
									found = true;
									break;
								}
							}
						}

						if (found) {
							break;
						}
					}
				}

				if (!found) {
					mSmartHandler.resetValue(ControlTable.CT_VOICE_INPUT_RESULT);
				}

				mSmartHandler.resetValue(ControlTable.CT_VOICE_INPUT);
				mSoundMeter.start();
				mSoundMeterStopped = false;
			}
		});

		new Thread(new Runnable() {
			@Override
			public void run() {
				// Thread �� ����
				try {
					File modelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_MODEL);
					File labelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_LABEL);
					if (modelFile.exists() && labelFile.exists()) {
						// 사용자 모델 사용
						CameraDataView.init(getApplicationContext(), ((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC);
					} else {
						CameraDataView.init(getApplicationContext(), null);
					}
				} catch (Exception e) {

				}
			}
		}).start();

		mSensorManager.registerListener(this, mSensorAccelerometer, SensorManager.SENSOR_DELAY_GAME);
		mSensorManager.registerListener(this, mSensorMagnetometer, SensorManager.SENSOR_DELAY_GAME);
		mSensorManager.registerListener(this, mSensorLight, SensorManager.SENSOR_DELAY_GAME);

		mProcessGmailTaskList = new ArrayList<ProcessGmailTask>();

		// init camera
		mCameraView = new CameraView(mActivity, true);
		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				if (mCameraView != null) {
					synchronized (mCameraView) {
						try {
							if (!mCameraView.openCamera(0)) {
								mCanCamera = false;
								finish();
							}

							if (CameraInfo.CAMERA_FACING_BACK == CameraView.getCameraInfoFacing(0)) {
								mCameraFacingBackId = 0;
								mCameraFacingFrontId = 1;
							} else {
								mCameraFacingBackId = 1;
								mCameraFacingFrontId = 0;
							}

						} catch (Exception e) {
							mCanCamera = false;
							e.printStackTrace();
						}

						if (mCanCamera) {
							if (mCameraView.hasFlash()) {
								mCanFlashOn = true;
							} else {
								mCanFlashOn = false;
							}

							mCameraView.setLayoutParams(new LayoutParams(1, 1));

							if (mRootLayout.getChildAt(0) instanceof WebView) {
								mRootLayout.addView(mCameraView, 1);
							} else {
								mRootLayout.addView(mCameraView, 0);
							}
						}
					}
				}
			}
		}, 500);

		restartTask(500);
		mSmartHandler.allowCommunication();

		String product = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(ApplicationROBOTIS.PREF_PRODUCT_NAME, null);
		if (product != null) {
			for (int indexProduct = 0; indexProduct < SUPPORT_HEART_BEAT_PRODUCT.length; indexProduct++) {
				if (product.equalsIgnoreCase(SUPPORT_HEART_BEAT_PRODUCT[indexProduct])) {
					mHeartBeat.sendEmptyMessageDelayed(0, mHeartBeatDelay);
					break;
				}
			}
		}

		View decorView = getWindow().getDecorView();
		decorView.setOnSystemUiVisibilityChangeListener
				(new View.OnSystemUiVisibilityChangeListener() {
					@Override
					public void onSystemUiVisibilityChange(int visibility) {
						if ((visibility & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) == 0) {
							Log.i("ROBOTIS", "### SYSTEM_UI_FLAG_HIDE_NAVIGATION VISIBLE");
							mIsVisibleNavigationBar = true;
						} else {
							Log.i("ROBOTIS", "### SYSTEM_UI_FLAG_HIDE_NAVIGATION NOT VISIBLE");
							mIsVisibleNavigationBar = false;
						}
					}
				});

//		new Handler().postDelayed(new Runnable() {
//			@Override
//			public void run() {
//				mSmartHandler.setReady(true);
//			}
//		}, 3000);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home: {
				if (mIsDisconnected) {
					finish();
				} else {
					MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SmartMaxActivity.this)
							.setTitle(R.string.exit_smart_activity_title)
							.setDescription(R.string.exit_smart_activity_description)
							.setStyle(Style.HEADER_WITH_TITLE)
							.setCancelable(true)
							.setNegativeText("Cancel")
							.setPositiveText("Ok")
							.onPositive(new MaterialDialog.SingleButtonCallback() {
								@Override
								public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
									finish();
								}
							})
							.show();

				}
				return true;
			}
		}

		return super.onOptionsItemSelected(item);
	}

	private void setScreenWidthHeight() {
		/*int navigationBarHeight = 0;

		if (isNavigationBar()) {
			Resources resources = getApplicationContext().getResources();
			int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
			if (resourceId > 0) {
				navigationBarHeight = resources.getDimensionPixelSize(resourceId);
			}
		}

		if (!mIsVisibleNavigationBar) {
			navigationBarHeight = 0;
		}*/

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);

		mScreenWidth = size.x;
		mScreenHeight = size.y;

		int tempTitlebarHeight = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_TITLEBAR_HEIGHT, HomeActivity.TITLEBAR_HEIGHT_VALUE);
		int tempNavigationbarHeight = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_NAVIGATIONBAR_HEIGHT, 0);
		int tempScreenWidth = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_SCREEN_WIDTH, 0);
		int tempScreenHeight = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_SCREEN_HEIGHT, 0);

		if (tempTitlebarHeight < 0) { // 갤럭시 s10 에서 - 값이 나옴.
			tempTitlebarHeight = tempTitlebarHeight * -1;
		}

		if (mSmartHandler.getData(CT_PHONE_ORIENTATION).currentValue == 1 || mSmartHandler.getData(CT_PHONE_ORIENTATION).currentValue == 2) {
			if (mSmartHandler.getData(CT_PHONE_ORIENTATION).currentValue == 2) { // current landscape // 회전 명령은 들어왔지만 회전되기 전에 신호가 들어올 수 있으므로....
				if (tempScreenWidth > tempScreenHeight) {
//					Log.i("ROBOTIS", "*** set 01");
					mScreenWidth = tempScreenWidth - tempNavigationbarHeight;
					mScreenHeight = tempScreenHeight - tempTitlebarHeight;
				} else {
//					Log.i("ROBOTIS", "*** set 02");
					mScreenWidth = tempScreenHeight - tempNavigationbarHeight;
					mScreenHeight = tempScreenWidth - tempTitlebarHeight;
				}
			} else { // current portrait
				if (tempScreenWidth > tempScreenHeight) {
//					Log.i("ROBOTIS", "*** set 03");
					mScreenHeight = tempScreenWidth - tempTitlebarHeight - tempNavigationbarHeight;
					mScreenWidth = tempScreenHeight;
				} else {
//					Log.i("ROBOTIS", "*** set 04");
					mScreenHeight = tempScreenHeight - tempTitlebarHeight - tempNavigationbarHeight;
					mScreenWidth = tempScreenWidth;
				}
			}
		} else {
			if (mScreenWidth > mScreenHeight) { // current landscape
				if (tempScreenWidth > tempScreenHeight) {
//					Log.i("ROBOTIS", "*** set 05");
					mScreenWidth = tempScreenWidth - tempNavigationbarHeight;
					mScreenHeight = tempScreenHeight - tempTitlebarHeight;
				} else {
//					Log.i("ROBOTIS", "*** set 06");
					mScreenWidth = tempScreenHeight - tempNavigationbarHeight;
					mScreenHeight = tempScreenWidth - tempTitlebarHeight;
				}
			} else { // current portrait
				if (tempScreenWidth > tempScreenHeight) {
//					Log.i("ROBOTIS", "*** set 07");
					mScreenHeight = tempScreenWidth - tempTitlebarHeight - tempNavigationbarHeight;
					mScreenWidth = tempScreenHeight;
				} else {
//					Log.i("ROBOTIS", "*** set 08");
					mScreenHeight = tempScreenHeight - tempTitlebarHeight - tempNavigationbarHeight;
					mScreenWidth = tempScreenWidth;
				}
			}
		}

//		Log.i("ROBOTIS", "*** screenWidth : screenHeight = " + mScreenWidth + " : " + mScreenHeight + " ( " + tempScreenWidth + ", " + tempScreenHeight + ", " + tempTitlebarHeight + ", " + tempNavigationbarHeight + " ) " + mSmartHandler.getData(CT_PHONE_ORIENTATION).currentValue);

		mSmartHandler.setValue(CT_SCREEN_WIDTH, mScreenWidth);
		mSmartHandler.setValue(CT_SCREEN_HEIGHT, mScreenHeight);
	}

	@Override
	protected void onResume() {
//		Log.i("ROBOTIS", "*** setScreenWidthHeight 02");
		setScreenWidthHeight();

		mSmartHandler.resetValue(ControlTable.CT_RUN_APP);

		mSoundMeter.start();
		mSoundMeterStopped = false;

		if (mCameraView != null && mCanCamera && mCameraView.mCamera != null) {
			mCameraView.openCamera(mCameraView.mCameraId);
		}

		super.onResume();
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
//		Log.i("ROBOTIS", "*** setScreenWidthHeight 03");
		setScreenWidthHeight();

		File modelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_MODEL);
		File labelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_LABEL);

		if (modelFile.exists() && labelFile.exists()) {
			// 사용자 모델 사용
			CameraDataView.init(getApplicationContext(), ((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC);
		} else {
			CameraDataView.init(getApplicationContext(), null);
		}

		mRootLayout.setLayoutParams(new LayoutParams(mScreenWidth, mScreenHeight));
//					Log.i("ROBOTIS", "### itemNoitemNoitemNo : " + itemNo);
//		if (mBackgroundBitmap != null)
//			Log.i("ROBOTIS", "*** size : " + mScreenWidth + " / " + mScreenHeight + " : " + mBackgroundBitmap.getWidth() + " / " + mBackgroundBitmap.getHeight());
//		else
//			Log.i("ROBOTIS", "*** size : " + mScreenWidth + " / " + mScreenHeight);

		mVideoView.getHolder().setFixedSize(mScreenWidth, mScreenHeight);
		mVideoView.requestLayout();

		int itemNo = mSmartHandler.getData(CT_PHONE_ORIENTATION).currentValue;
		if (itemNo == 1) { // ����
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
		} else if (itemNo == 2) { // ����
			if(Build.VERSION.SDK_INT < Build.VERSION_CODES.FROYO){
				mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
			} else {
				int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
				if(rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_90){
					mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
				} else {
					mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
				}
			}
		} else { // �ڵ�
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
		}


		if (mCanCamera) {
			if (mCameraView != null) {
				mCameraView.openCamera(mCameraView.mCameraId);
				mCameraView.setZoom(mSmartHandler.getData(ControlTable.CT_CAMERA_ZOOM).currentValue);
			}
		}
		mDisplayView.rePos();

		super.onConfigurationChanged(newConfig);
	}

	@Override
	protected void onPause() {
		if (mSoundMeter.isRunning()) {
//			mSoundMeter.stop();
			soundMeterStopWithCheck(1);
			mSoundMeterStopped = true;
		}

		if (mCameraView != null) {
			mCameraView.releaseCamera();
		}

		super.onPause();

		Log.i("robotis", "### onPause : " + isFinishing());
		if (isFinishing()) {
			doDestroy();
		}
	}

	@Override
	protected void onStop() {
		super.onStop();
	}

	@Override
	public void onBackPressed() {
		if (mIsDisconnected) {
			super.onBackPressed();
		} else {
			MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SmartMaxActivity.this)
					.setTitle(R.string.exit_smart_activity_title)
					.setDescription(R.string.exit_smart_activity_description)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setNegativeText("Cancel")
					.setPositiveText("Ok")
					.onPositive(new MaterialDialog.SingleButtonCallback() {
						@Override
						public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
							finish();
						}
					})
					.show();
		}
	}

	private void handleReadInstruction(int[] buffer) {
		int address = 0;
		int length = 0;
		ControlTable.Data data = null;

		address = buffer[PKT.PARAMETER.idx] | (buffer[PKT.PARAMETER.idx + 1] << 8);
		length = buffer[PKT.PARAMETER.idx + 2];

		try {
			data =  mSmartHandler.getData(address);
			if (data == null) {
				return;
			}
		} catch (Exception e) {
			return;
		}

//		Log.i("ROBOTIS", "### handleReadInstruction : " + address);

		if (mSmartHandler.getData(ControlTable.CT_SENSOR_DECIBEL).currentValue == 0 && !mSoundMeterStopped) {
//			mSoundMeter.stop();
			soundMeterStopWithCheck(1);
			mSoundMeter.start();
		}

		switch(data.address) {
			case ControlTable.CT_TOUCH_AREA_1:
			case ControlTable.CT_TOUCH_AREA_2:
			case ControlTable.CT_DISPLAY_BG:
			case ControlTable.CT_DISPLAY_FG_ITEM:
			case ControlTable.CT_DISPLAY_FG_AREA:
			case ControlTable.CT_DISPLAY_FG_AUTO:
			case ControlTable.CT_DISPLAY_TEXT_ITEM:
			case ControlTable.CT_DISPLAY_TEXT_AREA:
			case ControlTable.CT_DISPLAY_TEXT_SIZE:
			case ControlTable.CT_DISPLAY_TEXT_COLOR:
			case ControlTable.CT_DISPLAY_SHAPE_ITEM:
			case ControlTable.CT_DISPLAY_SHAPE_AREA:
			case ControlTable.CT_DISPLAY_SHAPE_SIZE:
			case ControlTable.CT_DISPLAY_SHAPE_COLOR:
			case ControlTable.CT_DISPLAY_NUMBER_ITEM:
			case ControlTable.CT_DISPLAY_NUMBER_AREA:
			case ControlTable.CT_DISPLAY_NUMBER_SIZE:
			case ControlTable.CT_DISPLAY_NUMBER_COLOR:
			case ControlTable.CT_PLAY_AUDIO_1:
			case ControlTable.CT_PLAY_AUDIO_2:
			case ControlTable.CT_TTS:
			case ControlTable.CT_PLAY_VIDEO:
			case ControlTable.CT_PLAY_VIDEO_PAUSE:
			case ControlTable.CT_VIBRATION:
			case ControlTable.CT_FLASH:
			case ControlTable.CT_RUN_APP:
			case ControlTable.CT_PHONE_ORIENTATION:
			case ControlTable.CT_VOICE_INPUT:
			case ControlTable.CT_MUSICAL_INSTRUMENT_SCALE:
			case ControlTable.CT_MUSICAL_INSTRUMENT_OCTAVE:
			case ControlTable.CT_MUSICAL_INSTRUMENT_ITEM:
			case ControlTable.CT_SENSOR_SHAKE:
			case ControlTable.CT_SENSOR_SLOPE_L:
			case ControlTable.CT_SENSOR_SLOPE_R:
			case ControlTable.CT_SENSOR_SLOPE_U:
			case ControlTable.CT_SENSOR_SLOPE_D:
			case ControlTable.CT_SENSOR_LIGHT:
			case ControlTable.CT_SENSOR_MAGNETIC_FIELD:
			case ControlTable.CT_SENSOR_ORIENTATION:
			case ControlTable.CT_SENSOR_DECIBEL:
			case ControlTable.CT_CAMERA_DIRECTION:
			case ControlTable.CT_CAMERA_FUNCTION:
			case ControlTable.CT_SET_DETECT_COLOR:
			case ControlTable.CT_CAMERA_RECORD:
			case ControlTable.CT_CAMERA_CAPTURE:
			case ControlTable.CT_CAMERA_ZOOM:
			case ControlTable.CT_SMS_NUMBER:
			case ControlTable.CT_SMS_CONTEXT:
			case ControlTable.CT_STATUSBAR_CONTEXT:
			case ControlTable.CT_VOICE_INPUT_RESULT:
			case ControlTable.CT_SEND_GMAIL:
			case ControlTable.CT_GESTURE:
			case ControlTable.CT_TOUCH_X_1:
			case ControlTable.CT_TOUCH_Y_1:
			case ControlTable.CT_TOUCH_X_2:
			case ControlTable.CT_TOUCH_Y_2:
			case ControlTable.CT_DISPLAY_POSITION_X:
			case ControlTable.CT_DISPLAY_POSITION_Y:
			case ControlTable.CT_PLAY_AUDIO_1_PITCH:
			case ControlTable.CT_PLAY_AUDIO_1_SPEED:
			case ControlTable.CT_PLAY_AUDIO_2_PITCH:
			case ControlTable.CT_PLAY_AUDIO_2_SPEED:
			case ControlTable.CT_RPI_CAMERA:
				// TYPE_W 인 경우에 대해 0을 넘기도록 처리하려 했으나 그냥 쓰레기 unsigned 값이 넘어가도록 둠.
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;

			// table values that need additional work.
			case ControlTable.CT_SCREEN_WIDTH:
			case ControlTable.CT_SCREEN_HEIGHT:
//				Log.i("ROBOTIS", "*** setScreenWidthHeight 04");
				setScreenWidthHeight();
				if (data.address == CT_SCREEN_WIDTH) {
					Log.i("ROBOTIS", "#### CT_SCREEN_WIDTH : " + mSmartHandler.getData(CT_SCREEN_WIDTH).currentValue);
				} else if (data.address == CT_SCREEN_HEIGHT) {
					Log.i("ROBOTIS", "#### CT_SCREEN_HEIGHT : " + mSmartHandler.getData(CT_SCREEN_HEIGHT).currentValue);
				}
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_VOLUME:
				AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
				mSmartHandler.setValue(data.address, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;

			case ControlTable.CT_FACE_DETECT_AREA:
			case ControlTable.CT_MOVEMENT_DETECT_AREA:
			case ControlTable.CT_LINE_DETECT_AREA:
				Log.i("ROBOTIS", "### CameraDataView.mDetectedArea : " + CameraDataView.mDetectedArea);
				mSmartHandler.setValue(data.address, CameraDataView.mDetectedArea);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_FACE_EYES_DISTANCE:
				mSmartHandler.setValue(data.address, (int) CameraDataView.mEyesDistance);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_FACE_DETECT_DIRECTION:
				mSmartHandler.setValue(data.address, CameraDataView.mFaceDirection);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_FACE_DETECT_LEFT_EYE_OPEN:
				mSmartHandler.setValue(data.address, CameraDataView.mFaceLeftEyeOpen);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_FACE_DETECT_RIGHT_EYE_OPEN:
				mSmartHandler.setValue(data.address, CameraDataView.mFaceRightEyeOpen);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_FACE_DETECT_SMILE:
				mSmartHandler.setValue(data.address, CameraDataView.mFaceSmile);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_DETECTED_COLOR:
				mSmartHandler.setValue(data.address, CameraDataView.mDetectedColorIndex);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_OBJECT_CLASSIFY_ID:
				Log.i("ROBOTIS", "### CameraDataView.mClassifierId : " + CameraDataView.mClassifierId);
				mSmartHandler.setValue(data.address, CameraDataView.mClassifierId);
				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_TIMER:
				if (mTimer == null) {
					mSmartHandler.resetValue(data.address);
				} else {
					if (mTimer.before(Calendar.getInstance())) {
						mSmartHandler.resetValue(data.address);
					} else {
						int timeLeft = (int) ((mTimer.getTimeInMillis() - Calendar.getInstance().getTimeInMillis()) / 1000);
						mSmartHandler.setValue(ControlTable.CT_TIMER, timeLeft);
					}
				}

				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			case ControlTable.CT_CURRENT_TIME:
			{
				Calendar calendar = Calendar.getInstance();

				mSmartHandler.setValue(ControlTable.CT_CURRENT_TIME, calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE));

				mSmartHandler.sendStatusPacket(address, length, data, false);
				break;
			}
			default:
			{
				if (data.address >= CT_USER_DATA && data.address < CT_USER_DATA + MAX_CUSTOM_NUMBER) {
					mSmartHandler.sendStatusPacket(address, length, data, false);
//				Log.i("ROBOTIS", "### CT_USER_DATA length R : " + length + " / " + data.address + " / " + data.currentValue);
				}
			}
		} //TODO add READ ins
	}

	private ActivityManager.MemoryInfo getAvailableMemory() {
		ActivityManager activityManager = (ActivityManager) this.getSystemService(Activity.ACTIVITY_SERVICE);
		ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
		activityManager.getMemoryInfo(memoryInfo);
		return memoryInfo;
	}

	private void handleWriteInstruction(int[] buffer) {
		MediaRowModel meidaRowModel = null;
		TextRowModel textRowModel = null;
		ControlTable.Data data = null;

		int address = 0;
		int itemNo = 0;
		int pos = 0;
		int size = 0;
		int colorIndex = 0;
		int octave = 0;
		int scale = 0;
		int smsContext = 0;
		Paint paint = null;

		Position position = new Position();

		address = buffer[PKT.PARAMETER.idx] | (buffer[PKT.PARAMETER.idx + 1] << 8);

//		Log.i("ROBOTIS", "###### handleWriteInstruction : " + address);
		try {
			data =  mSmartHandler.getData(address);
			if (data == null) {
				Log.i("ROBOTIS", "###### handleWriteInstruction : data null.");
				return;
			}
		} catch (Exception e) {
			return;
		}


		switch(data.address) {
			case ControlTable.CT_DEBUG:
				try {
					int values[] = new int[4];
					long value = 0;

					values[0] = buffer[PKT.PARAMETER.idx + 2];
					values[1] = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : 0;
					values[2] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : 0;
					values[3] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : 0;

					if (mSmartHandler.getData(address).currentValue == values[0] &&
							mSmartHandler.getData(address+1).currentValue == values[1] &&
							mSmartHandler.getData(address+2).currentValue == values[2] &&
							mSmartHandler.getData(address+3).currentValue == values[3]) {
						break;
					}

					value += values[0];
					value += values[1] * 256l;
					value += values[2] * 65536l;
					value += values[3] * 16777216l;

//				Log.i("ROBOTIS", "" + values[0] + " / " + values[1] + " / " + values[2] + " / " + values[3] + " (" + value + " )");

					mBitSet = Utils.convert(value);

					mSmartHandler.setValue(ControlTable.CT_DEBUG, values[0]);
					mSmartHandler.setValue(ControlTable.CT_DEBUG_EXP_1, values[1]);
					mSmartHandler.setValue(ControlTable.CT_DEBUG_EXP_2, values[2]);
					mSmartHandler.setValue(ControlTable.CT_DEBUG_EXP_3, values[3]);
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case ControlTable.CT_PRINT:
			case ControlTable.CT_PRINTLN:
				try {
					int values[] = new int[4];
					long value = 0;

					values[0] = buffer[PKT.PARAMETER.idx + 2];
					values[1] = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : 0;
					values[2] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : 0;
					values[3] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : 0;

					value += values[0];
					value += values[1] * 256l;
					value += values[2] * 65536l;
					value += values[3] * 16777216l;

					if (mPrintValue.split("\n").length > 300 ||  mPrintValue.length() > 5000) {
						mPrintValue = "";
					}

					mPrintValue += value + ((address == ControlTable.CT_PRINT) ? "    " : "\n");
//				Log.i("ROBOTIS", "### print : " + value + " / " + values[0] + " / " + values[1] + " / " + values[2] + " / " + values[3] + " / " + buffer.length);

					mSmartHandler.setValue(ControlTable.CT_PRINTLN, values[0]);
					mSmartHandler.setValue(ControlTable.CT_PRINTLN_EXP_1, values[1]);
					mSmartHandler.setValue(ControlTable.CT_PRINTLN_EXP_2, values[2]);
					mSmartHandler.setValue(ControlTable.CT_PRINTLN_EXP_3, values[3]);
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case CT_PHONE_ORIENTATION:
				if (mSmartHandler.getData(ControlTable.CT_CAMERA_RECORD).currentValue == 1) {
					break;
				}

				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];

					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						Log.i("ROBOTIS", "*** rotation NG : " + itemNo);
						break;
					}

//					Log.i("ROBOTIS", "*** rotation OK : " + itemNo);

					if (itemNo == 1) { // ����
						// 값을 설정하고 회전시켜야 함.
						// oncinfigchanged 에서 설정된 값을 기반으로 화면 w, h 를 판별하도록 코딩함.
						mSmartHandler.setValue(CT_PHONE_ORIENTATION, 1);
						setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
					} else if (itemNo == 2) { // ����
						mSmartHandler.setValue(CT_PHONE_ORIENTATION, 2);
						if(Build.VERSION.SDK_INT < Build.VERSION_CODES.FROYO){
							mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
						} else {
							int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
							if(rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_90){
								mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
							} else {
								mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
							}
						}
					} else { // �ڵ�
						mSmartHandler.setValue(CT_PHONE_ORIENTATION, 0);
						setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case ControlTable.CT_DISPLAY_BG:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (mCustomBitmap == null) {
						MediaRowModel temp = new MediaRowModel(0, 0, ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + File.separator + DRR_FACE_FILE, null, MediaListActivity.MEDIA_TYPE_BG_IMAGE, 0, null, null);
						temp.setBitmap(mScreenWidth, mScreenHeight, mMemSize);
						mCustomBitmap = temp.bitmap;
					}

					meidaRowModel = getMediaModel(itemNo, mBgList);

					if (meidaRowModel != null) {
						if (itemNo != mSmartHandler.getData(ControlTable.CT_DISPLAY_BG).currentValue) {
							if (meidaRowModel.bitmap == null) {
								meidaRowModel.setBitmap(mScreenWidth, mScreenHeight, mMemSize);
							}
							mBackgroundBitmap = meidaRowModel.bitmap;
							mBackgroundItemNo = itemNo;
							mSmartHandler.setValue(ControlTable.CT_DISPLAY_BG, itemNo);
						}
					} else {
						mBackgroundBitmap = null;
						mBackgroundItemNo = 0;
						mSmartHandler.resetValue(ControlTable.CT_DISPLAY_BG);
					}

					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mRootLayout.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case ControlTable.CT_DISPLAY_POSITION_X:
				try {
					int values[] = new int[4];
					long valueX = 0;
					long valueY = 0;

					values[0] = buffer[PKT.PARAMETER.idx + 2];
					values[1] = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : 0;
					values[2] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : 0;
					values[3] = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : 0;

					valueX = values[0];
					valueX += values[1] * 256l;
					valueY = values[2];
					valueY += values[3] * 256l;

					if (buffer.length <= WRITE_WORD_LENGTH) {
						mSmartHandler.setValue(ControlTable.CT_DISPLAY_POSITION_X, (int) valueX);
					} else {
						mSmartHandler.setValue(ControlTable.CT_DISPLAY_POSITION_X, (int) valueX);
						mSmartHandler.setValue(ControlTable.CT_DISPLAY_POSITION_Y, (int) valueY);
					}
					Log.i("ROBOTIS", "### CT_DISPLAY_FG_ITEM xy : " + valueX + " / " + valueY + " (" + values[0] + ", " + values[1] + ", " + values[2] + ", " + values[3] + ")");
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case ControlTable.CT_DISPLAY_POSITION_Y:
				try {
					int values[] = new int[2];
					long valueY = 0;

					values[0] = buffer[PKT.PARAMETER.idx + 2];
					values[1] = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : 0;

					valueY = values[0];
					valueY += values[1] * 256l;

					mSmartHandler.setValue(ControlTable.CT_DISPLAY_POSITION_Y, (int) valueY);
					Log.i("ROBOTIS", "### CT_DISPLAY_FG_ITEM y : " + valueY + " (" + values[0] + ", " + values[1] + ")");
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;

			case ControlTable.CT_DISPLAY_FG_ITEM:
				try {
					pos = buffer[PKT.PARAMETER.idx + 2];
					itemNo = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : itemNo;
					size = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : mSmartHandler.getData(address + 2).defaultValue; // wriet(w) �� len �̻�

//					Log.i("ROBOTIS", "###### CT_DISPLAY_FG_ITEM : " + itemNo + " / " + mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue + " / " + mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue);
					position.pos = pos;
					if (pos == 0) {
						position.point.x = mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue;
						position.point.y = mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue;
					}

					if (pos > 0) {
						if (mSmartHandler.getData(address).currentValue == pos &&
								mSmartHandler.getData(address + 1).currentValue == itemNo &&
								mSmartHandler.getData(address + 2).currentValue == size) {
							break;
						}
//				} else if (pos == 0) {
//					if (mSmart.getData(CT_DISPLAY_POSITION_X).currentValue == position.point.x &&
//							mSmart.getData(CT_DISPLAY_POSITION_Y).currentValue == position.point.y &&
//							mSmart.getData(address + 1).currentValue == itemNo &&
//							mSmart.getData(address + 2).currentValue == size) {
//						break;
//					}
					}

					meidaRowModel = getMediaModel(itemNo, mFgList);

					if (meidaRowModel != null) {
						if (meidaRowModel.bitmap == null) {
//							DisplayMetrics dm = new DisplayMetrics();
//							getWindowManager().getDefaultDisplay().getMetrics(dm);
//							meidaRowModel.setBitmap(dm.densityDpi);

							meidaRowModel.setBitmap(getWindowManager().getDefaultDisplay());
						}
					}
					mDisplayView.addMediaItem(MediaListActivity.MEDIA_TYPE_FG_IMAGE, itemNo, position, size);
//				mDisplayView.invalidate();
					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mDisplayView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_DISPLAY_FG_AUTO:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];

					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					meidaRowModel = getMediaModel(itemNo, mFgList);

					if (meidaRowModel != null) {
						meidaRowModel.setBitmap();
						mFgAuto = meidaRowModel.bitmap;
					} else {
						mFgAuto = null;
					}

					mSmartHandler.setValue(address, itemNo);
//				mDisplayView.invalidate();
					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mDisplayView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_DISPLAY_TEXT_ITEM:
				try {
					pos = buffer[PKT.PARAMETER.idx + 2];
					itemNo = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : itemNo; // wriet(b) �� len �̻�
					size = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : mSmartHandler.getData(address + 2).defaultValue; // wriet(w) �� len �̻�
					colorIndex = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : mSmartHandler.getData(address + 3).defaultValue; // wriet(w) �� len �̻�

					position.pos = pos;
					if (pos == 0) {
						position.point.x = mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue;
						position.point.y = mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue;
					}

//					Log.i("ROBOTIS", "### text display 01 : " + mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue + " / " + position.point.x + " / " + mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue + " / " + position.point.y);
//                    Log.i("ROBOTIS", "### text display 02 : " + pos + " / " + itemNo + " / " + size + " / " + colorIndex);

					if (itemNo != MAX_CUSTOM_NUMBER + 1) {
						if (pos > 0) {
							if (mSmartHandler.getData(address).currentValue == pos &&
									mSmartHandler.getData(address + 1).currentValue == itemNo &&
									mSmartHandler.getData(address + 2).currentValue == size &&
									mSmartHandler.getData(address + 3).currentValue == colorIndex) {
								break;
							}
//					} else if (pos == 0) {
//						if (mSmart.getData(CT_DISPLAY_POSITION_X).currentValue == position.point.x &&
//								mSmart.getData(CT_DISPLAY_POSITION_Y).currentValue == position.point.y &&
//								mSmart.getData(address + 1).currentValue == itemNo &&
//								mSmart.getData(address + 2).currentValue == size &&
//								mSmart.getData(address + 3).currentValue == colorIndex) {
//							break;
//						}
						}
					}

					paint = new Paint();
					textRowModel = getTextModel(itemNo, mTextList);

					if (textRowModel != null) {
						mDisplayView.addTextItem(TextListActivity.TEXT_TYPE, itemNo, position, paint, size, colorIndex, textRowModel.text);
					} else {
						mDisplayView.addTextItem(TextListActivity.TEXT_TYPE, itemNo, position, paint, size, colorIndex, null);
					}
//				mDisplayView.invalidate();
					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mDisplayView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_DISPLAY_NUMBER_ITEM:
				try {
					pos = buffer[PKT.PARAMETER.idx + 2];
					itemNo = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : itemNo; // wriet(b) �� len �̻�
					size = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : mSmartHandler.getData(address + 2).defaultValue; // wriet(w) �� len �̻�
					colorIndex = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : mSmartHandler.getData(address + 3).defaultValue; // wriet(w) �� len �̻�

					position.pos = pos;
					if (pos == 0) {
						position.point.x = mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue;
						position.point.y = mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue;
					}

//					Log.i("ROBOTIS", "### number display 01 : " + mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue + " / " + position.point.x + " / " + mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue + " / " + position.point.y);
//					Log.i("ROBOTIS", "### number display 02 : " + pos + " / " + itemNo + " / " + size + " / " + colorIndex);

					if (pos > 0) {
						if (mSmartHandler.getData(address).currentValue == pos &&
								mSmartHandler.getData(address + 1).currentValue == itemNo &&
								mSmartHandler.getData(address + 2).currentValue == size &&
								mSmartHandler.getData(address + 3).currentValue == colorIndex) {
							break;
						}
//				} else if (pos == 0) {
//					if (mSmart.getData(CT_DISPLAY_POSITION_X).currentValue == position.point.x &&
//							mSmart.getData(CT_DISPLAY_POSITION_Y).currentValue == position.point.y &&
//							mSmart.getData(address + 1).currentValue == itemNo &&
//							mSmart.getData(address + 2).currentValue == size &&
//							mSmart.getData(address + 3).currentValue == colorIndex) {
//						break;
//					}
					}

					paint = new Paint();

//					Log.i("ROBOTIS", "### number display : " + mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue + " / " + position.point.x + " / " + mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue + " / " + position.point.y);
					mDisplayView.addTextItem(TextListActivity.NUMBER_TYPE, itemNo, position, paint, size, colorIndex, Integer.toString(itemNo));
//				mDisplayView.invalidate();
					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mDisplayView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_DISPLAY_SHAPE_ITEM:
				try {
					pos = buffer[PKT.PARAMETER.idx + 2];
					itemNo = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : itemNo; // wriet(b) �� len �̻�
					size = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : mSmartHandler.getData(address + 2).defaultValue; // wriet(w) �� len �̻�
					colorIndex = (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 5] : mSmartHandler.getData(address + 3).defaultValue; // wriet(w) �� len �̻�

					position.pos = pos;
					if (pos == 0) {
						position.point.x = mSmartHandler.getData(CT_DISPLAY_POSITION_X).currentValue;
						position.point.y = mSmartHandler.getData(CT_DISPLAY_POSITION_Y).currentValue;
					}

					if (pos > 0) {
						if (mSmartHandler.getData(address).currentValue == pos &&
								mSmartHandler.getData(address + 1).currentValue == itemNo &&
								mSmartHandler.getData(address + 2).currentValue == size &&
								mSmartHandler.getData(address + 3).currentValue == colorIndex) {
							break;
						}
					} else if (pos == 0) {
//					if (mSmart.getData(CT_DISPLAY_POSITION_X).currentValue == position.point.x &&
//							mSmart.getData(CT_DISPLAY_POSITION_Y).currentValue == position.point.y &&
//							mSmart.getData(address + 1).currentValue == itemNo &&
//							mSmart.getData(address + 2).currentValue == size &&
//							mSmart.getData(address + 3).currentValue == colorIndex) {
//						break;
//					}
					}

					paint = new Paint();

					mDisplayView.addShapeItem(ShapeListActivity.SHAPE_TYPE, itemNo, position, paint, size, colorIndex, ShapeListActivity.SHAPE_TYPE_ARRAY[itemNo]);
//				mDisplayView.invalidate();
					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mDisplayView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_PLAY_AUDIO_1_PITCH:
				itemNo = buffer[PKT.PARAMETER.idx + 2];
				mPlayerAudio1Pitch = getValueForMediaplayer(itemNo);
				mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_1, itemNo);
				break;
			case ControlTable.CT_PLAY_AUDIO_1_SPEED:
				itemNo = buffer[PKT.PARAMETER.idx + 2];
				mPlayerAudio1Speed = getValueForMediaplayer(itemNo);
				mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_1_SPEED, itemNo);
				break;
			case ControlTable.CT_PLAY_AUDIO_2_PITCH:
				itemNo = buffer[PKT.PARAMETER.idx + 2];
				mPlayerAudio2Pitch = getValueForMediaplayer(itemNo);
				mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_2, itemNo);
				break;
			case ControlTable.CT_PLAY_AUDIO_2_SPEED:
				itemNo = buffer[PKT.PARAMETER.idx + 2];
				mPlayerAudio2Speed = getValueForMediaplayer(itemNo);
				mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_2_SPEED, itemNo);
				break;
			case ControlTable.CT_PLAY_AUDIO_1:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						break;
//					}

					mPlayerAudio1.reset();

					if (itemNo == 0) {
						mSmartHandler.resetValue(ControlTable.CT_PLAY_AUDIO_1);
					} else if (itemNo > 0) {
						mPlayerAudio1.setAudioStreamType(AudioManager.STREAM_MUSIC);
						mPlayerAudio1.setDataSource(getMediaModel(itemNo, mAudioList).path);
						mPlayerAudio1.prepare();

						if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
							PlaybackParams params = new PlaybackParams();
							params.setPitch(mPlayerAudio1Pitch);
							params.setSpeed(mPlayerAudio1Speed);
							mPlayerAudio1.setPlaybackParams(params);
						}

						mPlayerAudio1.start();

						mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_1, itemNo);
					}

				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_PLAY_AUDIO_2:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						break;
//					}

					mPlayerAudio2.reset();

					if (itemNo == 0) {
						mSmartHandler.resetValue(ControlTable.CT_PLAY_AUDIO_2);
					} else if (itemNo > 0) {
						mPlayerAudio2.setAudioStreamType(AudioManager.STREAM_MUSIC);
						mPlayerAudio2.setDataSource(getMediaModel(itemNo, mAudioList).path);
						mPlayerAudio2.prepare();

						if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
							PlaybackParams params = new PlaybackParams();
							params.setPitch(mPlayerAudio2Pitch);
							params.setSpeed(mPlayerAudio2Speed);
							mPlayerAudio2.setPlaybackParams(params);
						}

						mPlayerAudio2.start();

						mSmartHandler.setValue(ControlTable.CT_PLAY_AUDIO_2, itemNo);
					}

				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_MUSICAL_INSTRUMENT_SCALE:
				try {
					scale = buffer[PKT.PARAMETER.idx + 2];
					octave = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : mSmartHandler.getData(address + 1).defaultValue; // wriet(b) �� len �̻�
					itemNo= (buffer.length > WRITE_WORD_LENGTH) ? buffer[PKT.PARAMETER.idx + 4] : mSmartHandler.getData(address + 2).defaultValue; // wriet(w) �� len �̻�

//					if (mSmartHandler.getData(address).currentValue == scale &&
//							mSmartHandler.getData(address + 1).currentValue == octave &&
//							mSmartHandler.getData(address + 2).currentValue == itemNo) {
//						break;
//					}

					mPlayerMusicalInstrument.reset();

					if (itemNo == 0) {
						mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_SCALE);
						mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_OCTAVE);
						mSmartHandler.resetValue(ControlTable.CT_MUSICAL_INSTRUMENT_ITEM);
					} else if (itemNo > 0) {
						File tempMp3 = File.createTempFile("tmp", "mid", getCacheDir());
						tempMp3.deleteOnExit();
						FileOutputStream fos = new FileOutputStream(tempMp3);
						fos.write(MidiMaker.createMidiByte(itemNo, octave, scale));
						fos.close();

						FileInputStream fis = new FileInputStream(tempMp3);

						mPlayerMusicalInstrument.setAudioStreamType(AudioManager.STREAM_MUSIC);
						mPlayerMusicalInstrument.setDataSource(fis.getFD());
						mPlayerMusicalInstrument.prepare();
						mPlayerMusicalInstrument.start();

						mSmartHandler.setValue(ControlTable.CT_MUSICAL_INSTRUMENT_SCALE, scale);
						mSmartHandler.setValue(ControlTable.CT_MUSICAL_INSTRUMENT_OCTAVE, octave);
						mSmartHandler.setValue(ControlTable.CT_MUSICAL_INSTRUMENT_ITEM, itemNo);
					}

				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_TTS:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						break;
//					}

					mTts.stop();

					if (new File(((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + VOICE_FILE_DRR).exists() && itemNo >= 110 && itemNo <= 142) {
						Log.i("ROBOTIS", "### tts voice file exist.");
						if (mPlayerDrr == null) {
							mPlayerDrr = new MediaPlayer();
						}

						mPlayerDrr.reset();

						mPlayerDrr.setAudioStreamType(AudioManager.STREAM_MUSIC);
						mPlayerDrr.setDataSource(((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + VOICE_FILE_DRR);
						mPlayerDrr.prepare();


						if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
							Random r = new Random();

							PlaybackParams params = new PlaybackParams();
							float pitch = 0.2f + r.nextFloat() * (1.8f - 0.2f);
							float speed = 0.2f + r.nextFloat() * (1.8f - 0.2f);
							Log.i("ROBOTIS", "### pitch : speed = " + pitch + " : " + speed);

//							if (pitch < 0) {
//								pitch = 1 + (pitch * 0.1f); // 1 ~ 0.5
//							} else if (pitch > 0) {
//								pitch = 1 + (pitch * 0.2f); // 1 ~ 2
//							} else {
//								pitch = 1;
//							}
//
//							if (speed < 0) {
//								speed = 1 + (speed * 0.1f);
//							} else if (speed > 0) {
//								speed = 1 + (speed * 0.2f);
//							} else {
//								speed = 1;
//							}

							params.setPitch(pitch);
							params.setSpeed(speed);
							mPlayerDrr.setPlaybackParams(params);
						}

						mPlayerDrr.start();
					} else {
						Log.i("ROBOTIS", "### tts item : " + itemNo);
						if (itemNo == 0) {
							mSmartHandler.resetValue(ControlTable.CT_TTS);
						} else if (itemNo > 0) {
							mTts.speak(getTextModel(itemNo, mTextList).text, TextToSpeech.QUEUE_FLUSH, mTtsParams);
							mSmartHandler.setValue(ControlTable.CT_TTS, itemNo);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_PLAY_VIDEO:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					mVideoView.stopPlayback();
					mActivity.runOnUiThread(new Runnable() {
						@Override
						public void run() {
							mVideoView.setVisibility(View.GONE);
						}
					});

					if (itemNo == 0) {
						if (mCanCamera)  {
							mActivity.runOnUiThread(new Runnable() {
								@Override
								public void run() {
									mCameraView.setVisibility(View.VISIBLE);
								}
							});
						}

						mSmartHandler.resetValue(ControlTable.CT_PLAY_VIDEO);
					} else if (itemNo > 0) {
						if (mCanCamera) {
							mActivity.runOnUiThread(new Runnable() {
								@Override
								public void run() {
									mCameraView.setVisibility(View.GONE);
								}
							});
						}

						mActivity.runOnUiThread(new Runnable() {
							@Override
							public void run() {
								mVideoView.setVisibility(View.VISIBLE);
							}
						});
						mVideoView.setVideoPath(getMediaModel(itemNo, mVideoList).path);
						mVideoView.start();

						mSmartHandler.setValue(ControlTable.CT_PLAY_VIDEO, itemNo);
					}

					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mVideoView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_PLAY_VIDEO_PAUSE:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (itemNo == 0) {
						mVideoView.start();
						mSmartHandler.resetValue(ControlTable.CT_PLAY_VIDEO_PAUSE);
					} else if (itemNo > 0) {
						mVideoView.pause();
						mSmartHandler.setValue(ControlTable.CT_PLAY_VIDEO_PAUSE, itemNo);
					}

					mMainHandler.post(new Runnable() {
						@Override
						public void run() {
							mVideoView.invalidate();
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_VOLUME:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						break;
//					}

					AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
					audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, itemNo, isShowDebugView() ? AudioManager.FLAG_SHOW_UI : 0);
					mSmartHandler.setValue(ControlTable.CT_VOLUME, itemNo);

				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_VIBRATION:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo) {
//						break;
//					}

					if (itemNo == 0) {
						mViberator.cancel();
						mSmartHandler.resetValue(ControlTable.CT_VIBRATION);
					} else {
						mViberator.vibrate(itemNo * 10);
						mSmartHandler.setValue(ControlTable.CT_VIBRATION, itemNo);
						new CountDownTimer(itemNo * 10, itemNo * 10) {
							@Override
							public void onTick(long millisUntilFinished) {
							}

							@Override
							public void onFinish() {
								mSmartHandler.resetValue(ControlTable.CT_VIBRATION);
							}
						}.start();
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_FLASH:
				if (!mCanFlashOn) {
					break;
				}

				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (itemNo == 1) {
						if (mCanCamera) {
							mCameraView.setFlash(true);
						}
						mSmartHandler.setValue(ControlTable.CT_FLASH, 1);
					} else {
						if (mCanCamera) {
							mCameraView.setFlash(false);
						}
						mSmartHandler.resetValue(ControlTable.CT_FLASH);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_RUN_APP:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (itemNo == 0) {
						// restart instead of killing process;
						Intent intent = new Intent("com.robotis.smart.SmartActivity");
						sendBroadcast(intent);

						mSmartHandler.resetValue(ControlTable.CT_RUN_APP);
					} else {
						try {
							PackageManager pm = getPackageManager();
							Intent intent = pm.getLaunchIntentForPackage(getAppModel(itemNo, mAppList).packageName);
							intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
							startActivity(intent);

							mSmartHandler.setValue(ControlTable.CT_RUN_APP, itemNo);
						} catch (Exception e) {
							Toast.makeText(getApplicationContext(), getString(R.string.activity_can_not_be_run), Toast.LENGTH_SHORT).show();
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_TIMER:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2] | (buffer[PKT.PARAMETER.idx + 3] << 8);
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (itemNo == 0) {
						mSmartHandler.resetValue(ControlTable.CT_TIMER);
					} else {
						mTimer = Calendar.getInstance();
						mTimer.add(Calendar.SECOND, itemNo);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_VOICE_INPUT:
				try {
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo) {
						break;
					}

					if (itemNo == 0) {
						mMainHandler.post(new Runnable() {
							@Override
							public void run() {
								if (mRecognizerDialog.isShowing()) {
									mRecognizerDialog.dismiss();
									mSoundMeter.start();
									mSoundMeterStopped = false;
								}
								mSmartHandler.resetValue(ControlTable.CT_VOICE_INPUT);
							}
						});
					} else {
						mMainHandler.post(new Runnable() {
							@Override
							public void run() {
								if (!mRecognizerDialog.isShowing()) {
									soundMeterStopWithCheck(1);

									mRecognizerDialog.show();
								}
								mSmartHandler.setValue(ControlTable.CT_VOICE_INPUT, 1);
							}
						});
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_CAMERA_DIRECTION:
				if (mCanCamera) {
					if (mSmartHandler.getData(ControlTable.CT_CAMERA_RECORD).currentValue == 1) {
						break;
					}

					try {
						itemNo = buffer[PKT.PARAMETER.idx + 2];
						if (mSmartHandler.getData(address).currentValue == itemNo) {
							break;
						}

						mSmartHandler.resetValue(ControlTable.CT_CAMERA_ZOOM);
						if (itemNo == 1 || itemNo == 2) { // 1: back, 2: front
							// �ĸ�, ����� 1, 2 �� ������Ű�� ���� �Ʒ� �ּ� ó��
//						if (mCameraView.mCameraId != itemNo - 1) {
//							mCameraView.openCamera(itemNo - 1);
//						}

							if (itemNo == 1) {
								if (mCameraView.mCameraId != mCameraFacingBackId) {
									mCameraView.openCamera(mCameraFacingBackId);
								}
							} else {
								if (mCameraView.mCameraId != mCameraFacingFrontId) {
									mCameraView.openCamera(mCameraFacingFrontId);
								}
							}

							if (mCameraView.getLayoutParams().height != RelativeLayout.LayoutParams.MATCH_PARENT && mCameraView.getLayoutParams().width != RelativeLayout.LayoutParams.MATCH_PARENT) {
								mMainHandler.post(new Runnable() {
									@Override
									public void run() {
										mCameraView.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
									}
								});
							}
						} else {
							if (mCameraView.getLayoutParams().height != 1 && mCameraView.getLayoutParams().width != 1) {
								mMainHandler.post(new Runnable() {
									@Override
									public void run() {
										mCameraView.setLayoutParams(new RelativeLayout.LayoutParams(1, 1));
									}
								});
							}
						}

						mSmartHandler.setValue(ControlTable.CT_CAMERA_DIRECTION, itemNo);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_CAMERA_FUNCTION:
				if (mCanCamera) {
					try {
						itemNo = buffer[PKT.PARAMETER.idx + 2];
						if (mSmartHandler.getData(address).currentValue == itemNo) {
							break;
						}

						if (itemNo == CameraDataView.FUNCTION_NULL) {
							mCameraView.setColorIndex(ControlTable.COLORS.UNKNOWN.index);
							CameraDataView.setFunction(CameraDataView.FUNCTION_NULL);
						} else if (itemNo == CameraDataView.FUNCTION_FACE_DETECT) {
							mCameraView.setColorIndex(ControlTable.COLORS.RGB.index);
							CameraDataView.setFunction(CameraDataView.FUNCTION_FACE_DETECT);
						} else if (itemNo == CameraDataView.FUNCTION_MOVEMENT_DETECT) {
							mCameraView.setColorIndex(ControlTable.COLORS.RGB.index);
							CameraDataView.setFunction(CameraDataView.FUNCTION_MOVEMENT_DETECT);
						} else if (itemNo == CameraDataView.FUNCTION_COLOR_DETECT) {
							mCameraView.setColorIndex(ControlTable.COLORS.RGB.index);
							CameraDataView.setFunction(CameraDataView.FUNCTION_COLOR_DETECT);
						} else if (itemNo == CameraDataView.FUNCTION_LINE_DETECT) {
							mCameraView.setColorIndex(mCameraColorIndex);
							CameraDataView.setFunction(CameraDataView.FUNCTION_LINE_DETECT);
						} else if (itemNo == CameraDataView.FUNCTION_OBJECT_CLASSIFIER) {
							mCameraView.setColorIndex(ControlTable.COLORS.RGB.index);
							CameraDataView.setFunction(CameraDataView.FUNCTION_OBJECT_CLASSIFIER);
						}

						mSmartHandler.setValue(ControlTable.CT_CAMERA_FUNCTION, itemNo);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_SET_DETECT_COLOR:
				if (mCanCamera) {
					try {
						if (mCameraView != null) {
							itemNo = buffer[PKT.PARAMETER.idx + 2];
							if (mSmartHandler.getData(address).currentValue == itemNo) {
								break;
							}

							switch(itemNo) {
//						case 1:
								case 2:
								case 3:
								case 4:
								case 5:
									mCameraColorIndex = itemNo;
									break;
								default:
									mCameraColorIndex = ControlTable.COLORS.UNKNOWN.index;
									break;
							}
							mCameraView.setColorIndex(mCameraColorIndex);

							mSmartHandler.setValue(ControlTable.CT_SET_DETECT_COLOR, itemNo);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_CAMERA_RECORD:
				if (mCanCamera) {
					try {
						if (mCameraView != null) {
							itemNo = buffer[PKT.PARAMETER.idx + 2];
							if (mSmartHandler.getData(address).currentValue == itemNo) {
								break;
							}

							if (itemNo == 1) {
								if (mSmartHandler.getData(ControlTable.CT_CAMERA_RECORD).currentValue == 0) {
//									mSoundMeter.stop();
//									mSoundMeterStopped = true;
									soundMeterStopWithCheck(1);
									mCameraView.record(true);
									mSmartHandler.setValue(ControlTable.CT_CAMERA_RECORD, itemNo);
								}
							} else {
								if (mSmartHandler.getData(ControlTable.CT_CAMERA_RECORD).currentValue == 1) {
									if (mCameraView.record(false)) {
										mSoundMeter.start();
										mSoundMeterStopped = false;
									}
									mSmartHandler.setValue(ControlTable.CT_CAMERA_RECORD, 0);
								}
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_CAMERA_CAPTURE:
				if (mCanCamera) {
					try {
						if (mCameraView != null) {
							itemNo = buffer[PKT.PARAMETER.idx + 2];
							if (mSmartHandler.getData(address).currentValue == itemNo) {
								break;
							}

							if (itemNo == 1) {
								if (mCameraView.capture(((isShowDebugView()) ? true : false), mSmartHandler)) {
									mSmartHandler.setValue(ControlTable.CT_CAMERA_CAPTURE, itemNo);
								} else {
								}
							}
							else {
								mSmartHandler.setValue(ControlTable.CT_CAMERA_CAPTURE, 0);
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_CAMERA_ZOOM:
				if (mCanCamera) {
					try {
						if (mCameraView != null) {
							itemNo = buffer[PKT.PARAMETER.idx + 2];
							if (mSmartHandler.getData(address).currentValue == itemNo) {
								break;
							}

							mSmartHandler.setValue(ControlTable.CT_CAMERA_ZOOM, itemNo);
							mCameraView.setZoom(itemNo);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				break;
			case ControlTable.CT_SMS_NUMBER:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					smsContext = (buffer.length > WRITE_BYTE_LENGTH) ? buffer[PKT.PARAMETER.idx + 3] : mSmartHandler.getData(address + 1).defaultValue; // wriet(b) �� len �̻�
					if (mSmartHandler.getData(address).currentValue == itemNo &&
							mSmartHandler.getData(address).currentValue == smsContext)
					{
						break;
					}

					if (itemNo >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_SMS_NUMBER, itemNo);
					}

					if (smsContext >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_SMS_CONTEXT, smsContext);
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_SMS_CONTEXT:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo)
					{
						break;
					}

					if (itemNo >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_SMS_CONTEXT, itemNo);
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_STATUSBAR_CONTEXT:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo)
					{
						break;
					}

					if (itemNo >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_STATUSBAR_CONTEXT, itemNo);
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_VOICE_INPUT_RESULT:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo)
					{
						break;
					}

					if (itemNo >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_VOICE_INPUT_RESULT, itemNo);
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_SEND_GMAIL:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];

					if (itemNo == 1 || itemNo == 2)
					{
						String filePath = null;
						String fileName = null;
						File dir = null;

						if (itemNo == 1) {
							dir = new File(((ApplicationROBOTIS) getApplicationContext()).CAPTURED_DIR);
						} else if (itemNo == 2) {
							dir = new File(((ApplicationROBOTIS) getApplicationContext()).RECORDED_DIR);
						}

						if (dir != null) {
							String[] files = dir.list();
							Arrays.sort(files);

							if (files != null && files.length > 0) {
								fileName = files[files.length - 1];
								filePath = dir.getAbsolutePath() + "/" + fileName;

								if (!filePath.equals(mGmailAttachedFilePath)) {
									mGmailAttachedFilePath = filePath;
									mSmartHandler.setValue(ControlTable.CT_SEND_GMAIL, Mail.MAIL_STATUS_ING);
									mProcessGmailTask = new ProcessGmailTask();
									if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
										mProcessGmailTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, filePath, fileName, null);
									else
										mProcessGmailTask.execute(filePath, fileName, null);
									mProcessGmailTaskList.add(mProcessGmailTask);
									break;
								}
							}
						}
					} else {
						mSmartHandler.setValue(ControlTable.CT_SEND_GMAIL, Mail.MAIL_STATUS_NONE);
						if (mProcessGmailTask != null) {
							if (mProcessGmailTask.cancel(true)) {
								try {
									mProcessGmailTaskList.remove(mProcessGmailTaskList.indexOf(mProcessGmailTask));
								} catch (Exception e) {
									e.printStackTrace();
								}
								mGmailAttachedFilePath = "";
							}
						}
					}
				} catch (Exception e)
				{
					mSmartHandler.setValue(ControlTable.CT_SEND_GMAIL, Mail.MAIL_STATUS_NONE);
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_GESTURE:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
					if (mSmartHandler.getData(address).currentValue == itemNo)
					{
						break;
					}

					if (itemNo >= 0)
					{
						mSmartHandler.setValue(ControlTable.CT_GESTURE, itemNo);
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			case ControlTable.CT_RPI_CAMERA:
				try
				{
					itemNo = buffer[PKT.PARAMETER.idx + 2];
//					if (mSmartHandler.getData(address).currentValue == itemNo)
//					{
//						break;
//					}

					if (itemNo >= 0)
					{
						if (itemNo == 0) {
							mWebViewUse = false;
							mActivity.runOnUiThread(new Runnable() {
								@Override
								public void run() {
									mWebView.setVisibility(View.INVISIBLE);
								}
							});
							mSmartHandler.setValue(ControlTable.CT_RPI_CAMERA, itemNo);
						} else {
//							if (mSmartHandler.getData(CT_RPI_CAMERA).currentValue <= 0) {
							if (!mWebViewLoading) {
								mWebViewLoading = true;
								mWebViewUse = true;
								mActivity.runOnUiThread(new Runnable() {
									@Override
									public void run() {
										mWebView.setVisibility(View.VISIBLE);
									}
								});

								loadRpiCameraView();
							}
//							}
						}
					}
				} catch (Exception e)
				{
					e.printStackTrace();
				}
				break;
			default:
			{
				if (data.address >= CT_USER_DATA && data.address < CT_USER_DATA + MAX_CUSTOM_NUMBER) {
//                    Log.i("ROBOTIS", "### CT_USER_DATA length W : " + buffer.length + " / " + data.address + " / " + data.currentValue);
					int[] values = null;
					if (buffer.length > WRITE_WORD_LENGTH) {
						values = new int[4];
					} else if (buffer.length > WRITE_BYTE_LENGTH) {
						values = new int[2];
					} else {
						values = new int[1];
					}

					for (int index = 0; index < values.length; index++) {
						values[index] = buffer[PKT.PARAMETER.idx + 2 + index];
						mSmartHandler.setValue(data.address, values[index]);

						itemNo = data.address - 20000;

						try {
							String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
							DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
							SQLiteDatabase db = dbHelper.getWritableDB();

							// 삭제
							db.beginTransaction();
							String whereClause = DB.UserDataTable.ITEM_NO + "=" + itemNo;
							long rowId = db.delete(DB.UserDataTable.TABLE_NAME, whereClause, null);
							db.setTransactionSuccessful();
							db.endTransaction();
//							if (rowId > 0) {
//								Log.i("ROBOTIS", "### user data is deleted : " + itemNo);
//							} else {
//								Log.i("ROBOTIS", "### user data is not exist : " + itemNo);
//							}

							// 추가
							if (values[index] >= 0) {
								ContentValues contentValues = new ContentValues();
								contentValues.put(DB.UserDataTable.ITEM_NO, itemNo);
								contentValues.put(DB.UserDataTable.TEXT, values[index]);

								db.beginTransaction();
								rowId = db.insert(DB.UserDataTable.TABLE_NAME, null, contentValues);
								db.setTransactionSuccessful();
								db.endTransaction();
//								if (rowId > 0) {
//									Log.i("ROBOTIS", "### user data is inserted : " + itemNo);
//								} else {
//									Log.i("ROBOTIS", "### user data is not inserted : " + itemNo);
//								}
							}

							db.close();
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}
			}
		}//TODO add WRITE ins
	}

	private void soundMeterStopWithCheck(int sec) {
		for (int index = 0; index < sec * 10; index++) {
			mSoundMeter.stop();
			mSoundMeterStopped = true;

			boolean canMic = Utils.getMicrophoneAvailable(getApplicationContext());
//                                        Log.i("ROBOTIS", "### mic : " + canMic);
			if (canMic) {
				break;
			} else {
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}

	private void loadRpiCameraView() {
//		final String ip = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_RPI_IP, "");
		final String ip = "10.168.0.1";
		final String webViewData =
				"<html>\n" +
						"<head>\n" +
						"    <head>\n" +
						"<body>\n" +
						"<body style=\"margin: 0px; background: #0e0e0e;\">\n" +
						"<img style=\"-webkit-user-select: none;\" src=\"http://" + ip + ":8090/?action=stream\" width=\"100%\" height=\"100%\">\n" +
						"</body>\n" +
						"</body>\n" +
						"</html>";

		mActivity.runOnUiThread(new Runnable() {
			@Override
			public void run() {
//				mWebView.loadData(webViewData, "text/html", "UTF-8");
				mWebView.loadDataWithBaseURL(null, webViewData, "text/html", "UTF-8", null);
//				Log.i("ROBOTIS", "### mWebView.loadData ip : " + ip);
			}
		});
	}

	public MediaRowModel getMediaModel(int itemNo,  ArrayList<MediaRowModel> list) {
		MediaRowModel model = null;

		for (MediaRowModel rowModel : list) {
			if (rowModel.itemNo == itemNo) {
				model = rowModel;
				break;
			}
		}
		return model;
	}

	public TextRowModel getTextModel(int itemNo,  ArrayList<TextRowModel> list) {
		TextRowModel model = null;

		for (TextRowModel rowModel : list) {
			if (rowModel.itemNo == itemNo) {
				model = rowModel;
				break;
			}
		}
		return model;
	}

	public AppRowModel getAppModel(int itemNo,  ArrayList<AppRowModel> list) {
		AppRowModel model = null;

		for (AppRowModel rowModel : list) {
			if (rowModel.itemNo == itemNo) {
				model = rowModel;
				break;
			}
		}
		return model;
	}

	@Override
	public void onDestroy() {
//		doDestroy();

		super.onDestroy();
	}

	private void doDestroy() {
//		restartTask(0);

		mSmartHandler.stop();
		mHeartBeat.removeMessages(0);

		if (mPlayerAudio1 != null) mPlayerAudio1.release();
		if (mPlayerAudio2 != null) mPlayerAudio2.release();
		if (mTts != null) mTts.shutdown();
		if (mBluetoothReceiver != null) unregisterReceiver(mBluetoothReceiver);

		if (mCanCamera) {
			if (mCameraView != null) {
				synchronized (mCameraView) {
					if (mCameraView != null) {
						mCameraView.releaseCamera();
					}
				}
			}
		}

		for (MediaRowModel model : mBgList) {
			if (model.bitmap != null) {
				model.bitmap.recycle();
				model.bitmap = null;
			}
		}

		for (MediaRowModel model : mFgList) {
			if (model.bitmap != null) {
				model.bitmap.recycle();
				model.bitmap = null;
			}
		}

		if (mBackgroundBitmap != null) {
			mBackgroundBitmap.recycle();
			mBackgroundBitmap = null;
		}

		if (mCustomBitmap != null) {
			mCustomBitmap.recycle();
			mCustomBitmap = null;
		}

		for (ProcessGmailTask processGmailTask : mProcessGmailTaskList) {
			processGmailTask.cancel(true);
		}

		mSensorManager.unregisterListener(this);

		try {
			recognitionService.unregisterListener(IGestureRecognitionListener.Stub.asInterface(gestureListenerStub));
		} catch (Exception e) {
			e.printStackTrace();
		}
		recognitionService = null;
		unbindService(serviceConnection);
	}

	public void restartTask(int delay) {
		Log.i("ROBOTIS", "### restartTask start");
		try {
			Thread.sleep(delay);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		for (int i = 0; i < 5; i++) {
			// into the manage mode
			try {
				mSmartHandler.sendWritePacket(21, 0);
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		// task 가 종료되는 것을 대기
		// restart task
		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		// restart task
		try {
			Thread.sleep(200);
			mSmartHandler.sendWritePacket(21, 1);
			Thread.sleep(300);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		Log.i("ROBOTIS", "### restartTask end");
	}

	public void initMediaRowModelList(ArrayList<MediaRowModel> list, String type) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String selection = DB.MediaTable.TYPE + "=" + "'" + type + "'";
			String sortOrder = DB.MediaTable.ITEM_NO + " ASC";
			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(DB.MediaTable.TABLE_NAME);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					int id = cursor.getInt(cursor.getColumnIndex(DB.MediaTable._ID));
					int itemNo = cursor.getInt(cursor.getColumnIndex(DB.MediaTable.ITEM_NO));
					String path = cursor.getString(cursor.getColumnIndex(DB.MediaTable.PATH));
					String fileName = cursor.getString(cursor.getColumnIndex(DB.MediaTable.FILE_NAME));
					type = cursor.getString(cursor.getColumnIndex(DB.MediaTable.TYPE));
					int dpi = cursor.getInt(cursor.getColumnIndex(DB.MediaTable.DPI));
					String description = cursor.getString(cursor.getColumnIndex(DB.MediaTable.DESCRIPTION));
					String etc = cursor.getString(cursor.getColumnIndex(DB.MediaTable.ETC));

					if (MediaListActivity.MEDIA_TYPE_AUDIO.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG; //TODO
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_VIDEO.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG; //TODO
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_BG_IMAGE.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG; //TODO
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_FG_IMAGE.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_FG_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG; //TODO
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_FG_DIR + "/" + fileName;
						}
					}

					list.add(new MediaRowModel(id, itemNo, path, fileName, type, dpi, description, etc));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void initTextRowModelList(ArrayList<TextRowModel> list, String tableName) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String columnIndexItemNo = tableName.equals(DB.TextTable.TABLE_NAME) ? DB.TextTable.ITEM_NO : DB.PhoneTable.ITEM_NO;
			String columnIndexText = tableName.equals(DB.TextTable.TABLE_NAME) ? DB.TextTable.TEXT : DB.PhoneTable.PHONE_NO;
			String columnIndexEtc = tableName.equals(DB.TextTable.TABLE_NAME) ? DB.TextTable.ETC : DB.PhoneTable.ETC;
			String columnIndexType = tableName.equals(DB.TextTable.TABLE_NAME) ? DB.TextTable.TYPE : DB.PhoneTable.TYPE;
			String selection = null;
			String sortOrder = DB.TextTable.ITEM_NO + " ASC";

			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(tableName);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					list.add(new TextRowModel(cursor.getInt(cursor
							.getColumnIndex(DB.TextTable._ID)), cursor
							.getInt(cursor.getColumnIndex(columnIndexItemNo)),
							cursor.getString(cursor
									.getColumnIndex(columnIndexText)),
							cursor.getString(cursor
									.getColumnIndex(columnIndexType)), cursor
							.getString(cursor
									.getColumnIndex(columnIndexEtc))));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void initUserDataRowModelList(ArrayList<TextRowModel> list, String tableName) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String columnIndexItemNo = DB.UserDataTable.ITEM_NO;
			String columnIndexText = DB.UserDataTable.TEXT;
			String columnIndexEtc = DB.UserDataTable.ETC;
			String columnIndexType = DB.UserDataTable.TYPE;
			String selection = null;
			String sortOrder = DB.UserDataTable.ITEM_NO + " ASC";

			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(tableName);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					list.add(new TextRowModel(cursor.getInt(cursor
							.getColumnIndex(DB.UserDataTable._ID)), cursor
							.getInt(cursor.getColumnIndex(columnIndexItemNo)),
							cursor.getString(cursor
									.getColumnIndex(columnIndexText)),
							cursor.getString(cursor
									.getColumnIndex(columnIndexType)), cursor
							.getString(cursor
									.getColumnIndex(columnIndexEtc))));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void initAppRowModelList(ArrayList<AppRowModel> list, String tableName) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String columnIndexItemNo = DB.AppTable.ITEM_NO;
			String columnIndexTitle = DB.AppTable.TITLE;
			String columnIndexPackageName = DB.AppTable.PACKAGE_NAME;
			String columnIndexEtc = DB.AppTable.ETC;
			String selection = null;
			String sortOrder = DB.TextTable.ITEM_NO + " ASC";

			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(tableName);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					list.add(new AppRowModel(cursor.getInt(cursor.getColumnIndex(DB.TextTable._ID)),
							cursor.getInt(cursor.getColumnIndex(columnIndexItemNo)),
							cursor.getString(cursor.getColumnIndex(columnIndexTitle)),
							cursor.getString(cursor.getColumnIndex(columnIndexPackageName)),
							cursor.getString(cursor.getColumnIndex(columnIndexEtc))));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	class Position {
		int pos = 0;
		Point point = new Point(0, 0);
	}

	class DisplayData {
		// common
//		int pos; // key
		int itemNo;
		//		Point point;
		Position position;

		// text, number, shape
		Paint paint;
		int size;
		int colorIndex;

		Bitmap bitmap;	// fg
		String shape;	// shape
		String text;	// text, number

//		Movie gifMovie;
//		long mMovieStart;

		public DisplayData(int itemNo, Position position, Paint paint, int size, int colorIndex,
						   Bitmap bitmap, String shape, String text) {
			super();
			this.itemNo = itemNo;
			this.position = position;
			this.paint = paint;
			this.size = size;
			this.colorIndex = colorIndex;
			this.bitmap = bitmap;
			this.shape = shape;
			this.text = text;

			if (this.position.pos > 0) {
				this.position.point = getCenterPositionFromArea(this.position.pos);
			}

			// gif 처리리
			if (this.bitmap != null) {
				try {
					MediaRowModel meidaRowModel = getMediaModel(1, mFgList);
//					if (meidaRowModel.path.toLowerCase().indexOf(".gif") > 0) {
//						FileInputStream gifInputStream = new FileInputStream(meidaRowModel.path);
//						gifMovie = Movie.decodeStream(gifInputStream);
//						gifInputStream.close();
//					}
				} catch (Exception e) {

				}
			}
		}
	}

	class DisplayView extends View {
		LinkedHashMap<Position, DisplayData> fgMap;
		LinkedHashMap<Position, DisplayData> textMap;
		LinkedHashMap<Position, DisplayData> numberMap;
		LinkedHashMap<Position, DisplayData> shapeMap;

		public DisplayView(Context context) {
			super(context);

			fgMap = new LinkedHashMap<Position, DisplayData>();
			textMap = new LinkedHashMap<Position, DisplayData>();
			numberMap = new LinkedHashMap<Position, DisplayData>();
			shapeMap = new LinkedHashMap<Position, DisplayData>();
		}

		public void rePos() {
			for (DisplayData data : fgMap.values()) {
				if (fgMap.get(data.position).position.pos > 0) {
					fgMap.get(data.position).position.point = getCenterPositionFromArea(data.position.pos);
				}
			}

			for (DisplayData data : textMap.values()) {
				if (textMap.get(data.position).position.pos > 0) {
					textMap.get(data.position).position.point = getCenterPositionFromArea(data.position.pos);
				}
			}

			for (DisplayData data : numberMap.values()) {
				if (numberMap.get(data.position).position.pos > 0) {
					numberMap.get(data.position).position.point = getCenterPositionFromArea(data.position.pos);
				}
			}

			for (DisplayData data : shapeMap.values()) {
				if (shapeMap.get(data.position).position.pos > 0) {
					shapeMap.get(data.position).position.point = getCenterPositionFromArea(data.position.pos);
				}
			}
		}

		// for fg
		public void addMediaItem(String type, int itemNo,
								 Position position, int size) {
			addItem(type, itemNo, position, null, size, 0, null, null);
		}

		// for shape
		public void addShapeItem(String type, int itemNo, Position position, Paint paint, int size, int colorIndex, String shape) {
			paint.setColor(ControlTable.COLORS.getValue(colorIndex));
			addItem(type, itemNo, position, paint, size, colorIndex, shape, null);
		}

		// for text / number
		public void addTextItem(String type, int itemNo, Position position,
								Paint paint, int size, int colorIndex, String text) {
			paint.setColor(ControlTable.COLORS.getValue(colorIndex));
			paint.setTextSize(size);
			addItem(type, itemNo, position, paint, size, colorIndex, null, text);
		}

		public void addItem(String type, int itemNo, Position position, Paint paint, int size, int colorIndex, String shape, String text) {
			LinkedHashMap<Position, DisplayData> map = null;
			int address = -1;

			if (MediaListActivity.MEDIA_TYPE_FG_IMAGE.equals(type)) {
				map = fgMap;
				address = ControlTable.CT_DISPLAY_FG_ITEM;
			} else if (ShapeListActivity.SHAPE_TYPE.equals(type)) {
				map = shapeMap;
				address = ControlTable.CT_DISPLAY_SHAPE_ITEM;
			} else if (TextListActivity.TEXT_TYPE.equals(type)) {
				map = textMap;
				address = ControlTable.CT_DISPLAY_TEXT_ITEM;
			} else if (TextListActivity.NUMBER_TYPE.equals(type)) {
				map = numberMap;
				address = ControlTable.CT_DISPLAY_NUMBER_ITEM;
			}

			if (map == null) {
				return;
			}

			if (mapContainsKey(map, position)) {
				// 해당 좌표 또는 역역에 아이템이 있으면 삭제
				mSmartHandler.resetValue(address++);
				mSmartHandler.resetValue(address++);
				mSmartHandler.resetValue(address++);
				mSmartHandler.resetValue(address++);

//					map.remove(pos);
				mapRemove(map, position);

				address -= 4;
			} else {
				if (position.pos == 0
						&& position.point.x == 0 && position.point.y == 0) { // delete item
					if (itemNo == 0) {
						// 영역이 0 이고 아이템이 0 이면 모두 삭제
						mSmartHandler.resetValue(address++);
						mSmartHandler.resetValue(address++);
						mSmartHandler.resetValue(address++);
						mSmartHandler.resetValue(address++);

						map.clear();
//						Log.i("ROBOTIS", "############## map.clear()");
					}
				}
			}

			if ((position.pos == 0 && position.point.x > 0 && position.point.y > 0) ||
					(position.pos > 0)) {
				if (TextListActivity.NUMBER_TYPE.equals(type)) {
					if (size > 0) {
						mSmartHandler.setValue(address++, position.pos);
						mSmartHandler.setValue(address++, itemNo);
						mSmartHandler.setValue(address++, size);
						mSmartHandler.setValue(address++, colorIndex);

						map.put(position, new DisplayData(itemNo, position, paint, size, colorIndex, null, shape, text));
					}
				} else {
					if (itemNo > 0) {
						mSmartHandler.setValue(address++, position.pos);
						mSmartHandler.setValue(address++, itemNo);
						mSmartHandler.setValue(address++, size);
						mSmartHandler.setValue(address++, colorIndex);

						if (MediaListActivity.MEDIA_TYPE_FG_IMAGE.equals(type)) {
							MediaRowModel meidaRowModel = getMediaModel(itemNo, mFgList);
							map.put(position, new DisplayData(itemNo, position, paint, size, colorIndex, meidaRowModel.bitmap, shape, text));
						} else {
							map.put(position, new DisplayData(itemNo, position, paint, size, colorIndex, null, shape, text));
						}
					}
				}
			}
		}

		public boolean mapContainsKey(LinkedHashMap<Position, DisplayData> map, Position position) {
			Set<Position> set = map.keySet();
			Iterator<Position> iter = set.iterator();
			while (iter.hasNext()) {
				DisplayData data = map.get((Position)iter.next());
				if (data == null) {
					continue;
				}

				if (position.pos > 0) {
					if (data.position.pos == position.pos) {
						return true;
					}
				} else if (position.pos == 0) {
					if (data.position.point.x == position.point.x && data.position.point.y == position.point.y) {
						return true;
					}
				}
			}
			return false;
		}

		public void mapRemove(LinkedHashMap<Position, DisplayData> map, Position position) {
			for (Iterator <Map.Entry<Position, DisplayData>> iterator = map.entrySet().iterator(); iterator.hasNext();) {
				Map.Entry<Position, DisplayData> entry = iterator.next();

				DisplayData data = entry.getValue();
				if (data == null) {
					continue;
				}

//				Log.i("ROBOTIS", "### ================================== " + data.itemNo + " : " + position.pos + " / " + position.point.x + " / " + position.point.y + " : " + data.position.pos + " / " + data.position.point.x + " / " + data.position.point.y);
				if (position.pos > 0) {
					if (data.position.pos == position.pos) {
						iterator.remove();
					}
				} else if (position.pos == 0) {
					if (data.position.point.x == position.point.x && data.position.point.y == position.point.y) {
						iterator.remove();
					}
				}
			}
		}

		boolean mExpanded = false;
		long mPrevTime = Calendar.getInstance().getTimeInMillis();

		@Override
		protected void onDraw(Canvas canvas) {
			super.onDraw(canvas);

			if (mBackgroundBitmap != null) {
				canvas.drawBitmap(mBackgroundBitmap, null, new Rect(0, 0, mScreenWidth, mScreenHeight), null);
//				Log.i("ROBOTIS", "*** size : " + mScreenWidth + " / " + mScreenHeight + " : " + mBackgroundBitmap.getWidth() + " / " + mBackgroundBitmap.getHeight());
			}

			if (mCustomBitmap != null) { // Dr.R 얼굴 때문에...
				if (mBackgroundItemNo >= 49) {
//					Matrix matrix = new Matrix();
//					matrix.setRotate(90);
//					mCustomBitmap = Bitmap.createBitmap(mCustomBitmap, 0, 0, mScreenWidth, mScreenHeight, matrix, true);

					if (mExpanded) {
						canvas.drawBitmap(mCustomBitmap, null, new Rect(0, 0, mScreenWidth, mScreenHeight), null);
					} else {
						int wOffset = mScreenWidth / 50;
						int hOffset = mScreenHeight / 50;
						canvas.drawBitmap(mCustomBitmap,  null, new Rect(wOffset, hOffset, mScreenWidth - wOffset, mScreenHeight - hOffset), null);
					}

					if (Calendar.getInstance().getTimeInMillis() - mPrevTime > 1000) {
						mExpanded = !mExpanded;
						mPrevTime = Calendar.getInstance().getTimeInMillis();
					}
				}
			}

			if (!shapeMap.isEmpty()) {
				try {
//					for (int index = ControlTable.MAX_SYSTEM_NUMBER; index >= 1; index--) {
//						DisplayData data = shapeMap.get(index);

					// 순서 대로 받아오기 위해서 for 대신 while 로 변경
					LinkedHashMap<Position, DisplayData> shapeMapTemp = (LinkedHashMap<Position, DisplayData>) shapeMap.clone();

					Set<Position> set = shapeMapTemp.keySet();
					Iterator<Position> iter = set.iterator();
					while (iter.hasNext()) {
						DisplayData data = shapeMapTemp.get((Position)iter.next());
						if (data == null) {
							continue;
						}

						if (ShapeListActivity.SHAPE_TYPE_CIRCLE.equals(data.shape)) {// ��׸���
							canvas.drawCircle(data.position.point.x, data.position.point.y, data.size, data.paint);

						} else if (ShapeListActivity.SHAPE_TYPE_RECTANGLE.equals(data.shape)) {// �簢
							canvas.drawRect(data.position.point.x - data.size, data.position.point.y - data.size, data.position.point.x + data.size, data.position.point.y + data.size, data.paint);

						} else if (ShapeListActivity.SHAPE_TYPE_TRIANGLE.equals(data.shape)) {// �ﰢ
							int verticesColors[] = {
									ControlTable.COLORS.getValue(data.colorIndex), ControlTable.COLORS.getValue(data.colorIndex), ControlTable.COLORS.getValue(data.colorIndex),
									0xFF000000, 0xFF000000, 0xFF000000
							};

							float verts[] = {
									data.position.point.x - data.size, data.position.point.y + data.size/2,
									data.position.point.x + data.size, data.position.point.y + data.size/2,
									data.position.point.x, data.position.point.y - data.size
							};
							canvas.drawVertices(Canvas.VertexMode.TRIANGLES,
									verts.length,
									verts,
									0,
									null,
									0,
									verticesColors,
									0,
									null,
									0,
									0,
									data.paint);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

//			long now = android.os.SystemClock.uptimeMillis();

			if (!fgMap.isEmpty()) {
				try {
					// 순서 대로 받아오기 위해서 for 대신 while 로 변경
					LinkedHashMap<Position, DisplayData> fgMapTemp = (LinkedHashMap<Position, DisplayData>) fgMap.clone();

					Set<Position> set = fgMapTemp.keySet();
					Iterator<Position> iter = set.iterator();
					while (iter.hasNext()) {
						DisplayData data = fgMapTemp.get((Position)iter.next());

//					for (Iterator <Map.Entry<Position, DisplayData>> iterator = map.entrySet().iterator(); iterator.hasNext();) {
//						Map.Entry<Position, DisplayData> entry = iterator.next();
//						DisplayData data = entry.getValue();

						if (data == null) {
							continue;
						}

//						if (data.gifMovie != null) {
//							int dur = data.gifMovie.duration();
//							if (dur == 0) {
//								dur = 1000;
//							}
//
//							int relTime = (int)((now - data.mMovieStart) % dur);
//
//							float scaleX = data.bitmap.getWidth() / data.gifMovie.width();
//							float scaleY = data.bitmap.getHeight() / data.gifMovie.height();
//
//							float canvasWidth = canvas.getWidth();
//							float canvasHeight = canvas.getHeight();
//
//							canvas.scale(scaleX, scaleY);
//							data.gifMovie.setTime(relTime);
//							data.gifMovie.draw(canvas, data.position.point.x, data.position.point.y);
//						} else {
						Rect bitmapRect = null;
						if (1 <= data.size && data.size <= 10) {
							int rate = data.size;

							bitmapRect = new Rect(
									(int) (data.position.point.x - (data.bitmap.getWidth() / 2) * rate),
									(int) (data.position.point.y - (data.bitmap.getHeight() / 2) * rate),
									(int) (data.position.point.x + (data.bitmap.getWidth() / 2) * rate),
									(int) (data.position.point.y + (data.bitmap.getHeight() / 2) * rate));
						} else if (11 <= data.size && data.size <= 20) {
							int rate = data.size - 10;

							bitmapRect = new Rect(
									(int) (data.position.point.x - (data.bitmap.getWidth() / 2) / rate),
									(int) (data.position.point.y - (data.bitmap.getHeight() / 2) / rate),
									(int) (data.position.point.x + (data.bitmap.getWidth() / 2) / rate),
									(int) (data.position.point.y + (data.bitmap.getHeight() / 2) / rate));
						} else {
							bitmapRect = new Rect(
									(int) (data.position.point.x - data.bitmap.getWidth() / 2),
									(int) (data.position.point.y - data.bitmap.getHeight() / 2),
									(int) (data.position.point.x + data.bitmap.getWidth() / 2),
									(int) (data.position.point.y + data.bitmap.getHeight() / 2));
						}
						canvas.drawBitmap(data.bitmap, null, bitmapRect, null);
						Log.i("ROBOTIS", "+++ data " + data.itemNo + " / " + data.bitmap + " / " + bitmapRect + " / " + data.position.point.x + " / " + data.position.point.y + " / " + data.bitmap.getWidth() + " / " + data.bitmap.getHeight() + " / " + data.size);

						data = null;
						bitmapRect = null;
					}
//					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			if (mFgAuto != null && (CameraDataView.mFaceDirection >= 7 && CameraDataView.mFaceDirection <= 13)) {
//				PointF rateItemImage = CameraDataView.calculateInSampleSize(mFgAuto, CameraDataView.mEyesDistance, CameraDataView.mEyesDistance);
				PointF rateItemImage = CameraDataView.calculateInSampleSize(mFgAuto, CameraDataView.mFaceWidth, CameraDataView.mFaceHeight);
				Rect bitmapRect = new Rect(
						(int)(CameraDataView.mObjMidPoint.x - mFgAuto.getWidth() / 2 * rateItemImage.x),
						(int)(CameraDataView.mObjMidPoint.y - mFgAuto.getHeight() / 2 * rateItemImage.x),
						(int)(CameraDataView.mObjMidPoint.x + mFgAuto.getWidth() / 2 * rateItemImage.x),
						(int)(CameraDataView.mObjMidPoint.y + mFgAuto.getHeight() / 2 * rateItemImage.x));

				if (CameraDataView.mObjMidPoint.x > 0 && CameraDataView.mObjMidPoint.y > 0) {
					if (mFgAuto != null && !mFgAuto.isRecycled()) {
						canvas.drawBitmap(mFgAuto, null, bitmapRect, null);
					}
				}
			}

			if (!textMap.isEmpty()) {
				try {
					// 순서 대로 받아오기 위해서 for 대신 while 로 변경
					LinkedHashMap<Position, DisplayData> textMapTemp = (LinkedHashMap<Position, DisplayData>) textMap.clone();

					Set<Position> set = textMapTemp.keySet();
					Iterator<Position> iter = set.iterator();
					while (iter.hasNext()) {
						DisplayData data = textMapTemp.get((Position)iter.next());
						if (data == null) {
							continue;
						}

						// �ؽ�Ʈ ���
						float textWidth = 0;
						float textHeight = 0;
						float[] widths = new float[data.text.length()];

						Rect rect = new Rect();
						data.paint.getTextBounds(data.text, 0, data.text.length(), rect);
						data.paint.getTextWidths(data.text, widths);
						for (float width : widths) {
							textWidth += width;
						}
//						textWidth = rect.right - rect.left;
						textHeight = Math.abs(rect.bottom + rect.top);

						canvas.drawText(data.text, data.position.point.x - textWidth/2, data.position.point.y + textHeight/2, data.paint);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			if (!numberMap.isEmpty()) {
				try {
					// 순서 대로 받아오기 위해서 for 대신 while 로 변경
					LinkedHashMap<Position, DisplayData> numberMapTemp = (LinkedHashMap<Position, DisplayData>) numberMap.clone();

					Set<Position> set = numberMapTemp.keySet();
					Iterator<Position> iter = set.iterator();
					while (iter.hasNext()) {
						DisplayData data = numberMapTemp.get((Position)iter.next());
						if (data == null) {
							continue;
						}
						// ���� ���
						float textWidth = 0;
						float textHeight = 0;
						float[] widths = new float[data.text.length()];

						Rect rect = new Rect();
						data.paint.getTextBounds(data.text, 0, data.text.length(), rect);
						data.paint.getTextWidths(data.text, widths);
						for (float width : widths) {
							textWidth += width;
						}
//						textWidth = rect.right - rect.left;
						textHeight = Math.abs(rect.bottom + rect.top);

						canvas.drawText(data.text, data.position.point.x - textWidth/2, data.position.point.y + textHeight/2, data.paint);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			String debugContext = "";
			if (isShowDebugView()) {
				for (int index = 0; index < mBitSet.length(); index++) {
					if (mBitSet.get(index)) {
						switch (index) {
							case 0:
								debugContext += String.format(getString(R.string.debug_vision),
										CameraDataView.mDetectedArea, CameraDataView.mDetectedColorIndex);
								break;
							case 1:
								debugContext += String.format(getString(R.string.debug_sensor_shake),
										mSmartHandler.getData(ControlTable.CT_SENSOR_SHAKE).currentValue);
								break;
							case 2:
								debugContext += String.format(getString(R.string.debug_sensor_slope),
										mSmartHandler.getData(ControlTable.CT_SENSOR_SLOPE_U).currentValue,
										mSmartHandler.getData(ControlTable.CT_SENSOR_SLOPE_D).currentValue,
										mSmartHandler.getData(ControlTable.CT_SENSOR_SLOPE_R).currentValue,
										mSmartHandler.getData(ControlTable.CT_SENSOR_SLOPE_L).currentValue);
								break;
							case 3:
								debugContext += String.format(getString(R.string.debug_sensor_light),
										mSmartHandler.getData(ControlTable.CT_SENSOR_LIGHT).currentValue);
								break;
							case 4:
								debugContext += String.format(getString(R.string.debug_sensor_magnetic_field),
										mSmartHandler.getData(ControlTable.CT_SENSOR_MAGNETIC_FIELD).currentValue);
								break;
							case 5:
								debugContext += String.format(getString(R.string.debug_sensor_orientation),
										mSmartHandler.getData(ControlTable.CT_SENSOR_ORIENTATION).currentValue);
								break;
							case 6:
								debugContext += String.format(getString(R.string.debug_sensor_decibel),
										mSmartHandler.getData(ControlTable.CT_SENSOR_DECIBEL).currentValue);
								break;
							case 7:
								debugContext += String.format(getString(R.string.debug_touch_area),
										mSmartHandler.getData(ControlTable.CT_TOUCH_AREA_1).currentValue,
										mSmartHandler.getData(ControlTable.CT_TOUCH_AREA_2).currentValue);
								break;
							case 8:
								debugContext += String.format(getString(R.string.debug_voice_input),
										mSmartHandler.getData(ControlTable.CT_VOICE_INPUT_RESULT).currentValue);
								break;
							case 9:
								debugContext += String.format(getString(R.string.debug_sms),
										mSmartHandler.getData(ControlTable.CT_SMS_NUMBER).currentValue,
										mSmartHandler.getData(ControlTable.CT_SMS_CONTEXT).currentValue);
								break;
							case 10:
								debugContext += String.format(getString(R.string.debug_status_bar),
										mSmartHandler.getData(ControlTable.CT_STATUSBAR_CONTEXT).currentValue);
								break;
							default:
								break;
						}
					}
				}
			}
			mDebugView.setText(debugContext);
//			mDebugView.setText("" + Smart.tempCount);

			if (!mPrintValuePrev.equals(mPrintValue)) {
				mPrintView.setText(mPrintValue);
				mPrintValuePrev = mPrintValue;

				if (mCanScroll) {
					mPrintScrollView.fullScroll(ScrollView.FOCUS_DOWN);
				}
			}

			this.invalidate();
		}
	}

	final int RESET_DELAY = 100;
	Handler mTouchHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			switch (msg.what) {
				case MotionEvent.ACTION_UP: {
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_AREA_1);
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_X_1);
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_Y_1);
					break;
				}
				case MotionEvent.ACTION_POINTER_UP: {
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_AREA_2);
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_X_2);
					mSmartHandler.resetValue(ControlTable.CT_TOUCH_Y_2);
					break;
				}
			}
			super.handleMessage(msg);
		}
	};

	@Override
	public boolean onTouch(View v, MotionEvent ev) {
		mCanScroll = false;

		final int action = MotionEventCompat.getActionMasked(ev);
		switch (action) {
			case MotionEvent.ACTION_DOWN: {
				final int pointerIndex = MotionEventCompat.getActionIndex(ev);
				mSmartHandler.setValue(ControlTable.CT_TOUCH_AREA_1, getAreaFromPoint(new PointF(MotionEventCompat.getX(ev, pointerIndex), MotionEventCompat.getY(ev, pointerIndex))));
				mSmartHandler.setValue(ControlTable.CT_TOUCH_X_1, (int) MotionEventCompat.getX(ev, pointerIndex));
				mSmartHandler.setValue(ControlTable.CT_TOUCH_Y_1, (int) MotionEventCompat.getY(ev, pointerIndex));
				mTouchHandler.removeMessages(MotionEvent.ACTION_UP);
				break;
			}

			case MotionEvent.ACTION_POINTER_DOWN: {
				final int pointerIndex = MotionEventCompat.getActionIndex(ev);
				mSmartHandler.setValue(ControlTable.CT_TOUCH_AREA_2, getAreaFromPoint(new PointF(MotionEventCompat.getX(ev, pointerIndex), MotionEventCompat.getY(ev, pointerIndex))));
				mSmartHandler.setValue(ControlTable.CT_TOUCH_X_2, (int) MotionEventCompat.getX(ev, pointerIndex));
				mSmartHandler.setValue(ControlTable.CT_TOUCH_Y_2, (int) MotionEventCompat.getY(ev, pointerIndex));
				mTouchHandler.removeMessages(MotionEvent.ACTION_POINTER_UP);
				break;
			}

			case MotionEvent.ACTION_MOVE: {
				if (ev.getPointerCount() == 1) {
					mSmartHandler.setValue(ControlTable.CT_TOUCH_AREA_1, getAreaFromPoint(new PointF(MotionEventCompat.getX(ev, 0), MotionEventCompat.getY(ev, 0))));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_X_1, (int) MotionEventCompat.getX(ev, 0));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_Y_1, (int) MotionEventCompat.getY(ev, 0));
//	    		mSmart.resetValue(ControlTable.CT_TOUCH_AREA_2);
					mTouchHandler.removeMessages(MotionEvent.ACTION_UP);
					mTouchHandler.sendEmptyMessageDelayed(MotionEvent.ACTION_POINTER_UP, RESET_DELAY);
				} else if (ev.getPointerCount() > 1) {
					mSmartHandler.setValue(ControlTable.CT_TOUCH_AREA_1, getAreaFromPoint(new PointF(MotionEventCompat.getX(ev, 0), MotionEventCompat.getY(ev, 0))));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_AREA_2, getAreaFromPoint(new PointF(MotionEventCompat.getX(ev, 1), MotionEventCompat.getY(ev, 1))));

					mSmartHandler.setValue(ControlTable.CT_TOUCH_X_1, (int) MotionEventCompat.getX(ev, 0));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_Y_1, (int) MotionEventCompat.getY(ev, 0));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_X_2, (int) MotionEventCompat.getX(ev, 1));
					mSmartHandler.setValue(ControlTable.CT_TOUCH_Y_2, (int) MotionEventCompat.getY(ev, 1));

					mTouchHandler.removeMessages(MotionEvent.ACTION_UP);
					mTouchHandler.removeMessages(MotionEvent.ACTION_POINTER_UP);
				}
				break;
			}

			case MotionEvent.ACTION_CANCEL:
			case MotionEvent.ACTION_UP: {
//	        mSmart.resetValue(ControlTable.CT_TOUCH_AREA_1);
				mTouchHandler.sendEmptyMessageDelayed(MotionEvent.ACTION_UP, RESET_DELAY);
				mCanScroll = true;
				break;
			}

			case MotionEvent.ACTION_POINTER_UP: {
//	        mSmart.resetValue(ControlTable.CT_TOUCH_AREA_2);
				mTouchHandler.sendEmptyMessageDelayed(MotionEvent.ACTION_POINTER_UP, RESET_DELAY);
				break;
			}
		}

		mPrintScrollView.dispatchTouchEvent(ev);

		return true;
	}

	private String getNumberOnly(String phoneNumber) {
		String numberOnly = "";

		if (phoneNumber != null) {
			for (int indexA = 0; indexA < phoneNumber.length(); indexA++) {
				try {
					if (Character.isDigit(phoneNumber.charAt(indexA))) {
						numberOnly += phoneNumber.charAt(indexA);
					}
				} catch (Exception e) {
				}
			}
		}
		return numberOnly;
	}

	private long mLastTime;
	private float[] mSpeeds = new float[5];
	private float mSpeed;
	private float mLastX;
	private float mLastY;
	private float mLastZ;

	private int count = 0;

	float[] mGravity;
	float[] mGeomagnetic;

	@Override
	public void onSensorChanged(SensorEvent event) {
		// <kigate> clone �� ������� ������ ���� ������ ����ϴ� ��� ���ο��� ������ ��ħ
		float[] valuesClone = event.values.clone();

		// ��鸲
		if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
			long currentTime = System.currentTimeMillis();
			long gabOfTime = (currentTime - mLastTime);

			float x, y, z;

			if (gabOfTime > 50) {
				mLastTime = currentTime;

				count++;
				if (count >= mSpeeds.length) {
					count = 0;
				}

				x = valuesClone[SensorManager.DATA_X];
				y = valuesClone[SensorManager.DATA_Y];
				z = valuesClone[SensorManager.DATA_Z];

				mSpeeds[count] = Math.round(Math.abs(x + y + z - mLastX - mLastY - mLastZ) /
						gabOfTime * 500);

				mLastX = valuesClone[SensorManager.DATA_X];
				mLastY = valuesClone[SensorManager.DATA_Y];
				mLastZ = valuesClone[SensorManager.DATA_Z];

				mSpeed = 0;
				for (int index = 0; index < mSpeeds.length; index++) {
					mSpeed = mSpeed + mSpeeds[index];
				}
				mSpeed = mSpeed / mSpeeds.length;
				if (mSpeed > 255) mSpeed = 255;

				mSmartHandler.setValue(ControlTable.CT_SENSOR_SHAKE, Math.round(mSpeed));
			}
		}

		// ���� & ����
		if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER)
			mGravity = valuesClone;
		if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD)
			mGeomagnetic = valuesClone;
		if (mGravity != null && mGeomagnetic != null) {
			float R[] = new float[9];
			float I[] = new float[9];
			boolean success = SensorManager.getRotationMatrix(R, I, mGravity,
					mGeomagnetic);
			if (success) {
				float orientation[] = new float[3];

				SensorManager.getOrientation(R, orientation);
				float lrVal = orientation[1]; // X / pitch
				float udVal = orientation[2]; // Y / roll
				float orientationVal = orientation[0];

				lrVal = (float) ((lrVal)*(180.0f/Math.PI));
				udVal = (float) ((udVal)*(180.0f/Math.PI));

				// ����
				switch (getWindowManager().getDefaultDisplay().getRotation()) {
					case Surface.ROTATION_0:
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_U, Math.round(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_D, Math.round(((int) lrVal > 0) ? (int) lrVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_L, Math.round(((int) udVal > 0) ? (int) udVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_R, Math.round(((int) udVal < 0) ? (int) udVal * -1 : 0));
						break;
					case Surface.ROTATION_90:
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_U, Math.round(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_D, Math.round(((int) udVal > 0) ? (int) udVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_L, Math.round(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_R, Math.round(((int) lrVal > 0) ? (int) lrVal : 0));
						break;
					case Surface.ROTATION_180:
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_U, Math.round(((int) lrVal > 0) ? (int) lrVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_D, Math.round(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_L, Math.round(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_R, Math.round(((int) udVal > 0) ? (int) udVal : 0));
						break;
					case Surface.ROTATION_270:
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_U, Math.round(((int) udVal > 0) ? (int) udVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_D, Math.round(((int) udVal < 0) ? (int) udVal * -1 : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_L, Math.round(((int) lrVal > 0) ? (int) lrVal : 0));
						mSmartHandler.setValue(ControlTable.CT_SENSOR_SLOPE_R, Math.round(((int) lrVal < 0) ? (int) lrVal * -1 : 0));
						break;
				}

				// ����
				orientationVal = (float) ((orientationVal)*(180.0f/Math.PI));
				if (orientationVal < 0) {
					orientationVal = 360 + orientationVal;
				}

				mSmartHandler.setValue(ControlTable.CT_SENSOR_ORIENTATION, Math.round(orientationVal));
			}
		}

		// ����
		if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
			mSmartHandler.setValue(ControlTable.CT_SENSOR_LIGHT, Math.round(valuesClone[0]));
		}

		// �ڱ���
		if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
			double value = Math.sqrt(Math.pow(valuesClone[0], 2) + Math.pow(valuesClone[1], 2)
					+ Math.pow(valuesClone[2], 2));
			mSmartHandler.setValue(ControlTable.CT_SENSOR_MAGNETIC_FIELD, (int) Math.round(value));
		}
	}

	@Override
	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}

	private int mSampleRate = 8000; // The audio sampling rate to use.
	private int mAudioSource = MediaRecorder.AudioSource.VOICE_RECOGNITION;  // The audio source to use.

	double mRmsSmoothed; // Temporally filtered version of RMS.
	double mAlpha = 0.9; // Coefficient of IIR smoothing filter for RMS.
	double mGain = 2500.0 / Math.pow(10.0, 90.0 / 20.0);
	double mRmsdB;

	@Override
	public void processAudioFrame(short[] audioFrame) {
		// Compute the RMS value. (Note that this does not remove DC).
		double rms = 0;
		for (int i = 0; i < audioFrame.length; i++) {
			rms += audioFrame[i] * audioFrame[i];
		}
		rms = Math.sqrt(rms / audioFrame.length);

		if (rms > 0) {
			// Compute a smoothed version for less flickering of the display.
			mRmsSmoothed = mRmsSmoothed * mAlpha + (1 - mAlpha) * rms;
			mRmsdB = 20.0 * Math.log10(mGain * mRmsSmoothed);
		} else {
			mRmsdB = -20;
		}

		if (mSmartHandler.getData(ControlTable.CT_SENSOR_DECIBEL).currentValue == 0 && mRmsdB == -20) {
			return;
		}

		mSmartHandler.setValue(ControlTable.CT_SENSOR_DECIBEL, (int) Math.round(20 + mRmsdB));
	}

	private Point[] getCenterPositionsByArea() {
		Point[] positions = new Point[ControlTable.GRID_SIZE];
		int width = mScreenWidth / positions.length;
		int height = mScreenHeight / positions.length;

//		Log.i("ROBOTIS", "### getCenterPositionsByArea : " + mScreenWidth + " / " + mScreenHeight);

		// �� ��ġ�� x, y �߽��� ���
		for (int index = 0; index < positions.length; index++) {
			positions[index] = new Point();
			positions[index].x = (width * (index)) + (width / 2);
			positions[index].y = (height * (index)) + (height / 2);
		}

		return positions;
	}

	private Point getCenterPositionFromArea(int pos) {
//		Log.i("ROBOTIS", "### getCenterPositionFromArea : " + pos);
		if (pos == ControlTable.MAX_SYSTEM_NUMBER) {
			return new Point(ControlTable.MAX_SYSTEM_NUMBER,ControlTable.MAX_SYSTEM_NUMBER);
		}

		Point[] positions = getCenterPositionsByArea();
		int yPos = (pos - 1) / ControlTable.GRID_SIZE;
		int xPos = (pos - 1) % ControlTable.GRID_SIZE;

		return new Point(positions[xPos].x, positions[yPos].y);
	}

	private int getAreaFromPoint(PointF point) {
		int width = mScreenWidth;
		int height = mScreenHeight;

		int yPos = (int) ((point.y) / (height / ControlTable.GRID_SIZE)) * ControlTable.GRID_SIZE;
		int xPos = (int) ((point.x) / (width / ControlTable.GRID_SIZE)) + 1;

		return xPos + yPos;
	}

	private class ProcessGmailTask extends AsyncTask<String, Void, Void>
	{
		@Override
		protected Void doInBackground(String... params)
		{
			try {
				mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_ING);
				SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
				Mail m = new Mail(Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null)) + Mail.GMAIL_ADDRESS, Mail.decode(pref.getString(Mail.PREF_PASSWORD, null)));
				String to = Mail.decode(pref.getString(Mail.PREF_TO, null));
				if (to == null || to.length() < 1) {
					to = Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null));
				}
				String[] toArr = {to + Mail.GMAIL_ADDRESS};
				m.setTo(toArr);
				m.setFrom(Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null)) + Mail.GMAIL_ADDRESS);
				m.setSubject(getString(R.string.send_gmail_title));
				m.setBody(getString(R.string.send_gmail_body));
				if (params != null && params[0] != null) {
					if (params[1] == null) {
						m.addAttachment(params[0], params[0]);
					} else {
						m.addAttachment(params[0], params[1]);
					}
				}
				if (m.send()) {
					mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_OK);
				} else {
					mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_NONE);
					mGmailAttachedFilePath = "";
				}
			} catch (Exception e) {
				mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_ERROR);
				mGmailAttachedFilePath = "";
				e.printStackTrace();
			}
			return null;
		}

		@Override
		protected void onPostExecute(Void result) {
			try {
				mProcessGmailTaskList.remove(mProcessGmailTaskList.indexOf(this));
			} catch (Exception e) {
				e.printStackTrace();
			}
			super.onPostExecute(result);
		}
	}

	@Override
	public boolean handleMessage(Message msg)
	{
//		if (msg.getTarget() == mDeviceWriteHandlerMain || msg.getTarget() == mDeviceWriteHandlerLooper) {
//			handleWriteInstruction((int[]) msg.obj);
//		} else if (msg.getTarget() == mDeviceReadHandlerMain || msg.getTarget() == mDeviceWriteHandlerLooper) {
//			handleReadInstruction((int[]) msg.obj);
//		} else
		if (msg.getTarget() == mGmailHandler) {
			switch (msg.what)
			{
				case Mail.MAIL_STATUS_ING:
					if (isShowDebugView()) {
						Toast.makeText(getApplicationContext(), R.string.send_gmail_ing, Toast.LENGTH_SHORT).show();
					}
					break;
				case Mail.MAIL_STATUS_ERROR:
					if (isShowDebugView()) {
						Toast.makeText(getApplicationContext(), R.string.send_gmail_error, Toast.LENGTH_SHORT).show();
					}
					break;
				case Mail.MAIL_STATUS_OK:
					if (isShowDebugView()) {
						Toast.makeText(getApplicationContext(), R.string.send_gmail_ok, Toast.LENGTH_SHORT).show();
					}
					break;
				case Mail.MAIL_STATUS_NONE:
					break;
			}

			mSmartHandler.setValue(ControlTable.CT_SEND_GMAIL, msg.what);
			return true;
		}
		return false;
	}

	private boolean isShowDebugView() {
		if (mSmartHandler.getData(ControlTable.CT_DEBUG).currentValue == 0 &&
				mSmartHandler.getData(ControlTable.CT_DEBUG_EXP_1).currentValue == 0 &&
				mSmartHandler.getData(ControlTable.CT_DEBUG_EXP_2).currentValue == 0 &&
				mSmartHandler.getData(ControlTable.CT_DEBUG_EXP_3).currentValue == 0) {
			return false;
		}
		return true;
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == DeviceListActivity.REQ_CODE) {
//
		}
		super.onActivityResult(requestCode, resultCode, data);
	}

	public boolean isNavigationBar() {
		int id = getResources().getIdentifier("config_showNavigationBar", "bool", "android");
		return id > 0 && getResources().getBoolean(id);
	}

	public boolean doAutoConnection(boolean showDialog) {
		String deviceAddress = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
		if (!((ApplicationROBOTIS) getApplicationContext()).mConnected && deviceAddress != null) {
			try {
				if (showDialog)
					sendBroadcast(new Intent(ACTION_ACL_READY));

				SmartConnection.getInstance(this).connectToAccessory(deviceAddress);
				return true;
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return false;
	}
}