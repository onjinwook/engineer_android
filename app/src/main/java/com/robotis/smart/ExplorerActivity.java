package com.robotis.smart;

import android.app.Activity;
import android.app.ListActivity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.robotis.sdk.connection.ApplicationROBOTIS;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class ExplorerActivity extends ListActivity implements OnItemClickListener {
	public static String RET_STRING_PATH = "return01";
	public static String EXTRA_PATH = "extra_path";
	public static String EXTRA_IS_SAVE_MODE = "extra_is_save_mode";
	
	private String[] mItems;
	private String mTitle;
	private TextView mTitleView;
	
	private Comparator<File> mComparator;
	private File[] mCurrentFiles;
//	private FilenameFilter mFilter;
	
	private String mPath;
	private Button mBtnScan;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
//		requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.explorer);
		
//		mFilter = new FilenameFilter() {
//			public boolean accept(File dir, String filename) {
//				if (new File(dir, filename).isDirectory()) 
//					return true;
//				
//				return filename.toUpperCase().endsWith(".TSKX");
//			}
//		};
		
		mComparator = new Comparator<File>() {
			public int compare(File object1, File object2) {
				String fileName1 = (object1.isDirectory()) ? "/" + object1.getName() : object1.getName();
				String fileName2 = (object2.isDirectory()) ? "/" + object2.getName() : object2.getName();
				
				return fileName1.compareToIgnoreCase(fileName2);
			}
		};
		
//		mTitle = Environment.getExternalStorageDirectory().getAbsolutePath()  + File.separator + getString(R.string.home_folder1)  + File.separator + getString(R.string.home_folder2);
		mTitle = ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR;
		if (mPath != null) {
			mTitle = mPath;
		}
		
		mBtnScan = (Button) findViewById(R.id.scan_button);
		setButtonText();
		mBtnScan.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View arg0) {
				//TODO
				Intent data = new Intent();
				data.putExtra(RET_STRING_PATH, mTitle);
				setResult(RESULT_OK, data);
				finish();
			}
		});
		
//		setTitle(mTitle);
		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.explorer_title);
		mTitleView = (TextView) findViewById(R.id.title);
		mTitleView.setText(mTitle);
		mTitleView.setSelected(true);
		
//		mCurrentFiles = new File(mTitle).listFiles(mFilter);
		mCurrentFiles = new File(mTitle).listFiles();
		getFilesList();
		
		getListView().setOnItemClickListener(this);
	}

	private void getFilesList() {
		if (mCurrentFiles == null || mComparator == null) {
			return;
		}
		
		Arrays.sort(mCurrentFiles, mComparator);
		
		int index = 1;
		mItems = new String[mCurrentFiles.length + 1];
		
		mItems[0] = "..";
		for (File file : mCurrentFiles) {
			mItems[index++] = (file.isDirectory()) ? "/" + file.getName() : file.getName();
		}
		setListAdapter(new MyArrayAdapter(this));
	}

	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		Intent data = new Intent();
		
		if (arg2 == 0) {
			if (!mTitle.equals(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR)) {
//			if (!mTitle.equals(ApplicationROBOTIS.SMART_DIR)) {
				mTitle = mTitle.substring(0, mTitle.lastIndexOf("/"));
//				setTitle(mTitle);
				mTitleView.setText(mTitle);
				
//				mCurrentFiles = new File(mTitle).listFiles(mFilter);
				mCurrentFiles = new File(mTitle).listFiles();
				getFilesList();
				
				setButtonText();
			}
			return;
		}
		
		if (mCurrentFiles[arg2 - 1].isDirectory()) {
			mTitle = mCurrentFiles[arg2 - 1].getAbsolutePath();
//			setTitle(mTitle);
			mTitleView.setText(mTitle);
			
//			mCurrentFiles = new File(mCurrentFiles[arg2 - 1].getAbsolutePath()).listFiles(mFilter);
			mCurrentFiles = new File(mCurrentFiles[arg2 - 1].getAbsolutePath()).listFiles();
			getFilesList();
			
			setButtonText();
		}
	}
	
	public void setButtonText() {
		String currentFolder = "";
		try {
			currentFolder = mTitle.split("/")[mTitle.split("/").length - 1];
		} catch (Exception e) {
			e.printStackTrace();
		}
		mBtnScan.setText(String.format(getString(R.string.menu_scan), currentFolder));
	}
	
	class ViewHolder {
		ImageView iv;
		TextView tv;
	}
	
	class MyArrayAdapter extends ArrayAdapter {
		Context context;
		
		public MyArrayAdapter(Context context) {
			super(context, R.layout.list_item, mItems);
			this.context = context;
		}
		
		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			ViewHolder holder;
			
			if(convertView == null) {
				holder = new ViewHolder();
				
				LayoutInflater inflater = ((Activity)context).getLayoutInflater();
				convertView = (View)inflater.inflate(R.layout.list_item, null);
				
				holder.iv = (ImageView)convertView.findViewById(R.id.item_image);
				holder.tv = (TextView)convertView.findViewById(R.id.item_text);
				
				holder.tv.setTextSize(15.0f);
				holder.tv.setTypeface(null, Typeface.BOLD);
				
				int textSize = (int)holder.tv.getTextSize();
				holder.tv.setPadding(textSize, 0, 0, 0);
				holder.tv.setSingleLine();
				
				convertView.setPadding(textSize, textSize / 2, textSize / 2, textSize / 2);
				
				holder.iv.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
								
				convertView.setTag(holder);
			}
			else
				holder = (ViewHolder)convertView.getTag();
			
			if(position == 0 || mItems[position].startsWith("/")) {
				holder.iv.setImageResource(R.drawable.icon_folder);
				holder.tv.setText(mItems[position].replaceFirst("/", ""));
			}
			else {
				holder.iv.setImageResource(R.drawable.icon_file);
				holder.tv.setText(mItems[position]);
			}
			
			return convertView;
		}
	}
}
