package com.robotis.smart;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.core.view.GravityCompat;
import androidx.viewpager.widget.ViewPager;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.smart.data.ProjectInfo;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.Dir;
import com.robotis.smart.util.FtpUtil;
import com.robotis.smart.util.ZipResourceFileCustom;
import com.robotis.smart.util.ZipResourceFileCustom.ZipEntryRO;
import com.robotis.ui.connection.DeviceListActivity;
import com.robotis.viewpagerindicator.TabPageIndicator;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.sauronsoftware.ftp4j.FTPClient;
import it.sauronsoftware.ftp4j.FTPException;
import it.sauronsoftware.ftp4j.FTPFile;
import it.sauronsoftware.ftp4j.FTPIllegalReplyException;

import static android.preference.PreferenceManager.getDefaultSharedPreferences;
import static android.view.MenuItem.SHOW_AS_ACTION_ALWAYS;
import static com.robotis.smart.R.menu.item;
import static com.robotis.smart.RPiSettingActivity.PREF_UPDATE_CHECKED_DATE_OF_SERVER;
import static com.robotis.smart.SmartConnection.ACTION_ACL_READY;
import static com.robotis.smart.util.FtpUtil.downloadFile;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
	public static final boolean BT_OUT = true; // BT 연결버튼을 밖에서 처리하는 경우. 이전버전과 분류하여 코딩하기 위해 사용.

	public static int screenWidth = 0;

	public static String PREF_TITLEBAR_HEIGHT = "titlebarHeight";
	public static String PREF_NAVIGATIONBAR_HEIGHT = "navigationbarHeight";
	public static String PREF_SCREEN_WIDTH = "screenWidth";
	public static String PREF_SCREEN_HEIGHT = "screenHeight";

	public static String PREF_UPDATE_TEST = "updateTest";
	public static String UPDATE_TEST = "update test";
	public static boolean DEVELOPER_TEST = false;

	int mScreenWidth = 0;
	int mScreenHeight = 0;

	public static int TITLEBAR_HEIGHT_VALUE = 35;

	public static final String PREF_UPDATE_DATE_NOTICE = "PREF_UPDATE_DATE_NOTICE";
//	final String PREF_UPDATE_DATE_ = "PREF_UPDATE_DATE_";

	final String SERVER_ROOT_DIR = "R+SmartU";
	final String SERVER_UPDATE_DIR = "R+SmartU/Update";
	final String PRODUCTS_FILE = "products.txt";
	final String NOTICE_FILE = "notice.txt";
	public static final String EXAMPLES_FILE = "examples.txt";
	public static final String VERSION_PROJECT_FILE = "version.txt";
	public static final String OC_VALUE_FILE = "ocvalue.txt";
//	public static final String OC_VALUE_FILE = "Smart_OC.txt";

	//	NavigationView mNavigationView;
	Handler mHandler;
	boolean mHasException = true;

	ImageView mImageView;

	SharedPreferences mPref;
	private boolean mIsBackKeyPressed = false;

	private FragmentAdapter mAdapter;
	ViewPager mViewPager;
	TabPageIndicator mIndicator;
	LinearLayout mIndicatorRoot;

	ArrayList<FragmentLevel> mFragmentLevels;
	FragmentLevelCustom mFragmentLevelCustom;
	FloatingActionButton mFab;

	ArrayList<ServerData> mProductResourceToUpdate = new ArrayList<>();
	ArrayList<ServerData> mUpdateProductDateList = new ArrayList<>();

	final String FTP_ADDRESS = "xxxxxx";
	final String FTP_FIRST = "xxxxxx";
	final String FTP_SECOND = "xxxxxx";
	boolean mUseFtp = false;

	final int NOTICE_VERSION = -1; // change version when notice_context is updated
	private boolean mVersionUpdated = false;

	private BroadcastReceiver mBluetoothReceiver;
	public int mActivityToRun;
	private MaterialStyledDialog mBTconnectionDialog;

	private boolean isFirst = true;

	private Handler mHandlerToRun = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			Log.i("ROBOTIS", "### mHandlerToRun : " + msg.what);
			if (mBTconnectionDialog.isShowingCustom()) {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						mBTconnectionDialog.dismiss();
					}
				});
			}

			if (msg.what == 1) {
				Intent intentToRun = new Intent(getApplicationContext(), SmartMaxActivity.class);
				intentToRun.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
				startActivity(intentToRun);
			} else if (msg.what == 2) {
				Intent intentToRun = new Intent(getApplicationContext(), RPiSettingActivity.class);
				startActivity(intentToRun);
			}
		}
	};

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

	Dynamixel mDxl;

	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		mHandler = new Handler();

		mBTconnectionDialog = new MaterialStyledDialog.Builder(HomeActivity.this)
				.setTitle(R.string.notice)
				.setDescription(getString(R.string.connecting))
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(false)
				.setPositiveText("Close")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						mBTconnectionDialog.dismiss();
					}
				})
				.build();

		Display display = getWindowManager().getDefaultDisplay();
		Point size = new Point();
		display.getSize(size);
		screenWidth = size.x;

		setContentView(R.layout.home_activity_layout);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
//		actionBar.setDisplayHomeAsUpEnabled(true);

		mIndicatorRoot = (LinearLayout) findViewById(R.id.indicatorRoot);
		mImageView = (ImageView) findViewById(R.id.lodingPage);

		DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
//		ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
//				this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
//		drawer.setDrawerListener(toggle);
//		toggle.syncState();

//		mNavigationView = (NavigationView) findViewById(R.id.nav_view);
//		mNavigationView.setVisibility(View.GONE);
//		mNavigationView.setNavigationItemSelectedListener(this);
//		mNavigationView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
//			@Override
//			public void onViewAttachedToWindow(View view) {
//				// get recent products list by system language and download it.
////				if (hasPermission()) {
//					displayProduct();
//
//					if (mUseFtp) {
//						if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
//							new UpdateNoticeAndProductListTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
//						else
//							new UpdateNoticeAndProductListTask().execute(null, null, null);
//					}
////				}
//			}
//
//			@Override
//			public void onViewDetachedFromWindow(View view) {
//
//			}
//		});

		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
		ScreenView screenView = new ScreenView(getApplicationContext());
		screenView.setLayoutParams(params);
		drawer.addView(screenView, 0);

//		if (!hasPermission()) {
//			requestPermission();
//		}

		try {
			Dir.makeDefaultDir();
		} catch (Exception e) {
			e.printStackTrace();
		}


		mPref = getDefaultSharedPreferences(getApplicationContext());

		mViewPager = (ViewPager) findViewById(R.id.pager);
		mIndicator = (TabPageIndicator) findViewById(R.id.indicator);
		mFab = (FloatingActionButton) findViewById(R.id.update);

		mFab.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {
				Snackbar.make(view, R.string.update_exist, Snackbar.LENGTH_LONG)
						.setAction("OK", new OnClickListener() {
							@Override
							public void onClick(View view) {
								if (mUseFtp) {
									new DownloadProductResourceTask().execute();
								}
							}
						}).show();
			}
		});

		try {
			long version = 0;
			int prefVersion = (int) mPref.getLong(ApplicationROBOTIS.PREF_PREV_APP_VERSION, -1);

			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
				version = getPackageManager().getPackageInfo(getPackageName(), 0).getLongVersionCode();
			} else {
				version = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
			}

			Log.i("ROBOTIS", "### version Code : " + version);
			Log.i("ROBOTIS", "### pref version Code : " + prefVersion);

			if (prefVersion < 0) {
				Log.i("ROBOTIS", "### First install");
				// 처음 설치되는 경우, 아무것도 하지 않음.
//                try {
//                    Dir.deleteRecursive(new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/RoboPlus/ROBOTIS ENGINEER/System/"));
//                } catch (Exception e) {
//                    Log.i("ROBOTIS", "### System director init ERROR!!");
//                }

				String dbPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/RoboPlus/ROBOTIS ENGINEER/System/Dr.R/";
				if (new File(dbPath).exists()) {
					underV102();
				}
			} else if (prefVersion < 102) {
				// TODO 업데이트 됨. 필요시 코드 추가.
//                Log.i("ROBOTIS", "### underV102();");
//                underV102();
			}

			mPref.edit().putLong(ApplicationROBOTIS.PREF_PREV_APP_VERSION, version).commit();
		} catch (PackageManager.NameNotFoundException e) {
			e.printStackTrace();
		}

		setProductInfoIntoApplication();

		checkVersionUpdated();
		checkNeedToNotice();
