package com.robotis.smart;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager.NameNotFoundException;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceClickListener;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.util.SparseBooleanArray;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.data.ProjectInfo;
import com.robotis.smart.util.CustomContentResolver;
import com.robotis.smart.util.CustomMediaScanner;
import com.robotis.smart.util.Utils;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;

import it.sauronsoftware.ftp4j.FTPAbortedException;
import it.sauronsoftware.ftp4j.FTPClient;
import it.sauronsoftware.ftp4j.FTPDataTransferException;
import it.sauronsoftware.ftp4j.FTPDataTransferListener;
import it.sauronsoftware.ftp4j.FTPException;
import it.sauronsoftware.ftp4j.FTPIllegalReplyException;

//import static com.robotis.sdk.connection.ApplicationROBOTIS.SYSTEM_DIR;
import static com.robotis.smart.HomeActivity.getProjectInfos;
import static com.robotis.smart.R.string.setting_image_display_in_gallery;

public class SettingActivity extends AppCompatPreferenceActivity implements OnPreferenceClickListener {
/*	PreferenceScreen mMediaFilePreference;
	File mNoMediaFile;*/

	public static final String SETTING = "Setting";
	static final int DEFAULT_GESTURE_DISTANCE = 15;
	final int REQ_EXPLORER = 0;

	PreferenceScreen mAccessibilityPreference;
	PreferenceScreen mInitExamplePreference;
	PreferenceScreen mGestureDistancePreference;
	PreferenceScreen mBluetoothPreference;
	PreferenceScreen mImageDisplayPreference;
	PreferenceScreen mMediaScanPreference;
	PreferenceScreen mUpdateCheckPreference;
	PreferenceScreen mInitVersionInfoPreference;

	PreferenceScreen mAppVersionPreference;
	int mAppVersionClickCount = 0;


	ArrayList<String> mProjectsToInit;
	CustomMediaScanner mCustomMediaScanner;
	Activity mActivity;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
//		requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		super.onCreate(savedInstanceState);
//		getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE, R.layout.custom_title);

		mActivity = this;
		mAppVersionClickCount = 0;

//		TextView titleLabel = (TextView) findViewById(R.id.titleLabel);
//		titleLabel.setVisibility(View.VISIBLE);
//		titleLabel.setText(R.string.setting);

		addPreferencesFromResource(R.xml.setting);

		mAccessibilityPreference = (PreferenceScreen) findPreference(getString(R.string.setting_accessibility_service));
		mAccessibilityPreference.setOnPreferenceClickListener(this);

		mInitExamplePreference = (PreferenceScreen) findPreference(getString(R.string.setting_init_example));
		mInitExamplePreference.setSummary(String.format(getString(R.string.setting_init_example_summary), ApplicationROBOTIS.PRODUCT_NAME));
		mInitExamplePreference.setOnPreferenceClickListener(this);

		mGestureDistancePreference = (PreferenceScreen) findPreference(getString(R.string.setting_gesture_distance));
		mGestureDistancePreference.setOnPreferenceClickListener(this);

		mBluetoothPreference = (PreferenceScreen) findPreference(getString(R.string.setting_bluetooth));
		mBluetoothPreference.setOnPreferenceClickListener(this);

		mImageDisplayPreference = (PreferenceScreen) findPreference(getString(setting_image_display_in_gallery));
		mImageDisplayPreference.setOnPreferenceClickListener(this);

		mMediaScanPreference = (PreferenceScreen) findPreference(getString(R.string.setting_media_scan));
		mMediaScanPreference.setOnPreferenceClickListener(this);

		mUpdateCheckPreference = (PreferenceScreen) findPreference(getString(R.string.setting_update_check));
		mUpdateCheckPreference.setOnPreferenceClickListener(this);

		mInitVersionInfoPreference = (PreferenceScreen) findPreference(getString(R.string.setting_init_version_info));
		mInitVersionInfoPreference.setSummary(String.format(getString(R.string.setting_init_version_info_summary), ApplicationROBOTIS.PRODUCT_NAME));
		mInitVersionInfoPreference.setOnPreferenceClickListener(this);

		mAppVersionPreference = ((PreferenceScreen) findPreference(getString(R.string.setting_version)));
		mAppVersionPreference.setOnPreferenceClickListener(this);

