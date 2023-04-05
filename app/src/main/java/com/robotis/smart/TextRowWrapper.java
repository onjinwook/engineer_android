package com.robotis.smart;

import android.view.View;
import android.widget.TextView;

class TextRowWrapper {
	View base;
	TextView itemNo;
	TextView text;
	TextView etc;
	
	TextRowWrapper(View base) {
		this.base = base;
	}
	
	public TextView getItemNo() {
		if (itemNo == null) {
			itemNo = (TextView)base.findViewById(R.id.itemNo);
		}		
		return itemNo;
	}
	
	public TextView getText() {
		if (text == null) {
			text = (TextView)base.findViewById(R.id.text);
		}		
		return text;
	}
	
	public TextView getEtc() {
		if (etc == null) {
			etc = (TextView)base.findViewById(R.id.etc);
		}		
		return etc;
	}
}
