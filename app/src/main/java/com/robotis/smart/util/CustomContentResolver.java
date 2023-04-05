package com.robotis.smart.util;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.media.MediaScannerConnection.OnScanCompletedListener;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.CountDownTimer;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio.Media;
import android.util.Log;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;

import java.io.File;
import java.util.ArrayList;

public class CustomContentResolver {
	
	Activity mActivity;
	String mPath;
	
	public void start(final Activity activity, final String path) {
		mActivity = activity;
		mPath = path;
		
		if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
			new DeleteContentTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
		else
			new DeleteContentTask().execute(null, null, null);
	}

	int mProgressValue;
	
	public int modifyFolderFormat(Activity activity, String id) {
		int rowCount = -1;
		
		Uri uri = MediaStore.Files.getContentUri("external");
		Cursor cursor = null;
		String sortOrder = null;
		String selection = Media._ID + " = " + "'" + id + "'";
		cursor = mActivity.getContentResolver().query(
				uri, new String[] {"format"}, selection, null, sortOrder);
		if (cursor != null && cursor.getCount() > 0) {
			while (cursor.moveToNext()) {
				if (!"12289".equals(cursor.getString(0))) {
					ContentValues values = new ContentValues();
					values.put("format" , 0x3001);
//					String where = Media._ID + " = " + "'" + "?" + "'";
//					String[] selectionArgs = {"id"};
					String where = Media._ID + " = " + "'" + id + "'";
					String[] selectionArgs = null;
					try {
						rowCount = activity.getContentResolver().update(MediaStore.Files.getContentUri("external"), values, where, selectionArgs);
					} catch (Exception e) {
						Log.e("ROBOTIS", e.toString());
						e.printStackTrace();
						rowCount = -1;
					}					
				}
			}
		}
		
		if (cursor != null) {
			cursor.close();
		}
		
		return rowCount;
	}
	
	public Uri insertFolderFormat(Activity activity, String path) {
		ContentValues values = new ContentValues();
		values.put(MediaStore.MediaColumns.DATA, path);
		values.put("format" , 0x3001);
		values.put(MediaStore.MediaColumns.DATE_MODIFIED, System.currentTimeMillis() / 1000);
		return activity.getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
	}
	
	private ArrayList<File> mFileList;;
	public void recurse(File dirFile, int depth) {
		mFileList.add(dirFile);
		
		String contents[] = dirFile.list();
		if (contents != null) { 
			for (int i = 0; i < contents.length; i++) {
				File child = new File(dirFile, contents[i]);

				if (child.isDirectory()) {
					recurse(child, depth + 1);
				} else {
					mFileList.add(child);
				}
			}
		}
	}
	
	private class DeleteContentTask extends AsyncTask<String, Void, Void>
	{
		ProgressDialog mDlgProgress;
		
		@Override
		protected void onPreExecute() {
			mDlgProgress = new ProgressDialog(mActivity);
			mDlgProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			mDlgProgress.setCancelable(false);
			mDlgProgress.setMessage(mActivity.getString(R.string.media_scan_search));
			mDlgProgress.show();
		}

		@Override
		protected Void doInBackground(String... params)
		{
			// search to delete
			Uri uri = MediaStore.Files.getContentUri("external");
			Cursor cursor = null;
			String sortOrder = Media.DATA + ", " + Media._ID + " ASC";
			String selection = Media.DATA + " LIKE " + "'" + mPath + "/%'" + " OR " + Media.DATA + " = " + "'" + mPath + "'";;
			cursor = mActivity.getContentResolver().query(
					uri, new String[] {Media.DATA, Media._ID}, selection, null, sortOrder);
			if (cursor != null) {
				mDlgProgress.setMax(cursor.getCount());
				mProgressValue = 1;
				Log.i("ROBOTIS", "# db count : " + cursor.getCount());
				
				while (cursor.moveToNext()) {
					String data = cursor.getString(0);
					String id = cursor.getString(1);
					
//					Log.i("ROBOTIS", "- db : " + data);
					if (data != null && !new File(data).exists()) {
						String where = MediaStore.Files.FileColumns._ID + " = " + "'" + id + "'";
						int rowCount = mActivity.getContentResolver().delete(MediaStore.Files.getContentUri("external"), where, null);
						Log.i("ROBOTIS", "- " + rowCount + " deleted.");
					}
					mDlgProgress.setProgress(mProgressValue++);
				}
			}
			if (cursor != null) cursor.close();
			
			return null;
		}
		