		if (getIntent() != null) {
			if (getString(R.string.setting_accessibility_service).equals(getIntent().getStringExtra(SETTING))) {
				openAccessibilityService();
			} else if (getString(R.string.setting_gesture_distance).equals(getIntent().getStringExtra(SETTING))) {
				showGestureDistanceSettingDialog();
			} else if (getString(R.string.setting_bluetooth).equals(getIntent().getStringExtra(SETTING))) {
				openBTDeviceList();
			}
		}

		mProjectsToInit = new ArrayList<String>();

/*		mMediaFilePreference = (PreferenceScreen) findPreference(getString(R.string.setting_media_file));
		mMediaFilePreference.setOnPreferenceClickListener(this);*/

//		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
//		setSupportActionBar(toolbar);
//		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));
//
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();;
				return true;
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	protected void onResume() {
		super.onResume();

//		boolean foundHiddenFile = findHiddelFile(new File(ApplicationROBOTIS.SMART));
//		mImageDisplayPreference.setChecked(foundHiddenFile);

		try {
			String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;

			mAppVersionPreference.setSummary(version);
		} catch (NameNotFoundException e) {
			e.printStackTrace();
		}
	}

//	@Override
//	public void onConfigurationChanged(Configuration newConfig) {
//		if (mCustomMediaScanner != null) {
//			mCustomMediaScanner.stop();	
//		}
//		
//		super.onConfigurationChanged(newConfig);
//	}

	@Override
	protected void onPause() {
		super.onPause();
	}
	
/*	private void invalidateMediaFilePreference() {
		mNoMediaFile = new File(((ApplicationSmart) getApplicationContext()).Smart + "/" + ".nomedia");
		
		if (mNoMediaFile.exists()) {
			mMediaFilePreference.setTitle(getString(R.string.setting_media_file_show));
		} else {
			mMediaFilePreference.setTitle(getString(R.string.setting_media_file_hide));
		}
	}*/

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);

		if (requestCode == REQ_EXPLORER && resultCode == RESULT_OK) {
			String path = data.getStringExtra(ExplorerActivity.RET_STRING_PATH);
			new CustomContentResolver().start(SettingActivity.this, path);
		}
	}

	@Override
	public boolean onPreferenceClick(Preference preference) {
		if (preference.getKey().equals(getString(R.string.setting_accessibility_service))) {
			openAccessibilityService();
		} else if (preference.getKey().equals(getString(R.string.setting_gesture_distance))) {
			showGestureDistanceSettingDialog();
		} else if (preference.getKey().equals(getString(R.string.setting_bluetooth))) {
			openBTDeviceList();
		} else if (preference.getKey().equals(getString(R.string.setting_init_example))) {
			ArrayList<ProjectInfo> projectInfoList = getProjectInfos(getApplicationContext());
			int examplesCount = 0;
			for (int i = 0; i < projectInfoList.size(); i++) {
				examplesCount += projectInfoList.get(i).titleNameList.size();
			}

			final String[] items = new String[examplesCount];
			final String[] exampleFolders = new String[examplesCount];

			int index = 0;
			for (int i = 0; i < projectInfoList.size(); i++) {
				for (int j = 0; j < projectInfoList.get(i).titleNameList.size(); j++) {
					items[index] = "[" + projectInfoList.get(i).levelName + "] " + projectInfoList.get(i).titleNameList.get(j);
					exampleFolders[index] = projectInfoList.get(i).folderNameList.get(j);
					index++;
				}
			}

			final ListView listView = new ListView(getApplicationContext());
			listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
			listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_multiple_choice, items));
			listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
			listView.setDividerHeight(1);

			Utils.setListViewHeightBasedOnChildren(listView);
//			DisplayMetrics metrics = new DisplayMetrics();
//			getWindowManager().getDefaultDisplay().getMetrics(metrics);
//			ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//			listView.setLayoutParams(params);

			final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingActivity.this)
					.setTitle(R.string.setting_init_example)
