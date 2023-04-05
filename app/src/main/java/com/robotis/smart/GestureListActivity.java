package com.robotis.smart;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.gestures.GestureInfo;
import com.robotis.gestures.IGestureRecognitionListener;
import com.robotis.gestures.IGestureRecognitionService;
import com.robotis.gestures.classifier.Distribution;
import com.robotis.gestures.classifier.GestureClassifier;
import com.robotis.quickaction.QuickAction;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.util.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.robotis.sdk.connection.ApplicationROBOTIS.TRAINING_SET;
import static com.robotis.smart.R.menu.item;
import static com.robotis.smart.R.string.add_item_info;
import static com.robotis.smart.R.string.select_new_item_no;

public class GestureListActivity extends AppCompatActivity {
	Activity mActivity;

	ListView mListView;
	TextView mEmptyView;
	ArrayList<TextRowModel> mGestureList;

	int mClickedLineNo = -1;
	int mDeleteditemNo = -1;

	MaterialStyledDialog mDialog;
	int mActionType = -1;
	boolean mDoInsert = false;
	boolean mIsRecorded = false;
	
	IGestureRecognitionService recognitionService;
	private final ServiceConnection serviceConnection = new ServiceConnection() {
		@Override
		public void onServiceConnected(ComponentName className, IBinder service) {
			recognitionService = IGestureRecognitionService.Stub.asInterface(service);
			try {
				recognitionService.setActiveDir(((ApplicationROBOTIS) getApplicationContext()).DB_DIR);
				
				recognitionService.startClassificationMode(TRAINING_SET);
				recognitionService.registerListener(IGestureRecognitionListener.Stub.asInterface(gestureListenerStub));
			} catch (RemoteException e1) {
				e1.printStackTrace();
			}
			
			initList();
			Collections.sort(mGestureList);
			((GestureViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
			showEmptyView();
		}

		@Override
		public void onServiceDisconnected(ComponentName className) {
			recognitionService = null;
		}
	};
	
	IBinder gestureListenerStub = new IGestureRecognitionListener.Stub() {

		@Override
		public void onGestureLearned(String gestureName) throws RemoteException {
//			Toast.makeText(MainActivity.this, String.format(Gesture %s learned", gestureName), Toast.LENGTH_SHORT).show();
			System.err.println("Gesture %s learned");
			recognitionService.stopLearnMode();
			
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
			
//			Button btnReady = (Button) mDialog.findViewById(btnReady);
//			Button btnInsert = (Button) mDialog.findViewById(btnInsert);
			btnReady.setEnabled(true);
			btnReady.setTextColor(Color.BLACK);
			btnInsert.setEnabled(true);
			btnInsert.setTextColor(Color.BLACK);

//			EditText editText = (EditText) mDialog.findViewById(R.id.text);
//			EditText editEtc = (EditText) mDialog.findViewById(R.id.etc);
			editText.setEnabled(true);
			editEtc.setEnabled(true);

			if (mActionType == QuickAction.ID_TRAIN_ITEM) {
				editText.setEnabled(false);
				editEtc.setEnabled(false);
			}
			
			mIsRecorded = true;
			
//			Vibrator viberator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
//			viberator.vibrate(100);
			
//			final AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
//			final int volume = am.getStreamVolume(AudioManager.STREAM_MUSIC);
//			am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / 2, 0);
			
			MediaPlayer mp = MediaPlayer.create(getApplicationContext(), R.raw.gesture_beep);
//			mp.setAudioStreamType(AudioManager.STREAM_MUSIC);
//			mp.setOnCompletionListener(new OnCompletionListener() {
//				@Override
//				public void onCompletion(MediaPlayer mp) {
//					am.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
//				}
//			});
			mp.start();
		}

		@Override
		public void onTrainingSetDeleted(String trainingSet) throws RemoteException {
//			Toast.makeText(MainActivity.this, String.format("Training set %s deleted", trainingSet), Toast.LENGTH_SHORT).show();
			System.err.println(String.format("Training set %s deleted", trainingSet));
		}

		@Override
		public void onGestureRecognized(final Distribution distribution) throws RemoteException {
			runOnUiThread(new Runnable() {
				@Override
				public void run() {
					if ((int)distribution.getBestDistance() <= PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_gesture_distance), SettingMaxActivity.DEFAULT_GESTURE_DISTANCE)) {
						Toast.makeText(GestureListActivity.this, String.format(getString(R.string.gesture_description_result), distribution.getBestIdentifier(), distribution.getBestLabel(), "" + (int)distribution.getBestDistance()), Toast.LENGTH_SHORT).show();
					}
				}
			});
		}
	};