		@Override
		protected void onPostExecute(Void result) {
			mDlgProgress.dismiss();
			
			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
            if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
                new UpdateContentTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
            else
                new UpdateContentTask().execute(null, null, null);
		}
	}
	
	private class UpdateContentTask extends AsyncTask<String, Void, Void>
	{
		ProgressDialog mDlgProgress;
		
		final CountDownTimer cdTimer = new CountDownTimer(2000, 2000) {
			@Override
			public void onTick(long millisUntilFinished) {
			}
			
			@Override
			public void onFinish() {
				if (mDlgProgress != null && mDlgProgress.isShowing()) {
					mDlgProgress.dismiss();						
					Toast.makeText(mActivity, mActivity.getString(R.string.media_scan_error), Toast.LENGTH_SHORT).show();
				}
			}
		};
		
		@Override
		protected void onPreExecute() {
			mDlgProgress = new ProgressDialog(mActivity);
			mDlgProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			mDlgProgress.setCancelable(false);
			mDlgProgress.setMessage(mActivity.getString(R.string.media_scan_update));
			mDlgProgress.show();
			
			cdTimer.start();
		}

		@Override
		protected Void doInBackground(String... params)
		{
			int folderCount = 0;
			int fileCount = 0;
			
			// update
			mFileList = new ArrayList<File>();
			recurse(new File(mPath), 0);
			if (mFileList.indexOf(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR)) < 0) {
				mFileList.add(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).ROBOPLUS_DIR));
			}
			
			if (mFileList.size() > 0) {
				Log.i("ROBOTIS", "# files count : " + mFileList.size());
				mDlgProgress.setMax(mFileList.size());
				mProgressValue = 1;
				
				for (int i = 0; i < mFileList.size(); i++) {
					String path = mFileList.get(i).getAbsolutePath();
//					Log.i("ROBOTIS", "- file : " + " : " + path);
					if (new File(path).isDirectory()) {
						Uri uri = MediaStore.Files.getContentUri("external");
						Cursor cursor = null;
						String sortOrder = null;
						String selection = Media.DATA + " = " + "'" + path + "'";
						cursor = mActivity.getContentResolver().query(
								uri, new String[] {Media._ID}, selection, null, sortOrder);
						if (cursor == null || cursor.getCount() <= 0) {
							insertFolderFormat(mActivity, path);
							Log.i("ROBOTIS", "insert : " + " : " + path);
						} else {
							while (cursor.moveToNext()) {
								int rowCount = modifyFolderFormat(mActivity, cursor.getString(0));
								Log.i("ROBOTIS", "update : " + rowCount + " : " + cursor.getString(0) + " " + path);
							}
						}
						
						if (cursor != null) {
							cursor.close();
						}
						
						folderCount++;
					} else {
						Uri uri = MediaStore.Files.getContentUri("external");
						Cursor cursor = null;
						String sortOrder = null;
						String selection = Media.DATA + " = " + "'" + path + "'";
						cursor = mActivity.getContentResolver().query(
								uri, new String[] {Media.DATA}, selection, null, sortOrder);
						if (cursor == null || cursor.getCount() <= 0) {
							MediaScannerConnection.scanFile(mActivity, new String[] {path}, null, new OnScanCompletedListener() {
								@Override
								public void onScanCompleted(String path, Uri uri) {
									synchronized (cdTimer) {
										cdTimer.cancel();
										cdTimer.start();								
									}
								}
							});	
						} else {
							synchronized (cdTimer) {
								cdTimer.cancel();
								cdTimer.start();								
							}
						}
						
						if (cursor != null) {
							cursor.close();
						}
						
						fileCount++;
					}
					
					mDlgProgress.setProgress(mProgressValue++);
				}
				Log.i("ROBOTIS", "# files count : " + fileCount + " / " + folderCount);
			}
			
			return null;
		}
		
		@Override
		protected void onPostExecute(Void result) {
			if (mDlgProgress != null && mDlgProgress.isShowing()) {
				if (mProgressValue > mDlgProgress.getMax()) {
					mDlgProgress.dismiss();
					Toast.makeText(mActivity, mActivity.getString(R.string.media_scan_complete), Toast.LENGTH_SHORT).show();
//					Log.i("ROBOTIS", "# get files end. temp");
				}
			}
		}
	}
}