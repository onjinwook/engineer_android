package com.robotis.smart;

import android.os.Bundle;

public class BackgroundImageActivity extends MediaListActivity {
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.setMediaType(MEDIA_TYPE_BG_IMAGE);
		super.onCreate(savedInstanceState);
	}
}