	class GestureViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public GestureViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mGestureList.size();
		}

		public Object getItem(int position) {
			return position;
		}

		public long getItemId(int position) {
			return position;
		}

		public View getView(final int position, View convertView, ViewGroup parent) {
			View row = convertView;
			TextRowWrapper wrapper = null;

			if (row == null) {
				row = (LinearLayout) mInflater.inflate(
						R.layout.list_view_text_item_2_line, parent, false);
				wrapper = new TextRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (TextRowWrapper) row.getTag();
			}

			TextRowModel rowModel = mGestureList.get(position);
			wrapper.getItemNo().setText(Integer.toString(rowModel.itemNo));
			wrapper.getItemNo().setTag(position);
			wrapper.getItemNo().setOnClickListener(this);
			wrapper.getItemNo().setTextColor(rowModel.color);
			
			wrapper.getText().setText(rowModel.text);
			wrapper.getText().setTextColor(rowModel.color);
			
			wrapper.getEtc().setText(rowModel.etc);
			wrapper.getEtc().setTextColor(Color.DKGRAY);

			return row;
		}

		@Override
		public void onClick(View v) {
			mClickedLineNo = Integer.parseInt(v.getTag().toString());
			showItemMenu();
		}
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.list_view);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mGestureList = new ArrayList<TextRowModel>();
		mListView = (ListView) findViewById(R.id.listview);
		mEmptyView = (TextView) findViewById(android.R.id.empty);
		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				Toast.makeText(getApplicationContext(), getString(R.string.gesture_description), Toast.LENGTH_SHORT).show();
			}
		});

		mListView.setAdapter(new GestureViewAdapter(this));
		
		mActivity = this;

		showEmptyView();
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
			case R.string.add_item:
				int itemNo = getItemNo();
				if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_cant_add),
							Toast.LENGTH_SHORT).show();
					return false;
				}

				mActionType = QuickAction.ID_ADD_ITEM;
				dialogText(null, null);
				break;
			case R.string.setting:
				Intent intent = new Intent(getApplicationContext(), SettingMaxActivity.class);
				intent.putExtra(SettingMaxActivity.SETTING, getString(R.string.setting_gesture_distance));
				startActivity(intent);
				break;
		}
		return super.onOptionsItemSelected(item);
	}
	
	@Override
	protected void onResume() {
		super.onResume();
		
		Intent bindIntent = new Intent("com.robotis.smart.gestures.GESTURE_RECOGNIZER");
		bindIntent.setPackage(getPackageName());
		bindService(bindIntent, serviceConnection, Context.BIND_AUTO_CREATE);
	}

	@Override
	protected void onPause() {
		super.onPause();
		
		try {
			recognitionService.unregisterListener(IGestureRecognitionListener.Stub.asInterface(gestureListenerStub));
		} catch (Exception e) {
			e.printStackTrace();
		}
		recognitionService = null;
		unbindService(serviceConnection);
	}

