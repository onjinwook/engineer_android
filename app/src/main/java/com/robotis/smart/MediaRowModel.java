package com.robotis.smart;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.view.Display;

import com.robotis.sdk.connection.ApplicationROBOTIS;


public class MediaRowModel implements Comparable<Object> {
	int id;
	int itemNo;
	String path;
	String fileName;
	String description;
	String type;
	int dpi = ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE;
	String etc;
	Bitmap bitmap;
	
	MediaRowModel(int id, int itemNo, /*String uri, */String path, String fileName, String type, int dpi, String description, String etc) {
		this.id = id;
		this.itemNo = itemNo;
		this.path = path;
		this.fileName = fileName;
		this.type = type;
		this.dpi = dpi;
		this.description = description;
		this.etc = etc;
	}
	
	public void setBitmap() {
		try
		{
			if (this.bitmap != null) {
				this.bitmap.recycle();
			}
			
			this.bitmap = BitmapFactory.decodeFile(path);
		} catch (Exception e)
		{
			this.bitmap = null;
		}
	}

	public void setBitmap(int reqWidth, int reqHeight, long memSize) {
		// for background resize
		try
		{
			if (this.bitmap != null) {
				this.bitmap.recycle();
			}

			this.bitmap = decodeSampledBitmapFromResource(reqWidth, reqHeight, memSize);
		} catch (Exception e)
		{
			this.bitmap = null;
		}
	}

	public void setBitmap(Display display) {
		try
		{
			if (this.bitmap != null) {
				this.bitmap.recycle();
			}
			
			// DPI �� �°� �̹��� ����
//			Options options = new Options();
//			options.inDensity = dpi;
//			options.inTargetDensity = deviceDpi;
//			options.inScaled = true;
//			
//			this.bitmap = BitmapFactory.decodeFile(path, options);

			DisplayMetrics dm = new DisplayMetrics();
			display.getMetrics(dm);

			Point size = new Point();
			display.getSize(size);

			String defaultScreenSizeStr = etc;
			if (defaultScreenSizeStr == null) {
				defaultScreenSizeStr = "";
			}
			String[] defaultScreenSizeStrArr = defaultScreenSizeStr.split("/");
			float[] defaultScreenSizeFloatArr = new float[2];
			float defaultScreenWidth = ApplicationROBOTIS.DEFAUT_WIDTH;
			if (defaultScreenSizeStrArr.length >= 2) {
				defaultScreenSizeFloatArr[0] = Float.parseFloat(defaultScreenSizeStrArr[0]);
				defaultScreenSizeFloatArr[1] = Float.parseFloat(defaultScreenSizeStrArr[1]);
				defaultScreenWidth = (defaultScreenSizeFloatArr[0] > defaultScreenSizeFloatArr[1]) ? defaultScreenSizeFloatArr[1] : defaultScreenSizeFloatArr[0];
			}

			// MediaRowModel 과 연관있음. [(float) dpi * 100) / 100;] 로 검색
			float scaleDesity = (float) Math.floor(dm.densityDpi / (float) dpi * 100) / 100;
//			float scaleDesity = (float) Math.floor(dm.densityDpi / (float) dpi * 10) / 10;
			float screenWidth = (size.x > size.y) ? size.y : size.x;
			float screenHeight = (size.x > size.y) ? size.x : size.y;
			float scaleScreenWidth = screenWidth / (defaultScreenWidth * scaleDesity);
			float scaleScreenHeight = screenHeight / (defaultScreenWidth * scaleDesity);

//			if (dm.densityDpi != dpi) {
			if (dm.densityDpi != dpi || screenWidth != defaultScreenWidth) {
//				Bitmap bm = null;
//				bm = BitmapFactory.decodeFile(path);
//				if (scaleDesity == 1 && scaleScreenWidth == 1 && scaleScreenHeight == 1) {
//					this.bitmap = bm.copy(Bitmap.Config.ARGB_8888,true);
//				} else {
//					this.bitmap = Bitmap.createScaledBitmap(bm, (int) (bm.getWidth() * scaleDesity * scaleScreenWidth), (int) (bm.getHeight() * scaleDesity * scaleScreenWidth), true);
//				}
//
//				bm.recycle();
//				bm = null;

				if (scaleDesity == 1 && scaleScreenWidth == 1 && scaleScreenHeight == 1) {
					this.bitmap = BitmapFactory.decodeFile(path);
				} else {
					this.bitmap = BitmapFactory.decodeFile(path);
					this.bitmap = Bitmap.createScaledBitmap(this.bitmap, (int) (this.bitmap.getWidth() * scaleDesity * scaleScreenWidth), (int) (this.bitmap.getHeight() * scaleDesity * scaleScreenWidth), true);
				}
			} else {
				this.bitmap = BitmapFactory.decodeFile(path);
			}
			
		} catch (Exception e)
		{
			e.printStackTrace();
			this.bitmap = null;
		}
	}
	
	public int compareTo(Object another) {
		String id1 = String.format("%03d", this.itemNo);
		String id2 = String.format("%03d", ((MediaRowModel)another).itemNo);
		return id1.compareToIgnoreCase(id2);
	}


	public Bitmap decodeSampledBitmapFromResource(/*Resources res, int resId,*/
												  int reqWidth, int reqHeight, long memSize) {

		// First decode with inJustDecodeBounds=true to check dimensions
		final BitmapFactory.Options options = new BitmapFactory.Options();
		options.inJustDecodeBounds = true;
	    /*BitmapFactory.decodeResource(res, resId, options);*/
		BitmapFactory.decodeFile(path, options);

		// Calculate inSampleSize
		options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
		if (memSize <= 1000848640) {
			options.inSampleSize = options.inSampleSize * 2;
		}

		// Decode bitmap with inSampleSize set
		options.inJustDecodeBounds = false;
		options.inPreferredConfig = Bitmap.Config.RGB_565;
	    /*return BitmapFactory.decodeResource(res, resId, options);*/
		return BitmapFactory.decodeFile(path, options);
	}

	public static int calculateInSampleSize(
			BitmapFactory.Options options, int reqWidth, int reqHeight) {
		// Raw height and width of image
		final int height = options.outHeight;
		final int width = options.outWidth;
		int inSampleSize = 1;

		if (height > reqHeight || width > reqWidth) {

			final int halfHeight = height / 2;
			final int halfWidth = width / 2;

			// Calculate the largest inSampleSize value that is a power of 2 and keeps both
			// height and width larger than the requested height and width.
			while ((halfHeight / inSampleSize) >= reqHeight
					&& (halfWidth / inSampleSize) >= reqWidth) {
				inSampleSize *= 2;
			}
		}

//		Log.i("ROBOTIS", "### inSampleSize : " + inSampleSize);
		return inSampleSize;
	}
}
