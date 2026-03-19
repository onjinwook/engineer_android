package com.robotis.smart;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.telephony.SmsMessage;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.quickaction.QuickAction;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.viewpagerindicator.TabPageIndicator;

import java.util.ArrayList;

import static com.robotis.smart.R.id.pager;
import static com.robotis.smart.R.menu.item;

public class SmsListActivity extends AppCompatActivity {

	Activity mActivity;

	private FragmentAdapter mAdapter;
	private BroadcastReceiver mSmsReceiver;

	ViewPager mPager;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.list_view_fragment_item);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mActivity = this;

		mAdapter = new FragmentAdapter(getSupportFragmentManager());

		mPager = (ViewPager) findViewById(pager);
		mPager.setAdapter(mAdapter);

		TabPageIndicator indicator = (TabPageIndicator) findViewById(R.id.indicator);
		indicator.setViewPager(mPager);

		mSmsReceiver = new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {
				int phoneItemIndex = ControlTable.MAX_CUSTOM_NUMBER + 1;
				int textItemIndex = ControlTable.MAX_CUSTOM_NUMBER + 1;

				// change textview to default color
				for (int index = 0; index < mAdapter.getSmsFragment(0).size(); index++) {
					mAdapter.getSmsFragment(0).getTextRowModel(index).color = Color.LTGRAY;
				}

				for (int index = 0; index < mAdapter.getSmsFragment(1).size(); index++) {
					mAdapter.getSmsFragment(1).getTextRowModel(index).color = Color.LTGRAY;
				}

				// parsing sms data
				String callerId = null;
				String msg = null;
				Bundle bundle = intent.getExtras();
				SmsMessage[] msgs = null;
				if (bundle != null) {
					Object[] pdus = (Object[]) bundle.get("pdus");
					msgs = new SmsMessage[pdus.length];
					if (msgs != null && msgs.length > 0) {
						msgs[0] = SmsMessage.createFromPdu((byte[]) pdus[0]);
						callerId = msgs[0].getDisplayOriginatingAddress();
						msg = msgs[0].getDisplayMessageBody();

						if (callerId != null) {
							callerId = getNumberOnly(callerId);
						}
						if (callerId == null || callerId.length() < 1) {
							callerId = msgs[0].getOriginatingAddress();
							if (callerId != null) {
								callerId = getNumberOnly(callerId);
							}
						}
					}

					// parsing caller id
					if (callerId != null && callerId.length() > 0) {
						for (int index = 0; index < mAdapter.getSmsFragment(0).size(); index++) {
							if (callerId.equals(mAdapter.getSmsFragment(0).getTextRowModel(index).text)) {
								phoneItemIndex = index;
								break;
							}
						}
					}

					// parsing msg
					if (msg != null && msg.length() > 0) {
						for (int index = 0; index < mAdapter.getSmsFragment(1).size(); index++) {
							if (msg.equalsIgnoreCase(mAdapter.getSmsFragment(1).getTextRowModel(index).text)) {
								textItemIndex = index;
								break;
							}
						}
					}

					try {
						mAdapter.getSmsFragment(0).getTextRowModel(phoneItemIndex).color = Color.YELLOW;
					} catch (Exception e) {
						e.printStackTrace();
					}
					try {
						mAdapter.getSmsFragment(1).getTextRowModel(textItemIndex).color = Color.YELLOW;
					} catch (Exception e) {
						e.printStackTrace();
					}

					mAdapter.getSmsFragment(0).notifyDataSetChanged();
					mAdapter.getSmsFragment(1).notifyDataSetChanged();
				}
			}
		};
		IntentFilter filter1 = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
		IntentFilter filter2 = new IntentFilter("android.intent.action.DATA_SMS_RECEIVED");
		filter2.addDataScheme("sms");
		filter2.addDataAuthority("localhost", null);

		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
			registerReceiver(mSmsReceiver, filter1, Context.RECEIVER_NOT_EXPORTED);
			registerReceiver(mSmsReceiver, filter2, Context.RECEIVER_NOT_EXPORTED);
		} else {
			registerReceiver(mSmsReceiver, filter1);
			registerReceiver(mSmsReceiver, filter2);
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

		return true;
	}


	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();
				;
				return true;
			case R.string.add_item:
				int itemNo = ControlTable.MAX_CUSTOM_NUMBER;

				itemNo = mAdapter.getSmsFragment(mPager.getCurrentItem()).getItemNo();
				if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_cant_add),
							Toast.LENGTH_SHORT).show();
					break;
				}

				if (mPager.getCurrentItem() == 0) {
					dialogText(QuickAction.ID_ADD_ITEM_PHONE);
				} else if (mPager.getCurrentItem() == 1) {
					dialogText(QuickAction.ID_ADD_ITEM_TEXT);
				}
				break;
		}
		return super.onOptionsItemSelected(item);
	}

	private String getNumberOnly(String phoneNumber) {
		String numberOnly = "";

		if (phoneNumber != null) {
			for (int indexA = 0; indexA < phoneNumber.length(); indexA++) {
				try {
					if (Character.isDigit(phoneNumber.charAt(indexA))) {
						numberOnly += phoneNumber.charAt(indexA);
					}
				} catch (Exception e) {
				}
			}
		}
		return numberOnly;
	}

	@Override
	protected void onDestroy() {
		if (mSmsReceiver != null) unregisterReceiver(mSmsReceiver);
		super.onDestroy();
	}

	class FragmentAdapter extends FragmentPagerAdapter {

		ArrayList<SmsFragment> list = new ArrayList<SmsFragment>();

		public FragmentAdapter(FragmentManager fm) {
			super(fm);
			SmsFragment.CONTENT = new String[]{getString(R.string.phone_number), getString(R.string.text)};
		}

		@Override
		public Fragment getItem(int position) {
			SmsFragment smaFragment = SmsFragment.newInstance(SmsFragment.CONTENT[position % SmsFragment.CONTENT.length]);
			list.add(smaFragment);
			return smaFragment;
		}

		@Override
		public CharSequence getPageTitle(int position) {
			return SmsFragment.CONTENT[position % SmsFragment.CONTENT.length].toUpperCase();
		}

		@Override
		public int getCount() {
			return SmsFragment.CONTENT.length;
		}

		public SmsFragment getSmsFragment(int position) {
			return list.get(position);
		}
	}

	public void dialogText(final int type) {
		LayoutInflater inflater = mActivity.getLayoutInflater();
		View view = inflater.inflate(R.layout.dialog_single_edittext, null);

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);

		final EditText editText = (EditText) view.findViewById(R.id.text);
		editText.setWidth(size.x);

		String description = "";
		if (type == QuickAction.ID_ADD_ITEM_PHONE) {
			description = getString(R.string.add_phone_item);
			editText.setInputType(InputType.TYPE_CLASS_PHONE);
		} else {
			description = getString(R.string.add_text_item);
		}

		new MaterialStyledDialog.Builder(SmsListActivity.this)
				.setTitle(getTitle())
				.setDescription(description)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(view, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("OK")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						String text = editText.getText().toString().trim();
						if (text.length() > 0) {
							if (type == QuickAction.ID_ADD_ITEM_PHONE) {
								ContentValues values = new ContentValues();
								values.put(DB.PhoneTable.ITEM_NO, mAdapter.getSmsFragment(0).getItemNo());
								values.put(DB.PhoneTable.PHONE_NO, text.toString());
								mAdapter.getSmsFragment(0).insertItem(values);
							} else {
								ContentValues values = new ContentValues();
								values.put(DB.TextTable.ITEM_NO, mAdapter.getSmsFragment(1).getItemNo());
								values.put(DB.TextTable.TEXT, text.toString());
								mAdapter.getSmsFragment(1).insertItem(values);
							}
						}
					}
				}).show();
	}
}
