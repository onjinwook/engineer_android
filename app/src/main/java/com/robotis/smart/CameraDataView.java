package com.robotis.smart;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.hardware.Camera;
import android.hardware.Camera.CameraInfo;
import android.media.FaceDetector;
import android.media.FaceDetector.Face;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.util.Classifier;
import com.robotis.smart.util.TensorFlowImageClassifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;

public class CameraDataView extends View {
	// These are the settings for the original v1 Inception model. If you want to
	// use a model that's been produced from the TensorFlow for Poets codelab,
	// you'll need to set IMAGE_SIZE = 299, IMAGE_MEAN = 128, IMAGE_STD = 128,
	// INPUT_NAME = "Mul", and OUTPUT_NAME = "final_result".
	// You'll also need to update the MODEL_FILE and LABEL_FILE paths to point to
	// the ones you produced.
	//
	// To use v3 Inception model, strip the DecodeJpeg Op from your retrained
	// model first:
	//
	// python strip_unused.py \
	// --input_graph=<retrained-pb-file> \
	// --output_graph=<your-stripped-pb-file> \
	// --input_node_names="Mul" \
	// --output_node_names="final_result" \
	// --input_binary=true

	// inception v1
//	private static final int TF_OC_INPUT_SIZE = 224;
//
//	private static final int TF_OC_IMAGE_MEAN = 117;
//	private static final float TF_OC_IMAGE_STD = 1;
//	private static final String TF_OC_INPUT_NAME = "input";
//	private static final String TF_OC_OUTPUT_NAME = "output";
//	public static final String TF_OC_MODEL_FILE = "file:///android_asset/tf_oc.pb";
//	public static final String TF_OC_LABEL_FILE = "file:///android_asset/tf_oc.txt";


	private static final int TF_OC_INPUT_SIZE = 224;

	private static final int TF_OC_IMAGE_MEAN = 128;
	private static final float TF_OC_IMAGE_STD = 128;
	private static final String TF_OC_INPUT_NAME = "input";
	private static final String TF_OC_OUTPUT_NAME = "final_result";
	public static final String TF_OC_MODEL_FILE = "file:///android_asset/tf_oc_system.tflite";
	public static final String TF_OC_LABEL_FILE = "file:///android_asset/tf_oc_system.txt";

	// inception v3
//	python retrain.py --bottleneck_dir=./workspace/bottlenecks --model_dir=./workspace/inception  --output_graph=./workspace/flowers_graph.pb --output_labels=./workspace/flowers_labels.txt --image_dir ./workspace/flower_photos --how_many_training_steps 1000
//	python strip_unused.py --input_graph=./workspace/flowers_graph.pb --output_graph=./workspace/flowers_graph_op.pb --input_node_names=Mul --output_node_names=final_result --input_binary=true

//	private static final int INPUT_SIZE = 299;
//	private static final int IMAGE_MEAN = 128;
//	private static final float IMAGE_STD = 128;
//	private static final String INPUT_NAME = "Mul";
//	private static final String OUTPUT_NAME = "final_result";
//	private static final String MODEL_FILE = "file:///android_asset/flowers_graph_op.pb";
//	private static final String LABEL_FILE = "file:///android_asset/flowers_labels.txt";

	// mobilenet
	// https://github.com/tensorflow/models/blob/master/research/slim/nets/mobilenet_v1.md

//	python retrain.py --bottleneck_dir=./workspace/bottlenecks --model_dir=./workspace/inception  --output_graph=./workspace/Smart_OC.pb --output_labels=./workspace/Smart_OC.txt --image_dir ./workspace/flower_photos --architecture mobilenet_1.0_224 --how_many_training_steps 1000

//	python retrain.py --bottleneck_dir=./workspace/bottlenecks --model_dir=./workspace/inception  --output_graph=./workspace/flowers_graph.pb --output_labels=./workspace/flowers_labels.txt --image_dir ./workspace/flower_photos --architecture mobilenet_1.0_224 --how_many_training_steps 1000
//	TensorFlowImageClassifier 의 thread 홀드 값 수정 필요.
//	private static final int TF_OC_INPUT_SIZE_CUSTOM = 224;
	private static final int TF_OC_IMAGE_MEAN_CUSTOM = 128;
	private static final float TF_OC_IMAGE_STD_CUSTOM = 128;
	private static final String TF_OC_INPUT_NAME_CUSTOM = "input";
	private static final String TF_OC_OUTPUT_NAME_CUSTOM = "final_result";
//	private static final String MODEL_FILE = "file:///android_asset/flowers_graph.pb";
//	private static final String LABEL_FILE = "file:///android_asset/flowers_labels.txt";
	public static String TF_OC_MODEL_FILE_CUSTOM = "file:///android_asset/tf_oc_custom.tflite";
	public static String TF_OC_LABEL_FILE_CUSTOM = "file:///android_asset/tf_oc_custom.txt";

	private static Classifier mObjectClassifier;
	public static List<Classifier.Recognition> mClassifierResults = null;
	public static int mClassifierId = 0;

	private static final int TF_OD_API_INPUT_SIZE = 300;
	public static final String TF_OD_MODEL_FILE = "file:///android_asset/tf_od.pb";
	public static final String TF_OD_LABEL_FILE = "file:///android_asset/tf_od.txt";

//	private static Classifier mObjectDetector;

	private static FaceDetector.Face[] mDetectedFace;
	private static Face mTempFace;
	public static float mEyesDistance;
	public static float mFaceWidth;
	public static float mFaceHeight;

	private static com.google.mlkit.vision.face.FaceDetector mFaceDetectorNew;
	private static volatile boolean mFaceDetectInProgress = false;
	public static int mFaceDirection = 0;
	public static int mFaceLeftEyeOpen = 0;
	public static int mFaceRightEyeOpen = 0;
	public static int mFaceSmile = 0;

	private static int mMaxfaces = 1;
	private static FaceDetector myFaceDetector;
	private static int mNumberOfObj;

	public static PointF mObjMidPoint;
	public static int mDetectedArea = 0; // 1 ~ 25
	public static int mDetectedColorIndex = ControlTable.COLORS.UNKNOWN.index;

	private static CameraData mData;
	private static CameraData mDataOld;
	private static Bitmap mBitmap = null;
	private static Bitmap mBitmapOld = null;
	private static long mDataOldUpdatedTime = 0;
	private static Paint mPnt;

	public static int FUNCTION_NULL = 0;
	public static int FUNCTION_FACE_DETECT = 1;
	public static int FUNCTION_COLOR_DETECT = 2;
	public static int FUNCTION_MOVEMENT_DETECT = 3;
	public static int FUNCTION_LINE_DETECT = 4;
	public static int FUNCTION_LANE_DETECT = 6;
	public static int FUNCTION_OBJECT_CLASSIFIER = 5;
	public static int FUNCTION_OBJECT_DETECT = 7;
	public static int mFunction = FUNCTION_NULL;

