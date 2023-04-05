package com.robotis.smart;

import android.os.Bundle;

public class AudioActivity extends MediaListActivity {

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.setMediaType(MEDIA_TYPE_AUDIO);
		super.onCreate(savedInstanceState);
	}
}