//		checkNetwork();

		initLayout();

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int densityDPI = dm.densityDpi;

		mPref.edit().putInt(ApplicationROBOTIS.PREF_DPI, densityDPI).commit();

		doAutoConnection(false);

		View decorView = getWindow().getDecorView();
		decorView.setOnSystemUiVisibilityChangeListener
				(new View.OnSystemUiVisibilityChangeListener() {
					@Override
					public void onSystemUiVisibilityChange(int visibility) {
						if ((visibility & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) == 0) {
							Log.i("ROBOTIS", "### SYSTEM_UI_FLAG_HIDE_NAVIGATION VISIBLE");
							int navigationBarHeight = 0;

							if (isNavigationBar()) {
								Resources resources = getApplicationContext().getResources();
								int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
								if (resourceId > 0) {
									navigationBarHeight = resources.getDimensionPixelSize(resourceId);
								}
							}

							mPref.edit().putInt(PREF_NAVIGATIONBAR_HEIGHT, navigationBarHeight).commit();
						} else {
							Log.i("ROBOTIS", "### SYSTEM_UI_FLAG_HIDE_NAVIGATION NOT VISIBLE");
							int navigationBarHeight = 0;

							mPref.edit().putInt(PREF_NAVIGATIONBAR_HEIGHT, navigationBarHeight).commit();
						}
					}
				});

		// 하루한번 업데이트 확인.
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		String today = sdf.format(Calendar.getInstance().getTime());
		if (!today.equals(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(PREF_UPDATE_CHECKED_DATE_OF_SERVER, null))) {
			// TODO kigate 나중에 활성화 시켜야 함. => X
			// RPiSettingActiviy 에서 무조건 업데이트 체크 버튼을 활성화 하게 되어있음.
//			checkUpdateOnServer();
//			PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_UPDATE_CHECKED_DATE_OF_SERVER, today).commit();
		}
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

	public void setActivityToRun(int classToRun) {
//		Log.i("ROBOTIS", "### setActivityToRun : " + mActivityToRun);
		mActivityToRun = classToRun;
	}

	private void checkNeedToNotice() {
//		if (NOTICE_VERSION != mPref.getInt(ApplicationROBOTIS.PREF_NOTICE_VERSION, 0)) {
		if (NOTICE_VERSION > mPref.getInt(ApplicationROBOTIS.PREF_NOTICE_VERSION, 0)) {
			mPref.edit().putBoolean(ApplicationROBOTIS.PREF_DISPLAY_NOTICE, true).commit();
		} else {
			mPref.edit().putBoolean(ApplicationROBOTIS.PREF_DISPLAY_NOTICE, false).commit();
		}

		if (getString(R.string.notice_context).trim().length() > 0) {
			if (mPref.getBoolean(ApplicationROBOTIS.PREF_DISPLAY_NOTICE, false)) {
				LayoutInflater inflater = getLayoutInflater();
				View view = inflater.inflate(R.layout.notice_popup, null);
				CheckBox checkBox = (CheckBox) view.findViewById(R.id.displayAgain);
				checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
					@Override
					public void onCheckedChanged(CompoundButton arg0, boolean checked) {
						if (checked) {
							mPref.edit().putInt(ApplicationROBOTIS.PREF_NOTICE_VERSION, NOTICE_VERSION).commit();
						} else {
//							mPref.edit().putInt(ApplicationROBOTIS.PREF_NOTICE_VERSION, -1).commit();
						}
					}
				});


				final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(HomeActivity.this)
						.setTitle(R.string.notice)
						.setCustomView(view)
//					.setDescription(select_new_item_no)
						.setStyle(Style.HEADER_WITH_TITLE)
						.setCancelable(false)
						.setScrollable(true, 15)
						.setPositiveText("OK")
						.show();
			}
		}
	}

	private void checkVersionUpdated() {
		try {
			if (getPackageManager().getPackageInfo(getPackageName(), 0).versionCode != mPref.getInt(ApplicationROBOTIS.PREF_VERION, 0)) {
				mVersionUpdated = true;
			}
		} catch (PackageManager.NameNotFoundException e) {
			e.printStackTrace();
		}
	}

	public void initLayout() {
//		if ("PRODUCT_NAME".equalsIgnoreCase(ApplicationROBOTIS.PRODUCT_NAME)) {
		if(MainActivity.isFirstStart) {
//			MainActivity.isFirstStart = false;
			Log.d("ROBOTIS", "여기 들어옴.");
//			setTitle(ApplicationROBOTIS.PRODUCT_NAME);
			if (mUseFtp) {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
					new UpdateProductResourceTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ApplicationROBOTIS.PRODUCT_NAME, null, null);
				else
					new UpdateProductResourceTask().execute(ApplicationROBOTIS.PRODUCT_NAME, null, null);
			} else {
				FileFilter ff = new FileFilter() {
					@Override
					public boolean accept(File file) {
						if (file.isDirectory()) {
							return true;
						} else {
							return false;
						}
					}
				};

				String language = "-" + ApplicationROBOTIS.getLanguageByExampleFile(getApplicationContext());
				File exampleFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + EXAMPLES_FILE + language);

				File exampleDir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR);

				if (exampleDir.listFiles(ff) == null ||
						exampleDir.listFiles(ff).length < 1 ||
						!exampleFile.exists()) {
					Log.d("ROBOTIS", "존재하지 않음.");
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
						new InitFromSystemFilesTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
					else
						new InitFromSystemFilesTask().execute(null, null, null);
				} else if (mVersionUpdated) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
						new VersionUpdatedTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
					else
						new VersionUpdatedTask().execute(null, null, null);
				}

			}
		} else {
//			setTitle(R.string.app_name);
		}

		ArrayList<ProjectInfo> projectInfoList = getProjectInfos(getApplicationContext());

		mFragmentLevels = new ArrayList<>();
		for (int i = 0; i < projectInfoList.size(); i++) {
			mFragmentLevels.add(FragmentLevel.newInstance(projectInfoList.get(i)));
			mFragmentLevels.get(i).mLevelName = projectInfoList.get(i).levelName;
		}
		mFragmentLevelCustom = new FragmentLevelCustom();

		mAdapter = new FragmentAdapter(getSupportFragmentManager());

		mViewPager.setAdapter(mAdapter);

		if (mPref.getString(ApplicationROBOTIS.PREF_PRODUCT_NAME, null) != null) {
			mIndicatorRoot.setVisibility(View.VISIBLE);
			mImageView.setVisibility(View.GONE);
			try {
				if (mImageView.getDrawable() != null && ((BitmapDrawable) mImageView.getDrawable()).getBitmap() != null) {
					((BitmapDrawable) mImageView.getDrawable()).getBitmap().recycle();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}

			mIndicatorRoot.removeViewAt(0);

			LinearLayout indicatorLayout = (LinearLayout) LayoutInflater.from(getApplicationContext()).inflate(R.layout.indicator_view, mIndicatorRoot, false).findViewById(R.id.indicatorLayout);
			mIndicator = (TabPageIndicator) indicatorLayout.findViewById(R.id.indicator);
			mIndicator.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
				@Override
				public void onGlobalLayout() {
					ViewGroup.LayoutParams params = mIndicator.getLayoutParams();
					((LinearLayout.LayoutParams) params).rightMargin = mIndicator.getHeight() * 3;
					mIndicator.setLayoutParams(params);

//					ArrayList<View> outViews = new ArrayList<>();
//					getWindow().getDecorView().findViewsWithText(outViews, getString(R.string.accessibility_overflow), View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
				}
			});
			mIndicatorRoot.addView(indicatorLayout, 0);
			mIndicatorRoot.setBackgroundColor(Color.TRANSPARENT);

			mIndicator.setViewPager(mViewPager);
			mIndicator.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
				@Override
				public void onPageSelected(int position) {
				}

				@Override
				public void onPageScrolled(int arg0, float arg1, int arg2) {
				}

				@Override
				public void onPageScrollStateChanged(int arg0) {
					if (arg0 == 0) {
						mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_LEVEL, "" + mViewPager.getCurrentItem()).commit();
					}
				}
			});
		} else {
			/*mIndicatorRoot.setVisibility(View.GONE);
			mImageView.setVisibility(View.VISIBLE);

			mImageView.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.loading_page)));
			mImageView.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View view) {
					Snackbar snackbar = Snackbar.make(view, R.string.display_menu, 4000)
							.setAction("OK", null);

					View snackbarView = snackbar.getView();
					TextView textView = (TextView) snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
					textView.setMaxLines(5);  // show multiple line

					snackbar.show();
				}
			});*/

			getDefaultSharedPreferences(getApplicationContext()).edit().putString(ApplicationROBOTIS.PREF_PRODUCT_NAME, /*getString(R.string.app_name)*/"ROBOTIS ENGINEER").commit();
			setProductInfoIntoApplication();

			try {
				Dir.checkProductDir();
			} catch (Exception e) {
				e.printStackTrace();
			}

			initLayout();
		}

		String prevLevel = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_LEVEL, "0");
		mViewPager.setCurrentItem(Integer.parseInt(prevLevel));

		try {
			Dir.makeDefaultDir();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_sdcard), Toast.LENGTH_SHORT).show();
			finish();
		}

		if (mPref.getBoolean("label_project_help", true)) {
			final TextView help = (TextView) findViewById(R.id.help);
			if (help != null) {
				help.setText(getString(R.string.label_project_description));
				help.setVisibility(View.VISIBLE);
				help.setOnClickListener(new OnClickListener() {
					@Override
					public void onClick(View v) {
						help.setVisibility(View.GONE);
						mPref.edit().putBoolean("label_project_help", false).commit();
					}
				});
			}
		}

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int densityDPI = dm.densityDpi;

		mPref.edit().putInt(ApplicationROBOTIS.PREF_DPI, densityDPI).commit();
	}

	public static ArrayList<ProjectInfo> getProjectInfos(Context context) {
		return getProjectInfos(context, false);
	}

	@NonNull
	public static ArrayList<ProjectInfo> getProjectInfos(Context context, boolean existOnly) {
		ArrayList<ProjectInfo> projectInfoList = new ArrayList<>();
		try {
			String language = "-" + ApplicationROBOTIS.getLanguageByExampleFile(context);
			InputStream inputStream = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + EXAMPLES_FILE + language);
			if (inputStream  != null) {
				InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
				BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

				// read every line of the file into the line-variable, on line at the time
				while(true) {
					final String line = bufferedReader.readLine();
					if (line == null) {
						break;
					}

					// Check whether the EXAMPLE can be displayed.
					if (!startWidth(line, "#") && !startWidth(line, "@")) {
						String[] info = line.split(":");

						if (!existOnly || info[1].trim().length() > 0) {
							if (projectInfoList.size() < 1) {
								ProjectInfo projectInfo = new ProjectInfo(info[0]);
								projectInfo.folderNameList.add(info[1]);
								projectInfo.titleNameList.add(info[2]);
								projectInfoList.add(projectInfo);
							} else {
								if (projectInfoList.get(projectInfoList.size() - 1).levelName.equalsIgnoreCase(info[0])) {
									projectInfoList.get(projectInfoList.size() - 1).folderNameList.add(info[1]);
									projectInfoList.get(projectInfoList.size() - 1).titleNameList.add(info[2]);
								} else {
									ProjectInfo projectInfo = new ProjectInfo(info[0]);
									projectInfo.folderNameList.add(info[1]);
									projectInfo.titleNameList.add(info[2]);
									projectInfoList.add(projectInfo);
								}
							}
						}
					}
				};
				inputStream.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return projectInfoList;
	}

	private Menu mMenu;
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		Log.i("ROBOTIS", "### ++++++++++++++++++++++++++ onCreateOptionsMenu");
		// Inflate the menu; this adds items to the action bar if it is present.
		// settings 삭제.

//		getMenuInflater().inflate(R.menu.main, menu);
//		mMenu = menu;

		mMenu = menu;
		getMenuInflater().inflate(item, mMenu);
		menu.add(0, R.string.setting, 0, R.string.setting);
		menu.add(1, R.string.rpi_setting, 0, R.string.rpi_setting); // kigate ENG2
		menu.add(2, R.string.use_bluetooth, 0, "");

		menu.findItem( R.string.use_bluetooth).setShowAsAction(SHOW_AS_ACTION_ALWAYS);
		menu.findItem( R.string.use_bluetooth).setIcon(R.drawable.ico_bt_off);

		checkBluetoothStatus();

		return true;
	}

	private void checkBluetoothStatus() {
		if (BT_OUT) {
			if (mMenu != null) {
				if (((ApplicationROBOTIS) getApplicationContext()).mConnected) {
					mMenu.findItem(R.string.use_bluetooth).setIcon(R.drawable.ico_bt_on);
				} else {
					mMenu.findItem(R.string.use_bluetooth).setIcon(R.drawable.ico_bt_off);
				}
			}
		}
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
//			case android.R.id.home:
//				finish();;
//				return true;
			case R.string.setting: {
				Intent intent = new Intent(getApplicationContext(), SettingMaxActivity.class);
				startActivityForResult(intent, 0);
				break;
			}
			case R.string.rpi_setting: {
				if (!((ApplicationROBOTIS) getApplicationContext()).mConnected) {
					setActivityToRun(2);
					if (doAutoConnection(true) == false) {
						Toast.makeText(getApplicationContext(), getString(R.string.connect_first), Toast.LENGTH_SHORT).show();
					}
//					Intent intentBt = new Intent(getApplicationContext(), DeviceListActivity.class);
//					startActivity(intentBt);
				} else {
					Intent intent = new Intent(getApplicationContext(), RPiSettingActivity.class);
					startActivity(intent);
				}
				break;
			}
			case R.string.use_bluetooth: {
				Intent intent = new Intent(getApplicationContext(), DeviceListActivity.class);
				startActivity(intent);
				break;
			}
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);

		if (resultCode == RESULT_OK) {
			if ((data != null && data.getBooleanExtra("update", false)) || DEVELOPER_TEST) {
				if (mUseFtp) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
						new UpdateNoticeAndProductListTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
					else
						new UpdateNoticeAndProductListTask().execute(null, null, null);
				}
			}

			initLayout();
		}
	}

	@Override
	protected void onResume() {
		Log.i("ROBOTIS", "### ++++++++++++++++++++++++++ onResume");
		super.onResume();

		try {
			Dir.makeDefaultDir();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_sdcard), Toast.LENGTH_SHORT).show();
			finish();
		}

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
					Log.i("ROBOTIS", "### mBluetoothReceiver ACTION_ACL_DISCONNECTED");

