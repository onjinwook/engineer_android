package com.robotis.smart;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Point;
import android.hardware.Camera;
import android.hardware.Camera.CameraInfo;
import android.hardware.Camera.PictureCallback;
import android.hardware.Camera.Size;
import android.media.CamcorderProfile;
import android.media.MediaRecorder;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.provider.MediaStore;
import android.provider.MediaStore.Images;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import static com.robotis.smart.CameraDataView.FUNCTION_OBJECT_CLASSIFIER;
import static com.robotis.smart.CameraDataView.FUNCTION_OBJECT_DETECT;
import static com.robotis.smart.CameraDataView.mFunction;

class CameraView extends SurfaceView implements SurfaceHolder.Callback, PictureCallback, Callback {
    public Camera mCamera;
    public SurfaceHolder mHolder;
    public static CameraData mData;
    public static CameraData mDataOld;
    public static Size mPreviewSize;
    public int mCameraId = Camera.CameraInfo.CAMERA_FACING_BACK;

    int mColorIndex = ControlTable.COLORS.UNKNOWN.index;
    boolean mDebugMode = false;
    boolean mTempImage = false;
    boolean mCanCapture = false;

    MediaRecorder mMediaRecorder;

    int mRequestedOrientation = -1;
    long mRecordStartTime = 0;
    int mTimeInterval = 1000;
    long mRecordStopTime = 0;
    long mCaptureTime = 0;
    String mSavedfilePath = null;

    // 640 x 480 에선 회면 회전 관련 정상 (Galaxy Tab 10.1 후면 카메라 320 x 240 미지원)
    // Point preViewSize = new Point(320, 240);
    // 수정시 CameraView.setBitmap 에서 resizeBitmap() 하는 부분 수정 해줄것
    Point preViewSize = new Point(640, 480);

    Activity mActivity;

    Handler mHandler;
    boolean mHandlerFlag = false;
    boolean mRunnableFlag = false;

    boolean mRunAsThread = false;

    Smart mSmart = null;
    SmartHandler mSmartHandler = null;

    ProcessTakePicture mPictureTaken;

    public static final String PREF_CAMERA_ID = "cameraId";

    public CameraView(Activity activity, AttributeSet attrs, boolean runAsThread) {
        super(activity, attrs);
        mCanCapture = false;
        mActivity = activity;
        mRunAsThread = runAsThread;
        init();
    }

    public CameraView(Activity activity, boolean runAsThread) {
        super(activity);
        mCanCapture = false;
        mActivity = activity;
        mRunAsThread = runAsThread;
        init();
    }

    public CameraView(Activity activity, int colorIndex, boolean runAsThread) {
		super(activity);
		this.mColorIndex = colorIndex;
		mCanCapture = false;
		mActivity = activity;
		mRunAsThread = runAsThread;
		init();
	}

	public void init() {
        mHolder = getHolder();
        mHolder.addCallback(this);
        mHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        mHandler = new Handler(this);
    }

	@SuppressLint("WrongConstant")
	public boolean openCamera() throws Exception {
		try
		{
			mRequestedOrientation = mActivity.getRequestedOrientation();

			releaseCamera();

			if (mCamera == null) {
			    try {
					mCamera = Camera.open();
				} catch (Exception e) {
					e.printStackTrace();
					Toast.makeText(getContext(), getContext().getString(R.string.error_camera_reboot), Toast.LENGTH_LONG).show();
					return false;
				}
			}

			setParamas(Camera.CameraInfo.CAMERA_FACING_BACK);
			mCanCapture = true;
		} catch (Exception e)
		{
			throw new Exception();
		}
    	return true;
	}

	@SuppressLint("WrongConstant")
    public boolean openCamera(int cameraId) {
    	mRequestedOrientation = mActivity.getRequestedOrientation();

    	releaseCamera();

    	if (mCamera == null) {
            mCameraId = cameraId;
            try {
            	if (cameraId > Camera.getNumberOfCameras() - 1) {
            		Toast.makeText(getContext(), getContext().getString(R.string.not_support_the_device), Toast.LENGTH_LONG).show();
            		return false;
            	}

				mCamera = Camera.open(cameraId);
			} catch (Exception e) {
				e.printStackTrace();
				Toast.makeText(getContext(), getContext().getString(R.string.error_camera_reboot), Toast.LENGTH_LONG).show();
				return false;
			}
        }

        setParamas(cameraId);
        mCanCapture = true;
        return true;
    }

