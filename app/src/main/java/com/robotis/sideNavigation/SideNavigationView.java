package com.robotis.sideNavigation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.XmlResourceParser;
import android.net.Uri;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;
//import com.robotis.smart.AppListActivity;
//import com.robotis.smart.AudioActivity;
//import com.robotis.smart.BackgroundImageActivity;
//import com.robotis.smart.CameraCaptureActivity;
//import com.robotis.smart.CameraRecordActivity;
//import com.robotis.smart.FlashActivity;
//import com.robotis.smart.ForegroundImageActivity;
//import com.robotis.smart.GestureListActivity;
//import com.robotis.smart.GmailActivity;
//import com.robotis.smart.HomeActivity;
//import com.robotis.smart.MusicalInstrumentListActivity;
//import com.robotis.smart.NumberActivity;
//import com.robotis.smart.SensorDecibelActivity;
//import com.robotis.smart.SensorLightActivity;
//import com.robotis.smart.SensorMagneticFieldActivity;
//import com.robotis.smart.SensorOrientationActivity;
//import com.robotis.smart.SensorShakeActivity;
//import com.robotis.smart.SensorSlopeActivity;
//import com.robotis.smart.SettingActivity;
//import com.robotis.smart.ShapeListActivity;
//import com.robotis.smart.SmartActivity;
//import com.robotis.smart.SmsListActivity;
//import com.robotis.smart.SpeechToTextListActivity;
//import com.robotis.smart.StatusbarListActivity;
//import com.robotis.smart.TextListActivity;
//import com.robotis.smart.TextToSpeechListActivity;
//import com.robotis.smart.TimeActivity;
//import com.robotis.smart.TimerActivity;
//import com.robotis.smart.TouchActivity;
//import com.robotis.smart.VibrationActivity;
//import com.robotis.smart.VideoActivity;
//import com.robotis.smart.VisionColorDetectActivity;
//import com.robotis.smart.VisionFaceDetectActivity;
//import com.robotis.smart.VisionLineFollowertActivity;
//import com.robotis.smart.VisionMovementDetectActivity;
//import com.robotis.smart.VolumeActivity;

import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * View of displaying side navigation.
 * 
 * @author e.shishkin
 * 
 */
public class SideNavigationView extends LinearLayout implements ISideNavigationCallback {
	private static final String LOG_TAG = SideNavigationView.class.getSimpleName();

	private LinearLayout navigationMenu;
	private ListView listView;
	private View outsideView;

	private ISideNavigationCallback callback;
	private ArrayList<SideNavigationItem> menuItems;
	
	private Activity mActivity;
	
	private final int MSG_SHOW_TASK = 0;
	private final int MSG_NEW_TASK= 1;
	private final int MSG_DELETE_TASK = 2;
	
