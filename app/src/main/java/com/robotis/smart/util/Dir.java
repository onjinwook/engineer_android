package com.robotis.smart.util;

import android.content.Context;
import android.preference.PreferenceManager;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class Dir {
	public static void makeDefaultDir() throws Exception {
		String[] pathArray = new String[] {
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR,
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR/*, ApplicationROBOTIS.TEMP_DIR,
				ApplicationROBOTIS.SYSTEM_DIR, ApplicationROBOTIS.CUSTOM_DIR*/};
		
		for (String path : pathArray) {
			File f = new File(path);
			if (!f.exists()) {
				if (!f.mkdir()) {
					throw new Exception();
				}
			}
		}
	}
	
	public static void makeDir(Context context, String projectName) throws Exception {
		String projectGroup = context.getString(R.string.label_smart_project_custom);
		ApplicationROBOTIS applicationSmart = (ApplicationROBOTIS) context;
		
		if (projectName == null) {
			throw new Exception();
		}
		
		try {
			initPath(context, projectName, projectGroup);
			checkDir(context, applicationSmart);
			
			PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, projectName).commit();
			PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_GROUP, projectGroup).commit();
		} catch (Exception e) {
			throw e;
		}
	}

	public static void checkDir(String path) throws Exception {
		File f = new File(path);
		if (!f.exists()) {
			if (!f.mkdirs()) {
				throw new Exception();
			}
		}
	}

	public static void checkProductDir() throws Exception {
		String[] pathArray = new String[]{
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR,
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR};

		for (String path : pathArray) {
			File f = new File(path);
//			Log.i("ROBOTIS", "### " + path);
			if (!f.exists()) {
				if (!f.mkdir()) {
					throw new Exception();
				}
			}
		}
	}

	public static void checkDir(Context context, ApplicationROBOTIS applicationSmart) throws Exception {
		String[] pathArray = new String[] {
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR,
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR,
				((ApplicationROBOTIS)ApplicationROBOTIS.appContext).TEMP_DIR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR,
//				applicationSmart.PROJECT_TYPE_DIR,
				applicationSmart.PROJET_DIR, applicationSmart.DB_DIR,
				applicationSmart.IMAGE_DIR, applicationSmart.IMAGE_BG_DIR,
				applicationSmart.IMAGE_FG_DIR, applicationSmart.AUDIO_DIR,
				applicationSmart.VIDEO_DIR, applicationSmart.CAPTURED_DIR,
				applicationSmart.RECORDED_DIR, applicationSmart.TASK_DIR, applicationSmart.MOTION_DIR};
		
		for (String path : pathArray) {
			File f = new File(path);
			if (!f.exists()) {
				if (!f.mkdir()) {
					throw new Exception();
				}
			}
		}
		
//		// DB_DIR �� ����
//		DBHelper dbHelper = new DBHelper(context);
//		SQLiteDatabase db = dbHelper.getReadableDB();
//		db.close();
//		dbHelper.close();
	}
	
	public static void deleteDir(Context context, String projectName) throws Exception {
		ApplicationROBOTIS applicationSmart = (ApplicationROBOTIS) context;
		
		try {
			deleteRecursive(new File(applicationSmart.PROJECT_TYPE_DIR + "/" + projectName));
		} catch (Exception e) {
			throw e;
		}
		
		// �⺻ ������Ʈ������ ����
		PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, null).commit();
		PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null).commit();
	}
	
	public static void deleteRecursive(File fileOrDirectory) throws Exception {
	    if (fileOrDirectory.isDirectory())
	        for (File child : fileOrDirectory.listFiles())
	            deleteRecursive(child);

	    if (!fileOrDirectory.exists()) {
	    	throw new Exception();
	    }
	    fileOrDirectory.delete();
	}
	
	public static void changeDir(Context context, String projectName, String projectGroup) throws Exception {
		// �⺻ ������Ʈ������ ����
		PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, projectName).commit();
		PreferenceManager.getDefaultSharedPreferences(context).edit().putString(ApplicationROBOTIS.PREF_PROJECT_GROUP, projectGroup).commit();
		initPath(context, projectName, projectGroup);
	}
	
	/**
	 * @param context
	 * @param projectName
	 * @param projectGroup
	 */
	private static void initPath(Context context, String projectName, String projectGroup) {
		if (projectName == null || projectGroup == null) {
			return;
		}
		
		// ������� �� ����
		ApplicationROBOTIS applicationSmart = (ApplicationROBOTIS) context;
		applicationSmart.PROJECT_NAME = projectName;
		
//		if (context.getString(R.string.label_smart_project_example).equalsIgnoreCase(projectGroup)) {
//			applicationSmart.PROJECT_TYPE_DIR = applicationSmart.SYSTEM_DIR;
//			
//			String language = context.getResources().getConfiguration().locale.getLanguage();
//			if ("en".equalsIgnoreCase(language) || "ko".equalsIgnoreCase(language) || "ja".equalsIgnoreCase(language)) {
//				DBHelper.DB_LANGUAGE = "-" + language;
//				
//			} else {
//				DBHelper.DB_LANGUAGE = "-" + "en";
//			}
//		} else {
//			applicationSmart.PROJECT_TYPE_DIR = applicationSmart.CUSTOM_DIR;
//			DBHelper.DB_LANGUAGE = "";
//		}

		applicationSmart.PRODUCT_NAME = PreferenceManager.getDefaultSharedPreferences(context).getString(applicationSmart.PREF_PRODUCT_NAME, null);
		if (applicationSmart.PRODUCT_NAME == null || applicationSmart.PRODUCT_NAME.equals("PRODUCT_NAME")) {
			return;
		}
		
		if (context.getString(R.string.label_smart_project_example).equalsIgnoreCase(projectGroup)) {
			applicationSmart.PROJECT_TYPE_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR;
		} else {
			applicationSmart.PROJECT_TYPE_DIR = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR;
		}
		
		applicationSmart.PROJET_DIR = applicationSmart.PROJECT_TYPE_DIR + "/" + applicationSmart.PROJECT_NAME;
		applicationSmart.DB_DIR = applicationSmart.PROJET_DIR + "/Db";
		applicationSmart.IMAGE_DIR = applicationSmart.PROJET_DIR + "/Image";
		applicationSmart.IMAGE_BG_DIR = applicationSmart.IMAGE_DIR + "/Bg";
		applicationSmart.IMAGE_FG_DIR = applicationSmart.IMAGE_DIR + "/Fg";
		applicationSmart.AUDIO_DIR = applicationSmart.PROJET_DIR + "/Audio";
		applicationSmart.VIDEO_DIR = applicationSmart.PROJET_DIR + "/Video";
		applicationSmart.CAPTURED_DIR = applicationSmart.PROJET_DIR + "/Captured";
		applicationSmart.RECORDED_DIR = applicationSmart.PROJET_DIR + "/Recorded";
		applicationSmart.TASK_DIR = applicationSmart.PROJET_DIR + "/Task";
		applicationSmart.MOTION_DIR = applicationSmart.PROJET_DIR + "/Motion";

//		if (context.getString(R.string.label_smart_project_example).equalsIgnoreCase(projectGroup)) {
//			File dbSrcFile = null;
//			File gstSrcFile = null;
//			File tfSrcFile = null;
//
//			String language = "";
//			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//				language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
//			} else {
//				language = context.getResources().getConfiguration().locale.getLanguage();
//			}
//
//			if ("en".equalsIgnoreCase(language) || "ko".equalsIgnoreCase(language) || "ja".equalsIgnoreCase(language) || "zh".equalsIgnoreCase(language)) {
//				dbSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.DB_NAME + "-" + language);
//				gstSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TRAINING_SET + ".gst" + "-" + language);
//				tfSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TF_OC_LABEL + "-" + language);
//			} else {
//				dbSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.DB_NAME + "-" + "ko");
//				gstSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TRAINING_SET + ".gst" + "-" + "ko");
//				tfSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TF_OC_LABEL + "-" + "ko");
//			}
//
//			if (dbSrcFile != null && !dbSrcFile.exists()) {
//				dbSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.DB_NAME + "-" + "en");
//				if (dbSrcFile != null && !dbSrcFile.exists()) {
//					dbSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.DB_NAME + "-" + "ko");
//				}
//			}
//
//			if (gstSrcFile != null && !gstSrcFile.exists()) {
//				gstSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TRAINING_SET + ".gst" + "-" + "en");
//				if (gstSrcFile != null && !gstSrcFile.exists()) {
//					gstSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TRAINING_SET + ".gst" + "-" + "ko");
//				}
//			}
//
//			if (tfSrcFile != null && !tfSrcFile.exists()) {
//				tfSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TF_OC_LABEL + "-" + "en");
//				if (tfSrcFile != null && !tfSrcFile.exists()) {
//					tfSrcFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TF_OC_LABEL + "-" + "ko");
//				}
//			}
//
//			if (dbSrcFile != null) {
//				File dbDestFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.DB_NAME);
//				if (!dbDestFile.exists()) {
//					copy(dbSrcFile, dbDestFile);
//				}
//			}
//
//			if (gstSrcFile != null) {
//				File gstDestFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TRAINING_SET + ".gst");
//				if (!gstDestFile.exists()) {
//					copy(gstSrcFile, gstDestFile);
//				}
//			}
//
//			if (gstSrcFile != null) {
//				File tfDestFile = new File(applicationSmart.DB_DIR + "/" + ApplicationROBOTIS.TF_OC_LABEL);
//				if (!tfDestFile.exists()) {
//					copy(tfSrcFile, tfDestFile);
//				}
//			}
//		}
		
		try {
			checkDir(context, applicationSmart);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void copy(File srcFile, File destFile) {
		try {
			FileInputStream fis = new FileInputStream(srcFile);
			FileOutputStream fos = new FileOutputStream(destFile);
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

	// ���� ����� ���ο� ����� �ű� \SmartOllo => \Robotis\smart 
//	private static void oldPathToNewPath(Context context) {
//		ApplicationSmart applicationSmart = (ApplicationSmart) context;
//		File oldFile = new File(applicationSmart.SD_CARD + "/SmartOllo");
//		
//		if (oldFile.exists()) {
//			File robotisHome = new File(applicationSmart.ROBOTIS);
//			if (!robotisHome.exists()) {
//				robotisHome.mkdir();
//			}
//			oldFile.renameTo(new File(applicationSmart.SMART));
//			
//			context.sendBroadcast(new Intent(
//					Intent.ACTION_MEDIA_MOUNTED,
//					Uri.parse("file://" + new File(((ApplicationSmart) context).SMART))));
//		}
//	}
}