//	@Override
//	protected void onListItemClick(ListView l, View v, int position, long id) {
//		super.onListItemClick(l, v, position, id);
//		Toast.makeText(getApplicationContext(), getString(R.string.gesture_description), Toast.LENGTH_SHORT).show();
//	}

	private void showItemMenu() {
		final String[] items = new String[] {getString(R.string.change_item_no), getString(R.string.replace_item), getString(R.string.delete_item), getString(R.string.train_item)};

		final ListView listView = new ListView(getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, items));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(GestureListActivity.this)
				.setTitle("[" + mGestureList.get(mClickedLineNo).itemNo + "] " + mGestureList.get(mClickedLineNo).text)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				if (items[i].equals(getString(R.string.change_item_no))) {
					mActionType = QuickAction.ID_EDIT_ITEM;
					ArrayList<String> itemNoList = new ArrayList<String>();
					for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
						itemNoList.add(Integer.toString(index));
					}

					for (int index = 0; index < mGestureList.size(); index++) {
						if (index != mClickedLineNo) {
							int located = itemNoList.indexOf(Integer.toString(mGestureList.get(index).itemNo));
							if (located >= 0) {
								itemNoList.remove(located);
							}
						}
					}

					final String[] items = new String[itemNoList.size()];
					itemNoList.toArray(items);

					dialogItemNo(itemNoList, items);
				} else if (items[i].equals(getString(R.string.replace_item))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					dialogText(mGestureList.get(mClickedLineNo).text, mGestureList.get(mClickedLineNo).etc);
				} else if (items[i].equals(getString(R.string.delete_item))) {
					mActionType = QuickAction.ID_DELETE_ITEM;
					deleteItem(mClickedLineNo);
				} else if (items[i].equals(getString(R.string.train_item))) {
					mActionType = QuickAction.ID_TRAIN_ITEM;
					dialogText(mGestureList.get(mClickedLineNo).text, mGestureList.get(mClickedLineNo).etc);
				}
				dialog.dismiss();
			}
		});
	}

	public void initList() {
		try {
			boolean hasAlready = false;
			
			List<GestureInfo> gestureInfoList = recognitionService.getGestureInfoList(TRAINING_SET);
			for (GestureInfo gestureInfo : gestureInfoList) {
				hasAlready = false;
				
				try {
					if (gestureInfo.identifier != null) {
						for (TextRowModel textRowModel : mGestureList) {
							if (textRowModel.itemNo == Integer.parseInt(gestureInfo.identifier)) {
								hasAlready = true;
								break;
							}
						}
					}
					
					if (!hasAlready) {
						mGestureList.add(new TextRowModel(0, Integer.parseInt(gestureInfo.identifier), gestureInfo.label, null, gestureInfo.description));
					}
				} catch (NumberFormatException e) {
				}
			}
		} catch (RemoteException e1) {
			e1.printStackTrace();
		}
	}
	
	public void insertItem(int itemNo, ContentValues values) {
		Log.i("ROBOTIS", "############ insertItem");
		String label = (values.get(GestureClassifier.PREFIX_LABEL) == null) ? "" : values.get(GestureClassifier.PREFIX_LABEL).toString();
		String description = (values.get(GestureClassifier.PREFIX_DESCRIPTION) == null) ? "" : values.get(GestureClassifier.PREFIX_DESCRIPTION).toString();
		
		mGestureList.add(new TextRowModel(0, itemNo, label, null, description));

		Collections.sort(mGestureList);
		((GestureViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
		showEmptyView();
		Toast.makeText(getApplicationContext(),
			getString(R.string.item_added), Toast.LENGTH_SHORT).show();
	}
	
	public void changeItemNo(int index, ContentValues values) {
		String newIdentifier = (values.get(GestureClassifier.PREFIX_IDENTIFIER) == null) ? null : values.get(GestureClassifier.PREFIX_IDENTIFIER).toString();
		if (newIdentifier == null) {
			Toast.makeText(getApplicationContext(),
					getString(R.string.item_isnt_added), Toast.LENGTH_SHORT).show();
			return;
		}
		
		try {
			Integer.parseInt(newIdentifier);
		} catch (NumberFormatException e1) {
			Toast.makeText(getApplicationContext(),
					getString(R.string.item_isnt_added), Toast.LENGTH_SHORT).show();
			return;
		}
		
		try {
			if (recognitionService.updateIdentifier(TRAINING_SET, Integer.toString(mGestureList.get(index).itemNo), newIdentifier)) {
				mGestureList.get(index).itemNo = Integer.parseInt(newIdentifier);
				
				Collections.sort(mGestureList);
				((GestureViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_added), Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added), Toast.LENGTH_SHORT).show();
			}
		} catch (NumberFormatException e) {
			e.printStackTrace();
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}
	
	public void deleteItem(int index) {
		try {
			if (recognitionService.deleteByIdentifier(TRAINING_SET, Integer.toString(mGestureList.get(index).itemNo))) {
				mGestureList.remove(index);
				
				Collections.sort(mGestureList);
				((GestureViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_deleted), Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_deleted), Toast.LENGTH_SHORT).show();
			}
		} catch (RemoteException e) {
			e.printStackTrace();
		}
	}
	
	public int getItemNo() {
		int itemNo = 1;
		if (mGestureList.size() > 0) {
			itemNo = mGestureList.get(mGestureList.size() - 1).itemNo + 1;
		}

		// 200 �̻� ���� ����ó�� (200 �� ���̿� �� ���� ���� ��� �װ��� ����)
		if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
			if (mGestureList.size() < ControlTable.MAX_CUSTOM_NUMBER) {
				itemNo = 1;
			}
			
			for (int index = 0; index < mGestureList.size(); index++) {
				if (mGestureList.get(index).itemNo == index + 1) {
					itemNo = mGestureList.get(index).itemNo + 1;
				}
			}
		}
		return itemNo;
	}
	
	public void dialogItemNo(ArrayList<String> itemNoList,
                                    final String[] items) {
		final ListView listView = new ListView(getApplicationContext());
		listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
//        listView.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items));
		listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_single_choice, items));
		listView.setItemChecked(itemNoList.indexOf(Integer.toString(mGestureList.get(mClickedLineNo).itemNo)), true);
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);
//		listView.setSelection(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)));

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(GestureListActivity.this)
				.setTitle(getTitle())
				.setDescription(select_new_item_no)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				ContentValues values = new ContentValues();
				values.put(GestureClassifier.PREFIX_IDENTIFIER, items[i]);
				changeItemNo(mClickedLineNo, values);

				dialog.dismiss();
			}
		});
	}

	EditText editText;
	EditText editEtc;
	Button btnInsert;
	Button btnReady;

	public void dialogText(final String oldText, final String oldEtc) {
		mDoInsert = false;
		mIsRecorded = false;
		
		LayoutInflater inflater = mActivity.getLayoutInflater();
		View view = inflater.inflate(R.layout.dialog_gesture, null);

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);
		
		editText = (EditText) view.findViewById(R.id.text);
		editText.setHint(getString(R.string.gesture_item_text));
		editText.setWidth(size.x);
		
		editEtc = (EditText) view.findViewById(R.id.etc);
		editEtc.setHint(getString(R.string.gesture_item_description));

		btnInsert = (Button) view.findViewById(R.id.btnInsert);
		btnInsert.setTextColor(Color.GRAY);
		btnInsert.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				mDoInsert = true;
				mDialog.dismiss();

				if (mDoInsert) {
					String text = editText.getText().toString().trim();
					String etc = editEtc.getText().toString().trim();
					if (text.length() > 0) {
						ContentValues values = new ContentValues();
						switch (mActionType) {
							case QuickAction.ID_ADD_ITEM:
								values.put(GestureClassifier.PREFIX_LABEL, text);
								values.put(GestureClassifier.PREFIX_IDENTIFIER, Integer.toString(getItemNo()));
								values.put(GestureClassifier.PREFIX_DESCRIPTION, etc);
								insertItem(getItemNo(), values);
								break;
							case QuickAction.ID_REPLACE_ITEM:
								values.put(GestureClassifier.PREFIX_LABEL, text);
								values.put(GestureClassifier.PREFIX_IDENTIFIER, Integer.toString(mDeleteditemNo));
								values.put(GestureClassifier.PREFIX_DESCRIPTION, etc);
								insertItem(mDeleteditemNo, values);
								break;
							default:
								break;
						}
					}
				} else {
					if (mIsRecorded) {
						try {
							recognitionService.cancelGesture(TRAINING_SET);
						} catch (RemoteException e) {
							e.printStackTrace();
						}
					}
				}

				try {
					recognitionService.stopLearnMode();
				} catch (RemoteException e) {
					e.printStackTrace();
				}
			}
		});

		btnReady = (Button) view.findViewById(R.id.btnReady);
		btnReady.setTextColor(Color.BLACK);
		btnReady.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
