package com.robotis.smart.util;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.media.MediaScannerConnection.MediaScannerConnectionClient;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import com.robotis.smart.R;

import java.io.File;
import java.util.ArrayList;

public class CustomMediaScanner implements MediaScannerConnectionClient {
	public static int WAITING_LIMIT_TIME = 2000;
	
	private MediaScannerConnection mMs;
	private File mFile;
	private ArrayList<File> mFileList;
	int mCompletedNo = 1;
	
	CountDownTimer mTimer;
	boolean mShowDialog;
	public ProgressDialog mDialog;
	int mProgress;
	Context mContext;
	Activity mActivity;
	
	int mScanFileCount = 0;
	
	Handler mHandler = new Handler(new Callback() {
		
		@Override
		public boolean handleMessage(Message msg) {
			switch (msg.what) {
				case 0: 
				{
//					try {
//						// 占쏙옙占쏙옙占쏙옙占� 80% 占쏙옙占쏙옙占싱몌옙 占쏙옙캐占쏙옙 占쏙옙占싻뤄옙 占쏙옙占쏙옙
//						if (((float)mProgress / mFileList.size()) * 100f < 80) {
//							new File(ApplicationROBOTIS.SMART + "/" + ".nomedia").createNewFile();
//							
////							mContext.sendBroadcast(new Intent(
////									Intent.ACTION_MEDIA_MOUNTED,
////		//							Uri.parse("file://" + Environment.getExternalStorageDirectory())));
////									Uri.parse("file://" + new File(((ApplicationROBOTIS) mContext).SMART))));
//						} else {
//						}
//					} catch (IOException e) {
//						e.printStackTrace();
//					}
					
					if (mDialog.isShowing()) { 
						mDialog.dismiss();
					}
					
					break;
				}
				case 1:
				{
					mDialog.setMax(mFileList.size());
					mDialog.show();
					
					mProgress = 0;
					mDialog.setProgress(mProgress);
					
					break;
				}
				case 2:
				{
					Toast.makeText(mContext, mContext.getString(R.string.loading_list), Toast.LENGTH_SHORT).show();
					break;
				}
				default:
					break;
			}
			return true;
		}
	});

	public CustomMediaScanner(Context context, int timeLimit) {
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
	
	public CustomMediaScanner(Activity activity, boolean showDialog, int timeLimit) {
		mActivity = activity;
		mContext = mActivity.getApplicationContext();
	    mMs = new MediaScannerConnection(activity, this);
	    
	    if (timeLimit > 0) {
	    	mTimer = new CountDownTimer(timeLimit, 1000) {
				@Override
				public void onTick(long millisUntilFinished) {
				}
				
				@Override
				public void onFinish() {
					if (mDialog != null && mDialog.isShowing()) {
						mHandler.sendEmptyMessage(0);
					}
					
					mMs.disconnect();
				}
			};	    	
	    }
	    
		mShowDialog = showDialog;
		
		mDialog = new ProgressDialog(mActivity);
		mDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
		mDialog.setCancelable(false);
	}

	@Override
	public void onMediaScannerConnected() {
		mHandler.sendEmptyMessage(2);
		
		new Thread(new Runnable() {
			
			@Override
			public void run() {
				recurse(mFile, 0);
				
				if (mShowDialog) {
					mHandler.sendEmptyMessage(1);
				}
				
				mScanFileCount = 0;
				
				Log.i("ROBOTIS", "mediascan started");
				try {
					for (File file : mFileList) {
						if (mMs.isConnected()) {
							mScanFileCount++;
							mMs.scanFile(file.getAbsolutePath(), null);						
						}
					}
				} catch (Exception e) {
//					e.printStackTrace();
					Log.e("ROBOTIS", e.toString());
				}
				Log.i("ROBOTIS", "mediascan end");
				
				if (mTimer != null) {
					mTimer.start();
				}
			}
		}).start();
	}

	@Override
	public void onScanCompleted(String path, Uri uri) {
	    mScanFileCount--;
	    if (mScanFileCount <= 0) {
	    	mMs.disconnect();
	    }
	    
	    if (mDialog != null) {
	    	mDialog.setProgress(++mProgress);
	    	if (mDialog.getProgress() == mDialog.getMax()) {
	    		if (mDialog.isShowing()) { 
					mDialog.dismiss();
	    		}
	    		
	    		if (mTimer != null) {
	    			mTimer.cancel();
	    			mTimer = null;
	    		}
	    	}
	    }
	    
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

				if (child.isDirectory()) {
					recurse(child, depth + 1);
				} else {
					mFileList.add(child);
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
