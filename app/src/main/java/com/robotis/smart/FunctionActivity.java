package com.robotis.smart;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Resources.NotFoundException;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.util.CustomMediaScanner;
import com.robotis.smart.util.Dir;
import com.robotis.smart.util.Utils;
import com.robotis.stickygridheaders.StickyGridHeadersSimpleArrayAdapter;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FunctionActivity extends AppCompatActivity implements OnItemClickListener {
    // m.Task ���
  	private final int MSG_SHOW_TASK = 0;
  	private final int MSG_NEW_TASK= 1;
  	private final int MSG_DELETE_TASK = 2;
  	
  	// m.Motion
  	private final int MSG_SHOW_MOTION = 10;
  	private final int MSG_NEW_MOTION= 11;
  	private final int MSG_DELETE_MOTION = 12;
  	private final String PREF_SHOW_FUNCTION_CAN_ADD = "pref_show_function_can_add";
  	
  	private int mMsgCurrent = 0;

	SharedPreferences mPref;
	
    private GridView mGridView;
    private List<FunctionRowModel> mGridViewItemList;
    private StickyGridHeadersSimpleArrayAdapter<?> mGridViewAdapter;

    CustomMediaScanner mCustomMediaScanner;

	private Context functionContext;

    private Handler mHandler = new Handler(new Callback() {
 		@Override
 		public boolean handleMessage(Message msg) {
 			switch (msg.arg1) {
 				// m.task ����. ��ġ���� ���� ��� �������� �̵�
 				case MSG_SHOW_TASK:
 				case MSG_SHOW_MOTION:
 				{
 					try {
 		    			Intent intent = new Intent(Intent.ACTION_VIEW);
 		    			intent.addCategory(Intent.CATEGORY_DEFAULT);
 		    			if (msg.arg1 == MSG_SHOW_TASK) {
 		    				intent.setComponent(new ComponentName("com.robotis.task2","com.robotis.task2.DirectlyLoadActivity"));
 		    			} else {
 		    				intent.setComponent(new ComponentName("com.robotis.motion","com.robotis.motion.DirectlyLoadActivity"));
// 		    				intent.putExtra("packageName", getPackageName());
// 		    				if (msg.arg2 == 1) { // if new motion
// 		    					intent.putExtra("new", true);
// 		    				}
 		    			}
 		    			
 		    			intent.putExtra("packageName", getPackageName());
	    				if (msg.arg2 == 1) { // if new motion
	    					intent.putExtra("new", true);
	    				}
 		    			
 						intent.setData(Uri.parse(msg.obj.toString()));
 						intent.putExtra("fixOpenPath", true);
 						intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 						getApplicationContext().startActivity(intent);
 					} catch (Exception e) {
 						Uri uri = null;
 						if (msg.arg1 == MSG_SHOW_TASK) {
 		    				uri = Uri.parse("market://details?id=com.robotis.task2");
 		    			} else {
 		    				uri = Uri.parse("market://details?id=com.robotis.motion");
 		    			}
 						Intent intent = new Intent(Intent.ACTION_VIEW, uri);
 						intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 						getApplicationContext().startActivity(intent);
 						
 						if (msg.arg1 == MSG_SHOW_TASK) {
 							Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_task_link_message), Toast.LENGTH_SHORT).show();
 		    			} else {
 		    				Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_motion_link_message), Toast.LENGTH_SHORT).show();
 		    			}
 					}
 					break;
 				}
 				// �� �½�ũ �ۼ�
 				case MSG_NEW_TASK:
 				case MSG_NEW_MOTION:
 				{
					final EditText fileName = new EditText(getApplicationContext());
					fileName.setTextColor(Color.BLACK);
					String title = "";
					String description = "";
					if (msg.arg1 == MSG_NEW_TASK) {
						title = getString(R.string.m_task);
						description = getString(R.string.input_new_task_name);
					} else {
						title = getString(R.string.m_motion);
						description = getString(R.string.input_new_motion_name);
					}

					new MaterialStyledDialog.Builder(FunctionActivity.this)
							.setTitle(title)
							.setStyle(Style.HEADER_WITH_TITLE)
							.setCancelable(true)
							.setDescription(description)
							.setScrollable(true, 15)
							.setCustomView(fileName, 10, 20, 10, 0)
							.setNegativeText("Cancel")
							.setPositiveText("Ok")
							.onPositive(new MaterialDialog.SingleButtonCallback() {
								@Override
								public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
									{
										if (fileName.getText().toString().replaceAll(" ", "").length() > 0) {
											File file = null;
											FileInputStream fis = null;
											FileOutputStream fos = null;

											try {
												if (mMsgCurrent == MSG_NEW_TASK) {
													file = new File(((ApplicationROBOTIS) getApplicationContext().getApplicationContext()).TASK_DIR + "/" + fileName.getText().toString() + ".tsk3");
												} else {
													file = new File(((ApplicationROBOTIS) getApplicationContext().getApplicationContext()).MOTION_DIR + "/" + fileName.getText().toString() + ".mtn3");
												}

												if (file.exists()) {
													Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.file_exist), Toast.LENGTH_LONG).show();
													return;
												}

												if (mMsgCurrent == MSG_NEW_TASK) {
													if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk3").exists()) {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk3");
													} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tskx").exists()) {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tskx");
													} else {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk");
													}
												} else {
													if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn3").exists()) {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn3");
													} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtnx").exists()) {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtnx");
													} else {
														fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn");
													}
												}

												fos = new FileOutputStream(file);
												byte[] buff = new byte[1024];
												int read = 0;

												while ((read = fis.read(buff)) > 0) {
													fos.write(buff, 0, read);
												}
											} catch (NotFoundException e) {
											} catch (FileNotFoundException e) {
											} catch (IOException e) {
											} finally {
												try {
													if (fis != null) {
														fis.close();
													}
												} catch (Exception e) {
												}
												try {
													if (fos != null) {
														fos.close();
													}
												} catch (Exception e) {
												}
											}

											if (file.exists()) {
												Message msg = new Message();
												if (mMsgCurrent == MSG_NEW_TASK) {
													msg.arg1 = MSG_SHOW_TASK;
													msg.arg2 = 1; // 1 : new task
												} else {
													msg.arg1 = MSG_SHOW_MOTION;
													msg.arg2 = 1; // 1 : new motion
												}
												mMsgCurrent = msg.arg1;

												msg.obj = file.getAbsoluteFile();
												mHandler.sendMessage(msg);
											} else {
												if (mMsgCurrent == MSG_NEW_TASK) {
													Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.error_new_task_name), Toast.LENGTH_LONG).show();
												} else {
													Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.error_new_motion_name), Toast.LENGTH_LONG).show();
												}
											}
										}
									}
								}
							})
							.show();
 					break;
 				}
 				// �½�ũ ����
 				case MSG_DELETE_TASK:
 				case MSG_DELETE_MOTION:
 				{
 					final File file = new File(msg.obj.toString());

					new MaterialStyledDialog.Builder(FunctionActivity.this)
							.setTitle(file.getName())
//							.setDescription("Description Here")
							.setStyle(Style.HEADER_WITH_TITLE)
							.setCancelable(true)
							.setScrollable(true, 15)
//							.setCustomView(fileName, 10, 20, 10, 0)
							.setNegativeText(R.string.label_cancel)
							.setPositiveText(R.string.label_delete)
							.onPositive(new MaterialDialog.SingleButtonCallback() {
								@Override
								public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
									if (file.delete()) {
										if (mMsgCurrent == MSG_DELETE_TASK) {
											Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_deleted), Toast.LENGTH_LONG).show();
										} else {
											Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_deleted), Toast.LENGTH_LONG).show();
										}
									} else {
										if (mMsgCurrent == MSG_DELETE_TASK) {
											Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_LONG).show();
										} else {
											Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_cant_be_deleted), Toast.LENGTH_LONG).show();
										}
									}
								}
							})
							.show();
 					break;
 				}
 			}
 			return true;
 		}
 	});

	public void onCreate(Bundle savedInstanceState) {
		functionContext = this;
		super.onCreate(savedInstanceState);

		setContentView(R.layout.home_grid);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mPref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

		setTitle(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
		
		mGridView = (GridView) findViewById(R.id.asset_grid);
		mGridView.setOnItemClickListener(this);
		mGridViewItemList = new ArrayList<FunctionRowModel>();
		
		boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
		for (String label : getResources().getStringArray(R.array.functions)) {
			FunctionRowModel rowModel = new FunctionRowModel(-1, label);
			if (isChecked) {
				if (rowModel.canAdd) {
					mGridViewItemList.add(rowModel);
				}
			} else {
				mGridViewItemList.add(rowModel);
			}
		}
		
		// ��� ������ ��ɸ� ���͸�
		LinearLayout filterLayout = (LinearLayout) findViewById(R.id.filterLayout);
		filterLayout.setVisibility(View.VISIBLE);
		
		mGridViewAdapter = new StickyGridHeadersSimpleArrayAdapter<String>(getApplicationContext()
                .getApplicationContext(), (List) mGridViewItemList,
                R.layout.home_header, R.layout.home_item);
		mGridView.setAdapter(mGridViewAdapter);
		
		mCustomMediaScanner = new CustomMediaScanner(getApplicationContext(), CustomMediaScanner.WAITING_LIMIT_TIME);
	}

	private Menu mMenu;
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		// settings 삭제.
//        getMenuInflater().inflate(R.menu.main, menu);
		mMenu = menu;

		getMenuInflater().inflate(R.menu.function, mMenu);

		if (!getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
			mMenu.findItem(R.id.project_rename).setVisible(false);
			mMenu.findItem(R.id.project_delete).setVisible(false);
		}

		boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
		if (isChecked) {
			mMenu.findItem(R.id.modifiable_items).setTitle(R.string.all_items);
		} else {
			mMenu.findItem(R.id.modifiable_items).setTitle(R.string.modifiable_items);
		}

		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// Handle action bar item clicks here. The action bar will
		// automatically handle clicks on the Home/Up button, so long
		// as you specify a parent activity in AndroidManifest.xml.
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();;
                break;
            case R.id.project_rename:
                showRenameProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.project_copy:
                showCopyProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.project_delete:
                showDeleteProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.modifiable_items:
                mGridViewItemList.clear();

                boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
                isChecked = !isChecked;
                mPref.edit().putString(PREF_SHOW_FUNCTION_CAN_ADD, Boolean.toString(isChecked)).commit();

                for (String label : getResources().getStringArray(R.array.functions)) {
                    FunctionRowModel rowModel = new FunctionRowModel(-1, label);
                    if (isChecked) {
                        if (rowModel.canAdd) {
                            mGridViewItemList.add(rowModel);
                        }
                    } else {
                        mGridViewItemList.add(rowModel);
                    }
                }

                if (isChecked) {
                    item.setTitle(R.string.all_items);
                } else {
                    item.setTitle(R.string.modifiable_items);
                }

                mGridViewAdapter.notifyDataSetChanged();
                break;
        }

		return super.onOptionsItemSelected(item);
	}

	@Override
	protected void onResume() {
		super.onResume();
	}
	
	@Override
	protected void onPause()
	{
		super.onPause();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}

	@Override
	public void onItemClick(AdapterView<?> arg0, View v, int position, long id) {
		Class<?> functionClass = getFunctionActivity(position);
		if (functionClass != null) {
			Intent intent = new Intent(getApplicationContext(), functionClass);
    		startActivity(intent);	
		}
	}
	
	/**
	 * ��� ȣ��
	 */
	private Class<?> getFunctionActivity(int position) {
		String title = mGridViewItemList.get(position).functionName;

		if (getString(R.string.face_detect).equalsIgnoreCase(title)) {
			return VisionFaceDetectActivity.class;
		} else if  (getString(R.string.color_detect).equalsIgnoreCase(title)) {
			return VisionColorDetectActivity.class;
		} else if  (getString(R.string.movement_detect).equalsIgnoreCase(title)) {
			return VisionMovementDetectActivity.class;
		} else if  (getString(R.string.line_detect).equalsIgnoreCase(title)) {
			return VisionLineFollowertActivity.class;
		} else if  (getString(R.string.object_classifier).equalsIgnoreCase(title)) {
			return VisionObjectClassifyListActivity.class;
		} else if  (getString(R.string.object_detect).equalsIgnoreCase(title)) {
			return VisionObjectDetectActivity.class;
		} else if  (getString(R.string.background_image).equalsIgnoreCase(title)) {
			return BackgroundImageActivity.class;
		} else if  (getString(R.string.foreground_image).equalsIgnoreCase(title)) {
			return ForegroundImageActivity.class;
		} else if  (getString(R.string.text).equalsIgnoreCase(title)) {
			return TextListActivity.class;
		} else if  (getString(R.string.user_data).equalsIgnoreCase(title)) {
			return UserDataListActivity.class;
		} else if  (getString(R.string.number).equalsIgnoreCase(title)) {
			return NumberActivity.class;
		} else if  (getString(R.string.shape).equalsIgnoreCase(title)) {
			return ShapeListActivity.class;
		} else if  (getString(R.string.play_video).equalsIgnoreCase(title)) {
			return VideoActivity.class;
		} else if  (getString(R.string.play_audio).equalsIgnoreCase(title)) {
			return AudioActivity.class;
		} else if  (getString(R.string.camera_record).equalsIgnoreCase(title)) {
			return CameraRecordActivity.class;
		} else if  (getString(R.string.camera_capture).equalsIgnoreCase(title)) {
			return CameraCaptureActivity.class;
		} else if  (getString(R.string.tts).equalsIgnoreCase(title)) {
			return TextToSpeechListActivity.class;
		} else if  (getString(R.string.stt).equalsIgnoreCase(title)) {
			return SpeechToTextListActivity.class;
		} else if  (getString(R.string.musical_instrument).equalsIgnoreCase(title)) {
			return MusicalInstrumentListActivity.class;
		} else if  (getString(R.string.sensor_shake).equalsIgnoreCase(title)) {
			return SensorShakeActivity.class;
		} else if  (getString(R.string.sensor_light).equalsIgnoreCase(title)) {
			return SensorLightActivity.class;
		} else if  (getString(R.string.sensor_magnetic_field).equalsIgnoreCase(title)) {
			return SensorMagneticFieldActivity.class;
		} else if  (getString(R.string.sensor_slope).equalsIgnoreCase(title)) {
			return SensorSlopeActivity.class;
		} else if  (getString(R.string.sensor_orientation).equalsIgnoreCase(title)) {
			return SensorOrientationActivity.class;
		} else if  (getString(R.string.sensor_decibel).equalsIgnoreCase(title)) {
			return SensorDecibelActivity.class;
		} else if  (getString(R.string.touch).equalsIgnoreCase(title)) {
			return TouchActivity.class;
		} else if  (getString(R.string.gesture).equalsIgnoreCase(title)) {
			return GestureListActivity.class;
		} else if  (getString(R.string.volume).equalsIgnoreCase(title)) {
			return VolumeActivity.class;
		} else if  (getString(R.string.vibration).equalsIgnoreCase(title)) {
			return VibrationActivity.class;
		} else if  (getString(R.string.flash).equalsIgnoreCase(title)) {
			return FlashActivity.class;
		} else if  (getString(R.string.installed_app).equalsIgnoreCase(title)) {
			return AppListActivity.class;
		} else if  (getString(R.string.timer).equalsIgnoreCase(title)) {
			return TimerActivity.class;
		} else if  (getString(R.string.time).equalsIgnoreCase(title)) {
			return TimeActivity.class;
		} else if  (getString(R.string.statusbar).equalsIgnoreCase(title)) {
			return StatusbarListActivity.class;
		} else if  (getString(R.string.sms).equalsIgnoreCase(title)) {
			return SmsListActivity.class;
		} else if  (getString(R.string.gmail).equalsIgnoreCase(title)) {
			return GmailActivity.class;
		} else if (getString(R.string.setting).equalsIgnoreCase(title)) {
			return SettingMaxActivity.class;
		} else if (getString(R.string.m_task).equalsIgnoreCase(title)) {
			// �½�ũ ��� ���̾�α� ǥ��
			String[] fileNames;

			File folder = new File(((ApplicationROBOTIS) getApplicationContext()).TASK_DIR);
			final File[] files = folder.listFiles(new FileFilter() {
				@Override
				public boolean accept(File pathname) {
					if (pathname.getName().toLowerCase().endsWith(".tsk3") || pathname.getName().toLowerCase().endsWith(".tskx") || pathname.getName().toLowerCase().endsWith(".tsk")) {
						return true;
					}
					return false;
				}
			});

			if (files == null) {
				Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
				return null;
			}

			Arrays.sort(files);
			fileNames = new String[files.length + 1];

			for (int i = 1; i <= files.length; i++) {
				fileNames[i] = files[i - 1].getName();
			}

			// for test
//			fileNames = new String[5];
//			for (int i = 1; i < fileNames.length; i++) {
//				fileNames[i] = "file " + i;
//			}

			fileNames[0] = getApplicationContext().getString(R.string.new_task);

			ListView listView = new ListView(getApplicationContext());
			listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_1, fileNames));
			Utils.setListViewHeightBasedOnChildren(listView);

			final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(FunctionActivity.this)
					.setTitle(R.string.m_task)
					.setDescription(R.string.delete_with_long_click)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setCustomView(listView, 10, 20, 10, 0)