//					.setDescription(select_new_item_no)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setNegativeText("Cancel")
					.setPositiveText(R.string.label_init)
					.setCustomView(listView, 10, 20, 10, 0)
					.onPositive(new MaterialDialog.SingleButtonCallback() {
						@Override
						public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
							SparseBooleanArray checkedItems = listView.getCheckedItemPositions();
							for (int i = 0; i < listView.getCount(); i++) {
								if (checkedItems.get(i)) {
									mProjectsToInit.add(exampleFolders[i]);
								}
							}

							if (mProjectsToInit.size() <= 0) {
								return;
							}

							unZipXAPKZipFiles();
						}
					})
					.show();
		} else if (preference.getKey().equals(getString(setting_image_display_in_gallery))) {
			int checkedItem = 0;
			if (PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean(getString(setting_image_display_in_gallery), false)) {
				checkedItem = 1;
			} else {
				checkedItem = 0;
			}


			final String[] items = new String[] {
					getString(R.string.setting_image_display_in_gallery_off),
					getString(R.string.setting_image_display_in_gallery_on),
			};
			final ListView listView = new ListView(getApplicationContext());
			listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
//			listView.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items));
			listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_single_choice, items));
			listView.setItemChecked(checkedItem, true);
			listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
			listView.setDividerHeight(1);

			Utils.setListViewHeightBasedOnChildren(listView);
//			DisplayMetrics metrics = new DisplayMetrics();
//			getWindowManager().getDefaultDisplay().getMetrics(metrics);
//			ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//			listView.setLayoutParams(params);

			final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingActivity.this)
					.setTitle(setting_image_display_in_gallery)
//					.setDescription(select_new_item_no)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setCustomView(listView, 10, 20, 10, 0)
					.show();

			listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
				@Override
				public void onItemClick(AdapterView<?> adapterView, View view, int i, long which) {
					dialog.dismiss();

					if (mCustomMediaScanner == null) {
//						mCustomMediaScanner = new CustomMediaScanner(getApplicationContext(), 30000);
						mCustomMediaScanner = new CustomMediaScanner(mActivity, true, CustomMediaScanner.WAITING_LIMIT_TIME);
					}

					// isMediaScannerRunning returns false always.
//					if (mCustomMediaScanner.isMediaScannerRunning()) {
					mCustomMediaScanner.stop();
//					}

					boolean display = false;
					if (which == 0) {
						display = false;
					} else {
						display = true;
					}

					PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putBoolean(getString(setting_image_display_in_gallery), display).commit();

					doImageDisplayInGallery(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR), display);

					if (!display) {
						String where = MediaStore.Video.Media.DATA + " LIKE " + "'%" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + "%' AND " +
								MediaStore.Video.Media.DATA + " NOT LIKE " + "'%" + "/Recorded/" + "%' AND " +
								MediaStore.Video.Media.DATA + " NOT LIKE " + "'%" + "/Captured/" + "%'";
						getContentResolver().delete(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, where, null);
						getContentResolver().delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, where, null);
						getContentResolver().delete(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, where, null);
					}

					// for test
//		    		Cursor cursor = null;
//					String sortOrder = null;
//		    		String selection = MediaStore.Video.Media.DATA + " LIKE " + "'%" + ApplicationROBOTIS.SMART_DIR + "/" + "%' AND " +
//		    							MediaStore.Video.Media.DATA + " NOT LIKE " + "'%" + "/Captured/" + "%'";
//		    		Log.i("ROBOTIS", "start images....................................................");
//		    		cursor = getContentResolver().query(
//						    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[] {Media.DATA}, selection, null, sortOrder);
//					if (cursor != null) {
//						Log.i("ROBOTIS", "found : " + "cursor not null : " + cursor.getCount());
//						while (cursor.moveToNext()) {
//							Log.i("ROBOTIS", "found : " + cursor.getString(0));
//						}
//					} else {
//						Log.i("ROBOTIS", "found : " + "cursor null");
//					}