	private void setParamas(int cameraId) {

		Camera.Parameters params = mCamera.getParameters();
//        params.setPreviewSize(320, 240);
        params.setPreviewSize(preViewSize.x, preViewSize.y);

        List<String> focusModes = params.getSupportedFocusModes();
		if (focusModes != null && focusModes .contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
			// set Camera parameters
			params.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
//			mCamera.setParameters(params);
//			mCamera.autoFocus(new AutoFocusCallback() {
//				@Override
//				public void onAutoFocus(boolean arg0, Camera arg1) {
//				}
//			});
		}

		List<Size> sizes = params.getSupportedPictureSizes();
		Size pictureSize = null;
		int pixcelSize = preViewSize.x * preViewSize.y * 2;
		boolean asc = true;

		if (sizes.get(0).width * sizes.get(0).height > sizes.get(sizes.size() - 1).width * sizes.get(sizes.size() - 1).height ) {
			asc = false;
		}

		if (asc) {
			for (Size size : sizes) {
				if (size.width * size.height >= pixcelSize) {
					pictureSize = size;
					break;
				}
			}
		} else {
			for (int index = sizes.size() - 1; index >= 0; index--) {
				if (sizes.get(index).width * sizes.get(index).height >= pixcelSize) {
					pictureSize = sizes.get(index);
					break;
				}
			}
		}

		if (pictureSize != null) {
			params.setPictureSize(pictureSize.width, pictureSize.height);
		}

        // info.orientation == 0 in case of Galaxy Tab 10.1
        // info.orientation == 90 in case of general phone

        mCamera.setDisplayOrientation(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));

        mCamera.setParameters(params);

        mPreviewSize = mCamera.getParameters().getPreviewSize();
//		Log.i("ROBOTIS", "############# mPreviewSize : " + mPreviewSize.width + " / " + mPreviewSize.height);

        mData = new CameraData(cameraId);
        mDataOld = new CameraData(cameraId);;

        try {
            mCamera.setPreviewDisplay(mHolder);
            mCamera.setPreviewCallback(previewCallback);
            mCamera.startPreview();
        } catch (IOException e) {
            mCamera.stopPreview();
            mCamera.release();
            mCamera = null;
        }
	}

	public void releaseCamera() {
		if (mActivity != null) {
			stopRecord();
		}

		if (mCamera != null) {
            try {
                mCamera.setPreviewCallback(null);
                mCamera.stopPreview();
                mCamera.release();
            } catch (Exception e) {
            } finally {
                mCamera = null;
            }
        }
	}

    public void surfaceCreated(SurfaceHolder holder) {
        try {
        	if (mCamera == null) {
        		openCamera(mCameraId);
        	}

        	mCamera.setPreviewDisplay(mHolder);
            mCamera.setPreviewCallback(previewCallback);

//            Camera.Parameters params = mCamera.getParameters();
//            List<String> focusModes = params.getSupportedFocusModes();
//            if (focusModes != null && focusModes.contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
//            	// set Camera parameters
//            	params.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
//    			mCamera.setParameters(params);
//            	mCamera.autoFocus(new AutoFocusCallback() {
//        			@Override
//        			public void onAutoFocus(boolean arg0, Camera arg1) {
//        			}
//        		});
//            }
        } catch (IOException e) {
            mCamera.stopPreview();
            mCamera.release();
            mCamera = null;
        } catch (Exception e) {
		}
    }

	public void surfaceDestroyed(SurfaceHolder holder) {
        releaseCamera();
    }

    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    long mDataOldUpdatedTime;

    Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
        @Override
        public void onPreviewFrame(byte[] yuvdata, Camera camera) {
//			Camera.Parameters p = mCamera.getParameters();
//			List<String> focusModes = p.getSupportedFocusModes();
//			if(focusModes != null && focusModes.contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
////				mCamera.autoFocus(null);
//			}

            if(yuvdata != null && mData != null){
				if (!mHandlerFlag)
				{
					if (mRunAsThread) {
						// kigate 얼굴 따라가는 속도 및 데이터 처리에 영향을 미침.
						if (Calendar.getInstance().getTimeInMillis() - mDataOldUpdatedTime <= 200)
						{
							return;
						}
					}

					Message msg = new Message();
					mYuvData = yuvdata;
					mHandler.sendMessage(msg);
				}

//				 if (!mRunnableFlag)
//				 {
//					 mYuvData = yuvdata;
//					 mHandler.post(mRunnable);
//				 }
			}

            mDataOldUpdatedTime = Calendar.getInstance().getTimeInMillis();
        }
    };

    byte[] mYuvData = null;