//					.setNegativeText(R.string.label_cancel)
//					.setPositiveText(label_delete)
					.show();

			listView.setOnItemClickListener(new OnItemClickListener() {
				@Override
				public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
		    		Message msg = new Message();
	    			if (position == 0) {
						if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
							Toast.makeText(functionContext, R.string.cannot_use_upper_android_11, Toast.LENGTH_SHORT).show();
							return;
						}
	    				msg.arg1 = MSG_NEW_TASK;
	    			} else {
	    				msg.arg1 = MSG_SHOW_TASK;
	    				msg.obj = files[position - 1].getAbsolutePath();
	    			}
	    			mMsgCurrent = msg.arg1;

	    			mHandler.sendMessage(msg);

					dialog.dismiss();
				}
			});

			listView.setOnItemLongClickListener(new OnItemLongClickListener() {
				@Override
				public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
					Message msg = new Message();
					if (position == 0) {
						Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_SHORT).show();
					} else {
						msg.arg1 = MSG_DELETE_TASK;
						mMsgCurrent = msg.arg1;

						msg.obj = files[position - 1].getAbsolutePath();
						mHandler.sendMessage(msg);

						dialog.dismiss();
					}

					return true;
				}
			});
		} else if (getString(R.string.m_motion).equalsIgnoreCase(title)) {
			String[] fileNames;

			File folder = new File(((ApplicationROBOTIS) getApplicationContext()).MOTION_DIR);
			final File[] files = folder.listFiles(new FileFilter() {
				@Override
				public boolean accept(File pathname) {
					if (pathname.getName().toLowerCase().endsWith(".mtn3") || pathname.getName().toLowerCase().endsWith(".mtnx") || pathname.getName().toLowerCase().endsWith(".mtn")) {
						return true;
					}
					return false;
				}
			});

			if (files == null) {
				Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
				return null;
			}

			Arrays.sort(files);
			fileNames = new String[files.length + 1];

			for (int i = 1; i <= files.length; i++) {
				fileNames[i] = files[i - 1].getName();
			}

			// for test
//			fileNames = new String[5];
//			for (int i = 1; i < fileNames.length; i++) {
//				fileNames[i] = "file " + i;
//			}

			fileNames[0] = getApplicationContext().getString(R.string.new_motion);

			ListView listView = new ListView(getApplicationContext());
			listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_1, fileNames));
			Utils.setListViewHeightBasedOnChildren(listView);

			final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(FunctionActivity.this)
					.setTitle(R.string.m_motion)
					.setDescription(R.string.delete_with_long_click)
					.setStyle(Style.HEADER_WITH_TITLE)
					.setCancelable(true)
					.setScrollable(true, 15)
					.setCustomView(listView, 10, 20, 10, 0)