//					Toast.makeText(getApplicationContext(), getString(R.string.disconnected), Toast.LENGTH_LONG).show();
					Toast.makeText(getApplicationContext(), getString(R.string.not_connected), Toast.LENGTH_LONG).show();
					((ApplicationROBOTIS) getApplication()).mConnected = false;
					checkBluetoothStatus();

					if (mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								mBTconnectionDialog.dismiss();
							}
						});
					}
				} else if (SmartConnection.ACTION_ACL_CONNECTED.equalsIgnoreCase(intent
						.getAction())) {
					((ApplicationROBOTIS) getApplication()).mConnected = true;
					checkBluetoothStatus();

//					if (!checkRPiUpdateNeed()) {
//						if (mActivityToRun == 1) {
//							mHandlerToRun.sendEmptyMessageDelayed(1, 1000);
//						} else if (mActivityToRun == 2) {
//							mHandlerToRun.sendEmptyMessageDelayed(2, 1000);
//						}
//					}

					if (mActivityToRun == 1) {
						mHandlerToRun.sendEmptyMessageDelayed(1, 1000);
					} else if (mActivityToRun == 2) {
						mHandlerToRun.sendEmptyMessageDelayed(2, 1000);
					}

					mActivityToRun = 0;
				} else if (SmartConnection.ACTION_ACL_NOT_CONNECTED.equalsIgnoreCase(intent
						.getAction())) {
					((ApplicationROBOTIS) getApplication()).mConnected = false;

					if (mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
//								mBTconnectionDialog.dismiss();
								if (mBTconnectionDialog.getDescriptionView() != null)
									mBTconnectionDialog.getDescriptionView().setText(R.string.unable_to_connect);
							}
						});
					}
				} else if (ACTION_ACL_READY.equalsIgnoreCase(intent
						.getAction())) {
					if (!mBTconnectionDialog.isShowingCustom()) {
						runOnUiThread(new Runnable() {
							@Override
							public void run() {
								if (mBTconnectionDialog.getDescriptionView() != null)
									mBTconnectionDialog.getDescriptionView().setText(R.string.connecting);

								mBTconnectionDialog.show();
								mHandlerLoading.sendEmptyMessage(0);
							}
						});
					}
				}
			}
		};

		// OJW5014_20250902 - 수정
		// 기존: registerReceiver(mBluetoothReceiver, bluetootnFilter);
		// 수정:
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
			registerReceiver(mBluetoothReceiver, bluetootnFilter, Context.RECEIVER_NOT_EXPORTED);
		} else {
			registerReceiver(mBluetoothReceiver, bluetootnFilter);
		}

		checkBluetoothStatus();
	}

	@Override
	protected void onPause()
	{
		super.onPause();

		try {
			Rect rect = new Rect();
			Window window = getWindow();
			window.getDecorView().getWindowVisibleDisplayFrame(rect);
			int statusBarHeight = rect.top;
			int contentViewTop = window.findViewById(Window.ID_ANDROID_CONTENT).getTop();
			int titlebarHeight = contentViewTop - statusBarHeight;
			if (titlebarHeight == 0) {
				titlebarHeight = getSupportActionBar().getHeight();
			}
			mPref.edit().putInt(PREF_TITLEBAR_HEIGHT, titlebarHeight).commit();
			mPref.edit().putInt(PREF_SCREEN_WIDTH, mScreenWidth).commit();
			mPref.edit().putInt(PREF_SCREEN_HEIGHT, mScreenHeight).commit();
			Log.i("ROBOTIS", "### titlebar : (" + titlebarHeight + " / " + statusBarHeight + " / " + contentViewTop + " / " + getSupportActionBar().getHeight() + ")");
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (mBluetoothReceiver != null) unregisterReceiver(mBluetoothReceiver);
	}

	public boolean isNavigationBar() {
		int id = getResources().getIdentifier("config_showNavigationBar", "bool", "android");
		return id > 0 && getResources().getBoolean(id);
	}

	private Handler mTimerHandler = new Handler() {
		public void handleMessage(Message msg) {
			mIsBackKeyPressed = false;
		}
	};

	@Override
	public void onBackPressed() {
		if(mIsBackKeyPressed == false) {
			mIsBackKeyPressed = true;
			Toast.makeText(getApplicationContext(), getString(R.string.back_button_message), Toast.LENGTH_SHORT).show();
			mTimerHandler.sendEmptyMessageDelayed(0, 2000);
		}
		else {
			super.onBackPressed();
		}
	}

	@Override
	protected void onSaveInstanceState(Bundle outState) {
		super.onSaveInstanceState(outState);
	}

	@Override
	protected void onDestroy() {
		destroyProductInfoIntoApplication();
		DEVELOPER_TEST = false;

		super.onDestroy();
	}

	public static boolean unZip(Context context, String zipFilePath)
	{
		File fileResource = null;
		fileResource = new File(zipFilePath);

		ZipResourceFileCustom zrf;
		try {
			zrf = new ZipResourceFileCustom(fileResource.getAbsolutePath());
		} catch (IOException e1) {
			e1.printStackTrace();

			unzipSystemFile(context);
			try {
				zrf = new ZipResourceFileCustom(fileResource.getAbsolutePath());
			} catch (IOException e) {
				e.printStackTrace();
				return false;
			}
		}

		try {
			List<ZipEntryRO> entryList = (List<ZipEntryRO>) Arrays.asList(zrf.getAllEntries());
			Collections.sort(entryList);

			if (zipFilePath != null) {
				File file = new File(zipFilePath.replace(".zip", ""));
				try {
					Dir.deleteRecursive(file);
				} catch (Exception e) {
				}
			}

			for (ZipEntryRO entry : entryList) {
				String entryFileNameNormal = entry.mFileName;

				if (entryFileNameNormal.endsWith(ApplicationROBOTIS.HIDDEN_TAG)) {
					entryFileNameNormal = entryFileNameNormal.replace(ApplicationROBOTIS.HIDDEN_TAG, "");
				} else {
				}

				String hiddenTag = "";
				if (PreferenceManager.getDefaultSharedPreferences(context).getBoolean(context.getString(R.string.setting_image_display_in_gallery), false)) {
				} else {
					if (entry.mFileName.indexOf("/Image/Fg/") >= 0 ||
							entry.mFileName.indexOf("/Image/Bg/") >= 0 ||
							entry.mFileName.indexOf("/Audio/") >= 0 ||
							entry.mFileName.indexOf("/Video/") >= 0
					) {
						hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
					} else {

					}
				}

				DataInputStream is = new DataInputStream(
						zrf.getInputStream(entry.mFileName));

				if (entry.mFileName.endsWith(File.separator)) {
					File dir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + File.separator + "/System/" + entry.mFileName);
					dir.mkdir();
//					Log.v("ROBOTIS", "### dir.mkdir() : " + dir.mkdir() + " : " + dir.getAbsolutePath());
					continue;
				}

				OutputStream os = new BufferedOutputStream(
						new FileOutputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + File.separator + "/System/" + entryFileNameNormal + hiddenTag));
//				Log.i("ROBOTIS", "### files : " + (ApplicationROBOTIS.PRODUCT_DIR + File.separator + "/System/" + entryFileNameNormal + hiddenTag));;
				int bufferSize = 1024;
				byte[] buffer = new byte[bufferSize];
				int len = 0;
				while ((len = is.read(buffer)) != -1) {
					os.write(buffer, 0, len);
				}
				if (os != null)
					os.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
//			fileResource.delete();
			return false;
		}

//		fileResource.delete();
		return true;
	}

	class FragmentAdapter extends FragmentStatePagerAdapter {

		public FragmentAdapter(FragmentManager fm) {
			super(fm);
		}

		@Override
		public androidx.fragment.app.Fragment getItem(int position) {
			if (position >= mFragmentLevels.size()) {
				return mFragmentLevelCustom;
			}
			return mFragmentLevels.get(position);
		}

		@Override
		public CharSequence getPageTitle(int position) {
			if (position >= mFragmentLevels.size()) {
				return getString(R.string.level_custom);
			}

//			Log.i("ROBOTIS", "### mFragmentLevels.get(position).mLevelName : " + mFragmentLevels.get(position).mLevelName);
			return mFragmentLevels.get(position).mLevelName;
		}

		@Override
		public int getItemPosition(Object item) {
			FragmentLevel fragment = (FragmentLevel)item;
			return POSITION_NONE;
		}

		public int getCount() {
			return mFragmentLevels.size() + 1;
		}
	}

	@SuppressWarnings("StatementWithEmptyBody")
	@Override
	public boolean onNavigationItemSelected(MenuItem item) {
		// Handle navigation view item clicks here.

		if (item.getItemId() == R.id.nav_version) {
			PackageInfo packageInfo = null;
			try {
				packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
			} catch (Exception e) {
				e.printStackTrace();
			}

			if (packageInfo != null) {
				new MaterialStyledDialog.Builder(this)
						.setTitle("Version")
						.setDescription("App version. " + packageInfo.versionName/* + "\nContents version. " + currentUpdateDate*/)
//                        .setStyle(Style.HEADER_WITH_ICON)
						.setStyle(Style.HEADER_WITH_TITLE)
						.setCancelable(true)
						.setPositiveText("OK")
						.show();
			}
		} else if (item.getItemId() == R.id.nav_device) {
			Intent intent = new Intent(getApplicationContext(), DeviceListActivity.class);
			startActivity(intent);
		} else if (item.getItemId() == R.id.nav_emanual) {
			String language = "";
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
				language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
			} else {
				language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
			}

			Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://support.robotis.com/ko/e-manual_kor.htm#software/mobile_app/r+smart/smanrt_manual.htm"));
			if (!"ko".equalsIgnoreCase(language)) {
				//TODO 영문 링크
			}
			startActivity(browserIntent);
		} else if (item.getItemId() == R.id.update_product) {
			if (doUpdate(getApplicationContext())) {
				Toast.makeText(getApplicationContext(), R.string.updateing_product, Toast.LENGTH_SHORT).show();

				if (mUseFtp) {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
						new UpdateNoticeAndProductListTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
					else
						new UpdateNoticeAndProductListTask().execute(null, null, null);
				}
			} else {
				Toast.makeText(getApplicationContext(), R.string.turn_on_wifi, Toast.LENGTH_SHORT).show();
			}

			return false;
		} else {
			getDefaultSharedPreferences(getApplicationContext()).edit().putString(ApplicationROBOTIS.PREF_PRODUCT_NAME, /*item.getTitleCondensed().toString()*/"ROBOTIS ENGINEER").commit();
			setProductInfoIntoApplication();

			try {
				Dir.checkProductDir();
			} catch (Exception e) {
				e.printStackTrace();
			}

			initLayout();

			if (mUseFtp) {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
					new UpdateProductResourceTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, item.getTitleCondensed().toString(), null, null);
				else
					new UpdateProductResourceTask().execute(item.getTitleCondensed().toString(), null, null);
			} else {
				// do nothing
			}
		}

		DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
		drawer.closeDrawer(GravityCompat.START);
		return true;
	}

	private void setProductInfoIntoApplication() {
//		ApplicationROBOTIS.PRODUCT_NAME = getDefaultSharedPreferences(getApplicationContext()).getString(ApplicationROBOTIS.PREF_PRODUCT_NAME, ApplicationROBOTIS.PRODUCT_NAME);
//		ApplicationROBOTIS.PRODUCT_DIR = ApplicationROBOTIS.PRODUCT_DIR.substring(0, ApplicationROBOTIS.PRODUCT_DIR.lastIndexOf("/") + 1) + ApplicationROBOTIS.PRODUCT_NAME;
//		ApplicationROBOTIS.TEMP_DIR = ApplicationROBOTIS.PRODUCT_DIR + "/Temp";
//		ApplicationROBOTIS.CUSTOM_DIR = ApplicationROBOTIS.PRODUCT_DIR + "/Custom";
//		ApplicationROBOTIS.SYSTEM_DIR = ApplicationROBOTIS.PRODUCT_DIR + "/System";
	}

	private void destroyProductInfoIntoApplication() {
		ApplicationROBOTIS.PRODUCT_NAME = "PRODUCT_NAME";
		((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR;// + "/" + ApplicationROBOTIS.PRODUCT_NAME;
		((ApplicationROBOTIS)ApplicationROBOTIS.appContext).TEMP_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/Temp";
		((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/Custom";
		((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/System";
	}

	private class InitFromSystemFilesTask extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
			Toast.makeText(getApplicationContext(), R.string.project_example_loading_start, Toast.LENGTH_SHORT).show();
		}

		@Override
		protected String doInBackground(String... strings) {
			File[] existFiles = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR).listFiles();
			if (existFiles != null) {
				for (int index = 0; index < existFiles.length; index++) {
					if (!existFiles[index].isDirectory()) {
						existFiles[index].delete();
					}
				}
			}

			if (!unzipSystemFile(getApplicationContext())) return getString(R.string.error_communication);

			// 예제 zip 파일의 압축을 해제.
			FileFilter ff = new FileFilter() {
				@Override
				public boolean accept(File file) {
					if (file.getName().toLowerCase().endsWith(".zip")) {
						return true;
					} else {
						return false;
					}
				}
			};
			File exampleDir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR);
			File[] files = exampleDir.listFiles(ff);

			if (files != null) {
				for (int index = 0; index < files.length; index++) {
//					Log.i("ROBOTIS", "### zip name : " + files[index].getAbsolutePath());
					if (!HomeActivity.unZip(getApplicationContext(), files[index].getAbsolutePath())) {
						return getString(R.string.error_communication);
					}
				}
			} else {
				return getString(R.string.error_communication);
			}

			return getString(R.string.project_example_loading_done);
		}

		@Override
		protected void onPostExecute(String s) {
			super.onPostExecute(s);
			Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show();

			if (getString(R.string.project_example_loading_done).equalsIgnoreCase(s)) {
				initLayout();
			}
		}
	}

	private class VersionUpdatedTask extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
		}

		@Override
		protected String doInBackground(String... strings) {
			File[] existFiles = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR).listFiles();
			if (existFiles != null) {
				for (int index = 0; index < existFiles.length; index++) {
					if (!existFiles[index].isDirectory()) {
						existFiles[index].delete();
					}
				}
			}

			if (!unzipSystemFile(getApplicationContext())) return getString(R.string.error_communication);

			// 예제 zip 파일의 압축을 해제.
			FileFilter ff = new FileFilter() {
				@Override
				public boolean accept(File file) {
					if (file.getName().toLowerCase().endsWith(".zip")) {
						return true;
					} else {
						return false;
					}
				}
			};
			File exampleDir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR);
			File[] files = exampleDir.listFiles(ff);

			if (files != null) {
				for (int index = 0; index < files.length; index++) {
					if (!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + files[index].getName().replace(".zip","")).exists()) {
						Log.i("ROBOTIS", "### zip name : " + files[index].getAbsolutePath());
						if (!HomeActivity.unZip(getApplicationContext(), files[index].getAbsolutePath())) {
							return getString(R.string.error_communication);
						}
					}
				}
			} else {
				return getString(R.string.error_communication);
			}

			return getString(R.string.project_example_loading_done);
		}

		@Override
		protected void onPostExecute(String s) {
			super.onPostExecute(s);
			Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show();

			if (getString(R.string.project_example_loading_done).equalsIgnoreCase(s)) {
				try {
					mPref.edit().putInt(ApplicationROBOTIS.PREF_VERION, getPackageManager().getPackageInfo(getPackageName(), 0).versionCode).commit();
				} catch (PackageManager.NameNotFoundException e) {
					e.printStackTrace();
				}
				mVersionUpdated = false;

				initLayout();
			}
		}
	}

	private static boolean unzipSystemFile(Context context) {
		Log.i("ROBOTIS", "### unzipSystemFile");
		File fileResource = null;
		InputStream in = null;
		FileOutputStream out = null;

		File systemFolder = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + File.separator + "System");



		if (!systemFolder.exists()) {
			systemFolder.mkdirs();
		}

		try {
			fileResource = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + context.getPackageName());
			in = context.getResources().openRawResource(R.raw.system);
			out = new FileOutputStream(fileResource);
			byte[] buff = new byte[1024];
			int read = 0;

			while ((read = in.read(buff)) > 0) {
				out.write(buff, 0, read);
			}
		} catch (Resources.NotFoundException e1) {
			e1.printStackTrace();
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		} catch (IOException e1) {
			e1.printStackTrace();
		} finally {
			try {
				in.close();
			} catch (Exception e) {
			}
			try {
				out.close();
			} catch (Exception e) {
			}
		}

		ZipResourceFileCustom zrf;
		try {
			zrf = new ZipResourceFileCustom(fileResource.getAbsolutePath());
		} catch (IOException e1) {
			e1.printStackTrace();
			fileResource.delete();
			return false;
		}

		try {
			List<ZipEntryRO> entryList = (List<ZipEntryRO>) Arrays.asList(zrf.getAllEntries());
			Collections.sort(entryList);

			for (ZipEntryRO entry : entryList) {
				String entryFileNameNormal = entry.mFileName;

				DataInputStream is = new DataInputStream(
						zrf.getInputStream(entry.mFileName));

				if (entry.mFileName.endsWith(File.separator)) {
					File dir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + File.separator + "System" + File.separator + entry.mFileName);
					dir.mkdir();
					continue;
				}

				OutputStream os = new BufferedOutputStream(
						new FileOutputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + File.separator + "System" + File.separator + entryFileNameNormal));
