package com.robotis.smart.util;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.media.MediaRecorder;
import android.support.v7.widget.LinearLayoutCompat;
import android.view.View;
import android.view.View.MeasureSpec;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;

import org.mozilla.universalchardet.UniversalDetector;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.util.BitSet;

public class Utils {
	// <kigate> Bitset <-> long
	public static BitSet convert(long value) {
	    BitSet bits = new BitSet();
	    int index = 0;
	    while (value != 0L) {
	      if (value % 2L != 0) {
	        bits.set(index);
	      }
	      ++index;
	      value = value >>> 1;
	    }
	    return bits;
	  }

	  public static long convert(BitSet bits) {
	    long value = 0L;
	    for (int i = 0; i < bits.length(); ++i) {
	      value += bits.get(i) ? (1L << i) : 0L;
	    }
	    return value;
	  }

	public static void setListViewHeightBasedOnChildren(ListView listView) {
		ListAdapter listAdapter = listView.getAdapter();
		if (listAdapter == null) {
			// pre-condition
			return;
		}

		int totalHeight = 0;
		int desiredWidth = MeasureSpec.makeMeasureSpec(listView.getWidth(), MeasureSpec.AT_MOST);
		for (int i = 0; i < listAdapter.getCount(); i++) {
			View listItem = listAdapter.getView(i, null, listView);
			listItem.measure(desiredWidth, MeasureSpec.UNSPECIFIED);
//			totalHeight += listItem.getMeasuredHeight();
			totalHeight += listItem.getMinimumHeight();
//			totalHeight += ((AppCompatTextView) listItem).getLineHeight();
		}

//		if (listAdapter.getCount() > 0) {
//			View listItem = listAdapter.getView(0, null, listView);
//			listItem.measure(desiredWidth, MeasureSpec.UNSPECIFIED);
//			totalHeight += listItem.getMinimumHeight();
//		}
//		totalHeight = totalHeight * listAdapter.getCount();

		ViewGroup.LayoutParams params = listView.getLayoutParams();
		if (params == null) {
			params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
		}
		params.height = totalHeight + (listView.getDividerHeight() * (listAdapter.getCount() - 1)) * 1;
//		Log.i("ROBOTIS", "### " + params.height + " / " + totalHeight + " / " + listView.getDividerHeight());

		listView.setLayoutParams(params);
		listView.requestLayout();
	}

	public static void setListViewHeightBasedOnChildren(ListView listView, int minCount) {
		ListAdapter listAdapter = listView.getAdapter();
		if (listAdapter == null) {
			// pre-condition
			return;
		}

		if (minCount < listAdapter.getCount()) {
			minCount = listAdapter.getCount();
		}

		int totalHeight = 0;
		int desiredWidth = MeasureSpec.makeMeasureSpec(listView.getWidth(), MeasureSpec.AT_MOST);
		for (int i = 0; i < minCount; i++) {
			View listItem = listAdapter.getView(0, null, listView);
			listItem.measure(desiredWidth, MeasureSpec.UNSPECIFIED);
//			totalHeight += listItem.getMeasuredHeight();
			totalHeight += listItem.getMinimumHeight();
//			totalHeight += ((AppCompatTextView) listItem).getLineHeight();
		}

//		if (listAdapter.getCount() > 0) {
//			View listItem = listAdapter.getView(0, null, listView);
//			listItem.measure(desiredWidth, MeasureSpec.UNSPECIFIED);
//			totalHeight += listItem.getMinimumHeight();
//		}
//		totalHeight = totalHeight * listAdapter.getCount();

		ViewGroup.LayoutParams params = listView.getLayoutParams();
		if (params == null) {
			params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
		}
		params.height = totalHeight + (listView.getDividerHeight() * (minCount - 1)) * 1;
//		Log.i("ROBOTIS", "### " + params.height + " / " + totalHeight + " / " + listView.getDividerHeight());

		listView.setLayoutParams(params);
		listView.requestLayout();
	}

	// not work.
	public static String findFileEncoding(File file) throws IOException {
		byte[] buf = new byte[4096];
		java.io.FileInputStream fis = new java.io.FileInputStream(file);

		// (1)
		UniversalDetector detector = new UniversalDetector(null);

		// (2)
		int nread;
		while ((nread = fis.read(buf)) > 0 && !detector.isDone()) {
			detector.handleData(buf, 0, nread);
		}
		// (3)
		detector.dataEnd();

		// (4)
		String encoding = detector.getDetectedCharset();
		if (encoding != null) {
			System.out.println("Detected encoding = " + encoding);
		} else {
			System.out.println("No encoding detected.");
		}

		// (5)
		detector.reset();

		return encoding;
	}

	public static Charset detectCharset(File f) {
		String[] charsets = {"UTF-8", "windows-1253", "ISO-8859-7", "EUC-KR"};
		Charset charset = null;

		for (String charsetName : charsets) {
			charset = detectCharset(f, Charset.forName(charsetName));
			if (charset != null) {
				break;
			}
		}

		return charset;
	}

	private static Charset detectCharset(File f, Charset charset) {
		try {
			BufferedInputStream input = new BufferedInputStream(new FileInputStream(f));

			CharsetDecoder decoder = charset.newDecoder();
			decoder.reset();

			byte[] buffer = new byte[512];
			boolean identified = false;
			while ((input.read(buffer) != -1) && (!identified)) {
				identified = identify(buffer, decoder);
			}

			input.close();

			if (identified) {
				return charset;
			} else {
				return null;
			}

		} catch (Exception e) {
			return null;
		}
	}

	private static boolean identify(byte[] bytes, CharsetDecoder decoder) {
		try {
			decoder.decode(ByteBuffer.wrap(bytes));
		} catch (CharacterCodingException e) {
			return false;
		}
		return true;
	}

	public static BitmapDrawable createCheckerBoard(Resources res, int size)
	{
		size *= res.getDisplayMetrics().density;

		BitmapShader shader = new BitmapShader(Bitmap.createBitmap(new int[] {
				0xFFFFFFFF, 0xFFCCCCCC, 0xFFCCCCCC, 0xFFFFFFFF }, 2, 2, Bitmap.Config.RGB_565),
				BitmapShader.TileMode.REPEAT, BitmapShader.TileMode.REPEAT);
		Matrix matrix = new Matrix();
		matrix.setScale(size, size);
		shader.setLocalMatrix(matrix);

		Paint paint = new Paint();
		paint.setStyle(Paint.Style.FILL);
		paint.setShader(shader);

		Bitmap bm2 = Bitmap.createBitmap(size * 2, size * 2, Bitmap.Config.RGB_565);
		new Canvas(bm2).drawPaint(paint);

		BitmapDrawable drawable = new BitmapDrawable(res, bm2);
		drawable.setTileModeXY(BitmapShader.TileMode.REPEAT, BitmapShader.TileMode.REPEAT);

		return drawable;
	}

	public static boolean getMicrophoneAvailable(Context context) {
		MediaRecorder recorder = new MediaRecorder();
		recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
		recorder.setOutputFormat(MediaRecorder.OutputFormat.DEFAULT);
		recorder.setAudioEncoder(MediaRecorder.AudioEncoder.DEFAULT);
		recorder.setOutputFile(new File(context.getCacheDir(), "MediaUtil#micAvailTestFile").getAbsolutePath());
		boolean available = true;
		try {
			recorder.prepare();
			recorder.start();

		}
		catch (Exception exception) {
			available = false;
		}
		recorder.release();
		return available;
	}
}
