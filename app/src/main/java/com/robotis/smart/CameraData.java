package com.robotis.smart;

import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Color;

import com.robotis.smart.db.ControlTable;

public class CameraData {
//	public static int sThresholdColor = 60; // default 100 (100 in R+)
	public static int sThresholdColor = 100; // default 100 (100 in R+)
	public static int sThresholdDiff = 20; // default 30 (20 in R+)
	
    private Bitmap mBitmap = null;
    public boolean mRenewFlag = false;
    public boolean mPreccessFlag = false;
    public int mCameraId = 0;
    
    private int[] mRgbData;
    private int mColorIndex;
    private int mFrameSize;

    public CameraData(int cameraId) {
        this.mCameraId = cameraId;
    }
    
    public void yuvToRgb(int[] rgb, byte[] yuv420sp, int width, int height) {
        mPreccessFlag = true;
        
        for (int j = 0, yp = 0; j < height; j++) {
        	int uvp = mFrameSize + (j >> 1) * width, u = 0, v = 0;
            for (int i = 0; i < width; i++, yp++) {
                int y = (0xff & ((int) yuv420sp[yp])) - 16;
                if (y < 0) y = 0;
                if ((i & 1) == 0) {
                    v = (0xff & yuv420sp[uvp++]) - 128;
                    u = (0xff & yuv420sp[uvp++]) - 128;
                }
                
                int y1192 = 1192 * y;
                int r = (y1192 + 1634 * v);
                int g = (y1192 - 833 * v - 400 * u);
                int b = (y1192 + 2066 * u);
                
                if (r < 0) r = 0; else if (r > 262143) r = 262143;
                if (g < 0) g = 0; else if (g > 262143) g = 262143;
                if (b < 0) b = 0; else if (b > 262143) b = 262143;
                
                rgb[yp] = 0xff000000 | ((r << 6) & 0xff0000) | ((g >> 2) & 0xff00) | ((b >> 10) & 0xff);
            }
        }
        mPreccessFlag = false;
    }    
    
    /*public void yuvToGray(int[] rgb, byte[] yuv420sp, int width, int height) {
        mPreccessFlag = true;
        int threshold = 60;

        for (int j = 0, yp = 0; j < height; j++) {
            for (int i = 0; i < width; i++, yp++) {
                int y = (0xff & ((int) yuv420sp[yp])) - 16;
                
                if (y < threshold) {
//                    y = 0;
                } else {
                	y = 255;
                }
                
                rgb[yp] = 0xff000000 | (y << 16) | (y << 8) | y;
            }
        }
        mPreccessFlag = false;
    }*/
    
