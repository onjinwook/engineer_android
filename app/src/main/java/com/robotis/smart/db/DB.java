package com.robotis.smart.db;

import android.provider.BaseColumns;

public final class DB {
	private DB() {}
	
	public static final class MediaTable implements BaseColumns {
		private MediaTable() {}
		
		public static final String TABLE_NAME = "media";
		
		public static final String ITEM_NO = "item_no";
		public static final String PATH = "path";
		public static final String FILE_NAME = "file_name";
		public static final String DESCRIPTION = "descripton";
		public static final String TYPE = "type"; // video, audio, bg, fg
		public static final String DPI = "dpi";
		public static final String ETC = "etc";
	}
	
	public static final class TextTable implements BaseColumns {
		private TextTable() {}
		
		public static final String TABLE_NAME = "text";
		
		public static final String ITEM_NO = "item_no";
		public static final String TEXT = "text";
		public static final String TYPE = "type";
		public static final String ETC = "etc";
	}

	public static final class UserDataTable implements BaseColumns {
		private UserDataTable() {}

		public static final String TABLE_NAME = "user_data";

		public static final String ITEM_NO = "item_no";
		public static final String TEXT = "text";
		public static final String TYPE = "type";
		public static final String ETC = "etc";
	}
	
	public static final class PhoneTable implements BaseColumns {
		private PhoneTable() {}
		
		public static final String TABLE_NAME = "phone";
		
		public static final String ITEM_NO = "item_no";
		public static final String PHONE_NO = "phone_no";
		public static final String TYPE = "type";
		public static final String ETC = "etc";
	}
	
	public static final class AppTable implements BaseColumns {
		private AppTable() {}
		
		public static final String TABLE_NAME = "app";
		
		public static final String ITEM_NO = "item_no";
		public static final String TITLE = "title";
		public static final String PACKAGE_NAME = "package_name";
		public static final String ETC = "etc";
	}
}
