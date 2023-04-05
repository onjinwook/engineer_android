package com.robotis.smart.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.DB.*;

import static com.robotis.sdk.connection.ApplicationROBOTIS.DB_NAME;

public class DBHelper extends SQLiteOpenHelper {
	private static final int DB_VERSION = 3;
//	public static String DB_LANGUAGE = "";
	
	public DBHelper(Context context, String language) {
		// FIXMED: Dir.DB_DIR �� null/null �ΰ�찡 ����
		// 10-30 15:26:44.270: E/AndroidRuntime(22470): Caused by: java.lang.IllegalArgumentException: File null/null/Db/Smart.db contains a path separator
		// ȣ���� Ȯ��

		super(context, ((ApplicationROBOTIS) context).DB_DIR + "/" + DB_NAME + language, null, DB_VERSION);
//		super(context, "null/nulll" + "/" + DB_NAME + DB_LANGUAGE, null, DB_VERSION);
	}

	public DBHelper(Context context, String dbDir, String language) {
		// FIXMED: Dir.DB_DIR �� null/null �ΰ�찡 ����
		// 10-30 15:26:44.270: E/AndroidRuntime(22470): Caused by: java.lang.IllegalArgumentException: File null/null/Db/Smart.db contains a path separator
		// ȣ���� Ȯ��

		super(context, dbDir + "/" + DB_NAME + "-" + language, null, DB_VERSION);
//		super(context, "null/nulll" + "/" + DB_NAME + DB_LANGUAGE, null, DB_VERSION);
	}

	public DBHelper(Context context, String name, CursorFactory factory, int version) {
		super(context, name, factory, version);
	}
	
	@Override
	public void onCreate(SQLiteDatabase db) {//NOT NULL DEFAULT 0
		db.execSQL("CREATE TABLE " + MediaTable.TABLE_NAME + " ("
				+ MediaTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ MediaTable.ITEM_NO + " INTEGER,"
				+ MediaTable.PATH + " TEXT NOT NULL,"
				+ MediaTable.FILE_NAME + " TEXT NOT NULL,"
				+ MediaTable.TYPE + " TEXT NOT NULL,"
				+ MediaTable.DESCRIPTION + " TEXT,"
				+ MediaTable.ETC + " TEXT,"
				+ MediaTable.DPI + " INTEGER DEFAULT 320"
				+ ");");
		
		db.execSQL("CREATE TABLE " + TextTable.TABLE_NAME + " ("
				+ TextTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ TextTable.ITEM_NO + " INTEGER,"
				+ TextTable.TEXT + " TEXT NOT NULL,"
				+ TextTable.TYPE + " TEXT,"
				+ TextTable.ETC + " TEXT"
				+ ");");

		db.execSQL("CREATE TABLE " + UserDataTable.TABLE_NAME + " ("
				+ UserDataTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ UserDataTable.ITEM_NO + " INTEGER,"
				+ UserDataTable.TEXT + " TEXT NOT NULL,"
				+ UserDataTable.TYPE + " TEXT,"
				+ UserDataTable.ETC + " TEXT"
				+ ");");
		
		db.execSQL("CREATE TABLE " + PhoneTable.TABLE_NAME + " ("
				+ PhoneTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ PhoneTable.ITEM_NO + " INTEGER,"
				+ PhoneTable.PHONE_NO + " TEXT NOT NULL,"
				+ PhoneTable.TYPE + " TEXT,"
				+ PhoneTable.ETC + " TEXT"
				+ ");");
		
		db.execSQL("CREATE TABLE " + AppTable.TABLE_NAME + " ("
				+ AppTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ AppTable.ITEM_NO + " INTEGER,"
				+ AppTable.TITLE + " TEXT,"
				+ AppTable.PACKAGE_NAME + " TEXT,"
				+ AppTable.ETC + " TEXT"
				+ ");");
	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		// TODO Ŀ��� ó�� �� ��
		if (oldVersion < 3) {
			db.execSQL("CREATE TABLE " + UserDataTable.TABLE_NAME + " ("
			+ UserDataTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
					+ UserDataTable.ITEM_NO + " INTEGER,"
					+ UserDataTable.TEXT + " TEXT NOT NULL,"
					+ UserDataTable.TYPE + " TEXT,"
					+ UserDataTable.ETC + " TEXT"
					+ ");");
		}
	}
	
	@Override
	public void onOpen(SQLiteDatabase db) {
		super.onOpen(db);
	}

	public SQLiteDatabase getReadableDB() throws Exception {
		try {
			return getReadableDatabase();
		} catch (Exception e) {
			throw e;
		}
	}
	
	public SQLiteDatabase getWritableDB() throws Exception {
		try {
			return getWritableDatabase();
		} catch (Exception e) {
			throw e;
		}
	}
}