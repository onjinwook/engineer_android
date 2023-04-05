package com.robotis.smart;

import android.os.Bundle;

public class VideoActivity extends MediaListActivity {

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.setMediaType(MEDIA_TYPE_VIDEO);
		super.onCreate(savedInstanceState);
	}
}
