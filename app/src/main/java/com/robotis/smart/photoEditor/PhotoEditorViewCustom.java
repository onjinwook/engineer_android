package com.robotis.smart.photoEditor;

import android.content.Context;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.util.AttributeSet;
import android.util.Log;

import ja.burhanrashid52.photoeditor.PhotoEditorView;

public class PhotoEditorViewCustom extends PhotoEditorView {
    public PhotoEditorViewCustom(Context context) {
        super(context);
    }

    public PhotoEditorViewCustom(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public PhotoEditorViewCustom(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public PhotoEditorViewCustom(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public void test() {
//        int childCount = getChildCount();
////        for (int i = 0; i < childCount; i++) {
//////            getChildAt(i).setLayoutParams(new RelativeLayout.LayoutParams(
//////                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
//////            if (i == 0)
//////                getChildAt(i).setBackgroundColor(Color.RED);
//////            if (i == 1)
//////                getChildAt(i).setBackgroundColor(Color.GREEN);
//////            else
//////                getChildAt(i).setBackgroundColor(Color.BLUE);
////        }
        Log.i("ROBOTIS", "### view size : " + getWidth() + " / " + getHeight());
    }
}