//					Log.i("ROBOTIS", "start audio....................................................");
//					cursor = getContentResolver().query(
//						    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, new String[] {Media.DATA}, selection, null, sortOrder);
//					if (cursor != null) {
//						Log.i("ROBOTIS", "found : " + "cursor not null : " + cursor.getCount());
//						while (cursor.moveToNext()) {
//							Log.i("ROBOTIS", "found : " + cursor.getString(0));
//						}
//					} else {
//						Log.i("ROBOTIS", "found : " + "cursor null");
//					}
//
//					Log.i("ROBOTIS", "start video....................................................");
//					cursor = getContentResolver().query(
//						    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, new String[] {Media.DATA}, selection, null, sortOrder);
//					if (cursor != null) {
//						Log.i("ROBOTIS", "found : " + "cursor not null : " + cursor.getCount());
//						while (cursor.moveToNext()) {
//							Log.i("ROBOTIS", "found : " + cursor.getString(0));
//						}
//					} else {
//						Log.i("ROBOTIS", "found : " + "cursor null");
//					}
//
//					if (cursor != null) {
//						cursor.close();
//					}

					mCustomMediaScanner.scan(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR));
				}
			});
		} else if (preference.getKey().equals(getString(R.string.setting_media_scan))) {
			startActivityForResult(new Intent(this, ExplorerActivity.class), REQ_EXPLORER);
		} else if (preference.getKey().equals(getString(R.string.setting_update_check))) {
//			ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//			NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
//			Log.i("ROBOTIS", "################# activeNetwork : " + activeNetwork.getType());

			int checkedItem = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_update_check), 0);

			final String[] items = new String[] {
					getString(R.string.setting_update_check_wifi),
					getString(R.string.setting_update_check_mobile_data),
			};
			final ListView listView = new ListView(getApplicationContext());
			listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
			listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_single_choice, items));
			listView.setItemChecked(checkedItem, true);
			listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
			listView.setDividerHeight(1);

			Utils.setListViewHeightBasedOnChildren(listView);

			final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingActivity.this)
					.setTitle(R.string.setting_update_check)