	private Handler mHandler = new Handler(new Callback() {
		@Override
		public boolean handleMessage(Message msg) {
			switch (msg.arg1) {
				case MSG_SHOW_TASK:
				{
					try {
		    			Intent intent = new Intent(Intent.ACTION_VIEW);
		    			intent.addCategory(Intent.CATEGORY_DEFAULT);
						intent.setComponent(new ComponentName("com.robotis.mtask","com.robotis.mtask.SourceActivity"));
						intent.setData(Uri.parse(msg.obj.toString()));
						getContext().startActivity(intent);
					} catch (Exception e) {
						Uri uri2 = Uri.parse("market://details?id=com.robotis.mtask");
						getContext().startActivity(new Intent(Intent.ACTION_VIEW, uri2));
						Toast.makeText(getContext(), getContext().getString(R.string.m_task_link_message), Toast.LENGTH_SHORT).show();
					}
					break;
				}
				case MSG_NEW_TASK:
				{
					final EditText fileName = new EditText(getContext());
					
					AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
					builder.setTitle(R.string.input_new_task_name);
					builder.setView(fileName);
					builder.setPositiveButton(getContext().getString(R.string.label_confirm), new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (fileName.getText().toString().replaceAll(" ", "").length() > 0) {
								File taskFile = new File(((ApplicationROBOTIS) getContext().getApplicationContext()).TASK_DIR + "/" + fileName.getText().toString() + ".tsk");
								try {
									if (taskFile.createNewFile()) {
										Message msg = new Message();
										msg.arg1 = MSG_SHOW_TASK;
										msg.obj = taskFile.getAbsoluteFile();
										mHandler.sendMessage(msg);
									} else {
										Toast.makeText(getContext(), getContext().getString(R.string.error_new_task_name), Toast.LENGTH_LONG).show();
									}
								} catch (IOException e) {
									Toast.makeText(getContext(), getContext().getString(R.string.error_new_task_name), Toast.LENGTH_LONG).show();
									e.printStackTrace();
								}
							}
						}
					});
					builder.setNegativeButton(getContext().getString(R.string.label_cancel), null);
				    builder.create().show();
					break;
				}
				case MSG_DELETE_TASK:
				{
					final File file = new File(msg.obj.toString());
					AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
					builder.setTitle(file.getName());
					builder.setPositiveButton(getContext().getString(R.string.label_delete), new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (file.delete()) {
								Toast.makeText(getContext(), getContext().getString(R.string.task_deleted), Toast.LENGTH_LONG).show();
							} else {
								Toast.makeText(getContext(), getContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_LONG).show();
							}
						}
					});
					builder.setNegativeButton(getContext().getString(R.string.label_cancel), null);
				    builder.create().show();
					
					break;
				}
			}
			return true;
		}
	});

	/**
	 * Constructor of {@link SideNavigationView}.
	 * @param activith
	 */
	public SideNavigationView(Activity activith) {
		super(activith);
		mActivity = activith;
		load();
	}

	/**
	 * Constructor of {@link SideNavigationView}.
	 * @param activity
	 * @param attrs
	 */
	public SideNavigationView(Activity activity, AttributeSet attrs) {
		super(activity, attrs);
		mActivity = activity;
		load();
	}

	/**
	 * Loading of side navigation view.
	 */
	private void load() {
		if (isInEditMode()) {
			return;
		}
		initView();
	}

	/**
	 * Initialization layout of side menu.
	 */
	private void initView() {
		LayoutInflater.from(getContext()).inflate(R.layout.side_navigation, this, true);
		navigationMenu = (LinearLayout) findViewById(R.id.side_navigation_menu);
		listView = (ListView) findViewById(R.id.side_navigation_listview);
		outsideView = (View) findViewById(R.id.side_navigation_outside_view);
		outsideView.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				hideMenu();
			}
		});
		listView.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (callback != null) {
					callback.onSideNavigationItemClick(menuItems.get(position).getId());
				}
				hideMenu();
			}
		});
		
		// modified
		setMenuClickCallback(this);
		setMenuItems(R.menu.side_navigation_menu);
	}

	/**
	 * Setup of {@link ISideNavigationCallback} for callback of item click.
	 * @param callback
	 */
	public void setMenuClickCallback(ISideNavigationCallback callback) {
		this.callback = callback;
	}

	/**
	 * Setup of side menu items.
	 * @param menu - resource ID
	 */
	public void setMenuItems(int menu) {
		parseXml(menu);
		if (menuItems != null && menuItems.size() > 0) {
			listView.setAdapter(new SideNavigationAdapter());
		}
	}

	/**
	 * 
	 */
	public void setBackgroundResource(int resource) {
		listView.setBackgroundResource(resource);
	}

	/**
	 * Show side navigation menu.
	 */
	public void showMenu() {
		outsideView.setVisibility(View.VISIBLE);
		outsideView.startAnimation(AnimationUtils.loadAnimation(getContext(),
				R.anim.side_navigation_fade_in));
		navigationMenu.setVisibility(View.VISIBLE);
		navigationMenu.startAnimation(AnimationUtils.loadAnimation(getContext(),
				R.anim.side_navigation_in_from_left));
	}

	/**
	 * Hide side navigation menu.
	 */
	public void hideMenu() {
		outsideView.setVisibility(View.GONE);
		outsideView.startAnimation(AnimationUtils.loadAnimation(getContext(),
				R.anim.side_navigation_fade_out));
		navigationMenu.setVisibility(View.GONE);
		navigationMenu.startAnimation(AnimationUtils.loadAnimation(getContext(),
				R.anim.side_navigation_out_to_left));
	}

	/**
	 * Show/Hide side navigation menu depending on visibility.
	 */
	public void toggleMenu() {
		if (isShown()) {
			hideMenu();
		} else {
			showMenu();
		}
	}
	
	@Override
	public boolean isShown() {
		return navigationMenu.isShown();
	}

	/**
	 * Parse XML describe menu.
	 * @param menu - resource ID
	 */
	private void parseXml(int menu) {
		menuItems = new ArrayList<SideNavigationItem>();
		try {
			XmlResourceParser xrp = getResources().getXml(menu);
			xrp.next();
			int eventType = xrp.getEventType();
			while (eventType != XmlPullParser.END_DOCUMENT) {
				if (eventType == XmlPullParser.START_TAG) {
					String elemName = xrp.getName();
					if (elemName.equals("item")) {
						String textId = xrp.getAttributeValue(
								"http://schemas.android.com/apk/res/android",
								"title");
						String iconId = xrp.getAttributeValue(
								"http://schemas.android.com/apk/res/android",
								"icon");
						String resId = xrp.getAttributeValue(
								"http://schemas.android.com/apk/res/android",
								"id");
						SideNavigationItem item = new SideNavigationItem();
						item.setId(Integer.valueOf(resId.replace("@", "")));
						item.setText(resourceIdToString(textId));
						try {
							item.setIcon(Integer.valueOf(iconId.replace("@", "")));
						} catch (Exception e) {
						}
						menuItems.add(item);
					}
				}
				eventType = xrp.next();
			}
		} catch (Exception e) {
			Log.w(LOG_TAG, e);
		}
	}

	/**
	 * Convert resource ID to String.
	 * @param text
	 * @return
	 */
	private String resourceIdToString(String resId) {
		if (!resId.contains("@")) {
			return resId;
		} else {
			String id = resId.replace("@", "");
			return getResources().getString(Integer.valueOf(id));
		}
	}

	private class SideNavigationAdapter extends BaseAdapter {
		private LayoutInflater inflater;

		public SideNavigationAdapter() {
			inflater = LayoutInflater.from(getContext());
		}

		@Override
		public int getCount() {
			return menuItems.size();
		}

		@Override
		public Object getItem(int position) {
			return null;
		}

		@Override
		public long getItemId(int position) {
			return 0;
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			final ViewHolder holder;
			if (convertView == null) {
				convertView = inflater.inflate(R.layout.side_navigation_item, null);
				holder = new ViewHolder();
				holder.image = (ImageView) convertView.findViewById(R.id.side_navigation_item_icon);
				holder.text = (TextView) convertView.findViewById(R.id.side_navigation_item_text);
				convertView.setTag(holder);
			} else {
				holder = (ViewHolder) convertView.getTag();
			}
			holder.image.setImageResource(menuItems.get(position).getIcon());
			holder.text.setText(menuItems.get(position).getText());
			return convertView;
		}

		class ViewHolder {
			TextView text;
			ImageView image;
		}

	}

	@Override
	public void onSideNavigationItemClick(int itemId) {
		
//		String address = null;
//		Intent intent = null;
//
//		switch (itemId) {
//		case R.id.side_navigation_menu_item0_1:
//			intent = new Intent(mActivity, SettingActivity.class);
//			break;
//		case R.id.side_navigation_menu_item0_2:
//			if (BTConnection.isEnableBluetooth()) {
//				address = PreferenceManager.getDefaultSharedPreferences(getContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
//				if (address == null) {
//					Toast.makeText(getContext(), getContext().getString(R.string.no_connection_history), Toast.LENGTH_SHORT).show();
//					intent = new Intent(getContext(), DeviceListActivity.class);
//				} else {
//					intent = new Intent(getContext(), SmartActivity.class);
//					intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//					intent.putExtra(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, address);
//				}
//			} else {
//				intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
//				Toast.makeText(getContext(), getContext().getString(R.string.enable_bluetooth_then_run_again), Toast.LENGTH_LONG).show();
//			}
//			break;
//		case R.id.side_navigation_menu_item0_3:
////			baseLayout.addView(child, 0);
//			if (BTConnection.isEnableBluetooth()) {
//				intent = new Intent(getContext(), DeviceListActivity.class);
//			} else {
//				intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
//				Toast.makeText(getContext(), getContext().getString(R.string.enable_bluetooth_then_run_again), Toast.LENGTH_LONG).show();
//			}
//			break;
//		case R.id.side_navigation_menu_item0_4:
//			{
//				String[] fileNames;
//
//				File folder = new File(((ApplicationROBOTIS) getContext().getApplicationContext()).TASK_DIR);
//				final File[] files = folder.listFiles(new FileFilter() {
//					@Override
//					public boolean accept(File pathname) {
//						return pathname.getName().toLowerCase().endsWith(".tsk");
//					}
//				});
//				Arrays.sort(files);
//				fileNames = new String[files.length + 1];
//
//				for (int i = 0; i < files.length; i++) {
//					fileNames[i] = files[i].getName();
//				}
//
//				fileNames[fileNames.length - 1] = getContext().getString(R.string.new_task);;
//
//				AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
//			    builder.setTitle(getContext().getString(R.string.delete_with_long_click));
//			    builder.setItems(fileNames, new DialogInterface.OnClickListener() {
//			    	public void onClick(DialogInterface dialog, int which) {
//			    		Message msg = new Message();
//		    			if (which == files.length) {
//		    				msg.arg1 = MSG_NEW_TASK;
//		    			} else {
//		    				msg.arg1 = MSG_SHOW_TASK;
//		    				msg.obj = files[which].getAbsolutePath();
//		    			}
//
//		    			mHandler.sendMessage(msg);
//			    	}
//			    });
//
//			    final AlertDialog alertDialog = builder.create();
//			    alertDialog.setOnShowListener(new OnShowListener() {
//
//					@Override
//					public void onShow(DialogInterface dialog) {
//						ListView lv = alertDialog.getListView();
//				        lv.setOnItemLongClickListener(new OnItemLongClickListener()
//				        {
//						    @Override
//						    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id)
//						    {
//						    	Message msg = new Message();
//						    	if (position == files.length) {
//						    		Toast.makeText(getContext(), getContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_SHORT).show();
//				    			} else {
//				    				msg.arg1 = MSG_DELETE_TASK;
//				    				msg.obj = files[position].getAbsolutePath();
//				    				mHandler.sendMessage(msg);
//
//							        alertDialog.dismiss();
//				    			}
//
//						        return true;
//						    }
//					    });
//					}
//				});
//			    alertDialog.show();
//
//				return;
//			}
//		case R.id.side_navigation_menu_item1_1:
//			intent = new Intent(getContext(), VisionFaceDetectActivity.class);
//			break;
//		case R.id.side_navigation_menu_item1_2:
//			intent = new Intent(getContext(), VisionColorDetectActivity.class);
//			break;
//		case R.id.side_navigation_menu_item1_3:
//			intent = new Intent(getContext(), VisionMovementDetectActivity.class);
//			break;
//		case R.id.side_navigation_menu_item1_4:
//			intent = new Intent(getContext(), VisionLineFollowertActivity.class);
//			break;
//		case R.id.side_navigation_menu_item2_1:
//			intent = new Intent(getContext(), BackgroundImageActivity.class);
//			break;
//		case R.id.side_navigation_menu_item2_2:
//			intent = new Intent(getContext(), ForegroundImageActivity.class);
//			break;
//		case R.id.side_navigation_menu_item2_3:
//			intent = new Intent(getContext(), ShapeListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item2_4:
//			intent = new Intent(getContext(), TextListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item2_5:
//			intent = new Intent(getContext(), NumberActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_1:
//			intent = new Intent(getContext(), TextToSpeechListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_2:
//			intent = new Intent(getContext(), MusicalInstrumentListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_3:
//			intent = new Intent(getContext(), VolumeActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_4:
//			intent = new Intent(getContext(), AudioActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_5:
//			intent = new Intent(getContext(), SpeechToTextListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_6:
//			intent = new Intent(getContext(), VideoActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_7:
//			intent = new Intent(getContext(), CameraRecordActivity.class);
//			break;
//		case R.id.side_navigation_menu_item3_8:
//			intent = new Intent(getContext(), CameraCaptureActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_1:
//			intent = new Intent(getContext(), SensorShakeActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_2:
//			intent = new Intent(getContext(), SensorSlopeActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_3:
//			intent = new Intent(getContext(), SensorLightActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_4:
//			intent = new Intent(getContext(), SensorMagneticFieldActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_5:
//			intent = new Intent(getContext(), SensorOrientationActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_6:
//			intent = new Intent(getContext(), SensorDecibelActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_7:
//			intent = new Intent(getContext(), TouchActivity.class);
//			break;
//		case R.id.side_navigation_menu_item4_8:
//			intent = new Intent(getContext(), GestureListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_1:
//			intent = new Intent(getContext(), SmsListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_2:
//			intent = new Intent(getContext(), StatusbarListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_3:
//			intent = new Intent(getContext(), TimerActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_4:
//			intent = new Intent(getContext(), VibrationActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_5:
//			intent = new Intent(getContext(), FlashActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_6:
//			intent = new Intent(getContext(), AppListActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_7:
//			intent = new Intent(getContext(), TimeActivity.class);
//			break;
//		case R.id.side_navigation_menu_item5_8:
//			intent = new Intent(getContext(), GmailActivity.class);
//			break;
//		default:
//			break;
//		}
//
//		if (intent != null) {
//			if (!HomeActivity.class.equals(mActivity.getClass())) {
//				mActivity.finish();
//			}
//			getContext().startActivity(intent);
//		}
	}
}