    public void yuvToSingleTone(int[] rgb, byte[] yuv420sp, int width, int height, int colorIndex) {
        mPreccessFlag = true;

        for (int j = 0, yp = 0; j < height; j++) {
        	int uvp = mFrameSize + (j >> 1) * width, u = 0, v = 0;
            for (int i = 0; i < width; i++, yp++) {
                int y = (0xff & ((int) yuv420sp[yp])) - 16;
                if (y < 0) y = 0;
                if ((i & 1) == 0) {
                    v = (0xff & yuv420sp[uvp++]) - 128;
                    u = (0xff & yuv420sp[uvp++]) - 128;
                }
                
                int y1192 = 1192 * y;
                int r = (y1192 + 1634 * v);
                int g = (y1192 - 833 * v - 400 * u);
                int b = (y1192 + 2066 * u);
                
                if (r < 0) r = 0; else if (r > 262143) r = 262143;
                if (g < 0) g = 0; else if (g > 262143) g = 262143;
                if (b < 0) b = 0; else if (b > 262143) b = 262143;
                
                rgb[yp] = 0xff000000 | ((r << 6) & 0xff0000) | ((g >> 2) & 0xff00) | ((b >> 10) & 0xff);

                r = Color.red(rgb[yp]);
            	g = Color.green(rgb[yp]);
            	b = Color.blue(rgb[yp]);
                
                if (colorIndex == ControlTable.COLORS.BLACK.index) {
                	if (r < sThresholdColor && g < sThresholdColor && b < sThresholdColor && Math.abs(r - g) < sThresholdDiff && Math.abs(r - b) < sThresholdDiff) {
            			rgb[yp] = 0xff000000 | (r << 16) | (g << 8) | b;
    				} else {
    					rgb[yp] = 0xff000000 | (0xff << 16) | (0xff << 8) | 0xff;
    				}
                } else if (colorIndex == ControlTable.COLORS.RED.index) {
                	if (r > sThresholdColor && r > g && r > b && Math.abs(r - g) > sThresholdDiff && Math.abs(r - b) > sThresholdDiff) {
            			rgb[yp] = 0xff000000 | (r << 16) | (0x00 << 8) | 0x00;
    				} else {
    					rgb[yp] = 0xff000000 | (0xff << 16) | (0xff << 8) | 0xff;
    				}
                } else if (colorIndex == ControlTable.COLORS.GREEN.index) {
                	if (g > sThresholdColor && g > r && g > b && Math.abs(g - r) > sThresholdDiff && Math.abs(g - b) > sThresholdDiff) {
            			rgb[yp] = 0xff000000 | (0x00 << 16) | (g << 8) | 0x00;
    				} else {
    					rgb[yp] = 0xff000000 | (0xff << 16) | (0xff << 8) | 0xff;
    				}
                } else if (colorIndex == ControlTable.COLORS.BLUE.index) {
                	if (b > sThresholdColor && b > g && b > r && Math.abs(b - r) > sThresholdDiff && Math.abs(b - g) > sThresholdDiff) {
            			rgb[yp] = 0xff000000 | (0x00 << 16) | (0x00 << 8) | b;
    				} else {
    					rgb[yp] = 0xff000000 | (0xff << 16) | (0xff << 8) | 0xff;
    				}
                }
            }
        }
        mPreccessFlag = false;
    }

    public void setBitmap(byte[] data, int width, int height, int colorIndex, boolean resize){
        mFrameSize = width * height;
        if (mRgbData != null) {
            mRgbData = null;
        }
        mRgbData = new int[mFrameSize];
        mColorIndex = colorIndex;
        
        // FIXME outOfMemory
        mBitmap = Bitmap.createBitmap(width, height, Config.RGB_565);
        
        if(data != null && mBitmap != null && !mPreccessFlag){
            synchronized (mBitmap) {
            	if (colorIndex == ControlTable.COLORS.RGB.index) {
            		yuvToRgb(mRgbData, data, width, height);
            	} else if (colorIndex == ControlTable.COLORS.BLACK.index) {
            		yuvToSingleTone(mRgbData, data, width, height, colorIndex);
            	} else if (colorIndex == ControlTable.COLORS.RED.index) {
            		yuvToSingleTone(mRgbData, data, width, height, colorIndex);
            	} else if (colorIndex == ControlTable.COLORS.GREEN.index) {
            		yuvToSingleTone(mRgbData, data, width, height, colorIndex);
            	} else if (colorIndex == ControlTable.COLORS.BLUE.index) {
            		yuvToSingleTone(mRgbData, data, width, height, colorIndex);
            	}
            	
                mBitmap.setPixels(mRgbData, 0, width, 0, 0, width, height);
                mRenewFlag = true;
            }
        }

        if (resize) {
            resizeBitmap();
        }
    }
    
    public void resizeBitmap() {
    	mBitmap = Bitmap.createScaledBitmap(mBitmap, mBitmap.getWidth() / 2, mBitmap.getHeight() / 2, true);
    }
    
    public void setBitmap(Bitmap bitmap) {
    	mBitmap = bitmap;
    }
    
    public int[] getRgbData() {
        synchronized (mRgbData) {
            return mRgbData;            
        }
    }
    
    public Bitmap getbitmap() {
    	if (mBitmap == null) {
    		return null;
    	}
        synchronized (mBitmap) {
            return mBitmap;
        }
    }
    
    public int getColorIndex() {
    	return mColorIndex;
    }
    
    public void setRenewFlag(boolean value){
        mRenewFlag = value;
    }

}