	public static boolean mProcessFlag = false;
	private boolean mDebugMode = true;
	public static boolean mAutoDisplayFg = false;

	private static int mWidth;
	private static int mHeight;

	private static Context mContext;

	public CameraDataView(Context context, String tfModelPath) {
		super(context);
		mContext = context;
		init(context, tfModelPath);
	}

	public CameraDataView(Context context, String tfModelPath, AttributeSet attrs) {
		super(context, attrs);
		mContext = context;
		init(context, tfModelPath);
	}

	public CameraDataView(Context context, String tfModelPath, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
		mContext = context;
		init(context, tfModelPath);
	}


	public CameraDataView(Context context, String tfModelPath, boolean debugMode) {
		super(context);
		this.mDebugMode = debugMode;
		mContext = context;
		init(context, tfModelPath);
	}

//	private void init(String tfModelPath){
//		mPnt = new Paint();
//		mPnt.setColor(0xFFff0000);
//		mPnt.setTextSize(30);
//		mPnt.setStyle(Style.STROKE);
//		mPnt.setStrokeWidth(3);
//		mPnt.setAntiAlias(true);
//
//		mDetectedFace = new FaceDetector.Face[mMaxfaces];
//		mObjMidPoint = new PointF();
//		mObjMidPoint.set(-1, -1);
//
//		WindowManager wm = (WindowManager) getContext().getSystemService(Context.WINDOW_SERVICE);
//		mWidth = wm.getDefaultDisplay().getWidth();
//		mHeight = wm.getDefaultDisplay().getHeight();
//
//		if (mContext != null) {
//			try {
//				if (tfModelPath == null) {
//					// 기본 모델 사용
//					String actualFilename = TF_OC_LABEL_FILE.split("file:///android_asset/")[1];
//					InputStream is = null;
//
//					String language = "";
//					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//						language = mContext.getResources().getConfiguration().getLocales().get(0).getLanguage();
//					} else {
//						language = mContext.getResources().getConfiguration().locale.getLanguage();
//					}
//
//					try {
//						is = mContext.getAssets().open(actualFilename + "-" + language);
//						language = "-" + language;
//					} catch (IOException e) {
//						try {
//							is = mContext.getAssets().open(actualFilename + "-" + "en");
//							language = "-en";
//						} catch (IOException e1) {
//							e1.printStackTrace();
//							try {
//								is = mContext.getAssets().open(actualFilename);
//								language = "";
//							} catch (IOException e2) {
//								e1.printStackTrace();
//							}
//						}
//					}
//
//					Log.i("ROBOTIS", "################# 00");
//					mObjectClassifier =
//							TensorFlowImageClassifier.create(
//									mContext,
//									mContext.getAssets(),
//									TF_OC_MODEL_FILE,
//									TF_OC_LABEL_FILE + language,
//									TF_OC_INPUT_SIZE,
//									TF_OC_IMAGE_MEAN,
//									TF_OC_IMAGE_STD,
//									TF_OC_INPUT_NAME,
//									TF_OC_OUTPUT_NAME,
//									true);
//				} else {
//					TF_OC_MODEL_FILE_CUSTOM = tfModelPath + ".pb";
//					TF_OC_LABEL_FILE_CUSTOM = tfModelPath + ".txt";
//
//					Log.i("ROBOTIS", "################# 01");
//					mObjectClassifier =
//							TensorFlowImageClassifier.create(
//									mContext,
//									mContext.getAssets(),
//									TF_OC_MODEL_FILE_CUSTOM,
//									TF_OC_LABEL_FILE_CUSTOM,
//									TF_OC_INPUT_SIZE,
//									TF_OC_IMAGE_MEAN_CUSTOM,
//									TF_OC_IMAGE_STD_CUSTOM,
//									TF_OC_INPUT_NAME_CUSTOM,
//									TF_OC_OUTPUT_NAME_CUSTOM,
//									false);
//				}
//			} catch (final Exception e) {
//				Toast toast =
//						Toast.makeText(
//								mContext, "Classifier could not be initialized", Toast.LENGTH_SHORT);
//				toast.show();
//			}
//
//			try {
//				mObjectDetector = TensorFlowObjectDetectionAPIModel.create(
//						mContext.getAssets(), TF_OD_MODEL_FILE, TF_OD_LABEL_FILE, TF_OD_API_INPUT_SIZE);
//			} catch (final IOException e) {
//				Toast toast =
//						Toast.makeText(
//								mContext, "Detector could not be initialized", Toast.LENGTH_SHORT);
//				toast.show();
//			}
//		}
//	}