//					.setDescription(select_new_item_no)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setCustomView(listView, 10, 20, 10, 0)
					.show();

			listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
				@Override
				public void onItemClick(AdapterView<?> adapterView, View view, int i, long which) {
					dialog.dismiss();

					PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(getString(R.string.setting_update_check), (int) which).commit();

				}
			});
		} else if (preference.getKey().equals(getString(R.string.setting_init_version_info))) {
			new MaterialStyledDialog.Builder(SettingActivity.this)
					.setTitle("RESET UPDATE INFO")
					.setDescription(String.format(getString(R.string.setting_init_version_info_summary), ApplicationROBOTIS.PRODUCT_NAME))
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(false)
					.setNegativeText("Cancel")
					.setPositiveText("OK")
					.onPositive(new MaterialDialog.SingleButtonCallback() {
						@Override
						public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
							String language = "";
							if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
								language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
							} else {
								language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
							}

							new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + HomeActivity.VERSION_PROJECT_FILE).delete();
							PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(HomeActivity.PREF_UPDATE_DATE_NOTICE, "" + 0).commit();
							// 잘못 업데이트 된 파일이더라도 zip 을 지우면 초기화시 삭제되므로 적용 보류
//							File[] zipFiles = new File(ApplicationROBOTIS.SYSTEM_DIR).listFiles(new FilenameFilter() {
//								@Override
//								public boolean accept(File file, String name) {
//									return name.toLowerCase().endsWith(".zip");
//								}
//							});
//
//							if (zipFiles != null) {
//								for (int i = 0; i < zipFiles.length; i++) {
//									zipFiles[i].delete();
//								}
//							}

							Intent intent = new Intent();
							intent.putExtra("update", true);
							setResult(RESULT_OK, intent);
							finish();
						}
					})
					.show();
		} else if (preference.getKey().equals(getString(R.string.setting_version))) {
			if (mAppVersionClickCount > 5) {
				mAppVersionClickCount = 0;

				final EditText codeInput = new EditText(getApplicationContext());

				new MaterialStyledDialog.Builder(SettingActivity.this)
						.setTitle("DEVELOPER MODE")
						.setDescription(R.string.setting_developer_mode)
						.setStyle(Style.HEADER_WITH_TITLE)
						.setCustomView(codeInput)
						.setCancelable(false)
						.setNegativeText("Cancel")
						.setPositiveText("OK")
						.onPositive(new MaterialDialog.SingleButtonCallback() {
							@Override
							public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
								String code = codeInput.getText().toString();

								if (HomeActivity.UPDATE_TEST.equalsIgnoreCase(code)) {
									HomeActivity.DEVELOPER_TEST = true;
									Toast.makeText(getApplicationContext(),	"[" + code + "] activated.", Toast.LENGTH_SHORT).show();

									setResult(RESULT_OK);
								} else {
									Toast.makeText(getApplicationContext(),	"?", Toast.LENGTH_SHORT).show();
								}
							}
						})
						.show();
			} else {
				mAppVersionClickCount++;
			}
		}
		
		/*if(preference.getKey().equals(getString(R.string.setting_media_file))) {
			invalidateMediaFilePreference();
			
			final CustomMediaScanner customMediaScanner =new CustomMediaScanner(SettingActivity.this, true, 5000);
			if (customMediaScanner.isMediaScannerRunning()) {
				Toast.makeText(getApplicationContext(), getString(R.string.media_scanner_is_running), Toast.LENGTH_SHORT).show();
				return false;
			}
			
			if (customMediaScanner.mDialog != null) {
				customMediaScanner.mDialog.setOnDismissListener(new OnDismissListener() {
					
					@Override
					public void onDismiss(DialogInterface dialog) {
						invalidateMediaFilePreference();
					}
				});
			}
			
			TextView textView = new TextView(getApplicationContext());
			textView.setPadding(20, 0, 20, 0);
			
			AlertDialog.Builder builder = new AlertDialog.Builder(SettingActivity.this);
			builder.setView(textView);
			if (mNoMediaFile.exists()) {
				builder.setTitle(R.string.setting_media_file_show);
				textView.setText(getString(R.string.setting_media_file_show_detail));
			} else {
				builder.setTitle(R.string.setting_media_file_hide);
				textView.setText(getString(R.string.setting_media_file_hide_detail));
			}
			builder.setPositiveButton(getApplicationContext().getString(R.string.label_confirm), new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					try {
						if (mNoMediaFile.exists()) {
							mNoMediaFile.delete();
							// �Ｚ �迭���� mediascannerservice android os deadobjectexception �� �߻��ϸ� ��ĳ���� ������� ����.
							customMediaScanner.scan(new File(((ApplicationSmart) getApplicationContext()).Smart));
						} else {
							// getContentResolver().delete �ϸ� ȭ���� ������ 
							String where = MediaStore.Images.ImageColumns.DATA + " LIKE " + "'%/" + getString(R.string.app_name)+ "/%'";
							ContentValues values = new ContentValues();
							values.put("media_type", 0);
							// Files.getContentUri ���� LG Gpro ���� ������
							try {
								getContentResolver().update(MediaStore.Files.getContentUri("external"), values, where, null);
							} catch (Exception e) {
								getContentResolver().update(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values, where, null);
								getContentResolver().update(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values, where, null);
								getContentResolver().update(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values, where, null);
							}
							
							// �Ｚ �迭���� ������Ʈ�� db ������ �Ʒ� �ڵ忡 ���ؼ� �ݿ����� ����
							sendBroadcast(new Intent(
								Intent.ACTION_MEDIA_MOUNTED,
	//							Uri.parse("file://" + Environment.getExternalStorageDirectory())));
								Uri.parse("file://" + new File(((ApplicationSmart) getApplicationContext()).Smart))));
							
							mNoMediaFile.createNewFile();
						}
						invalidateMediaFilePreference();
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			});
			builder.setNegativeButton(getApplicationContext().getString(R.string.label_cancel), null);
		    builder.create().show();
		    return true;
		}*/
		return false;
	}

	private void showGestureDistanceSettingDialog() {
		TextView description = new TextView(getApplicationContext());
		final SeekBar seekbar = new SeekBar(getApplicationContext());
		seekbar.setMax(30);
		seekbar.setPadding(0, 10, 0, 10);
		seekbar.setProgress(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_gesture_distance), DEFAULT_GESTURE_DISTANCE));
		final TextView currentValue = new TextView(getApplicationContext());

//		description.setText(getString(R.string.setting_gesture_distance_description));
		seekbar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {
			}

			@Override
			public void onProgressChanged(SeekBar seekBar, int progress,
										  boolean fromUser) {
				currentValue.setText(String.format(getString(R.string.label_current_value), "" + progress));
			}
		});
		currentValue.setText(String.format(getString(R.string.label_current_value), "" + seekbar.getProgress()));

		LinearLayout layout = new LinearLayout(getApplicationContext());
		layout.setPadding(10, 10, 10, 10);
		layout.setOrientation(LinearLayout.VERTICAL);
		layout.addView(description);
		layout.addView(seekbar);
		layout.addView(currentValue);