//				Log.i("ROBOTIS", "### files : " + (ApplicationROBOTIS.PRODUCT_DIR + File.separator + "System" + File.separator + entryFileNameNormal));;
				int bufferSize = 1024;
				byte[] buffer = new byte[bufferSize];
				int len = 0;
				while ((len = is.read(buffer)) != -1) {
					os.write(buffer, 0, len);
				}
				if (os != null)
					os.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
			try {
				fileResource.delete();
			} catch(Exception e1) {
				e1.printStackTrace();
			}
			return false;
		} catch (Exception e1) {
			e1.printStackTrace();
			return false;
		}

		fileResource.delete();
		return true;
	}

	private class UpdateProductResourceTask extends AsyncTask<String, String, String> {

		@Override
		protected String doInBackground(String... strings) {
			if (strings != null && doUpdate(getApplicationContext())) {
				FTPClient ftpClient = FtpUtil.connnectingwithFTP(FTP_ADDRESS, FTP_FIRST, FTP_SECOND);
				if (ftpClient != null && ftpClient.isConnected()) {
					HashMap<String, ServerData> updateDataMap = new HashMap<>();

					// display product names on the sliding view and make folders.
					String currentUpdateDate = "" + Integer.MIN_VALUE;

					try {
						if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + VERSION_PROJECT_FILE).exists()) {
							InputStream inputStream = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + VERSION_PROJECT_FILE);
							if (inputStream != null) {
								InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
								BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

								// read every line of the file into the line-variable, on line at the time
								while (true) {
									String line = bufferedReader.readLine();
									if (line == null) {
										break;
									}

									Integer.parseInt(line.replace("!", ""));
									currentUpdateDate = line.replace("!", "");
								}
								;
								inputStream.close();

							}
						}
					} catch (FileNotFoundException e) {
						e.printStackTrace();
					} catch (IOException e) {
						e.printStackTrace();
					}

					mUpdateProductDateList = getUpdateDateList(ftpClient, currentUpdateDate);

					// get file list date by date, and make recent file map.
					for (int i = 0; i < mUpdateProductDateList.size(); i++) {
						ArrayList<ServerData> exampleInfoListByUpdateDate = getExampleInfoList(ftpClient, mUpdateProductDateList.get(i).path + "/products/" + strings[0], 999);
						for (int j = 0; j < exampleInfoListByUpdateDate.size(); j++) {
							updateDataMap.put(exampleInfoListByUpdateDate.get(j).key, exampleInfoListByUpdateDate.get(j));
						}
					}

					mProductResourceToUpdate.clear();
					for (Map.Entry<String, ServerData> entry : updateDataMap.entrySet()) {
						ServerData serverData = entry.getValue();
						mProductResourceToUpdate.add(serverData);
					}

					Collections.sort(mProductResourceToUpdate);

					// ftp 를 이용하는 경우 호출함. 에러 표시되서 주석처리 함.
//					if (mProductResourceToUpdate.size() > 0) {
//						runOnUiThread(new Runnable() {
//							@Override
//							public void run() {
//								mFab.setVisibility(View.VISIBLE);
//							}
//						});
//					} else {
//						runOnUiThread(new Runnable() {
//							@Override
//							public void run() {
//								mFab.setVisibility(View.GONE);
//							}
//						});
//					}

					try {
						ftpClient.disconnect(true);
					} catch (IOException e) {
						e.printStackTrace();
					} catch (FTPIllegalReplyException e) {
						e.printStackTrace();
					} catch (FTPException e) {
						e.printStackTrace();
					}
				}
			}

			return null;
		}

		@Override
		protected void onPostExecute(String s) {
			super.onPostExecute(s);
		}
	}

	private class DownloadProductResourceTask extends AsyncTask<String, String, String> {
		TextView downloadStatus;
		FTPClient ftpClient;
		MaterialStyledDialog dialog;
		MaterialStyledDialog.Builder builder;
		ArrayList<ServerData> data;
		boolean cancel = false;

		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			cancel = false;

			if (doUpdate(getApplicationContext())) {
				data = new ArrayList<ServerData>();

				downloadStatus = new TextView(getApplicationContext());
				downloadStatus.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
				downloadStatus.setPadding(0, 10, 0, 0);
				downloadStatus.setGravity(Gravity.CENTER);
				downloadStatus.setTextColor(Color.BLACK);
				downloadStatus.setText("Downloading... " + 0 + " / " + mProductResourceToUpdate.size());

				builder = new MaterialStyledDialog.Builder(HomeActivity.this)
						.setTitle("Update")
						.setCustomView(downloadStatus)
						.setStyle(Style.HEADER_WITH_TITLE)
						.setCancelable(false)
						.setNegativeText("Cancel")
						.onNegative(new MaterialDialog.SingleButtonCallback() {
							@Override
							public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
								cancel = true;
							}
						});
				dialog = builder.show();
			}
		}

		@Override
		protected String doInBackground(String... strings) {
			if (!doUpdate(getApplicationContext())) return null;
			mHasException = false;
			ArrayList<String> downloadFilePath = new ArrayList<>();

			ftpClient = FtpUtil.connnectingwithFTP(FTP_ADDRESS, FTP_FIRST, FTP_SECOND);
			if (ftpClient != null && ftpClient.isConnected()) {
				for (int i = 0; i < mProductResourceToUpdate.size(); i++) {
					if (cancel) {
						break;
					}

					String serverPath = mProductResourceToUpdate.get(i).path;
					String productFolderName = "/" + ApplicationROBOTIS.PRODUCT_NAME + "/";
					String path = serverPath.substring(serverPath.indexOf(productFolderName) + productFolderName.length());
					// /R+SmartU/Update/2018013001/products/Smart3/System => System
					// /R+SmartU/Update/2018013001/products/Smart3/System/examples.txt-ko => System/examples.txt-ko
					// /R+SmartU/Update/2018013001/products/Smart3/System/level1.example_01 => System/level1.example_01
					// /R+SmartU/Update/2018013001/products/Smart3/System/level1.example_01.zip => System/level1.example_01.zip

					if (mProductResourceToUpdate.get(i).type == FTPClient.TYPE_TEXTUAL) {
						try {
							Dir.checkDir(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/" + path);
						} catch (Exception e) {
							e.printStackTrace();
							mHasException = true;
						}
					} else {
						try {
							if (path.lastIndexOf("/") > 0) {
								Dir.checkDir(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/" + path.substring(0, path.lastIndexOf("/")));
							}
						} catch (Exception e) {
							e.printStackTrace();
							mHasException = true;
						}

						downloadFile(ftpClient, mProductResourceToUpdate.get(i).path, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/" + path);
						downloadFilePath.add(path);
					}

					data.add(mProductResourceToUpdate.get(i));
					runOnUiThread(new Runnable() {
						@Override
						public void run() {
							downloadStatus.setText("Downloading... " + data.size() + " / " + mProductResourceToUpdate.size());
						}
					});
				}

				if (!cancel && mHasException == false && mProductResourceToUpdate.size() > 0) {
					// TODO 에러 없이 다 다운로드 받으면 커밋
					for (int i = 0; i < downloadFilePath.size(); i++) {
						if (downloadFilePath.get(i).endsWith(".zip")) {
							HomeActivity.unZip(getApplicationContext(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/" + downloadFilePath.get(i));
						}
					}

//                    PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_UPDATE_DATE_ + PRODUCT_NAME, mUpdateProductDateList.get(mUpdateProductDateList.size() - 1).key).commit();
					// 테스트 버전이 아닌 경우에만 update 정보 기록
					try {
//						String date = mUpdateProductDateList.get(mUpdateProductDateList.size() - 1).key;
//						if (!date.substring(0, 1).equalsIgnoreCase("!") && !date.substring(1, 2).equalsIgnoreCase("!")) {
						FileOutputStream fos = null;
						try {
							fos = new FileOutputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + VERSION_PROJECT_FILE); // 파일 생성
							fos.write((mUpdateProductDateList.get(mUpdateProductDateList.size() - 1).key.replace("!", "")).getBytes()); // 파일에 내용 저장
							fos.close(); // 파일 닫기
						} catch (IOException e) {
							e.printStackTrace();
						}
//						}
					} catch (Exception e) {

					}
				}

				try {
					ftpClient.disconnect(true);
				} catch (IOException e) {
					e.printStackTrace();
				} catch (FTPIllegalReplyException e) {
					e.printStackTrace();
				} catch (FTPException e) {
					e.printStackTrace();
				}
			}
			return null;
		}

		@Override
		protected void onPostExecute(String s) {
			super.onPostExecute(s);

			try {
				dialog.dismiss();
			} catch (Exception e) {

			}

			if (!cancel) {
				initLayout();
				Toast.makeText(getApplicationContext(), R.string.project_example_loading_done, Toast.LENGTH_SHORT).show();
			}
		}
	}

	private class UpdateNoticeAndProductListTask extends AsyncTask<String, String, String> {

		@Override
		protected String doInBackground(String... strings) {
			if (!doUpdate(getApplicationContext())) return null;
			mHasException = false;

			FTPClient ftpClient = FtpUtil.connnectingwithFTP(FTP_ADDRESS, FTP_FIRST, FTP_SECOND);
			if (ftpClient != null && ftpClient.isConnected()) {
//                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putBoolean("set_accessibility_service", false).commit();
				HashMap<String, ServerData> updateDataMap = new HashMap<>();

				// Check update date of Local, Server.
				String currentUpdateDate = getDefaultSharedPreferences(getApplicationContext()).getString(PREF_UPDATE_DATE_NOTICE, "" + Integer.MIN_VALUE);
				String language = "";
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
					language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
				} else {
					language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
				}

				// display product names on the sliding view and make folders.
				if (!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + PRODUCTS_FILE + "-" + language).exists() &&
						!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + PRODUCTS_FILE + "-" + "en").exists()
				) {
					currentUpdateDate = "" + Integer.MIN_VALUE;
				}

				ArrayList<ServerData> updateNoticeDateList = getUpdateDateList(ftpClient, currentUpdateDate);
				Collections.sort(updateNoticeDateList);

				// get file list date by date, and make recent file map.
				for (int i = 0; i < updateNoticeDateList.size(); i++) {
					ArrayList<ServerData> exampleInfoListByUpdateDate = getExampleInfoList(ftpClient, updateNoticeDateList.get(i).path, 2);
					for (int j = 0; j < exampleInfoListByUpdateDate.size(); j++) {
						updateDataMap.put(exampleInfoListByUpdateDate.get(j).key, exampleInfoListByUpdateDate.get(j));
					}
				}

				// get recent products list by system language and download it.
				getProducstFile(ftpClient, updateDataMap);
				getNoticeFile(ftpClient, updateDataMap);

				if (mHasException == false && updateNoticeDateList.size() > 0) {
					// TODO 에러 없이 다 다운로드 받으면 커밋
					PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(PREF_UPDATE_DATE_NOTICE, updateNoticeDateList.get(updateNoticeDateList.size() - 1).key).commit();
				}

				try {
					ftpClient.disconnect(true);
				} catch (IOException e) {
					e.printStackTrace();
				} catch (FTPIllegalReplyException e) {
					e.printStackTrace();
				} catch (FTPException e) {
					e.printStackTrace();
				}
			}

			return null;
		}
	}

	private void getProducstFile(FTPClient ftpClient, HashMap<String, ServerData> updateDataMap) {
		for (Map.Entry<String, ServerData> entry : updateDataMap.entrySet()) {
			ServerData updateData = entry.getValue();
//            Log.i("ROBOTIS", "### updateData map : " + updateData.path + " : " + updateData.key);
			if (updateData.key.startsWith(PRODUCTS_FILE)) {
				downloadFile(ftpClient, updateData.path, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + updateData.key);
			}
		}

		displayProduct();
	}

	private void displayProduct() {
		String language = "";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
		} else {
			language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
		}

		// display product names on the sliding view and make folders.
		try {
			if (!language.equalsIgnoreCase("en") &&
					!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + PRODUCTS_FILE + "-" + language).exists() &&
					new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + PRODUCTS_FILE + "-" + "en").exists()
			) {
				language = "en";
			}

			final InputStream inputStream = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + PRODUCTS_FILE + "-" + language);
			if (inputStream  != null) {
				mHandler.post(new Runnable() {
					@Override
					public void run() {
						try {
//							mNavigationView.getMenu().findItem(item_product).getSubMenu().clear();

							InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
							BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

							// read every line of the file into the line-variable, on line at the time
							while(true) {
								String line = bufferedReader.readLine();
								if (line == null) {
									break;
								}

								// Check whether the PRODUCT can be displayed.
								if (!startWidth(line, "#") && !startWidth(line, "@")) {
//									mNavigationView.getMenu().findItem(item_product).getSubMenu().add(item_product_group, 0, 0, line.split(":")[0]).setTitleCondensed(line.split(":")[1]);
//									mNavigationView.getMenu().findItem(item_product).getSubMenu().getItem(mNavigationView.getMenu().findItem(item_product).getSubMenu().size() - 1).setIcon(R.drawable.img_empty);
								}
							};
							inputStream.close();
						} catch (IOException e1) {
							mHasException = true;
							e1.printStackTrace();
						}
					}
				});
			}
		} catch (FileNotFoundException e) {
			mHasException = true;
			e.printStackTrace();
		}
	}

	private void getNoticeFile(FTPClient ftpClient, HashMap<String, ServerData> updateDataMap) {
		String language = "";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
		} else {
			language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
		}

		for (Map.Entry<String, ServerData> entry : updateDataMap.entrySet()) {
			ServerData updateData = entry.getValue();
//            Log.i("ROBOTIS", "### updateData map : " + updateData.path + " : " + updateData.key);
			if (updateData.key.startsWith(NOTICE_FILE)) {
				downloadFile(ftpClient, updateData.path, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + updateData.key);
				if (updateData.key.endsWith(language)) {
					displayNotice(language);
				}
			}
		}
	}

	private void displayNotice(String language) {
		// display notice.
		try {
			if (!language.equalsIgnoreCase("en") &&
					!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + NOTICE_FILE + "-" + language).exists() &&
					new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + NOTICE_FILE + "-" + "en").exists()
			) {
				language = "en";
			}

			final InputStream inputStream = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + NOTICE_FILE + "-" + language);
			if (inputStream  != null) {
				mHandler.post(new Runnable() {
					@Override
					public void run() {
						try {
							String notice = "";

//                            String characterSet = Utils.findFileEncoding(new File(ApplicationROBOTIS.SMART_DIR + "/" + NOTICE_FILE + "-" + language));
//                            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, characterSet);
							InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
							BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

							while(true) {
								String line = bufferedReader.readLine();
								if (line == null) {
									break;
								}

								// Check whether the NOTICE line can be displayed.
								if (!startWidth(line, "#")) {
									notice += line + "\n";
								}
							};
							inputStream.close();

							if (notice.length() > 0) {
								notice = notice.substring(0, notice.length() - 1);

								ScrollView scrollView = new ScrollView(getApplicationContext());
								TextView textView = new TextView(getApplicationContext());
								scrollView.addView(textView);
								textView.setTextColor(Color.BLACK);
								textView.setText(notice);
								textView.setPadding(10, 10, 10, 10);

								ViewGroup.LayoutParams params = scrollView.getLayoutParams();
								if (params == null) {
									params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
								}

								DisplayMetrics metrics = new DisplayMetrics();
								getWindowManager().getDefaultDisplay().getMetrics(metrics);

								params.height = metrics.heightPixels / 2;
								scrollView.setLayoutParams(params);
								scrollView.requestLayout();

								new MaterialStyledDialog.Builder(HomeActivity.this)
										.setTitle("Notice")
//                                        .setDescription(notice)
										.setCustomView(scrollView)
										.setStyle(Style.HEADER_WITH_TITLE)
										.setCancelable(false)
										.setPositiveText("OK")
										.show();
							}
						} catch (IOException e1) {
							mHasException = true;
							e1.printStackTrace();
						}
					}
				});
			}
		} catch (FileNotFoundException e) {
			mHasException = true;
			e.printStackTrace();
		}
	}

	private ArrayList<ServerData> getUpdateDateList(FTPClient ftpClient, String currentUpdateDate) {
		ArrayList<ServerData> updateDateList = getExampleInfoList(ftpClient, SERVER_UPDATE_DIR, 1);
		boolean hasUpdate = false;

		// kigate test 폴더를 뒤에 갖다 순차적으로 정리. 뒤에 붙힘.
//		ArrayList<ServerData> updateDateListTemp = new ArrayList<>();
//		ArrayList<ServerData> updateDateListUpdate = new ArrayList<>();
//		for (int i = 0; i < updateDateList.size(); i++) {
//			String updateDate = updateDateList.get(i).key;
//			if (updateDate.substring(0, 1).equalsIgnoreCase("!") || updateDate.substring(1, 2).equalsIgnoreCase("!")) {
//				updateDateListUpdate.add(updateDateList.get(i));
//			} else {
//				updateDateListTemp.add(updateDateList.get(i));
//			}
//		}
//		updateDateList.clear();
//		updateDateList.addAll(updateDateListTemp);
//		updateDateList.addAll(updateDateListUpdate);

		// kigate sort compare 에서 대신 처리함.
		Collections.sort(updateDateList);

		for (int i = 0; i < updateDateList.size(); i++) {
			String updateDate = updateDateList.get(i).key;
			try {
				if (Integer.parseInt(currentUpdateDate.replace("!","")) < Integer.parseInt(updateDate.replace("!",""))) {
					for (int j = 0; j < i; j++) {
						updateDateList.remove(0);
					}
					hasUpdate = true;
					break;
				}
			} catch (NumberFormatException e) {
				mHasException = true;
				e.printStackTrace();
			}
		}

		if (!hasUpdate) {
			updateDateList.clear();
		}

		return updateDateList;
	}

	private ArrayList<ServerData> getExampleInfoList(FTPClient ftpClient, String dirName, int depth) {
		ArrayList<ServerData> result = new ArrayList<>();
		try {
			ftpClient.changeDirectory(dirName);
			FTPFile[] mFileArray = ftpClient.list();
			for (int i = 0; i < mFileArray.length; i++) {
				// Check whether the UPDATE FOLDER can be applied.
				if (startWidth(mFileArray[i].getName(), "#") || startWidth(mFileArray[i].getName(), "@")) {
					continue;
				}

				if (!isUpdateFolder(mFileArray[i].getName())) {
					continue;
				}

//                    int j = FTPClient.TYPE_BINARY;

				// If it is forder.
				if (mFileArray[i].getType() == FTPClient.TYPE_TEXTUAL) {
					String key = "";
					String serverPath = ftpClient.currentDirectory() + "/" + mFileArray[i].getName();
					if (serverPath.indexOf("/products/") >= 0) {
						key = serverPath.substring(serverPath.indexOf("/products/") + "/products/".length());
					} else {
						key = mFileArray[i].getName();
					}
					result.add(new ServerData(key, ftpClient.currentDirectory() + "/" + mFileArray[i].getName(), mFileArray[i].getType()));

					String path = (ftpClient.currentDirectory() + "/" + mFileArray[i].getName());
					if (path.endsWith("/")) {
						path = path.substring(0, path.length() - 1);
					}

					// /R+SmartU/Update folder is depth 1.
					String[] folders = (path.replace(SERVER_UPDATE_DIR + "/", "")).split("/");
					if (depth > folders.length) {
						result.addAll(getExampleInfoList(ftpClient, ftpClient.currentDirectory() + "/" + mFileArray[i].getName(), depth - 1));
						ftpClient.changeDirectory(ftpClient.currentDirectory() + "/..");
					}
				} else {
					String key = "";
					String serverPath = ftpClient.currentDirectory() + "/" + mFileArray[i].getName();
					if (serverPath.indexOf("/products/") >= 0) {
						key = serverPath.substring(serverPath.indexOf("/products/") + "/products/".length());
					} else {
						key = mFileArray[i].getName();
					}
					result.add(new ServerData(key, ftpClient.currentDirectory() + "/" + mFileArray[i].getName(), mFileArray[i].getType()));
				}
			}
		} catch (FTPException e) {
//			mHasException = true;
			e.printStackTrace();
			Log.i("ROBOTIS", "### " + dirName);
		} catch (Exception e) {
			mHasException = true;
			e.printStackTrace();
		}

		return result;
	}

	private static boolean startWidth(String line, String target) {
		if (line == null || line.length() < 2 || target == null) {
			return false;
		} else {
			String ch = line.substring(0, 1);
			if (ch.equalsIgnoreCase(target)) {
				return true;
			} else {
				ch = line.substring(1, 2);
				if (ch.equalsIgnoreCase(target)) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isUpdateFolder(String line) {
		if (line == null || line.length() < 2) {
			return true;
		} else {
			String ch = line.substring(0, 1);
			if (ch.equalsIgnoreCase("!")) {
				if (DEVELOPER_TEST) {
					return true;
				}
			} else {
				ch = line.substring(1, 2);
				if (ch.equalsIgnoreCase("!")) {
					if (DEVELOPER_TEST) {
						return true;
					}
				} else {
					return true;
				}
			}
		}
		return false;
	}

	public class ServerData implements Comparable {
		String key;
		String path;
		int type;

		public ServerData(String key, String path, int type) {
			this.key = key;
			this.path = path;
			this.type = type;
		}

		@Override
		public int compareTo(@NonNull Object o) {
			try {
				String path = ((ServerData) o).path.replace("!", "");

				//ascending order
				return this.path.replace("!", "").compareTo(path);
			} catch (Exception e) {
				return 0;
			}
		}
	}

	public boolean doUpdate(Context context){
		int updatePref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_update_check), 0);

		ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo activeNetwork = cm.getActiveNetworkInfo();

		if (updatePref == 0) {
			if (activeNetwork != null) {
				if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
					return true;
				}
			}
		} else if (updatePref == 1) {
			if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI ||
					activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
				return true;
			}
		}

		return false;
	}

	public void checkNetwork() {
		ConnectivityManager cm = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
		if (activeNetwork == null || (activeNetwork.getType() != ConnectivityManager.TYPE_WIFI && activeNetwork.getType() != ConnectivityManager.TYPE_MOBILE)) {
			Toast.makeText(getApplicationContext(), R.string.turn_on_wifi, Toast.LENGTH_LONG).show();
		}
	}

	class ScreenView extends View {

		public ScreenView(Context context) {
			super(context);
		}

		@Override
		protected void onDraw(Canvas canvas) {
			super.onDraw(canvas);
			mScreenWidth = canvas.getWidth();
			mScreenHeight = canvas.getHeight();
		}
	}

	// version 업데이트시 필요한 처리
	public void underV102() {
		ContentValues values = new ContentValues();
		values.put(DB.MediaTable.ETC, "565/1052");

		String dbPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/RoboPlus/ROBOTIS ENGINEER/System/Dr.R/Db";
		DBHelper dbHelper = null;
		SQLiteDatabase db = null;

		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "ko");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				Log.i("ROBOTIS", "### [ko] underV102 update : " + rowId);
			} else {
				Log.i("ROBOTIS", "### [ko]underV102 update fail.");
			}
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [ko] underV102 update exception.");
		}

		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "en");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [en] underV102 update exception.");
		}

		dbPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/RoboPlus/ROBOTIS ENGINEER/System/MAX-E1/Db";
		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "ko");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [en] underV102 update exception.");
		}

		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "en");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [en] underV102 update exception.");
		}

		dbPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/RoboPlus/ROBOTIS ENGINEER/System/SPI/Db";
		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "ko");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [en] underV102 update exception.");
		}

		try {
			dbHelper = new DBHelper(getApplicationContext(), dbPath, "en");
			db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + "201 OR " + DB.MediaTable._ID + "=" + "203";
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			db.close();
		} catch (Exception e) {
			Log.i("ROBOTIS", "### [en] underV102 update exception.");
		}
	}

	private void checkUpdateOnServer() {
		AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {
			int dlgType = 0; // 0 : nothing, 1 : img update, 2 : program Update

			@Override
			protected String doInBackground(String... strings) {
				FTPClient ftpClient = FtpUtil.connnectingwithFTP("www.robotis.com", "eng_read_only", "read_only_2019!@#");

				if (ftpClient != null && ftpClient.isConnected()) {
					Log.i("ROBOTIS", "+++ connected");
					FtpUtil.downloadFile(ftpClient, "./rpi_zero_w/ver.txt", ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/ver.txt");
					File verFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/ver.txt");
					Log.i("ROBOTIS", "+++ ver file 01 : " + verFile.exists());

					try {
						InputStream inputStream = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/ver.txt");
						if (inputStream  != null) {
							InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
							BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

							// 서버에서 잘 가져오는지, 내용은 맞게 표시되는지 확인하기 위한 코드
//							String info = "";
//							int line = 0;
//
//							while(true) {
//								String temp = bufferedReader.readLine();
//
//								if (temp == null) {
//									break;
//								}
//
//								if (line < 1) {
//									info = temp;
//								} else {
//									info = info + "\n" + temp;
//								}
//
//								line++;
//							};

							String info = null;
							int imgVersionOfServer = 0;
							int programVersionOfServer = 0;
							int imgVersionOfRpi = 0;
							int programVersionOfRpi = 0;

							while(true) {
								String temp = bufferedReader.readLine();

								if (temp == null) {
									break;
								}

								info = temp;
								imgVersionOfServer++;
							};

							inputStream.close();

							if (info != null) {
								try {
									programVersionOfServer = Integer.parseInt(info);
								} catch (Exception e) {
									e.printStackTrace();
								}

								if (imgVersionOfServer >= 1 && programVersionOfServer >= 1) {
									mPref.edit().putInt(RPiSettingActivity.PREF_IMG_VERSION_OF_SERVER, imgVersionOfServer).commit();
									mPref.edit().putInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_SERVER, programVersionOfServer).commit();

									imgVersionOfRpi = mPref.getInt(RPiSettingActivity.PREF_IMG_VERSION_OF_RPI, 1);
									programVersionOfRpi = mPref.getInt(RPiSettingActivity.PREF_PROGRAM_VERSION_OF_RPI, 1);

									if (imgVersionOfServer > imgVersionOfRpi) {
										dlgType = 1;
									} else if (imgVersionOfServer == imgVersionOfRpi && programVersionOfServer > programVersionOfRpi) {
										dlgType = 2;
									}
								}
							}

							Log.i("ROBOTIS", "+++ version info : " + imgVersionOfServer + ", " + programVersionOfServer + " / " + imgVersionOfRpi + ", " + programVersionOfRpi);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

				} else {
					Log.i("ROBOTIS", "+++ Not connected");
				}

				try {
					if (ftpClient != null) {
						ftpClient.disconnect(true);
					}
				} catch (IOException e) {
					e.printStackTrace();
				} catch (FTPIllegalReplyException e) {
					e.printStackTrace();
				} catch (FTPException e) {
					e.printStackTrace();
				} catch (Exception e) {
					e.printStackTrace();
				}

				return null;
			}

			@Override
			protected void onPostExecute(String s) {
				super.onPostExecute(s);

				if (dlgType > 0) {
					Toast.makeText(getApplicationContext(), getString(R.string.rpi_can_update_check_setting), Toast.LENGTH_LONG).show();
				}
			}
		};

		Log.i("ROBOTIS", "+++ Checking... Server.");
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB)
			asyncTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ApplicationROBOTIS.PRODUCT_NAME, null, null);
		else
			asyncTask.execute(ApplicationROBOTIS.PRODUCT_NAME, null, null);
	}
}