	public static void init(Context context, String tfModelPath) {
		mContext = context;

		mPnt = new Paint();
		mPnt.setColor(0xFFff0000);
		mPnt.setTextSize(30);
		mPnt.setStyle(Style.STROKE);
		mPnt.setStrokeWidth(3);
		mPnt.setAntiAlias(true);

		mDetectedFace = new FaceDetector.Face[mMaxfaces];
		mObjMidPoint = new PointF();
		mObjMidPoint.set(-1, -1);

		WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
		Point size = new Point();
		wm.getDefaultDisplay().getSize(size);
		mWidth = size.x;
		mHeight = size.y;

		if (mContext != null) {
			try {
				if (tfModelPath == null) {
					// 기본 모델 사용
					String actualFilename = TF_OC_LABEL_FILE.split("file:///android_asset/")[1];
					InputStream is = null;

					String language = "";
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
						language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
					} else {
						language = context.getResources().getConfiguration().locale.getLanguage();
					}

					try {
						is = mContext.getAssets().open(actualFilename + "-" + language);
						language = "-" + language;
					} catch (IOException e) {
						try {
							is = mContext.getAssets().open(actualFilename + "-" + "en");
							language = "-en";
						} catch (IOException e1) {
							e1.printStackTrace();
							try {
								is = mContext.getAssets().open(actualFilename);
								language = "";
							} catch (IOException e2) {
								e1.printStackTrace();
							}
						}
					}

					mObjectClassifier =
							TensorFlowImageClassifier.create(
									mContext,
									mContext.getAssets(),
									TF_OC_MODEL_FILE,
									TF_OC_LABEL_FILE + language,
									TF_OC_INPUT_SIZE,
									TF_OC_IMAGE_MEAN,
									TF_OC_IMAGE_STD,
									TF_OC_INPUT_NAME,
									TF_OC_OUTPUT_NAME,
									true);
					Log.i("ROBOTIS", "################# 02 : " + mObjectClassifier);
				} else {
					TF_OC_MODEL_FILE_CUSTOM = tfModelPath + ".tflite";
					TF_OC_LABEL_FILE_CUSTOM = tfModelPath + ".txt";

					mObjectClassifier =
							TensorFlowImageClassifier.create(
									mContext,
									mContext.getAssets(),
									TF_OC_MODEL_FILE_CUSTOM,
									TF_OC_LABEL_FILE_CUSTOM,
									TF_OC_INPUT_SIZE,
									TF_OC_IMAGE_MEAN_CUSTOM,
									TF_OC_IMAGE_STD_CUSTOM,
									TF_OC_INPUT_NAME_CUSTOM,
									TF_OC_OUTPUT_NAME_CUSTOM,
									false);
				}
			} catch (final Exception e) {
//				Toast toast =
//						Toast.makeText(
//								mContext, "Classifier could not be initialized", Toast.LENGTH_SHORT);
                Toast toast =
                        Toast.makeText(
                                mContext, "Custom tensorflow data is wrong.", Toast.LENGTH_SHORT);
				toast.show();
				e.printStackTrace();
				Log.i("ROBOTIS", "################# 02 : " + e.toString());
			}

//			try {
//				mObjectDetector = TensorFlowObjectDetectionAPIModel.create(
//						mContext.getAssets(), TF_OD_MODEL_FILE, TF_OD_LABEL_FILE, TF_OD_API_INPUT_SIZE);
//			} catch (final IOException e) {
//				Toast toast =
//						Toast.makeText(
//								mContext, "Detector could not be initialized", Toast.LENGTH_SHORT);
//				toast.show();
//			}
		}
	}

	public static Runnable mRunnable = new Runnable()
	{

		@Override
		public void run()
		{
			if (mContext == null) {
				return;
			}

			if (!mProcessFlag) {
				mData = CameraView.mData;
				mDataOld = CameraView.mDataOld;

				if(mData != null && /*mData.mRenewFlag &&*/ !mProcessFlag){
					mProcessFlag = true;
					mBitmap = createBitmap(mContext, mData);

					if (mFunction == FUNCTION_MOVEMENT_DETECT) {
						// delay to improve diff detection rate
						if (Calendar.getInstance().getTimeInMillis() - mDataOldUpdatedTime >= 200) {
							mBitmapOld = createBitmap(mContext, mDataOld);
						}
					}

					if (mBitmap == null) {
					} else {
						if (mFunction == FUNCTION_FACE_DETECT) {
							runFunctionFaceDetect(mBitmap);
						} else if (mFunction == FUNCTION_COLOR_DETECT) {
							runFunctionColorDetect(mBitmap);
						} else if (mFunction == FUNCTION_MOVEMENT_DETECT) {
							runFunctionMovementDetect(mBitmap, mBitmapOld);
//							Log.i("ROBOTIS", "############### move : " + mDetectedArea);
						} else if (mFunction == FUNCTION_LINE_DETECT) {
							runFunctionLineDetect(mBitmap);
//							Log.i("ROBOTIS", "############### line : " + mDetectedArea);
						} else if (mFunction == FUNCTION_OBJECT_CLASSIFIER) {
							runFunctionObjectClassfy(mBitmap);
						} else if (mFunction == FUNCTION_OBJECT_DETECT) {
							runFunctionObjectDetect(mBitmap);
						}
					}
					mProcessFlag = false;
				}
			}

			mDataOldUpdatedTime = Calendar.getInstance().getTimeInMillis();
		}
	};

	public static void setFunction(int function) {
		mFunction = function;
	}

	public static void autoDisplayFg(boolean enable) {
		mAutoDisplayFg = enable;
	}

	@Override
	protected void onDraw(Canvas canvas) {
		mData = CameraView.mData;
		mDataOld = CameraView.mDataOld;

		if(mData != null && mData.mRenewFlag && !mProcessFlag){
			mProcessFlag = true;
			mBitmap = createBitmap(getContext(), mData);

			if (mFunction == FUNCTION_MOVEMENT_DETECT) {
				if (Calendar.getInstance().getTimeInMillis() - mDataOldUpdatedTime >= 200) {
					mBitmapOld = createBitmap(getContext(), mDataOld);
					mDataOldUpdatedTime = Calendar.getInstance().getTimeInMillis();
				}
			}

			if (mBitmap == null) {
				return;
			}

			mDetectedArea = 0;

			if (mFunction == FUNCTION_FACE_DETECT) {
				runFunctionFaceDetect(mBitmap);
				runFunctionFaceDetectDebugView(canvas);
			} else if (mFunction == FUNCTION_COLOR_DETECT) {
				runFunctionColorDetect(mBitmap);
				runFunctionColorDetectDebugView(canvas);
			} else if (mFunction == FUNCTION_MOVEMENT_DETECT) {
				runFunctionMovementDetect(mBitmap, mBitmapOld);
				runFunctionMovementDetectDebugView(canvas);
			} else if (mFunction == FUNCTION_LINE_DETECT) {
				runFunctionLineDetect(mBitmap);
				runFunctionLineDetectDebugView(canvas, mBitmap);
			} else if (mFunction == FUNCTION_OBJECT_CLASSIFIER) {
				//TODO
//				Log.i("ROBOTIS", "############# mBitmap : " + mBitmap.getWidth() + " / " + mBitmap.getHeight());
				runFunctionObjectClassfy(mBitmap);
				runFunctionObjectClassfyDebugView(canvas, mBitmap);
			} else if (mFunction == FUNCTION_OBJECT_DETECT) {
				runFunctionObjectDetect(mBitmap);
				runFunctionObjectDetectDebugView(canvas, mBitmap);
			}

			mProcessFlag = false;
		} else
		{
			super.onDraw(canvas);
		}
		this.invalidate();
	}

	public static Bitmap createBitmap(Context context, CameraData data) {
		Bitmap bitmap = null;

		Matrix matrix = new Matrix();
		if (CameraView.getCameraInfoFacing(data.mCameraId) == CameraInfo.CAMERA_FACING_BACK) {
			matrix.postRotate(getDisplayRotationDegree(context));
			try {
				bitmap = Bitmap.createBitmap(data.getbitmap(), 0, 0,
						data.getbitmap().getWidth(), data.getbitmap().getHeight(), matrix, true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			matrix.preScale(-1, 1f); // �¿� ����
			matrix.postRotate(getDisplayRotationDegree(context));

			try {
				bitmap = Bitmap.createBitmap(data.getbitmap(), 0, 0,
						data.getbitmap().getWidth(), data.getbitmap().getHeight(), matrix, true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return bitmap;
	}

	public static void runFunctionMovementDetect(Bitmap bitmap, Bitmap bitmapOld) {
		if (bitmapOld == null) return;

		int thresholdDiff = 40000;
		int bitmapWidth = bitmap.getWidth();

		Rect detecArea = null;

		int[] rgbData = new int[bitmap.getWidth() * bitmap.getHeight()];
		int[] rgbDataOld = new int[bitmapOld.getWidth() * bitmap.getHeight()];

		try {
			bitmap.getPixels(rgbData, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
			bitmapOld.getPixels(rgbDataOld, 0, bitmapOld.getWidth(), 0, 0, bitmapOld.getWidth(), bitmapOld.getHeight());
		} catch (Exception e) {
			return;
		}

		Point[] positions = new Point[ControlTable.GRID_SIZE];
		int bitmapAreaWidth = bitmap.getWidth() / ControlTable.GRID_SIZE;
		int bitmapAreaHeight = bitmap.getHeight() / ControlTable.GRID_SIZE;

		int[] totalDiffArray = new int[ControlTable.GRID_SIZE * ControlTable.GRID_SIZE];
		int totalDiff = 0;
		int maxDiffCount = 0;
		int maxDiffArea = 0;

		// �� ��ġ�� x, y �߽��� ���
		for (int index = 0; index < ControlTable.GRID_SIZE; index++) {
			positions[index] = new Point();
			positions[index].x = (bitmapAreaWidth * (index)) + (bitmapAreaWidth / 2);
			positions[index].y = (bitmapAreaHeight * (index)) + (bitmapAreaHeight / 2);
		}

		for (int yPos = 0; yPos < ControlTable.GRID_SIZE; yPos++) {
			for (int xPos = 0; xPos < ControlTable.GRID_SIZE; xPos++) {
				totalDiff = 0;
				detecArea = new Rect(
						positions[xPos].x - bitmapAreaWidth / 4,
						positions[yPos].y - bitmapAreaHeight / 4,
						positions[xPos].x + bitmapAreaWidth / 4,
						positions[yPos].y + bitmapAreaHeight / 4);

				for (int y = detecArea.top; y < detecArea.bottom; y++) {
					for (int x = detecArea.left; x < detecArea.right; x++) {
						// computes changes in pixel intensity (brightness)
//						 totalDiff += Color.red(rgbData[y*bitmapWidth+x]) - Color.red(rgbDataOld[y*bitmapWidth+x]) + Color.green(rgbData[y*bitmapWidth+x]) - Color.green(rgbDataOld[y*bitmapWidth+x]) + Color.blue(rgbData[y*bitmapWidth+x]) - Color.blue(rgbDataOld[y*bitmapWidth+x]);
						// If you also wanted to take into account changes in hue and saturation

						// index error 07-25 16:06:31.593: E/AndroidRuntime(28376): java.lang.ArrayIndexOutOfBoundsException: length=153600; index=153632
		            	try {
							totalDiff += Math.abs(Color.red(rgbData[y*bitmapWidth+x]) - Color.red(rgbDataOld[y*bitmapWidth+x])) + Math.abs(Color.green(rgbData[y*bitmapWidth+x]) - Color.green(rgbDataOld[y*bitmapWidth+x])) + Math.abs(Color.blue(rgbData[y*bitmapWidth+x]) - Color.blue(rgbDataOld[y*bitmapWidth+x]));
						} catch (Exception e) {
							e.printStackTrace();
						}
				    }
				}

				totalDiffArray[yPos * ControlTable.GRID_SIZE + xPos] = totalDiff;
			}
		}

		// get max diff area
		for (int index = 0; index < totalDiffArray.length; index++) {
			if (maxDiffCount < totalDiffArray[index]) {
				maxDiffCount = totalDiffArray[index];
				maxDiffArea = index + 1;
			}
		}

		if (maxDiffCount > thresholdDiff) {
			mDetectedArea = maxDiffArea;
		} else {
			mDetectedArea = 0;
		}
	}

	private void runFunctionMovementDetectDebugView(Canvas canvas)
	{
		if (mDebugMode) {
			if (mDetectedArea > 0) {
	    		String strColor = "" + mDetectedArea;
		    	int areaWidth = getWidth() / ControlTable.GRID_SIZE;
		    	int areaHeigh = getHeight() / ControlTable.GRID_SIZE;
		    	Point point = getCenterPositionFromArea(mDetectedArea, areaWidth, areaHeigh);

		    	Rect displayArea = new Rect(
		    			point.x - areaWidth / 2,
		    			point.y - areaHeigh / 2,
		    			point.x + areaWidth / 2,
		    			point.y + areaHeigh / 2);

		    	Rect rect = new Rect();
		        mPnt.getTextBounds(strColor, 0, strColor.length(), rect);
		        int textWidth = Math.abs(rect.right - rect.left);
		        int textHeight = Math.abs(rect.bottom + rect.top);

		        mPnt.setStrokeWidth(10);
		        canvas.drawRect(displayArea, mPnt);
		        mPnt.setStrokeWidth(3);
		        canvas.drawText(strColor, point.x - textWidth / 2, point.y + textHeight / 2, mPnt);
			}
	    }
	}

	private Point[] getCenterPositionsByArea(int width, int height) {
		Point[] positions = new Point[ControlTable.GRID_SIZE];

		// �� ��ġ�� x, y �߽��� ���
		for (int index = 0; index < positions.length; index++) {
			positions[index] = new Point();
			positions[index].x = (width * (index)) + (width / 2);
			positions[index].y = (height * (index)) + (height / 2);
		}

		return positions;
	}

	private Point getCenterPositionFromArea(int pos, int width, int height) {
		Point[] positions = getCenterPositionsByArea(width, height);
		int yPos = (pos - 1) / ControlTable.GRID_SIZE;
		int xPos = (pos - 1) % ControlTable.GRID_SIZE;

		return new Point(positions[xPos].x, positions[yPos].y);
	}

	public static void runFunctionColorDetect(Bitmap bitmap) {
        int countBlack = 0;
        int countR = 0;
        int countG = 0;
        int countB = 0;

		int bitmapWidth = bitmap.getWidth();
		int bitmapHeight = bitmap.getHeight();

		Rect detecArea = new Rect(
				bitmapWidth / 2 - (bitmapWidth / ControlTable.GRID_SIZE / 2),
				bitmapHeight / 2 - (bitmapHeight / ControlTable.GRID_SIZE / 2),
				bitmapWidth / 2 + (bitmapWidth / ControlTable.GRID_SIZE / 2),
				bitmapHeight / 2 + (bitmapHeight / ControlTable.GRID_SIZE / 2));

		int minCount = (bitmapWidth / ControlTable.GRID_SIZE) * (bitmapHeight / ControlTable.GRID_SIZE) / 3 ;
//		int minCount = (bitmapWidth / ControlTable.GRID_SIZE) * (bitmapHeight / ControlTable.GRID_SIZE) / 10 ; // To detect dark green

		int[] rgbData = new int[bitmap.getWidth() * bitmap.getHeight()];

		try {
			bitmap.getPixels(rgbData, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
		} catch (Exception e) {
			return;
		}

		for (int y = detecArea.top; y < detecArea.bottom; y++) {
			for (int x = detecArea.left; x < detecArea.right; x++) {
		        int r = Color.red(rgbData[y*bitmapWidth+x]);
            	int g = Color.green(rgbData[y*bitmapWidth+x]);
            	int b = Color.blue(rgbData[y*bitmapWidth+x]);

            	if (r < CameraData.sThresholdColor && g < CameraData.sThresholdColor && b < CameraData.sThresholdColor && Math.abs(r - g) < CameraData.sThresholdDiff && Math.abs(r - b) < CameraData.sThresholdDiff) {
            		countBlack++;
            	}
            	if (g > CameraData.sThresholdColor && g > r && g > b && Math.abs(g - r) > CameraData.sThresholdDiff && Math.abs(g - b) > CameraData.sThresholdDiff) {
            		countG++;
            	}
            	if (b > CameraData.sThresholdColor && b > g && b > r && Math.abs(b - r) > CameraData.sThresholdDiff && Math.abs(b - g) > CameraData.sThresholdDiff) {
            		countB++;
            	}
            	if (r > CameraData.sThresholdColor && r > g && r > b && Math.abs(r - g) > CameraData.sThresholdDiff && Math.abs(r - b) > CameraData.sThresholdDiff) {
            		countR++;
            	}
		    }
		}
//		Log.i("ROBOTIS", countBlack + " / " + countR + " / " + countG + " / " + countB + " / " + minCount);

    	if (countBlack > countR && countBlack > countG && countBlack > countB && countBlack > minCount) {
    		mDetectedColorIndex = ControlTable.COLORS.BLACK.index;
    	} else if (countR > countBlack && countR > countG && countR > countB && countR > minCount) {
    		mDetectedColorIndex = ControlTable.COLORS.RED.index;
    	} else if (countG > countBlack && countG > countR && countG > countB && countG > minCount) {
    		mDetectedColorIndex = ControlTable.COLORS.GREEN.index;
    	} else if (countB > countBlack && countB > countR && countB > countG && countB > minCount) {
    		mDetectedColorIndex = ControlTable.COLORS.BLUE.index;
    	} else {
    		mDetectedColorIndex = ControlTable.COLORS.UNKNOWN.index;
    	}
	}

	private void runFunctionColorDetectDebugView(Canvas canvas)
	{
		if (mDebugMode) {
    		String strColor = "";
    		int intColor = ControlTable.COLORS.WHITE.value;
	    	int width = getWidth();
	    	int height = getHeight();

	    	Rect displayArea = new Rect(
	    			width / 2 - (width / ControlTable.GRID_SIZE / 2),
	    			height / 2 - (height / ControlTable.GRID_SIZE / 2),
					width / 2 + (width / ControlTable.GRID_SIZE / 2),
					height / 2 + (height / ControlTable.GRID_SIZE / 2));

	    	if (mDetectedColorIndex == ControlTable.COLORS.BLACK.index) {
	    		strColor = getContext().getString(R.string.color_black);
				intColor = ControlTable.COLORS.BLACK.value;
	    	} else if (mDetectedColorIndex == ControlTable.COLORS.RED.index) {
	    		strColor = getContext().getString(R.string.color_red);
				intColor = ControlTable.COLORS.RED.value;
	    	} else if (mDetectedColorIndex == ControlTable.COLORS.GREEN.index) {
	    		strColor = getContext().getString(R.string.color_green);
				intColor = ControlTable.COLORS.GREEN.value;
	    	} else if (mDetectedColorIndex == ControlTable.COLORS.BLUE.index) {
	    		strColor = getContext().getString(R.string.color_blue);
				intColor = ControlTable.COLORS.BLUE.value;
	    	} else {
	    		strColor = getContext().getString(R.string.color_unknow);
				intColor = ControlTable.COLORS.WHITE.value;
	    	}

	    	Rect rect = new Rect();
	        mPnt.getTextBounds(strColor, 0, strColor.length(), rect);
	        int textWidth = Math.abs(rect.right - rect.left);
	        int textHeight = Math.abs(rect.bottom + rect.top);

	        mPnt.setColor(intColor);
	        mPnt.setStrokeWidth(10);
	        canvas.drawRect(displayArea, mPnt);
	        mPnt.setStrokeWidth(3);
	        canvas.drawText(strColor, (width / 2) - textWidth / 2, (height / 2 - (height / ControlTable.GRID_SIZE / 2)) - textHeight, mPnt);
	        mPnt.setColor(Color.WHITE);
	    }
	}

	public static void runFunctionLineDetect(Bitmap bitmap) {
		int lineStart = -1;
		int lineEnd = -1;

		int tmpStart = -1;
		int tmpEnd = -1;
		int scanline = -1;

		//Min pixels to identify as tape
		int minPixels = 6;

		int width = bitmap.getWidth();
		int height = bitmap.getHeight() / 5; // 1 ~ 5 ������ �����ϱ� ����

		int[] rgbData = new int[bitmap.getWidth() * bitmap.getHeight()];

		try {
			bitmap.getPixels(rgbData, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
		} catch (Exception e) {
			return;
		}

		for (int y = 0; y < height; y+=50){
		    for (int x = 0; x < width; x++){
		        int pixVal = (0xff & (int) rgbData[y*width+x]);
		        if (pixVal != 255) {
		            if (tmpStart == -1){
		                tmpStart = x;
		            } else {
		                tmpEnd = x;
		                if ( tmpEnd-tmpStart > minPixels && (Math.abs((tmpEnd-tmpStart)/2 - height/2) < Math.abs((lineEnd-lineStart)/2 - height/2)) ){
		                    lineEnd = tmpEnd;
		                    lineStart = tmpStart;
		                    scanline = y;
		                }
		            }
		        } else {
		            tmpStart = -1;
		            tmpEnd = -1;
		        }
		    }
		}

		if (lineStart > -1 && lineEnd > -1 && scanline >-1) {
		    // Camera.previewsize �� ���� ȭ�� ������ �ٸ��Ƿ� ����
		    lineStart = (int) (lineStart * ((float) mWidth / bitmap.getWidth()));
		    lineEnd = (int) (lineEnd * ((float) mWidth / bitmap.getWidth()));
		    scanline = (int) (scanline * ((float) mHeight / bitmap.getHeight()));

		    mObjMidPoint.set((lineStart + lineEnd) / 2, scanline);

		    mDetectedArea = getAreaFromPoint(mObjMidPoint, mWidth, mHeight);
		} else {
			mDetectedArea = 0;
		}
	}

	public void runFunctionLineDetectDebugView(Canvas canvas, Bitmap bitmap) {
		int lineStart = -1;
		int lineEnd = -1;

		int tmpStart = -1;
		int tmpEnd = -1;
		int scanline = -1;

		//Min pixels to identify as tape
		int minPixels = 6;

		int width = bitmap.getWidth();
		int height = bitmap.getHeight() / 5; // 1 ~ 5 ������ �����ϱ� ����

		int[] rgbData = new int[bitmap.getWidth() * bitmap.getHeight()];

		try {
			bitmap.getPixels(rgbData, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
		} catch (Exception e) {
			return;
		}

		for (int y = 0; y < height; y+=50){
		    for (int x = 0; x < width; x++){
		        int pixVal = (0xff & (int) rgbData[y*width+x]);
		        if (pixVal != 255) {
		            if (tmpStart == -1){
		                tmpStart = x;
		            } else {
		                tmpEnd = x;
		                if ( tmpEnd-tmpStart > minPixels && (Math.abs((tmpEnd-tmpStart)/2 - height/2) < Math.abs((lineEnd-lineStart)/2 - height/2)) ){
		                    lineEnd = tmpEnd;
		                    lineStart = tmpStart;
		                    scanline = y;
		                }
		            }
		        } else {
		            tmpStart = -1;
		            tmpEnd = -1;
		        }
		    }
		}

		if (lineStart > -1 && lineEnd > -1 && scanline >-1) {
			if (mDebugMode) {
			    mPnt.setAlpha(255);
			    mPnt.setStrokeWidth(10);
			    canvas.drawLine(lineStart, scanline, lineEnd, scanline, mPnt);
			    mPnt.setStrokeWidth(3);
			}

		    // Camera.previewsize �� ���� ȭ�� ������ �ٸ��Ƿ� ����
		    lineStart = (int) (lineStart * ((float) getWidth() / bitmap.getWidth()));
		    lineEnd = (int) (lineEnd * ((float) getWidth() / bitmap.getWidth()));
		    scanline = (int) (scanline * ((float) getHeight() / bitmap.getHeight()));

		    mObjMidPoint.set((lineStart + lineEnd) / 2, scanline);

		    mDetectedArea = getAreaFromPoint(mObjMidPoint, getWidth(), getHeight());

		    if (mDebugMode) {
		        String area = Integer.toString(mDetectedArea);

		        Rect rect = new Rect();
		        mPnt.getTextBounds(area, 0, area.length(), rect);
		        int textWidth = rect.right - rect.left;
		        int textHeight = Math.abs(rect.bottom + rect.top);

		        mPnt.setColor(mData.getColorIndex() == ControlTable.COLORS.BLACK.index ? Color.LTGRAY : ControlTable.COLORS.getValue(mData.getColorIndex()));
		        canvas.drawText(area, mObjMidPoint.x - textWidth/2, mObjMidPoint.y + textHeight, mPnt);
		        mPnt.setColor(Color.RED);
		    }
		}

		if (mDebugMode) {
		    mPnt.setAlpha(200);
		    canvas.drawBitmap(bitmap, 0, 0, mPnt);
		}
	}

	public static void runFunctionFaceDetect(Bitmap bitmap) {
//		myFaceDetector = new FaceDetector(bitmap.getWidth(), bitmap.getHeight(), mMaxfaces);
//		mNumberOfObj = myFaceDetector.findFaces(bitmap, mDetectedFace);
//
//		if (mNumberOfObj <= 0) {
//			mObjMidPoint.set(-1, -1);
//			mDetectedArea = 0;
//			mEyesDistance = 0;
//		}
//
//		for(int i=0; i < mNumberOfObj; i++){
//			mTempFace = mDetectedFace[i];
//
//			if (mTempFace == null) {
//				mDetectedArea = 0;
//				mEyesDistance = 0;
//				return;
//			}
//
//			mTempFace.getMidPoint(mObjMidPoint);
//			mEyesDistance = mTempFace.eyesDistance();
//
//			Log.i("ROBOTIS", "### FACE : " + mObjMidPoint.x + " / " + mObjMidPoint.y + " / " + mEyesDistance);
//			// Camera.previewsize �� ���� ȭ�� ������ �ٸ��Ƿ� ����
//			mObjMidPoint.x = mObjMidPoint.x * ((float) mWidth / bitmap.getWidth());
//			mObjMidPoint.y = mObjMidPoint.y * ((float) mHeight / bitmap.getHeight());
//			mFaceWidth = mEyesDistance * 2.5f * ((float) mWidth / bitmap.getWidth());
//			mFaceHeight = mEyesDistance * 2.5f * ((float) mHeight / bitmap.getHeight());
//			mEyesDistance = mEyesDistance * 2.5f * ((float) mWidth / bitmap.getWidth());
////			Log.i("ROBOTIS", "### mEyesDistance : " + mEyesDistance);
//
//			mDetectedArea = getAreaFromPoint(mObjMidPoint, mWidth, mHeight);
//		}

		if (mFaceDetectorNew == null) {
			FaceDetectorOptions options = new FaceDetectorOptions.Builder()
					.setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
					.setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
					.build();
			mFaceDetectorNew = FaceDetection.getClient(options);
		}

		// ML Kit face detection (비동기 - UI 스레드 차단 방지)
		if (mFaceDetectInProgress) {
			return;
		}
		mFaceDetectInProgress = true;

		final int bmpWidth = bitmap.getWidth();
		final int bmpHeight = bitmap.getHeight();
		final int viewWidth = mWidth;
		final int viewHeight = mHeight;

		InputImage image = InputImage.fromBitmap(bitmap, 0);
		mFaceDetectorNew.process(image)
				.addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<java.util.List<com.google.mlkit.vision.face.Face>>() {
					@Override
					public void onSuccess(java.util.List<com.google.mlkit.vision.face.Face> faces) {
						if (faces.size() > 0) {
							mNumberOfObj = 1;

							com.google.mlkit.vision.face.Face face = faces.get(0);
							android.graphics.Rect bounds = face.getBoundingBox();
							mObjMidPoint.x = bounds.centerX() * ((float) viewWidth / bmpWidth);
							mObjMidPoint.y = (bounds.centerY() - bounds.height() * 0.1f) * ((float) viewHeight / bmpHeight);
							mFaceWidth = bounds.width() * ((float) viewWidth / bmpWidth);
							mFaceHeight = bounds.height() * ((float) viewHeight / bmpHeight);
							mEyesDistance = bounds.width() * ((float) viewWidth / bmpWidth) / 2;
							mDetectedArea = getAreaFromPoint(mObjMidPoint, viewWidth, viewHeight);

							mFaceDirection = (int) face.getHeadEulerAngleY() * 2 / 10 + 10;
							if (mFaceDirection < 1) {
								mFaceDirection = 1;
							} else if (mFaceDirection > 19) {
								mFaceDirection = 19;
							}

							Float leftEyeProb = face.getLeftEyeOpenProbability();
							Float rightEyeProb = face.getRightEyeOpenProbability();
							Float smileProb = face.getSmilingProbability();
							mFaceLeftEyeOpen = (leftEyeProb != null) ? (int) (leftEyeProb * 10) : 0;
							mFaceRightEyeOpen = (rightEyeProb != null) ? (int) (rightEyeProb * 10) : 0;
							mFaceSmile = (smileProb != null) ? (int) (smileProb * 10) : 0;
						} else {
							mNumberOfObj = 0;

							mObjMidPoint.set(-1, -1);
							mDetectedArea = 0;
							mEyesDistance = 0;

							mFaceDirection = 0;
							mFaceLeftEyeOpen = 0;
							mFaceRightEyeOpen = 0;
							mFaceSmile = 0;
						}
						mFaceDetectInProgress = false;
					}
				})
				.addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
					@Override
					public void onFailure(Exception e) {
						Log.e("ROBOTIS", "Face detection failed", e);
						mFaceDetectInProgress = false;
					}
				});
	}

	private void runFunctionFaceDetectDebugView(Canvas canvas)
	{
		if (mNumberOfObj <= 0) {
			mObjMidPoint.set(-1, -1);
		}

		for(int i=0; i < mNumberOfObj; i++){
			if (mDebugMode) {
				mPnt.setStrokeWidth(10);
				canvas.drawRect(
						(int)(mObjMidPoint.x - mFaceWidth/2),
						(int)(mObjMidPoint.y - mFaceHeight/2),
						(int)(mObjMidPoint.x + mFaceWidth/2),
						(int)(mObjMidPoint.y + mFaceHeight/2),
						mPnt);
				mPnt.setStrokeWidth(3);

				String area = Integer.toString(mDetectedArea);

				Rect rect = new Rect();
				mPnt.getTextBounds(area, 0, area.length(), rect);
				int textWidth = rect.right - rect.left;
				int textHeight = Math.abs(rect.bottom + rect.top);

				Log.i("ROBOTIS", "### mFaceDirection : " + mFaceDirection);
				if (mAutoDisplayFg && (mFaceDirection >= 7 && mFaceDirection <= 13)) {
					Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.face);
					PointF rateImage = calculateInSampleSize(bitmap, mFaceWidth, mFaceHeight);
					Rect bitmapRect = new Rect(
							(int)(mObjMidPoint.x - bitmap.getWidth() / 2 * rateImage.x),
							(int)(mObjMidPoint.y - bitmap.getHeight() / 2 * rateImage.x),
							(int)(mObjMidPoint.x + bitmap.getWidth() / 2 * rateImage.x),
							(int)(mObjMidPoint.y + bitmap.getHeight() / 2 * rateImage.x));
					canvas.drawBitmap(bitmap, null, bitmapRect, null);
				}

				canvas.drawText(area, mObjMidPoint.x - textWidth/2, mObjMidPoint.y + textHeight/2, mPnt);
			}
		}

        // 추가정보 출력.
        String faceInfo = "";

        faceInfo = "Direction : " + Integer.toString(mFaceDirection) + "\n";
//				mPnt.getTextBounds(faceInfo, 0, area.length(), rect);
//				textWidth = rect.right - rect.left;
//				textHeight = Math.abs(rect.bottom + rect.top);
//				canvas.drawText(faceInfo, 10, 200 + textHeight/2 * 1, mPnt);

        faceInfo += "Left eye open : " + Integer.toString(mFaceLeftEyeOpen) + "\n";
        faceInfo += "Right eye open : " + Integer.toString(mFaceRightEyeOpen) + "\n";
        faceInfo += "Smile : " + Integer.toString(mFaceSmile) + "\n";
        faceInfo += "Eyes distance : " + Integer.toString((int) mEyesDistance);

        if (mFaceInfoListener != null) {
            mFaceInfoListener.onFaceInfoUpdated(faceInfo);
        }
	}

	public static void runFunctionObjectClassfy(Bitmap bitmap) {
		try {
//		Log.i("ROBOTIS", "################# runFunctionObjectClassfy start");
			mClassifierResults = mObjectClassifier.recognizeImage(cropCenterBitmap(bitmap, TF_OC_INPUT_SIZE, TF_OC_INPUT_SIZE));
//		Log.i("ROBOTIS", "################# runFunctionObjectClassfy end");
			if (mClassifierResults.size() > 0/* && mClassifierResults.get(0).getConfidence() >= 0.5f*/) {
				try {
					mClassifierId = Integer.parseInt(mClassifierResults.get(0).getId()) + 1;
				} catch (NumberFormatException e) {
				}
			} else {
				mClassifierId = 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void runFunctionObjectClassfyDebugView(Canvas canvas, Bitmap bitmap) {
		if (mDebugMode) {
			String strColor = "";
			int width = getWidth();
			int height = getHeight();

			//TODO
			if (mClassifierResults.size() > 0/* && mClassifierResults.get(0).getConfidence() >= 0.5f*/) {
				strColor = (Integer.parseInt(mClassifierResults.get(0).getId()) + 1) + "." + mClassifierResults.get(0).getTitle() + " " + mClassifierResults.get(0).getConfidence();
			}

//			try {
//				Log.i("ROBOTIS", "### " + mClassifierResults.get(0).getTitle() + " / " + mClassifierResults.get(1).getTitle() + " / " + mClassifierResults.get(2).getTitle());
//			} catch (Exception e) {
//				try {
//					Log.i("ROBOTIS", "### " + mClassifierResults.get(0).getTitle() + " / " + mClassifierResults.get(1).getTitle());
//				} catch (Exception e1) {
//					try {
//						Log.i("ROBOTIS", "### " + mClassifierResults.get(0).getTitle());
//					} catch (Exception e2) {
//
//					}
//				}
//			}

			Rect rect = new Rect();
			mPnt.setColor(Color.WHITE);
			mPnt.setTextSize(70);
			mPnt.setStyle(Style.FILL);
			mPnt.setStrokeWidth(3);
			mPnt.getTextBounds(strColor, 0, strColor.length(), rect);

			int textWidth = Math.abs(rect.right - rect.left);
			int textHeight = Math.abs(rect.bottom + rect.top);

			canvas.drawText(strColor, (width / 2) - textWidth / 2, (height / 2) - textHeight / 2, mPnt);

//			for (int i = 0; i < mClassifierResults.size(); i++) {
//				strColor = mClassifierResults.get(i).getId() + "." + mClassifierResults.get(i).getTitle() + " / " + mClassifierResults.get(i).getConfidence();
//
//				Rect rect = new Rect();
//				mPnt.setColor(Color.WHITE);
//				mPnt.setTextSize(70);
//				mPnt.setStyle(Style.FILL);
//				mPnt.setStrokeWidth(3);
//				mPnt.getTextBounds(strColor, 0, strColor.length(), rect);
//
//				int textWidth = Math.abs(rect.right - rect.left);
//				int textHeight = Math.abs(rect.bottom + rect.top);
//
//				canvas.drawText(strColor, (width / 2) - textWidth / 2, (height / 2) - textHeight + (textHeight * 2 * i), mPnt);
//			}


			if (mDebugMode && bitmap != null) {
				mPnt.setAlpha(200);
//				canvas.drawBitmap(bitmap, 0, 0, mPnt);
				canvas.drawBitmap(cropCenterBitmap(bitmap, TF_OC_INPUT_SIZE, TF_OC_INPUT_SIZE), 0, 0, mPnt);
			}
		}
	}

	public static void runFunctionObjectDetect(Bitmap bitmap) {
////		Log.i("ROBOTIS", "################# runFunctionObjectClassfy start");
//		mClassifierResults = mObjectDetector.recognizeImage(cropCenterBitmap(bitmap, TF_OD_API_INPUT_SIZE, TF_OD_API_INPUT_SIZE));
////		Log.i("ROBOTIS", "################# runFunctionObjectClassfy end");
//		if (mClassifierResults.size() > 0/* && mClassifierResults.get(0).getConfidence() >= 0.5f*/) {
//			try {
//				mClassifierId = Integer.parseInt(mClassifierResults.get(0).getId()) + 1;
//			} catch (NumberFormatException e) {
//			}
//		} else {
//			mClassifierId = 0;
//		}
	}

	private void runFunctionObjectDetectDebugView(Canvas canvas, Bitmap bitmap) {
		if (mDebugMode) {
			String strColor = "";
			int width = getWidth();
			int height = getHeight();

			//TODO
			if (mClassifierResults.size() > 0/* && mClassifierResults.get(0).getConfidence() >= 0.5f*/) {
				strColor = (Integer.parseInt(mClassifierResults.get(0).getId()) + 1) + "." + mClassifierResults.get(0).getTitle() + " " + mClassifierResults.get(0).getConfidence();
			}

			Rect rect = new Rect();
			mPnt.setColor(Color.WHITE);
			mPnt.setTextSize(70);
			mPnt.setStyle(Style.FILL);
			mPnt.setStrokeWidth(3);
			mPnt.getTextBounds(strColor, 0, strColor.length(), rect);

			int textWidth = Math.abs(rect.right - rect.left);
			int textHeight = Math.abs(rect.bottom + rect.top);

			canvas.drawText(strColor, (width / 2) - textWidth / 2, (height / 2) - textHeight / 2, mPnt);

//			for (int i = 0; i < mClassifierResults.size(); i++) {
//				strColor = mClassifierResults.get(i).getId() + "." + mClassifierResults.get(i).getTitle() + " / " + mClassifierResults.get(i).getConfidence();
//
//				Rect rect = new Rect();
//				mPnt.setColor(Color.WHITE);
//				mPnt.setTextSize(70);
//				mPnt.setStyle(Style.FILL);
//				mPnt.setStrokeWidth(3);
//				mPnt.getTextBounds(strColor, 0, strColor.length(), rect);
//
//				int textWidth = Math.abs(rect.right - rect.left);
//				int textHeight = Math.abs(rect.bottom + rect.top);
//
//				canvas.drawText(strColor, (width / 2) - textWidth / 2, (height / 2) - textHeight + (textHeight * 2 * i), mPnt);
//			}


			if (mDebugMode && bitmap != null) {
				mPnt.setAlpha(200);
				canvas.drawBitmap(bitmap, 0, 0, mPnt);
			}
		}
	}

	public static PointF calculateInSampleSize(
            Bitmap bitmap, float reqWidth, float reqHeight) {
	    // Raw height and width of image
		final int width = bitmap.getWidth();
	    final int height = bitmap.getHeight();

        // Calculate ratios of height and width to requested height and width
	    float rateWidth = (float) reqWidth / (float) width;
	    float rateHeight = (float) reqHeight / (float) height;

	    return new PointF(rateWidth, rateHeight);
	}

	public static int getAreaFromPoint(PointF point, int width, int height) {
		int yPos = (int) ((point.y) / (height / ControlTable.GRID_SIZE)) * ControlTable.GRID_SIZE;
		int xPos = (int) ((point.x) / (width / ControlTable.GRID_SIZE)) + 1;

		return xPos + yPos;
	}

	@Override
	protected void onDetachedFromWindow() {
		if (mBitmap != null) mBitmap.recycle();
		if (mBitmapOld != null) mBitmapOld.recycle();

		super.onDetachedFromWindow();
	}

	public static int getDisplayRotation(Context context) {
        int rotation = ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay()
                .getRotation();
        return rotation;
    }

	public static int getDisplayRotationDegree(Context context) {
		Camera.CameraInfo info = new Camera.CameraInfo();
	    Camera.getCameraInfo(mData.mCameraId, info);

	    return getDisplayRotationDegree(context, info);
	}

	public static int getDisplayRotationDegree(Context context, int cameraId) {
		Camera.CameraInfo info = new Camera.CameraInfo();
	    Camera.getCameraInfo(cameraId, info);

	    return getDisplayRotationDegree(context, info);
	}

	public static int getDisplayRotationDegree(Context context, CameraInfo info) {
		int orientation = 0;
		int result = 0;

		switch (getDisplayRotation(context)) {
			case Surface.ROTATION_0:
				orientation = 0;
				break;
			case Surface.ROTATION_90:
				orientation = 90;
				break;
			case Surface.ROTATION_180:
				orientation = 180;
				break;
			case Surface.ROTATION_270:
				orientation = 270;
				break;
			default:
				break;
		}

		// <kigate> ī�޶� ���⿡ ���� ȸ���� ������ ��ȯ�ϴ� ���
		if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
			result = (info.orientation + orientation) % 360;
			result = (360 - result) % 360; // compensate the mirror
		} else { // back-facing
			result = (info.orientation - orientation + 360) % 360;
		}
		
		return result;
	}

	public static Bitmap cropCenterBitmap(Bitmap src, int w, int h) {
		if(src == null)
			return null;

		// TODO added x.x to see more wide area
		// preview size 640 x 480

		src = Bitmap.createScaledBitmap(src, (int) (src.getWidth() * 0.6), (int) (src.getHeight() * 0.6), true);

		int width = src.getWidth();
		int height = src.getHeight();

		if(width < w && height < h)
			return src;

		int x = 0;
		int y = 0;

		if(width > w)
			x = (width - w)/2;

		if(height > h)
			y = (height - h)/2;

		int cw = w; // crop width
		int ch = h; // crop height

		if(w > width)
			cw = width;

		if(h > height)
			ch = height;

		return Bitmap.createBitmap(src, x, y, cw, ch);
	}

	public interface OnFaceInfoListener {
		public void onFaceInfoUpdated(String data);
	}
	private OnFaceInfoListener mFaceInfoListener;
	public void setOnFaceInfoListener(OnFaceInfoListener listener) {
		mFaceInfoListener = listener;
	}
}