//					.setNegativeText(R.string.label_cancel)
//					.setPositiveText(label_delete)
					.show();

			listView.setOnItemClickListener(new OnItemClickListener() {
				@Override
				public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
					Message msg = new Message();
					if (position == 0) {
						if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
							Toast.makeText(functionContext, R.string.cannot_use_upper_android_11, Toast.LENGTH_SHORT).show();
							return;
						}
						msg.arg1 = MSG_NEW_MOTION;
					} else {
						msg.arg1 = MSG_SHOW_MOTION;
						msg.obj = files[position - 1].getAbsolutePath();
					}
					mMsgCurrent = msg.arg1;

					mHandler.sendMessage(msg);

					dialog.dismiss();
				}
			});

			listView.setOnItemLongClickListener(new OnItemLongClickListener() {
				@Override
				public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
					Message msg = new Message();
					if (position == 0) {
						Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_cant_be_deleted), Toast.LENGTH_SHORT).show();
					} else {
						msg.arg1 = MSG_DELETE_MOTION;
						mMsgCurrent = msg.arg1;

						msg.obj = files[position - 1].getAbsolutePath();
						mHandler.sendMessage(msg);

						dialog.dismiss();
					}

					return true;
				}
			});
		} else if (getString(R.string.motion_offset).equalsIgnoreCase(title)) {
			String project = null;

			if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
				project = getString(R.string.label_smart_project_custom);
			} else {
				project = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null);