//    Runnable mRunnable = new Runnable()
//	{
//
//		@Override
//		public void run()
//		{
//			mRunnableFlag = true;
//
//			if (mColorIndex == ControlTable.COLORS.RGB.index ||
//					mColorIndex == ControlTable.COLORS.BLACK.index || mColorIndex == ControlTable.COLORS.RED.index || mColorIndex == ControlTable.COLORS.GREEN.index || mColorIndex == ControlTable.COLORS.BLUE.index) {
//	    		mDataOld.setBitmap(mData.getbitmap());
//	    		mData.setBitmap(mYuvData, mPreviewSize.width, mPreviewSize.height, mColorIndex);
//	    	}
//
//			mRunnableFlag = false;
//		}
//	};

	// handleMessage ��� runnable �� �����
	@Override
	public boolean handleMessage(Message msg)
	{
		mHandlerFlag = true;

		if (mColorIndex == ControlTable.COLORS.RGB.index ||
				mColorIndex == ControlTable.COLORS.BLACK.index || mColorIndex == ControlTable.COLORS.RED.index || mColorIndex == ControlTable.COLORS.GREEN.index || mColorIndex == ControlTable.COLORS.BLUE.index) {
    		mDataOld.setBitmap(mData.getbitmap());
			if (mFunction == FUNCTION_OBJECT_CLASSIFIER || mFunction == FUNCTION_OBJECT_DETECT) {
				mData.setBitmap(mYuvData, mPreviewSize.width, mPreviewSize.height, mColorIndex, false);
			} else {
				mData.setBitmap(mYuvData, mPreviewSize.width, mPreviewSize.height, mColorIndex, true);
			}

    		if (mRunAsThread) {
//    			post(CameraDataView.mRunnable);
    			Thread cameraDataThread = new Thread(CameraDataView.mRunnable);
    			cameraDataThread.setPriority(Thread.MIN_PRIORITY);
    			cameraDataThread.start();
    		}

    		mHandlerFlag = false;
    		return true;
    	}

		mHandlerFlag = false;
		return false;
	}

    public void setZoom(int value) {
    	if (mCamera == null) return;

    	Camera.Parameters params = mCamera.getParameters();
    	if (params.isZoomSupported()) {
    		if (value > params.getMaxZoom()) {
    			value = params.getMaxZoom();
    		}
    		params.setZoom(value);
			mCamera.setParameters(params);
    	}
    }

    public int getMaxZoom() {
    	if (mCamera == null) return 0;

    	Camera.Parameters params = mCamera.getParameters();
    	if (params.isZoomSupported()) {
    		return params.getMaxZoom();
    	}

    	return 0;
    }

    public int getZoom() {
    	if (mCamera == null) return 0;

    	Camera.Parameters params = mCamera.getParameters();
    	if (params.isZoomSupported()) {
    		return params.getZoom();
    	}

    	return 0;
    }

    public boolean record(boolean record) {
    	if (record) {
    		return startRecord();
    	} else {
    		return stopRecord();
    	}
    }

    synchronized public boolean capture(boolean debugMode) {
    	mDebugMode = debugMode;
    	long curTime = Calendar.getInstance().getTimeInMillis();

    	if (curTime - mCaptureTime > mTimeInterval) {
    		if (mCanCapture) {
    			mCanCapture = false;

    			mCamera.setPreviewCallback(null); // ��� ���, Galaxy S2 ���� ����¡��
    			mCamera.takePicture(null, null, this);
//    			onPictureTakenCustom();

//    	    	mCaptureTime = curTime;
    	    	return true;
    		}
    	}

    	return false;
    }

    synchronized public boolean capture(boolean debugMode, boolean tempImage) {
    	mTempImage = tempImage;
    	return capture(debugMode);
    }

    synchronized public boolean capture(boolean debugMode, Smart smart) {
    	mSmart = smart;
    	return capture(debugMode);
    }

	synchronized public boolean capture(boolean debugMode, SmartHandler smartHandler) {
		mSmartHandler = smartHandler;
		return capture(debugMode);
	}

	@SuppressLint("WrongConstant")
    private boolean startRecord() {
    	if (mCamera != null) {
    		if (mRecordStopTime >= 0) {
	            try {
	            	Camera.Parameters params = mCamera.getParameters();
	            	Calendar cal = Calendar.getInstance();
	            	SimpleDateFormat sdFormat = new SimpleDateFormat("yyyyMMddHHmmss");
	            	String filePath = ((ApplicationROBOTIS) getContext().getApplicationContext()).RECORDED_DIR + "/" + sdFormat.format(cal.getTime()) + ".3gp";

	            	mCamera.setParameters(params);
	                mCamera.stopPreview();
	                mCamera.unlock();

                	mMediaRecorder = new MediaRecorder();
	                mMediaRecorder.setCamera(mCamera);
	                mMediaRecorder.setAudioSource(MediaRecorder.AudioSource.CAMCORDER);
	                mMediaRecorder.setVideoSource(MediaRecorder.VideoSource.CAMERA);
	                mMediaRecorder.setProfile(CamcorderProfile.get(mCameraId, CamcorderProfile.QUALITY_LOW));
	                mMediaRecorder.setVideoSize(preViewSize.x, preViewSize.y);

					if (CameraView.getCameraInfoFacing(mCameraId) == CameraInfo.CAMERA_FACING_FRONT
							&& getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
						mMediaRecorder.setOrientationHint((360 - CameraDataView.getDisplayRotationDegree(getContext(), mCameraId)) % 360);
	                } else {
	                	mMediaRecorder.setOrientationHint(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));
	                }

	//    	        try {
	//    		        mMediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
	//    		        mMediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.DEFAULT);
	//    		        mMediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.DEFAULT);
	//    			} catch (IllegalStateException e) {
	//    				e.printStackTrace();
	//    			}
	                mMediaRecorder.setOutputFile(filePath);
	                mMediaRecorder.setPreviewDisplay(mHolder.getSurface());
	                mMediaRecorder.prepare();
	                mMediaRecorder.start();

	                mRequestedOrientation = mActivity.getRequestedOrientation();
	                switch (getResources().getConfiguration().orientation){
	                    case Configuration.ORIENTATION_PORTRAIT:
	                        if(android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO){
	                        	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
	                        } else {
	                            int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
		                        if(rotation == android.view.Surface.ROTATION_90 || rotation == android.view.Surface.ROTATION_180){
		                        	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
	                            } else {
	                            	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
	                            }
	                        }
	                    break;

	                    case Configuration.ORIENTATION_LANDSCAPE:
	                        if(android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO){
	                        	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
	                        } else {
	                            int rotation = mActivity.getWindowManager().getDefaultDisplay().getRotation();
	                            if(rotation == android.view.Surface.ROTATION_0 || rotation == android.view.Surface.ROTATION_90){
	                            	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
	                            } else {
	                            	mActivity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
	                            }
	                        }
	                    break;
	                }

	    	    	mRecordStartTime = Calendar.getInstance().getTimeInMillis();
	    	    	mRecordStopTime = -1;

	    	    	File file = new File(filePath);
					ContentValues values = new ContentValues(3);
					values.put(MediaStore.Video.Media.TITLE, file.getName());
					values.put(MediaStore.Video.Media.MIME_TYPE, "video/3gp");
					values.put(MediaStore.Video.Media.DATA, filePath);
					getContext().getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
	            } catch (Exception e) {
	            	e.printStackTrace();
	            	return false;
	            }
	            return true;
    		}
        }
    	return false;
    }

	@SuppressLint("WrongConstant")
    private boolean stopRecord() {
    	mActivity.setRequestedOrientation(mRequestedOrientation);

    	if (mCamera != null) {
    		if (mRecordStartTime > 0 && (Calendar.getInstance().getTimeInMillis() - mRecordStartTime > mTimeInterval)) {
		    	try {
		    		mMediaRecorder.stop();
		    		mMediaRecorder.reset();
		            mMediaRecorder.release();
		            mMediaRecorder = null;

					mCamera.reconnect();
					mCamera.setPreviewCallback(previewCallback);
					mCamera.startPreview();

					mRecordStopTime = Calendar.getInstance().getTimeInMillis();
			    	mRecordStartTime = -1;
				} catch (Exception e) {
					e.printStackTrace();
				}

		    	return true;
    		}
    	}
    	return false;
    }

    public void setColorIndex(int colorIndex) {
		this.mColorIndex = colorIndex;
    }

    public boolean hasFlash() {
        try {
            Camera.Parameters cameraParams = mCamera.getParameters();
            List<String> flashModes = cameraParams.getSupportedFlashModes();

            if (flashModes.contains(Camera.Parameters.FLASH_MODE_TORCH)) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setFlash(boolean on) {
    	if (mCameraId == Camera.CameraInfo.CAMERA_FACING_BACK) {
	        Camera.Parameters params = mCamera.getParameters();

	        if (on) {
	            params.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
	        } else {
	            params.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
	        }

	        mCamera.setParameters(params);
	    }
    }

	@Override
	public void onPictureTaken(byte[] data, Camera camera)
	{
		if (mPictureTaken == null || mPictureTaken.getStatus() == AsyncTask.Status.FINISHED) {
			mPictureTaken = new ProcessTakePicture();
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
				mPictureTaken.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, data);
			else
				mPictureTaken.execute(data);
		}

		mCamera.setPreviewCallback(previewCallback);
		mCamera.startPreview();
	}

//	public void onPictureTakenCustom()
//	{
//		ByteArrayOutputStream out = new ByteArrayOutputStream();
//		YuvImage yuvImage = new YuvImage(mYuvData, ImageFormat.NV21, mPreviewSize.width, mPreviewSize.height, null);
//		yuvImage.compressToJpeg(new Rect(0, 0, mPreviewSize.width, mPreviewSize.height), 100, out);
//		byte[] imageBytes = out.toByteArray();
//		Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
//
//		Matrix matrix = new Matrix();
//		if (CameraView.getCameraInfoFacing(mCameraId) == CameraInfo.CAMERA_FACING_BACK) {
//			matrix.postRotate(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));
//		} else {
//			matrix.preScale(-1, 1f); // �¿� ����
//			matrix.postRotate(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));
//		}
//
//		bitmap = Bitmap.createBitmap(bitmap, 0, 0,
//				bitmap.getWidth(), bitmap.getHeight(), matrix, true);
//
//		Calendar cal = Calendar.getInstance();
//    	SimpleDateFormat sdFormat = new SimpleDateFormat("yyyyMMddHHmmss");
//    	mSavedfilePath = Dir.CAPTURED_DIR + "/" + sdFormat.format(cal.getTime()) + ".jpg";
//		OutputStream outputStream = null;
//
//        try {
//            File file = new File(mSavedfilePath);
//            outputStream = new FileOutputStream(file);
//        	bitmap.compress(CompressFormat.JPEG, 100, outputStream);
//        	outputStream.close();
//
//            ContentValues values = new ContentValues(4);
//            values.put(Images.Media.TITLE, file.getName());
//            values.put(Images.Media.DISPLAY_NAME, file.getName());
//            values.put(Images.Media.MIME_TYPE, "image/jpeg");
//            values.put(Images.Media.DATA, mSavedfilePath);
//        	getContext().getContentResolver().insert(Images.Media.EXTERNAL_CONTENT_URI, values);
//
//        	if (mDebugMode) {
//        		Toast.makeText(getContext(), String.format(getContext().getString(R.string.camera_captured), file.getName()), Toast.LENGTH_SHORT).show();
//        	}
//        } catch (Exception e) {
//        	e.printStackTrace();
//        }
//
//        bitmap.recycle();
//
//        mCamera.startPreview();
//
//        mCanCapture = true;
//	}

//	public int getDisplayRotation() {
//        int rotation = mActivity.getWindowManager().getDefaultDisplay()
//                .getRotation();
//        return rotation;
//    }
//
//	private int getDisplayRotationDegree() {
//		int orientation = 0;
//
//		switch (getDisplayRotation()) {
//			case Surface.ROTATION_0:
//				orientation = 0;
//				break;
//			case Surface.ROTATION_90:
//				orientation = 90;
//				break;
//			case Surface.ROTATION_180:
//				orientation = 180;
//				break;
//			case Surface.ROTATION_270:
//				orientation = 270;
//				break;
//			default:
//				break;
//		}
//		return orientation;
//	}

//	public static int getDisplayOrientation(int degrees, int cameraId) {
//        // See android.hardware.Camera.setDisplayOrientation for
//        // documentation.
//        Camera.CameraInfo info = new Camera.CameraInfo();
//        Camera.getCameraInfo(cameraId, info);
//        int result;
//        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
//            result = (info.orientation + degrees) % 360;
//            result = (360 - result) % 360;  // compensate the mirror
//        } else {  // back-facing
//            result = (info.orientation - degrees + 360) % 360;
//        }
//
////        Log.i("ROBOTIS", "degrees ( " + degrees + " ), cameraId ( " + cameraId + " ), " + "result ( " + result + " )" + "camera.orientation ( " + info.orientation + " )");
//        return result;
//    }

	public static int getCameraInfoFacing(int cameraId) {
        Camera.CameraInfo info = new Camera.CameraInfo();
        Camera.getCameraInfo(cameraId, info);
        return info.facing;
    }
	
	private class ProcessTakePicture extends AsyncTask<byte[], Void, Void>
	{
		File file = null;
		
		@Override
		protected void onPostExecute(Void result) {
			try {
				if (mDebugMode && file != null) {
					Toast.makeText(getContext(), String.format(getContext().getString(R.string.camera_captured), file.getName()), Toast.LENGTH_SHORT).show();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			
			mCaptureTime = Calendar.getInstance().getTimeInMillis();
			super.onPostExecute(result);
		}

		@Override
		protected Void doInBackground(byte[]... params)
		{
			Bitmap bitmap = BitmapFactory.decodeByteArray(params[0], 0, params[0].length);
			
			Matrix matrix = new Matrix();
		    
			if (CameraView.getCameraInfoFacing(mCameraId) == CameraInfo.CAMERA_FACING_BACK) {
				matrix.postRotate(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));
			} else {
				matrix.preScale(-1, 1f); // �¿� ����
				matrix.postRotate(CameraDataView.getDisplayRotationDegree(getContext(), mCameraId));
			}
		
			bitmap = Bitmap.createBitmap(bitmap, 0, 0,
					bitmap.getWidth(), bitmap.getHeight(), matrix, true);
			
			Calendar cal = Calendar.getInstance();
	    	SimpleDateFormat sdFormat = new SimpleDateFormat("yyyyMMddHHmmss");
	    	
	    	if (mTempImage) {
	    		mSavedfilePath = ((ApplicationROBOTIS) getContext().getApplicationContext()).IMAGE_DIR + "/" + sdFormat.format(cal.getTime()) + ".jpg";
	    	} else {
	    		mSavedfilePath = ((ApplicationROBOTIS) getContext().getApplicationContext()).CAPTURED_DIR + "/" + sdFormat.format(cal.getTime()) + ".jpg";
	    	}
	    	
			OutputStream outputStream = null;
	        try {
	            file = new File(mSavedfilePath);
	            outputStream = new FileOutputStream(file);
	        	bitmap.compress(CompressFormat.JPEG, 100, outputStream);
	        	outputStream.close();
	        	
	        	if (mTempImage) {
		    	} else {
		    		ContentValues values = new ContentValues(4);
		            values.put(Images.Media.TITLE, file.getName());
		            values.put(Images.Media.DISPLAY_NAME, file.getName());
		            values.put(Images.Media.MIME_TYPE, "image/jpeg");
		            values.put(Images.Media.DATA, mSavedfilePath);
		        	getContext().getContentResolver().insert(Images.Media.EXTERNAL_CONTENT_URI, values);
		    	}
	        } catch (Exception e) {
	        	e.printStackTrace();
	        	file = null;
	        }
	        
	        bitmap.recycle();
	        
//	        mCamera.setPreviewCallback(previewCallback);
//	        mCamera.startPreview();
	        
	        mCanCapture = true;
	        
	        if (mSmart != null) {
	        	mSmart.resetValue(ControlTable.CT_CAMERA_CAPTURE);
	        }

	        if (mSmartHandler != null) {
	        	mSmartHandler.resetValue(ControlTable.CT_CAMERA_CAPTURE);
			}
	        
			return null;
		}
	}
}