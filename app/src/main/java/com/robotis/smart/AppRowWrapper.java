package com.robotis.smart;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

class AppRowWrapper {
	View base;
	TextView itemNo;
	ImageView thumbnailImage;
	TextView title;
	
	AppRowWrapper(View base) {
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
	
	public TextView getTitle() {
		if (title == null) {
			title = (TextView)base.findViewById(R.id.title);
		}		
		return title;
	}
}