//				Log.i("ROBOTIS", "### " + PRODUCT_NAME + " : " + project + " : " + ((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR + " : " + ((ApplicationROBOTIS) getApplicationContext()).PROJECT_NAME);

				boolean hasAllOffsetImages = true;
				for (int i = 0; i < 4; i++) {
					File offsetFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).PROJECT_NAME + "_0" + (i + 1) + ".offset");
					if (!offsetFile.exists()) {
						hasAllOffsetImages = false;
						break;
					}
				}

				if (!hasAllOffsetImages) {
					Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_offset_not_support), Toast.LENGTH_SHORT).show();
					return null;
				}
			}

			Intent intent = null;
			String address = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);

			if (address == null) {
				Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.no_connection_history) + " 03", Toast.LENGTH_SHORT).show();
				intent = new Intent(getApplicationContext(), DeviceListActivity.class);
				startActivityForResult(intent, DeviceListActivity.REQ_CODE);
			} else {
				intent = new Intent(getApplicationContext(), MotionOffsetActivity.class);
				intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
				intent.putExtra(MotionOffsetActivity.PROJECT, project);
				startActivity(intent);
			}
		}
		
		return null;
	}
	
    /**
     * ����� ���� ���� ���̾�α�
     */

	private void showRenameProjectDialog(final String projectName) {
		final EditText editText = new EditText(getApplicationContext());
		editText.setTextColor(Color.BLACK);
		editText.setHint(projectName);
		editText.setText(projectName);
		if (projectName != null)
			editText.setSelection(projectName.length());

		new MaterialStyledDialog.Builder(this)
				.setTitle(R.string.project_rename)
//				.setDescription("Description Here")
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(editText, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("Ok")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						{
							String srcProject = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name));
							String destProject = editText.getText().toString();

							if ("".equalsIgnoreCase(destProject.replaceAll(" ", "")) || destProject.equalsIgnoreCase(editText.getHint().toString())) {
								Toast.makeText(getApplicationContext(), R.string.error_project_rename, Toast.LENGTH_SHORT).show();
							} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject).exists()) {
								Toast.makeText(getApplicationContext(), R.string.error_project_rename_exist, Toast.LENGTH_SHORT).show();
							} else {
								File srcFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject);
								if (srcFile.renameTo(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject))) {
									try {
										Dir.changeDir(getApplicationContext(), destProject, getString(R.string.label_smart_project_custom));
										mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, destProject).commit();
										setTitle(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));

