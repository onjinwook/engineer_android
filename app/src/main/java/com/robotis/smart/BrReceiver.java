package com.robotis.smart;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BrReceiver extends BroadcastReceiver {

	@Override
	public void onReceive(Context context, Intent intent) {
		if ("com.robotis.smart.SmartActivity".equals(intent.getAction())) {
			Intent i = new Intent(context, SmartMaxActivity.class);
			i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY);
			context.startActivity(i);
		}
	}

}
