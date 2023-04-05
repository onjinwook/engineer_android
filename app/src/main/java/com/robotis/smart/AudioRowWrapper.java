package com.robotis.smart;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

class AudioRowWrapper {
	View base;
	ImageView thumbnailImage;
	TextView title;
	TextView fileName;
	
	AudioRowWrapper(View base) {
		this.base = base;
	}
	
	public ImageView getThumnailImage() {
		if (thumbnailImage == null) {
			thumbnailImage=(ImageView)base.findViewById(R.id.thumbnailImage);
		}
		
		return thumbnailImage;
	}

	public TextView getTitle() {
		if (title == null) {
			title = (TextView)base.findViewById(R.id.title);
		}		
		return title;
	}
	
	public TextView getFileName() {
		if (fileName == null) {
			fileName = (TextView)base.findViewById(R.id.fileName);
		}		
		return fileName;
	}
}