//								if (!new File(ApplicationROBOTIS.SMART_DIR + "/" + ".nomedia").exists()) {
										mCustomMediaScanner.scan(new File(((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR));
//								}
										Toast.makeText(getApplicationContext(), getString(R.string.project_changed), Toast.LENGTH_SHORT).show();
									} catch (Exception e) {
										Toast.makeText(getApplicationContext(), getString(R.string.project_rename_ok_but_error), Toast.LENGTH_SHORT).show();
										e.printStackTrace();
									}
								} else {
									Toast.makeText(getApplicationContext(), getString(R.string.error_project_rename_invalid_src_project), Toast.LENGTH_SHORT).show();
								}
							}
						}
					}
				})
				.show();
	}

    private void showDeleteProjectDialog(final String projectName) {
		new MaterialStyledDialog.Builder(this)
				.setTitle(R.string.project_delete)
//				.setDescription("Description Here")
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setNegativeText("Cancel")
				.setPositiveText("Ok")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						try {
							Dir.deleteDir(getApplicationContext(), projectName);
							Toast.makeText(getApplicationContext(), getString(R.string.project_deleted), Toast.LENGTH_SHORT).show();

							finish();
						} catch (Exception e) {
							Toast.makeText(getApplicationContext(), getString(R.string.error_project_delete), Toast.LENGTH_SHORT).show();
						}
					}
				})
				.show();
	}
    
    private void showCopyProjectDialog(final String projectName) {
		final EditText editText = new EditText(getApplicationContext());
		editText.setTextColor(Color.BLACK);
		editText.setHint(projectName);
		editText.setText(projectName);
		if (projectName != null)
			editText.setSelection(projectName.length());

		new MaterialStyledDialog.Builder(this)
				.setTitle(R.string.project_copy)
//				.setDescription("Description Here")
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(editText, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("Ok")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						String srcProject = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name));
						String destProject = editText.getText().toString();

						if ("".equalsIgnoreCase(destProject.replaceAll(" ", "")) || destProject.equalsIgnoreCase(editText.getHint().toString())) {
							Toast.makeText(getApplicationContext(), R.string.error_project_copy, Toast.LENGTH_SHORT).show();
						} else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject).exists()) {
							Toast.makeText(getApplicationContext(), R.string.error_project_copy_exist, Toast.LENGTH_SHORT).show();
						} else {
							if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
								if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
									new CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
								else
									new CopyTask().execute(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
							} else if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
								try {
									srcProject = ((ApplicationROBOTIS) getApplication()).PROJECT_NAME;
									if (srcProject != null) {
										if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
											new CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
										else
											new CopyTask().execute(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
									} else {
										Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
									}
								} catch (NotFoundException e) {
									Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
								}
							} else {
								Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
							}
						}
					}
				})
				.show();
    }
    
    private class CopyTask extends AsyncTask<String, String, Void>
	{
		private AlertDialog dialog;
		File mSrcFolder;
		File mDestFolder;
		long mReadLenth = 0;
		long mTotalLenth = 0;
		
		public void copyRecursive(File fileOrDirectory) {
			File file = null;
			
		    if (fileOrDirectory.isDirectory()) {
		    	if (fileOrDirectory.getAbsolutePath().indexOf(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR) >= 0) {
//		    		Log.i("ROBOTIS", "mkDir " + fileOrDirectory.getAbsolutePath().replace(ApplicationROBOTIS.SYSTEM_DIR + "/" + mSrcFolder.getName(), ApplicationROBOTIS.CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file.mkdir();
		    	} else {
//		    		Log.i("ROBOTIS", "mkDir " + fileOrDirectory.getAbsolutePath().replace(ApplicationROBOTIS.CUSTOM_DIR + "/" + mSrcFolder.getName(), ApplicationROBOTIS.CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file.mkdir();
		    	}
		    	
		        for (File child : fileOrDirectory.listFiles()) {
		        	copyRecursive(child);
		        }
		    } else {
		    	if (fileOrDirectory.getAbsolutePath().indexOf(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR) >= 0) {
//		    		Log.i("ROBOTIS", "copy " + fileOrDirectory.getAbsolutePath().replace(ApplicationROBOTIS.SYSTEM_DIR + "/" + mSrcFolder.getName(), ApplicationROBOTIS.CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
		    	} else {
//		    		Log.i("ROBOTIS", "copy " + fileOrDirectory.getAbsolutePath().replace(ApplicationROBOTIS.CUSTOM_DIR + "/" + mSrcFolder.getName(), ApplicationROBOTIS.CUSTOM_DIR + "/" + mDestFolder.getName()));
		    		file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
		    	}
		    	
		    	try {
					FileInputStream fis = new FileInputStream(fileOrDirectory);
					FileOutputStream fos = new FileOutputStream(file);
					byte[] buf = new byte[1024];
					int len;
//					float read = 0;
					
					while ((len = fis.read(buf)) > 0) {
						fos.write(buf, 0, len);
//						read += len;
						mReadLenth += len;
						publishProgress(Float.toString(mReadLenth), Float.toString(mTotalLenth));
					}
					fis.close();
					fos.close();
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				} catch (IOException e) {
					e.printStackTrace();
				}
		    }
		}
		
		@Override
		protected void onPostExecute(Void result) {
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
			
			dialog.setMessage(String.format(getString(R.string.completing_task_percent), 100));
			dialog.setCancelable(true);
			if (dialog.isShowing() == true) {
				try {
					dialog.dismiss();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			
			String projectGroup = getString(R.string.label_smart_project_custom);
			try {
				Dir.changeDir(getApplicationContext(), mDestFolder.getName(), projectGroup);
				mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, mDestFolder.getName()).commit();

				setTitle(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));

				mMenu.findItem(R.id.project_rename).setVisible(true);
				mMenu.findItem(R.id.project_delete).setVisible(true);

//				if (!new File(ApplicationROBOTIS.SMART_DIR + "/" + ".nomedia").exists()) {
					mCustomMediaScanner.scan(new File(((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR));
//				}
				Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.project_changed), Toast.LENGTH_SHORT).show();

				ApplicationROBOTIS.copyCustomFile(getApplicationContext());
			} catch (Exception e) {
				Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.project_copy_ok_but_error), Toast.LENGTH_SHORT).show();
				e.printStackTrace();
			}
		}

		@Override
		protected void onPreExecute() {
			int rotation = getWindowManager().getDefaultDisplay().getRotation();
			switch (rotation) {
				case Surface.ROTATION_0:
					setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
					break;
				case Surface.ROTATION_90:
					setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
					break;
				case Surface.ROTATION_180:
					setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
					break;
				case Surface.ROTATION_270:
					setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
					break;
			}
			
			dialog = new AlertDialog.Builder(FunctionActivity.this).create();
			dialog.setMessage(String.format(getString(R.string.completing_task_percent), 0));

			dialog.setCancelable(false);
			try {
				dialog.show();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		@Override
		protected void onProgressUpdate(String... values) {
			dialog.setMessage(String.format(getString(R.string.completing_task_percent), (int)((Float.parseFloat(values[0]) / Float.parseFloat(values[1])) * 100)));
		}

		@Override
		protected Void doInBackground(String... params)
		{
			mSrcFolder = new File(params[0]);
			mDestFolder = new File(params[1]);
			
			if (mSrcFolder != null && mDestFolder != null) {
//				Log.i("ROBOTIS", "" + getFolderSize(mSrcFolder) + " / " + mDestFolder.getName());
				mTotalLenth = getFolderSize(mSrcFolder);
				copyRecursive(mSrcFolder);
			}
			
			return null;
		}
		
		public long getFolderSize(File dir) {
			long size = 0;
			for (File file : dir.listFiles()) {
				if (file.isFile()) {
					size += file.length();
				} else
					size += getFolderSize(file);
			}
			return size;
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		if (requestCode == DeviceListActivity.REQ_CODE && resultCode == RESULT_OK) {
			String project = "";
			
			if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
				project = getString(R.string.label_smart_project_custom);
			} else {
				project = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null);
			}
			
			Intent intent = new Intent(getApplicationContext(), MotionOffsetActivity.class);
			intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
			intent.putExtra(MotionOffsetActivity.PROJECT, project);
			startActivity(intent);
		}
		super.onActivityResult(requestCode, resultCode, data);
	}
}
