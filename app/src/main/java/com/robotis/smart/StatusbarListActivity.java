package com.robotis.smart;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.Toast;

import static com.robotis.smart.R.menu.item;

public class StatusbarListActivity extends TextListActivity {
	BroadcastReceiver mStatusbarReceiver;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				Toast.makeText(getApplicationContext(), getString(R.string.statusbar_description), Toast.LENGTH_SHORT).show();
			}
		});

		IntentFilter filter = new IntentFilter(SmartAccessibilityService.ACTION_ACCESSIBILITY);
		mStatusbarReceiver = new BroadcastReceiver() {
			
			@Override
			public void onReceive(Context context, Intent intent) {
				String msg = intent.getStringExtra(SmartAccessibilityService.EXTRA_MSG);

				for (TextRowModel rowModel : mTextList) {
					if (msg.equalsIgnoreCase(rowModel.text)) {
						rowModel.color = Color.YELLOW;
					} else {
						rowModel.color = Color.LTGRAY;
					}
				}
				((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
			}
		};
		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
			registerReceiver(mStatusbarReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
		} else {
			registerReceiver(mStatusbarReceiver, filter);
		}
		
//		TextView accessibility = (TextView) findViewById(R.id.accessibility);
//		accessibility.setVisibility(View.VISIBLE);
//		accessibility.setOnClickListener(new OnClickListener() {
//			@Override
//			public void onClick(View v) {
////				Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
//				Intent intent = new Intent(getApplicationContext(), SettingActivity.class);
//				intent.putExtra(SettingActivity.SETTING, getString(R.string.setting_accessibility_service));
//				startActivity(intent);
//			}
//		});
		
		// ���� ǥ��
		if (PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean("set_accessibility_service", true)) {
			final TextView help = (TextView) findViewById(R.id.help);
			help.setText(getString(R.string.set_accessibility_service));
			help.setVisibility(View.VISIBLE);
			help.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					help.setVisibility(View.GONE);
					PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putBoolean("set_accessibility_service", false).commit();
				}
			});
		}
	}

	private Menu mMenu;
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		// settings 삭제.
		// getMenuInflater().inflate(R.menu.main, menu);
		mMenu = menu;

		getMenuInflater().inflate(item, mMenu);
		menu.add(0, R.string.add_item, 0, R.string.add_item);
		menu.add(0, R.string.setting, 0, R.string.setting);

		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();;
				return true;
			case R.string.setting:
//				Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
				Intent intent = new Intent(getApplicationContext(), SettingMaxActivity.class);
				intent.putExtra(SettingMaxActivity.SETTING, getString(R.string.setting_accessibility_service));
				startActivity(intent);
				break;
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		
		unregisterReceiver(mStatusbarReceiver);
	}
}
