package com.robotis.smart;

import android.os.Bundle;

public class ForegroundImageActivity extends MediaListActivity {

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.setMediaType(MEDIA_TYPE_FG_IMAGE);
		super.onCreate(savedInstanceState);
	}
}