//				InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
//				imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, InputMethodManager.RESULT_UNCHANGED_SHOWN);

				// to hide soft input keyboard
				btnReady.requestFocus();

				editText.setEnabled(false);
				editEtc.setEnabled(false);

				switch (getResources().getConfiguration().orientation) {
					case Configuration.ORIENTATION_PORTRAIT:
						if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO) {
							setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
						} else {
							int rotation = getWindowManager().getDefaultDisplay().getRotation();
							if (rotation == android.view.Surface.ROTATION_90 || rotation == android.view.Surface.ROTATION_180) {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT);
							} else {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
							}
						}
						break;
					case Configuration.ORIENTATION_LANDSCAPE:
						if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.FROYO) {
							setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
						} else {
							int rotation = getWindowManager().getDefaultDisplay().getRotation();
							if (rotation == android.view.Surface.ROTATION_0
									|| rotation == android.view.Surface.ROTATION_90) {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
							} else {
								setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
							}
						}
						break;
				}

				try {
					if (oldText != null) { // ����
						if (mClickedLineNo >= 0) {
							mDeleteditemNo = mGestureList.get(mClickedLineNo).itemNo; // ���� �Ǿ������ �� ���� �Ǹ鼭 ������

							if (mActionType != QuickAction.ID_TRAIN_ITEM) {
								deleteItem(mClickedLineNo);
								mClickedLineNo = -1;
							}
						}

						recognitionService.setIdentifier(Integer.toString(mDeleteditemNo));
					} else {
						recognitionService.setIdentifier(Integer.toString(getItemNo()));
					}

					recognitionService.setDescription(editEtc.getText().toString());
					recognitionService.startLearnMode(TRAINING_SET, editText.getText().toString());
					btnReady.setEnabled(false);
					btnReady.setTextColor(Color.GRAY);
					btnInsert.setEnabled(false);
					btnInsert.setTextColor(Color.GRAY);

					if (mIsRecorded) {
						recognitionService.cancelGesture(TRAINING_SET);
					}
				} catch (RemoteException e) {
					e.printStackTrace();
				}
			}
		});

		if (oldText != null) {
			editText.setText(oldText);
			editText.setSelection(oldText.length());
		}

		if (oldEtc != null) {
			editEtc.setText(oldEtc);
			editEtc.setSelection(oldEtc.length());
		}

		if (mActionType == QuickAction.ID_TRAIN_ITEM) {
			editText.setEnabled(false);
			editEtc.setEnabled(false);
		}

		mDialog = new MaterialStyledDialog.Builder(GestureListActivity.this)
				.setTitle(getTitle())
				.setDescription(add_item_info)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(false)
				.setScrollable(true, 15)
				.setCustomView(view, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.onNegative(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						if (mIsRecorded) {
							try {
								recognitionService.cancelGesture(TRAINING_SET);
							} catch (RemoteException e) {
								e.printStackTrace();
							}
						}

						try {
							recognitionService.stopLearnMode();
						} catch (RemoteException e) {
							e.printStackTrace();
						}
					}
				})
//				.setPositiveText("OK")
				.show();

//		final AlertDialog dialog = builder.create();
//		mDialog.setCanceledOnTouchOutside(true);

//		mDialog.setOnDismissListener(new OnDismissListener() {
//			@Override
//			public void onDismiss(DialogInterface dialog) {
//				Log.i("ROBOTIS", "############ onDismiss");
//
//			}
//		});
	}
	
	public ArrayList<TextRowModel> getList() {
		return mGestureList;
	}

	private void showEmptyView() {
		if (mListView.getAdapter().getCount() > 0) {
			mEmptyView.setVisibility(View.GONE);
		} else {
			mEmptyView.setVisibility(View.VISIBLE);
		}
	}
}