//		AlertDialog.Builder builder =new AlertDialog.Builder(SettingActivity.this);
//		builder.setTitle(getString(R.string.setting_gesture_distance));
//		builder.setView(layout);
//
//		AlertDialog alertDialog = builder.create();
//		alertDialog.setOnDismissListener(new OnDismissListener() {
//			@Override
//			public void onDismiss(DialogInterface dialog) {
//				PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(getString(R.string.setting_gesture_distance), seekbar.getProgress()).commit();
//			}
//		});
//		alertDialog.show();

		MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingActivity.this)
				.setTitle(R.string.setting_gesture_distance)
				.setDescription(R.string.setting_gesture_distance_description)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCustomView(layout)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setNegativeText("Cancel")
				.setPositiveText("OK")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(getString(R.string.setting_gesture_distance), seekbar.getProgress()).commit();
					}
				})
				.show();
	}

	private void openAccessibilityService() {
		Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
		startActivity(intent);
	}

	private void openBTDeviceList() {
		Intent intent = new Intent(getApplicationContext(), DeviceListActivity.class);
		startActivity(intent);
	}

	void unZipXAPKZipFiles() {
		AsyncTask<Object, Object, Boolean> unzipTask = new AsyncTask<Object, Object, Boolean>() {
			ProgressDialog mDlg;

			@Override
			protected void onPreExecute() {
				mDlg = new ProgressDialog(SettingActivity.this);
				mDlg.setMessage(getString(R.string.project_example_loading_start));
				mDlg.show();
//	            	Toast.makeText(getApplicationContext(), getString(R.string.project_example_loading_start), Toast.LENGTH_SHORT).show();
				super.onPreExecute();
			}

			@Override
			protected Boolean doInBackground(Object... params) {
				boolean success = true;

				for (int i = 0; i < mProjectsToInit.size(); i++) {
//					Log.i("ROBOTIS", "########### projectsToInit : " + mProjectsToInit.get(i) + ".zip");
					if (!HomeActivity.unZip(getApplicationContext(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mProjectsToInit.get(i) + ".zip")) {
						success = false;
					}
				}
				return success;
			}

			@Override
			protected void onPostExecute(Boolean result) {
				mDlg.dismiss();
				if (result) {
					Toast.makeText(getApplicationContext(), getString(R.string.project_example_loading_done), Toast.LENGTH_SHORT).show();
				} else {
					Toast.makeText(getApplicationContext(), getString(R.string.error_communication), Toast.LENGTH_SHORT).show();
				}
				super.onPostExecute(result);
			}

		};
		unzipTask.execute(new Object());
	}

	public FTPClient connnectingwithFTP(String ip, String userName, String pass) {
//        boolean status = false;
//        Log.i("ROBOTIS", "### connnectingwithFTP : ");
		try {
//            FTPClient mFtpClient = new FTPClient();
//            mFtpClient.setConnectTimeout(10 * 1000);
//            mFtpClient.connect(InetAddress.getByName(mIp));
//            status = mFtpClient.login(userName, pass);

			FTPClient ftpClient = new FTPClient();
			ftpClient.setAutoNoopTimeout(10 * 1000);
			ftpClient.connect(ip);
			ftpClient.login(userName, pass);
//            Log.i("ROBOTIS", "### mFtpClient : " + ftpClient.isConnected());

			return ftpClient;

			// FTPClient.TYPE_AUTO : 0, FTPClient.TYPE_TEXTUAL : 1, FTPClient.TYPE_BINARY : 2

//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01 / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01.json / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01.zip / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: Update / 1
		} catch (SocketException e) {
			e.printStackTrace();
		} catch (UnknownHostException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (FTPException e) {
			e.printStackTrace();
		} catch (FTPIllegalReplyException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	void downloadFile(FTPClient ftpClient, String remotePath, String localPath) {
		try {
			ftpClient.download(remotePath, new File(localPath), new FTPDataTransferListener() {
				@Override
				public void started() {
//                    Log.i("kigate", "### started");
				}

				@Override
				public void transferred(int i) {
//                    Log.i("kigate", "### transferred " + i);
				}

				@Override
				public void completed() {
//                    Log.i("kigate", "### completed");
				}

				@Override
				public void aborted() {
//                    Log.i("kigate", "### aborted");
				}

				@Override
				public void failed() {
//                    Log.i("kigate", "### failed");
				}
			});
		} catch (IOException e) {
			e.printStackTrace();
		} catch (FTPIllegalReplyException e) {
			e.printStackTrace();
		} catch (FTPException e) {
			e.printStackTrace();
		} catch (FTPDataTransferException e) {
			e.printStackTrace();
		} catch (FTPAbortedException e) {
			e.printStackTrace();
		}
	}

	public void doImageDisplayInGallery(File fileOrDirectory, boolean display) {
		if (fileOrDirectory.isDirectory())
			for (File child : fileOrDirectory.listFiles())
				doImageDisplayInGallery(child, display);

		if (fileOrDirectory.getParent().endsWith("Bg") ||
				fileOrDirectory.getParent().endsWith("Fg") ||
				fileOrDirectory.getParent().endsWith("Audio") ||
				fileOrDirectory.getParent().endsWith("Video")) {
//	    	Log.i("ROBOTIS", "---------- " + fileOrDirectory.getName());
			if (display) {
				if (fileOrDirectory.getName().endsWith(ApplicationROBOTIS.HIDDEN_TAG)) {
					// TODO need to change replace file only.
					// code under this changes folder as well.
//		    		fileOrDirectory.renameTo(new File(fileOrDirectory.getAbsolutePath().replace(ApplicationROBOTIS.HIDDEN_TAG, "")));
//		    		Log.i("ROBOTIS", "" + fileOrDirectory.getAbsolutePath());

					String newPath = fileOrDirectory.getAbsolutePath();
					newPath = newPath.substring(0, newPath.length() - ApplicationROBOTIS.HIDDEN_TAG.length());
					fileOrDirectory.renameTo(new File(newPath));
				}
			} else {
				if (!fileOrDirectory.getName().endsWith(ApplicationROBOTIS.HIDDEN_TAG)) {
					// ContentResolver().delete deletes files as well. So, rename first.
					fileOrDirectory.renameTo(new File(fileOrDirectory.getAbsolutePath() + ApplicationROBOTIS.HIDDEN_TAG));

					// takes too long time.
//		    		Uri uri = null;
//		    		String where = MediaStore.Video.Media.DATA + "='" + fileOrDirectory.getAbsolutePath() + "'";
//		    		if (fileOrDirectory.getParent().endsWith("Bg") ||
//		    	    		fileOrDirectory.getParent().endsWith("Fg")) {
//		    			uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
//		    		} else if (fileOrDirectory.getParent().endsWith("Audio")) {
//		    			uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
//		    		} else if (fileOrDirectory.getParent().endsWith("Video")) {
//		    			uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
//		    		}
//		    		if (uri != null) { 
//		    			int row = getContentResolver().delete(uri, where, null);
////		    			if (row > 0) {
////		    				Log.i("ROBOTIS", "db deleted ok : " + fileOrDirectory.getAbsolutePath());
////		    			} else {
////		    				Log.i("ROBOTIS", "db deleted no : " + fileOrDirectory.getAbsolutePath());
////		    			}
//		    		}
				}
			}
		}
	}

//	boolean mHasHiddenFile = false;
//	boolean findHiddelFile(File fileOrDirectory) {
//		mHasHiddenFile = false;
//		
//		hasHiddelFile(fileOrDirectory);
//		
//		return mHasHiddenFile;
//	}
//
//	void hasHiddelFile(File fileOrDirectory) {
//		 if (fileOrDirectory.isDirectory())
//		        for (File child : fileOrDirectory.listFiles()) {
//		        	if (mHasHiddenFile) {
//		        		break;
//		        	}
//		        	hasHiddelFile(child);
//		        }
//
//	    if (fileOrDirectory.getParent().endsWith("Bg") ||
//	    		fileOrDirectory.getParent().endsWith("Fg")) {
//		    	if (fileOrDirectory.getName().endsWith(ApplicationROBOTIS.HIDDEN_FILE)) {
//		    		mHasHiddenFile = true;
//		    	}
//	    }
//	}
}
