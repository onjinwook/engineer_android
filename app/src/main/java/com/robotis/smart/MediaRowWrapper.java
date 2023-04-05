package com.robotis.smart;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

class MediaRowWrapper {
	View base;
	TextView itemNo;
	ImageView thumbnailImage;
	TextView fileName;
	
	MediaRowWrapper(View base) {
		this.base = base;
	}
	
	public TextView getItemNo() {
		if (itemNo == null) {
			itemNo = (TextView)base.findViewById(R.id.itemNo);
		}		
		return itemNo;
	}
	
	public ImageView getThumnailImage() {
		if (thumbnailImage == null) {
			thumbnailImage=(ImageView)base.findViewById(R.id.thumbnailImage);
		}
		
		return thumbnailImage;
	}
	
	public TextView getFileName() {
		if (fileName == null) {
			fileName = (TextView)base.findViewById(R.id.fileName);
		}		
		return fileName;
	}
}
