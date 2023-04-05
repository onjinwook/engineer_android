package com.robotis.smart.util;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.media.MediaScannerConnection.MediaScannerConnectionClient;
import android.net.Uri;
import android.os.CountDownTimer;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.provider.MediaStore.Audio;
import android.provider.MediaStore.Images;
import android.provider.MediaStore.Images.Media;
import android.provider.MediaStore.Video;
import android.util.Log;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;

import java.io.File;
import java.util.ArrayList;

public class CustomMediaScanner_backup implements MediaScannerConnectionClient {
	private MediaScannerConnection mMs;
	private File mFile;
	private ArrayList<File> mFileList;
	int mCompletedNo = 1;
	
	CountDownTimer mTimer;
//	boolean mShowDialog;
//	public ProgressDialog mDialog;
//	int mProgress;
	Context mContext;
	Activity mActivity;
	
//	int mScanFileCount = 0;
	
//	Handler mHandler = new Handler(new Callback() {
//		
//		@Override
//		public boolean handleMessage(Message msg) {
//			switch (msg.what) {
//				case 0: 
//				{
////					try {
////						// ������� 80% �����̸� ��ĳ�� ���з� ����
////						if (((float)mProgress / mFileList.size()) * 100f < 80) {
////							new File(ApplicationROBOTIS.SMART_DIR + "/" + ".nomedia").createNewFile();
////							
//////							mContext.sendBroadcast(new Intent(
//////									Intent.ACTION_MEDIA_MOUNTED,
//////		//							Uri.parse("file://" + Environment.getExternalStorageDirectory())));
//////									Uri.parse("file://" + new File(((SmartApplication) mContext).SMART))));
////						} else {
////						}
////					} catch (IOException e) {
////						e.printStackTrace();
////					}
//					
//					mDialog.dismiss();
//					
//					break;
//				}
//				case 1:
//				{
//					mProgress = 0;
//					
//					mDialog.setMax(mFileList.size());
//					mDialog.setProgress(mProgress);
//					mDialog.show();
//					
//					break;
//				}
//				case 2:
//				{
////					Toast.makeText(mContext, mContext.getString(R.string.loading_list), Toast.LENGTH_SHORT).show();
//					break;
//				}
//				default:
//					break;
//			}
//			return true;
//		}
//	});

	public CustomMediaScanner_backup(Context context, int timeLimit) {
		mContext = context;
	    mMs = new MediaScannerConnection(context, this);
	    
	    if (timeLimit > 0) {
	    	mTimer = new CountDownTimer(timeLimit, 1000) {
				@Override
				public void onTick(long millisUntilFinished) {
				}
				
				@Override
				public void onFinish() {
					mMs.disconnect();
				}
			};	    	
	    }
	}
	
//	public CustomMediaScanner(Activity activity, boolean showDialog, int timeLimit) {
//		mActivity = activity;
//		mContext = mActivity.getApplicationContext();
//	    mMs = new MediaScannerConnection(activity, this);
//	    
//	    if (timeLimit > 0) {
//	    	mTimer = new CountDownTimer(timeLimit, 1000) {
//				@Override
//				public void onTick(long millisUntilFinished) {
//				}
//				
//				@Override
//				public void onFinish() {
//					if (mDialog != null && mDialog.isShowingCustom()) {
//						mHandler.sendEmptyMessage(0);
//					}
//					
//					mMs.disconnect();
//				}
//			};	    	
//	    }
//	    
//		mShowDialog = showDialog;
//		
//		mDialog = new ProgressDialog(mActivity);
//		mDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
//		mDialog.setCancelable(false);
//	}

