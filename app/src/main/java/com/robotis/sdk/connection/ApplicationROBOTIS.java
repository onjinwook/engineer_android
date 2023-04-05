package com.robotis.sdk.connection;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.util.Log;

import com.robotis.smart.HomeActivity;
import com.robotis.smart.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class ApplicationROBOTIS extends Application
{
    public static final float DEFAUT_WIDTH = 1080f;
    public static final float DEFAUT_HEIGHT = 2009f;

	public static final String PREF_DPI = "pref_dpi";
	public static final int PREF_DPI_DEFAULT_VALUE = 320;
	public static final String PREF_PRODUCT_NAME = "pref_product_name";
	public static final String PREF_PROJECT_NAME = "pref_project_name";
	public static final String PREF_PROJECT_GROUP = "pref_project_group";
	public static final String PREF_SHOW_PROJECT_CUSTOM = "pref_show_project_custom";
	public static final String PREF_SHOW_PROJECT_EXAMPLE = "pref_show_project_example";
	public static final String PREF_PROJECT_LEVEL = "pref_project_level";
	public static final String PREF_VERION = "pref_version";
	public static final String PREF_DISPLAY_NOTICE = "pref_display_notice";
	public static final String PREF_NOTICE_VERSION = "pref_notice_version";
	public static final String PREF_PREV_APP_VERSION = "pref_prev_app_version";
	public static final String PREF_PRODUCT_VERSION = "pref_product_version_";
	public static final String PREF_ADMIN_LEVEL = "pref_admin_level";

	public static String PRODUCT_NAME = "PRODUCT_NAME"; // 폴더명
	public static String PROJECT_NAME = null;
	
	public String SD_CARD = "";//Environment.getExternalStorageDirectory().getAbsolutePath();
	public String ROBOPLUS_DIR = SD_CARD + "/RoboPlus";
//	public static final String SMART_FOLDER_NAME = "SmartUnited";
//	public static final String SMART_DIR = ROBOPLUS_DIR + "/" + SMART_FOLDER_NAME;
	public String SMART_DIR = ROBOPLUS_DIR;
	public String PRODUCT_DIR = SMART_DIR + "/" + PRODUCT_NAME;
	
	public String PROJECT_TYPE_DIR = null;
	public String PROJET_DIR = PRODUCT_NAME + "/" + PROJECT_TYPE_DIR + "/" + PROJECT_NAME;
	public String DB_DIR = PROJET_DIR + "/Db";
	public String IMAGE_DIR = PROJET_DIR + "/Image";
	public String IMAGE_BG_DIR = IMAGE_DIR + "/Bg";
	public String IMAGE_FG_DIR = IMAGE_DIR + "/Fg";
	public String AUDIO_DIR = PROJET_DIR + "/Audio";
	public String VIDEO_DIR = PROJET_DIR + "/Video";
	public String CAPTURED_DIR = PROJET_DIR + "/Captured";
	public String RECORDED_DIR = PROJET_DIR + "/Recorded";
	public String TASK_DIR = PROJET_DIR + "/Task";
	public String MOTION_DIR = PROJET_DIR + "/Motion";

	public String TEMP_DIR = PRODUCT_DIR + "/Temp";
	public String CUSTOM_DIR = PRODUCT_DIR + "/Custom";
	public String SYSTEM_DIR = PRODUCT_DIR + "/System";

	public static final String TRAINING_SET = "Smart";
	public static final String DB_NAME = "Smart.db";
	public static final String GST_NAME = "Smart.gst";

	public static final String TF_OC = "Smart_OC";
	public static final String TF_OC_MODEL = "Smart_OC.pb";
	public static final String TF_OC_LABEL = "Smart_OC.txt";

	public static final String TF_OD = "Smart_OD";
	public static final String TF_OD_MODEL = "Smart_OD.pb";
	public static final String TF_OD_LABEL = "Smart_OD.txt";
	
	public static final String HIDDEN_TAG = "_hidden";

	public static final String[] SUPPORT_HEART_BEAT_PRODUCT = {"PR2"};
	
	public Connection mConnection;
	public boolean mConnected = false;
	
	public UartService mUartService;
	public ServiceConnection mServiceConnection;

	public static Context appContext;
	@Override
	public void onCreate()
	{

Log.d("ROBOTIS", "1번이다.");
		appContext = this;
		SD_CARD = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS).getPath();
		ROBOPLUS_DIR = SD_CARD + "/RoboPlus";
		SMART_DIR = ROBOPLUS_DIR + "/" + "ROBOTIS ENGINEER";
		PRODUCT_DIR = SMART_DIR;
		PROJECT_TYPE_DIR = null;
		PROJET_DIR = PROJECT_TYPE_DIR + "/" + PROJECT_NAME;
		DB_DIR = PROJET_DIR + "/Db";
		IMAGE_DIR = PROJET_DIR + "/Image";
		IMAGE_BG_DIR = IMAGE_DIR + "/Bg";
		IMAGE_FG_DIR = IMAGE_DIR + "/Fg";
		AUDIO_DIR = PROJET_DIR + "/Audio";
		VIDEO_DIR = PROJET_DIR + "/Video";
		CAPTURED_DIR = PROJET_DIR + "/Captured";
		RECORDED_DIR = PROJET_DIR + "/Recorded";
		TASK_DIR = PROJET_DIR + "/Task";
		MOTION_DIR = PROJET_DIR + "/Motion";
		TEMP_DIR = SMART_DIR + "/Temp";
		CUSTOM_DIR = SMART_DIR + "/Custom";
		SYSTEM_DIR = SMART_DIR + "/System";
		super.onCreate();
	}
	
	public void initService() {
		if (mConnection != null) {
			if (mUartService != null) {
				mConnection.setUartService(mUartService);	
			}
		}
	}
	
	public void bindService() {
		try {
//			Log.d("ROBOTIS", "### ApplicationROBOTIS bindService. 0");
			if (mServiceConnection != null) {
				Intent bindIntent = new Intent(getApplicationContext(), UartService.class);
				bindIntent.setPackage(getPackageName());
//				Log.d("ROBOTIS", "### ApplicationROBOTIS bindService. 1");
				bindService(bindIntent, mServiceConnection, Context.BIND_AUTO_CREATE);
//				Log.d("ROBOTIS", "### ApplicationROBOTIS bindService. 2");
			}
		} catch (Exception e) {
//			Log.d("ROBOTIS", "### ApplicationROBOTIS bindService. E : " + e.toString());
			e.printStackTrace();
		}
//		Log.d("ROBOTIS", "### ApplicationROBOTIS bindService. 3");
	}
	
	public void unbindService() {
		if (mServiceConnection != null) {
			try {
				unbindService(mServiceConnection);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	public synchronized void onTerminate()
	{
		super.onTerminate();
		
//		if (Bluetooth.mBluetoothService != null) {
//			Bluetooth.mBluetoothService.stop();
//		}
		
		if (mConnection != null) {
			try {
				mConnection.close();
			} catch (Exception e) {
			} finally {
				mConnection = null;
				mConnected = false;
			}
		}
	}

	public static String getLanguageByExampleFile (Context context) {
		String language = "";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
		} else {
			language = context.getResources().getConfiguration().locale.getLanguage();
		}

		if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + HomeActivity.EXAMPLES_FILE + "-" + language).exists()) {

		} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + HomeActivity.EXAMPLES_FILE + "-" + "en").exists()) {
			language = "en";
		} else {
			language = "ko";
		}

		return language;
	}

	public static String getLanguageByDbFile (Context context) {
		String language = "";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
		} else {
			language = context.getResources().getConfiguration().locale.getLanguage();
		}

		if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + DB_NAME + "-" + language).exists()) {

		} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + DB_NAME + "-" + "en").exists()) {
			language = "en";
		} else {
			language = "ko";
		}

		return language;
	}

	public static String getLanguageByGstFile (Context context) {
		String language = "";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
		} else {
			language = context.getResources().getConfiguration().locale.getLanguage();
		}

		if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + GST_NAME + "-" + language).exists()) {

		} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + GST_NAME + "-" + "en").exists()) {
			language = "en";
		} else {
			language = "ko";
		}

		return language;
	}

	public static boolean isUserProject(Context context) {
		if (context.getString(R.string.label_smart_project_custom).equalsIgnoreCase(PreferenceManager.getDefaultSharedPreferences(context).getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
			return true;
		} else {
			return false;
		}
	}

	public static void copyCustomFile (Context context) {
		if (!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + DB_NAME).exists()) {
			String language = getLanguageByDbFile(context);
			try {
				FileInputStream fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + DB_NAME + "-" + language);
				FileOutputStream fos = new FileOutputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + DB_NAME);
				byte[] buf = new byte[1024];
				int len;

				while ((len = fis.read(buf)) > 0) {
					fos.write(buf, 0, len);
				}
				fis.close();
				fos.close();
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		if (!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + GST_NAME).exists()) {
			String language = getLanguageByGstFile(context);
			try {
				FileInputStream fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + GST_NAME + "-" + language);
				FileOutputStream fos = new FileOutputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).DB_DIR + "/" + GST_NAME);
				byte[] buf = new byte[1024];
				int len;

				while ((len = fis.read(buf)) > 0) {
					fos.write(buf, 0, len);
				}
				fis.close();
				fos.close();
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