	@Override
	public void onMediaScannerConnected() {
//		mHandler.sendEmptyMessage(2);
		
		new Thread(new Runnable() {
			
			@Override
			public void run() {
//				recurse(mFile, 0);
//				
//				if (mShowDialog) {
//					mHandler.sendEmptyMessage(1);
//				}
//				
//				mScanFileCount = 0;
//				
//				for (File file : mFileList) {
//					if (mMs.isConnected()) {
//						mScanFileCount++;
//						
//						if (file.getAbsolutePath().endsWith(ApplicationROBOTIS.HIDDEN_FILE)) {
//							mMs.scanFile(file.getAbsolutePath(), null);
//							mMs.scanFile(file.getAbsolutePath().replace(ApplicationROBOTIS.HIDDEN_FILE, ""), null);
//						} else {
//							mMs.scanFile(file.getAbsolutePath(), null);
//							mMs.scanFile(file.getAbsolutePath() + ApplicationROBOTIS.HIDDEN_FILE, null);
//						}
//					}
//				}
//				
//				if (mTimer != null) {
//					mTimer.start();
//				}
				
				boolean display = PreferenceManager.getDefaultSharedPreferences(mContext).getBoolean(mContext.getString(R.string.setting_image_display_in_gallery), false);
				Log.i("ROBOTIS", "------------ display : " + display);
				
				// 직접 미디어 Data 먼저 업데이트 (파일까지 삭제를 방지하기 위해)
				Uri uri1 = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
				Cursor cursor1 = null;
				String sortOrder1 = null;
				String selection1 = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				cursor1 = mContext.getContentResolver().query(
					    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[] {Media._ID, Media.DATA, Media.MIME_TYPE}, selection1, null, sortOrder1);
				if (cursor1 != null) {
					while (cursor1.moveToNext()) {
						String selectionUpdate = Media.DATA + " = " + "'" + cursor1.getString(1) + "'";
						ContentValues valuesUpdate = new ContentValues(1);
			            valuesUpdate.put(Images.Media.DATA, cursor1.getString(1) + "_delete");
						mContext.getContentResolver().update(uri1, valuesUpdate, selectionUpdate, null);
					}
				}
				if (cursor1 != null) cursor1.close();

				Uri uri2 = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
				Cursor cursor2 = null;
				String sortOrder2 = null;
				String selection2 = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				cursor2 = mContext.getContentResolver().query(
					    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, new String[] {Media._ID, Media.DATA, Media.MIME_TYPE}, selection2, null, sortOrder2);
				if (cursor2 != null) {
					while (cursor2.moveToNext()) {
						String selectionUpdate = Media.DATA + " = " + "'" + cursor2.getString(1) + "'";
						ContentValues valuesUpdate = new ContentValues(1);
			            valuesUpdate.put(Video.Media.DATA, cursor2.getString(1) + "_delete");
						mContext.getContentResolver().update(uri2, valuesUpdate, selectionUpdate, null);
					}
				}
				if (cursor2 != null) cursor2.close();

				Uri uri3 = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
				Cursor cursor3 = null;
				String sortOrder3 = null;
				String selection3 = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				cursor3 = mContext.getContentResolver().query(
					    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, new String[] {Media._ID, Media.DATA, Media.MIME_TYPE}, selection3, null, sortOrder3);
				if (cursor3 != null) {
					while (cursor3.moveToNext()) {
						String selectionUpdate = Media.DATA + " = " + "'" + cursor3.getString(1) + "'";
						ContentValues valuesUpdate = new ContentValues(1);
			            valuesUpdate.put(Audio.Media.DATA, cursor3.getString(1) + "_delete");
						mContext.getContentResolver().update(uri3, valuesUpdate, selectionUpdate, null);
					}
				}
				if (cursor3 != null) cursor3.close();

				// 직접 미디어 Data 삭제 (파일까지 삭제됨)
				Uri uriImage = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
				String selectionImage = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				mContext.getContentResolver().delete(uriImage, selectionImage, null);

				Uri uriVideo = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
				String selectionVideo = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				mContext.getContentResolver().delete(uriVideo, selectionVideo, null);

				Uri uriAudio = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
				String selectionAudio = Media.DATA + " LIKE " + "'" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "%'";
				mContext.getContentResolver().delete(uriAudio, selectionAudio, null);

				if (display) {
					recurse(mFile, 0);

//					if (mShowDialog) {
//						mHandler.sendEmptyMessage(1);
//					}
//
//					mScanFileCount = 0;

					for (File file : mFileList) {
						if (file.getAbsolutePath().startsWith(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR)
								&& (file.getAbsolutePath().indexOf("/Bg/") >= 0 || file.getAbsolutePath().indexOf("/Fg/") >= 0)) {
							ContentValues values = new ContentValues(4);
				            values.put(Images.Media.TITLE, file.getName());
				            values.put(Images.Media.DISPLAY_NAME, file.getName());
				            values.put(Images.Media.MIME_TYPE, "image/jpeg");
				            values.put(Images.Media.DATA, file.getAbsolutePath());
				            mContext.getContentResolver().insert(Images.Media.EXTERNAL_CONTENT_URI, values);
//				            Log.i("ROBOTIS", "1. " + file.getName());
						} else if (file.getAbsolutePath().startsWith(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR)
								&& (file.getAbsolutePath().indexOf("/Video/") >= 0)) {
							ContentValues values = new ContentValues(3);
							values.put(MediaStore.Video.Media.TITLE, file.getName());
							values.put(MediaStore.Video.Media.MIME_TYPE, "video/3gp");
							values.put(MediaStore.Video.Media.DATA, file.getAbsolutePath());
							mContext.getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
//							Log.i("ROBOTIS", "2. " + file.getName());
						} else if (file.getAbsolutePath().startsWith(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR)
								&& (file.getAbsolutePath().indexOf("/Audio/") >= 0)) {
//							Intent intent = new Intent();
//							intent.putExtra(MediaStore.Audio.Media.DATA, mAudioList.get(position).path);
//							intent.putExtra(MediaStore.Audio.Media.TITLE, mAudioList.get(position).title);
//							intent.putExtra(MediaStore.Audio.Media.DISPLAY_NAME, mAudioList.get(position).fileName);
//							intent.putExtra(MediaStore.Audio.Media.MIME_TYPE, mAudioList.get(position).mimeType);
							ContentValues values = new ContentValues(3);
							values.put(MediaStore.Audio.Media.TITLE, file.getName());
							values.put(MediaStore.Audio.Media.MIME_TYPE, "audio");
							values.put(MediaStore.Audio.Media.DATA, file.getAbsolutePath());
							mContext.getContentResolver().insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values);
						} else {
//							Log.i("ROBOTIS", "3. " + file.getName());
						}
					}
					
					if (mTimer != null) {
						mTimer.start();
					}
				}
				
				// 검색 예
//				Cursor cursorSearch = null;
//				String sortOrderSearch = null;
//				String selectionSearch = Media.DATA + " LIKE " + "'" + ApplicationROBOTIS.SMART_DIR + "%'";
//				cursorSearch = mContext.getContentResolver().query(
//					    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[] {Media._ID, Media.DATA, Media.MIME_TYPE}, selectionSearch, null, sortOrderSearch);
//				if (cursorSearch != null) {
//					Log.i("ROBOTIS", "------------ cursor : " + cursorSearch.getCount());
//					while (cursorSearch.moveToNext()) {
//						Log.i("ROBOTIS", cursorSearch.getString(1));
//					}
//				}
//				
//				if (cursorSearch != null) cursorSearch.close();
			}
		}).start();
	}

	@Override
	public void onScanCompleted(String path, Uri uri) {
//	    mScanFileCount--;
//	    if (mScanFileCount <= 0) {
//	    	mMs.disconnect();
//	    }
//	    
//	    if (mDialog != null) {
//	    	mDialog.setProgress(++mProgress);
//	    	if (mDialog.getProgress() == mDialog.getMax()) {
//	    		mDialog.dismiss();
//	    		if (mTimer != null) {
//	    			mTimer.cancel();
//	    			mTimer = null;
//	    		}
//	    	}
//	    }
	    
	    if (mTimer != null) {
			mTimer.cancel();
			mTimer.start();
		}
	}
	
	public void scan(File f) {
		mFile = f;
	    mFileList = new ArrayList<File>();
	    
	    if (!mMs.isConnected()) {
	    	mMs.connect();	
	    }
	}
	
	public void stop() {
		mMs.disconnect();
	}
	
	void recurse(File dirFile, int depth) {
		mFileList.add(dirFile);
		
		String contents[] = dirFile.list();
		if (contents != null) { 
			for (int i = 0; i < contents.length; i++) {
//				System.out.println(contents[i]);
				File child = new File(dirFile, contents[i]);
				
				mFileList.add(child);
				
				if (child.isDirectory()) {
					recurse(child, depth + 1);
				}
			}
		}
	}
	
	public boolean isMediaScannerRunning() {
		Cursor query = mContext.getContentResolver().query(MediaStore.getMediaScannerUri(), new String[]{MediaStore.MEDIA_SCANNER_VOLUME}, null, null, null);
		if (query != null) {
			if (query.moveToFirst()) {
				int columnIndex = query.getColumnIndex(MediaStore.MEDIA_SCANNER_VOLUME);
				String volumeName = query.getString(columnIndex);
				if (volumeName != null) {
					return true;
				}
			}
			query.close();
		}
		return false;
	}
}
