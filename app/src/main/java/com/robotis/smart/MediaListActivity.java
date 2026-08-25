package com.robotis.smart;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.provider.MediaStore.Images.Media;
import android.provider.MediaStore.Video;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Surface;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.audioRecorder.AndroidAudioRecorder;
import com.robotis.audioRecorder.model.AudioChannel;
import com.robotis.audioRecorder.model.AudioSampleRate;
import com.robotis.audioRecorder.model.AudioSource;
import com.robotis.camera.CropImage;
import com.robotis.quickaction.QuickAction;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.CustomMediaScanner;
import com.robotis.smart.util.Utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;

import static com.robotis.quickaction.QuickAction.ID_ADD_ITEM;
import static com.robotis.smart.R.string.add_item_from_camera;
import static com.robotis.smart.R.string.add_item_from_camera_1;
import static com.robotis.smart.R.string.add_item_from_external;
import static com.robotis.smart.R.string.add_item_from_file_1;
import static com.robotis.smart.R.string.add_item_from_gallery;
import static com.robotis.smart.R.string.add_item_from_gallery_1;
import static com.robotis.smart.R.string.add_item_from_internal;
import static com.robotis.smart.R.string.add_item_from_record;
import static com.robotis.smart.R.string.item_isnt_added;
import static com.robotis.smart.R.string.select_new_item_no;

public class MediaListActivity extends AppCompatActivity implements
		ListView.OnScrollListener {

	public static String MEDIA_TYPE_AUDIO = "audio";
	public static String MEDIA_TYPE_VIDEO = "video";
	public static String MEDIA_TYPE_BG_IMAGE = "bg";
	public static String MEDIA_TYPE_FG_IMAGE = "fg";

	private final int PICK_FROM_GALLERY = 1;
	private final int PICK_FROM_FILE = 5;
	private final int PICK_FROM_CAMERA = 2;
	private final int CROP_FROM_CAMERA = 3;
	private final int PICK_FROM_AUDIO = 4;
	private final int VOICE_RECORD = 6;

	private Uri mMediaCaptureUri;
	private String mSavedfilePath;

	Activity mActivity;

	ListView mListView;
    TextView mEmptyView;
	private ArrayList<MediaRowModel> mMediaList;

	private boolean mBusy = false;
	private String mMediaType = MEDIA_TYPE_BG_IMAGE;
	private int mActionType = ID_ADD_ITEM;
	private int mClickedLineNo = -1;

	private long mCameraActionTime = -1;

	MediaPlayer mPlayer;
	int oldPlayposition = -1;
	CustomMediaScanner mCustomMediaScanner;

	SharedPreferences mPref;

	private int mScreenWidth;
	private int mScreenHeight;
	private long mMemSize;

	private class MediaViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public MediaViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mMediaList.size();
		}

		public Object getItem(int position) {
			return position;
		}

		public long getItemId(int position) {
			return position;
		}

		public View getView(final int position, View convertView, ViewGroup parent) {
			View row = convertView;
			MediaRowWrapper wrapper = null;

			if (row == null) {
				row = (LinearLayout) mInflater.inflate(
						R.layout.list_view_media_item, parent, false);
				wrapper = new MediaRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (MediaRowWrapper) row.getTag();
			}

			MediaRowModel rowModel = mMediaList.get(position);
			wrapper.getItemNo().setText(Integer.toString(rowModel.itemNo));
			wrapper.getItemNo().setTag(position);
			wrapper.getItemNo().setOnClickListener(this);

			wrapper.getFileName().setText(rowModel.fileName);

			if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
				wrapper.getThumnailImage().setVisibility(View.GONE);
			} else {
				if (!mBusy) {
					if (rowModel.bitmap == null) {
						if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
						} else {
							setImageThumbnail(wrapper, rowModel);
						}
					} else {
						wrapper.getThumnailImage().setImageBitmap(rowModel.bitmap);
					}
				} else {
					if (rowModel.bitmap == null) {
						wrapper.getThumnailImage().setImageResource(
								R.drawable.ic_no_image);
					} else {
						wrapper.getThumnailImage().setImageBitmap(rowModel.bitmap);
					}
				}
			}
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
		if (savedInstanceState != null) {
			String uri = savedInstanceState.getString("mMediaCaptureUri");
			if (uri != null) {
				mMediaCaptureUri = Uri.parse(uri);
			}
			mActionType = savedInstanceState.getInt("mActionType");
			mClickedLineNo = savedInstanceState.getInt("mClickedLineNo");
		}

		mPref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

		setContentView(R.layout.list_view);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mPlayer = new MediaPlayer();
		mPlayer.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				oldPlayposition = -1;
			}
		});

		mMediaList = new ArrayList<MediaRowModel>();
		initList();
		// list sorting
		Collections.sort(mMediaList);

		mListView = (ListView) findViewById(R.id.listview);
        mEmptyView = (TextView) findViewById(android.R.id.empty);

        mListView.setAdapter(new MediaViewAdapter(this));
		mListView.setOnScrollListener(this);
		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
//					try {
//						int playPosition = position;
//						if (playPosition == oldPlayposition) {
//							mPlayer.reset();
//							oldPlayposition = -1;
//						} else {
//							mPlayer.reset();
//							mPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
//							mPlayer.setDataSource(mMediaList.get(playPosition).path);
//
//							mPlayer.prepare();
//							mPlayer.start();
//
//							oldPlayposition = playPosition;
//						}
//					} catch (Exception e) {
//						e.printStackTrace();
//					}

					String filePath = mMediaList.get(position).path;
					int requestCode = 0;
					AndroidAudioRecorder.with(mActivity)
							// Required
							.setFilePath(filePath)
							.setColor(Color.BLACK)
							.setRequestCode(requestCode)
							// Optional
							.setSource(AudioSource.MIC)
							.setChannel(AudioChannel.STEREO)
							.setSampleRate(AudioSampleRate.HZ_48000)
							.setAutoStart(false)
							.setKeepDisplayOn(true)
							.setPreviewUi(true)
							// Start recording
							.record();

					return;
				}

				Intent intent = new Intent(getApplicationContext(), PreViewActivity.class);
				intent.putExtra("type", mMediaType);
				intent.putExtra("path", mMediaList.get(position).path);
				intent.putExtra("dpi", mMediaList.get(position).dpi);
				intent.putExtra("etc", mMediaList.get(position).etc);
				startActivity(intent);
			}
		});

		mActivity = this;

		mCustomMediaScanner = new CustomMediaScanner(getApplicationContext(), CustomMediaScanner.WAITING_LIMIT_TIME);

		if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
			if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
				new VideoThumbnailTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, VideoThumbnailTask.REFRESH_ALL);
			else
				new VideoThumbnailTask().execute(VideoThumbnailTask.REFRESH_ALL);
		}

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);

		mScreenWidth = size.x;
		mScreenHeight = size.y - PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_TITLEBAR_HEIGHT, HomeActivity.TITLEBAR_HEIGHT_VALUE);;

		ActivityManager.MemoryInfo memInfo = getAvailableMemory();
		mMemSize = memInfo.totalMem;

		showEmptyView();
	}

    private ActivityManager.MemoryInfo getAvailableMemory() {
		ActivityManager activityManager = (ActivityManager) this.getSystemService(Activity.ACTIVITY_SERVICE);
		ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
		activityManager.getMemoryInfo(memoryInfo);
		return memoryInfo;
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		// settings 삭제.
		getMenuInflater().inflate(R.menu.item, menu);
		menu.addSubMenu(0, R.string.add_item, 0, R.string.add_item);
		menu.findItem(R.string.add_item).setEnabled(false);

		if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
			menu.add(0, add_item_from_internal, 1, add_item_from_internal);
			menu.add(0, add_item_from_external, 2, add_item_from_external);
			menu.add(0, add_item_from_record, 3, add_item_from_record);
		} else if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
			menu.add(0, add_item_from_camera_1, 1, add_item_from_camera_1);
			menu.add(0, add_item_from_gallery_1, 2, add_item_from_gallery_1);
			menu.add(0, add_item_from_file_1, 2, add_item_from_file_1);
		} else {
			menu.add(0, add_item_from_camera, 1, add_item_from_camera);
			menu.add(0, add_item_from_gallery, 2, add_item_from_gallery);
			menu.add(0, add_item_from_file_1, 2, add_item_from_file_1);
		}

		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();;
				return true;
			case add_item_from_camera:
			case add_item_from_gallery:
			case add_item_from_file_1:
			case add_item_from_internal:
			case add_item_from_external:
			case add_item_from_record:
			case add_item_from_camera_1:
			case add_item_from_gallery_1:
				mActionType = QuickAction.ID_ADD_ITEM;
				int itemNo = getItemNo();
				if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_cant_add),
							Toast.LENGTH_SHORT).show();
					return false;
				}
				break;
		}

		switch (item.getItemId()) {
			case add_item_from_camera:
				doTakePhotoAction();
				break;
			case add_item_from_gallery:
				doTakeGalleryAction();
				break;
			case add_item_from_file_1:
				doTakeFileAction();
				break;
			case add_item_from_internal:
				doTakeAudioAction(android.provider.MediaStore.Audio.Media.INTERNAL_CONTENT_URI);
				break;
			case add_item_from_external:
				doTakeAudioAction(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
				break;
			case add_item_from_record:
				showRecordDialog(null);
				break;
			case add_item_from_camera_1:
				doTakePhotoAction();
				break;
			case add_item_from_gallery_1:
				doTakeGalleryAction();
				break;
		}

		return super.onOptionsItemSelected(item);
	}

	private void showRecordDialog(String fileName) {
		final EditText editText = new EditText(getApplicationContext());
		editText.setTextColor(Color.BLACK);
		if (fileName != null) {
			int pos = fileName.lastIndexOf(".");
			fileName = pos > 0 ? fileName.substring(0, pos) : fileName;
			editText.setText(fileName);
			editText.setSelection(fileName.length());
		}

		MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(MediaListActivity.this)
				.setTitle(getTitle())
				.setDescription(R.string.input_new_file_name)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(editText, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("OK")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						String text = editText.getText().toString().trim();
						if (text.length() > 0) {
							String hiddenTag = "";
							if (mPref.getBoolean(getString(R.string.setting_image_display_in_gallery), false)) {
							} else {
							hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
						}

						String filePath = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + text + ".wav" + hiddenTag;
						if (mActionType == ID_ADD_ITEM) {
							for (int i = 1; i <= ControlTable.MAX_CUSTOM_NUMBER; i++) {
								if (!new File(filePath).exists()) {
									break;
								} else {
									filePath = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + text + "(" + i + ").wav" + hiddenTag;
								}
							}
						}

						AndroidAudioRecorder.with(mActivity)
								// Required
								.setFilePath(filePath)
								.setColor(Color.BLACK)
								.setRequestCode(VOICE_RECORD)
								// Optional
								.setSource(AudioSource.MIC)
								.setChannel(AudioChannel.STEREO)
								.setSampleRate(AudioSampleRate.HZ_48000)
								.setAutoStart(false)
								.setKeepDisplayOn(true)
								// Start recording
								.record();
						}
					}
				}).show();
	}

	@Override
	protected void onSaveInstanceState(Bundle outState) {
		outState.putString("mMediaCaptureUri", mMediaCaptureUri != null ? mMediaCaptureUri.toString() : null);
		outState.putInt("mActionType", mActionType);
		outState.putInt("mClickedLineNo", mClickedLineNo);
		super.onSaveInstanceState(outState);
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (mPlayer != null) mPlayer.release();

		for (MediaRowModel model : mMediaList) {
			if (model.bitmap != null) {
				model.bitmap.recycle();
				model.bitmap = null;
			}
		}
	}

	private void showItemMenu() {
		ArrayList<String> itemsList = new ArrayList<>();
		ArrayList<String> itemsIdList = new ArrayList<>();

		itemsList.add(getString(R.string.change_item_no));
		itemsIdList.add("" + R.string.change_item_no);

		if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
			itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_internal));
			itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_external));
			itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_record));

			itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_internal);
			itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_external);
			itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_record);
		} else {
			if(mMediaType.equals(MEDIA_TYPE_VIDEO)){
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_camera_1));
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_gallery_1));
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_file_1));

				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_camera_1);
				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_gallery_1);
				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_file_1);
			}else{
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_camera));
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_gallery));
				itemsList.add(getString(R.string.replace_item) + " " + getString(R.string.add_item_from_file_1));

				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_camera);
				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_gallery);
				itemsIdList.add("" + R.string.replace_item + " " + R.string.add_item_from_file_1);
			}
		}
		itemsList.add(getString(R.string.delete_item));
		itemsIdList.add("" + R.string.delete_item);

		final String[] items = itemsList.toArray(new String[] {});
		final String[] itemsId = itemsIdList.toArray(new String[] {});

		final ListView listView = new ListView(getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, items));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(MediaListActivity.this)
				.setTitle("[" + mMediaList.get(mClickedLineNo).itemNo + "] " + mMediaList.get(mClickedLineNo).fileName)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				if (itemsId[i].equals("" + (R.string.change_item_no))) {
					mActionType = QuickAction.ID_EDIT_ITEM;
					ArrayList<String> itemNoList = new ArrayList<String>();
					for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
						itemNoList.add(Integer.toString(index));
					}

					for (int index = 0; index < mMediaList.size(); index++) {
						if (index != mClickedLineNo) {
							int located = itemNoList.indexOf(Integer.toString(mMediaList.get(index).itemNo));
							if (located >= 0) {
								itemNoList.remove(located);
							}
						}
					}

					final String[] items = new String[itemNoList.size()];
					itemNoList.toArray(items);

					dialogItemNo(itemNoList, items);
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_internal))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakeAudioAction(android.provider.MediaStore.Audio.Media.INTERNAL_CONTENT_URI);
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_external))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakeAudioAction(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (add_item_from_record))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					showRecordDialog(mMediaList.get(mClickedLineNo).fileName);
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_camera_1))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakePhotoAction();
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_gallery_1))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakeGalleryAction();
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_camera))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakePhotoAction();
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_gallery))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakeGalleryAction();
				} else if (itemsId[i].equals((R.string.replace_item) + " " + (R.string.add_item_from_file_1))) {
					mActionType = QuickAction.ID_REPLACE_ITEM;
					doTakeFileAction();
				} else if (itemsId[i].equals("" + (R.string.delete_item))) {
					mActionType = QuickAction.ID_DELETE_ITEM;
					deleteItem(mClickedLineNo);
				}
				dialog.dismiss();
			}
		});
	}

	public void onScroll(AbsListView view, int firstVisibleItem,
                         int visibleItemCount, int totalItemCount) {
	}

	public void onScrollStateChanged(AbsListView view, int scrollState) {
		switch (scrollState) {
		case OnScrollListener.SCROLL_STATE_IDLE:
			mBusy = false;

			if (!mMediaType.equals(MEDIA_TYPE_AUDIO)) {
				int first = view.getFirstVisiblePosition();
				int count = view.getChildCount();
				for (int i = 0; i < count; i++) {
					LinearLayout row = (LinearLayout) view.getChildAt(i);

					if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
					} else {
						if (mMediaList.get(first + i).bitmap == null) {
							Bitmap bm = BitmapFactory.decodeFile(mMediaList.get(first + i).path);
							if (bm != null) {
								int width = 48;
								int height = 48;
								if (bm.getWidth() > bm.getHeight()) {
									height = (int) (48 * (bm.getHeight() * 1.0 / bm.getWidth()));
								} else {
									width = (int) (48 * (bm.getWidth() * 1.0 / bm.getHeight()));
								}
								Bitmap bm1 = ThumbnailUtils.extractThumbnail(bm, width, height);
								if (bm1 != null) {
									((ImageView) row.findViewById(R.id.thumbnailImage)).setImageBitmap(bm1);
									mMediaList.get(first + i).bitmap = bm1;
								}

								bm.recycle();
							} else {
								((ImageView) row.findViewById(R.id.thumbnailImage)).setImageResource(
										R.drawable.ic_no_image);
							}
						}
					}
				}
			}

			break;
		case OnScrollListener.SCROLL_STATE_TOUCH_SCROLL:
			mBusy = true;
			break;
		case OnScrollListener.SCROLL_STATE_FLING:
			mBusy = true;
			break;
		}
	}

	/**
	 * 카占쌨라에쇽옙 占싱뱄옙占쏙옙 占쏙옙占쏙옙占쏙옙占쏙옙
	 */
	private void doTakePhotoAction() {
		mCameraActionTime = Calendar.getInstance().getTimeInMillis();
		Intent intent;

		if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
			intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
		} else {
			intent = new Intent(getApplicationContext(), CameraCaptureActivity.class);
			intent.putExtra("startActivityForResult", true);
		}
		try {
			startActivityForResult(intent, PICK_FROM_CAMERA);
		} catch (ActivityNotFoundException e1) {
			Toast.makeText(getApplicationContext(), getString(R.string.activity_not_found), Toast.LENGTH_LONG).show();
		}
	}

	/**
	 * 占쌕뱄옙 占싱뱄옙占쏙옙 占쏙옙占쏙옙占쏙옙占쏙옙
	 */
	private void doTakeGalleryAction() {
		Intent intent;
		String mimeType = mMediaType.equals(MEDIA_TYPE_VIDEO) ? "video/*" : "image/*";
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			intent = new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES);
			intent.setType(mimeType);
		} else {
			intent = new Intent(Intent.ACTION_GET_CONTENT);
			intent.setType(mimeType);
			intent.addCategory(Intent.CATEGORY_OPENABLE);
		}
		try {
			startActivityForResult(intent, PICK_FROM_GALLERY);
		} catch (Exception e1) {
			Toast.makeText(getApplicationContext(), getString(R.string.activity_not_found), Toast.LENGTH_LONG).show();
		}
	}

	private void doTakeFileAction() {
		// 占쌕뱄옙 호占쏙옙
		Intent intent = new Intent(Intent.ACTION_GET_CONTENT);

		try {
			if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
				intent.setType(android.provider.MediaStore.Video.Media.CONTENT_TYPE);
			} else {
				intent.setType(android.provider.MediaStore.Images.Media.CONTENT_TYPE);
			}
			startActivityForResult(intent, PICK_FROM_FILE);
		} catch (Exception e) {
			try {
				if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
					intent.setType("video/*");
				} else {
					intent.setType("images/*");
				}
				startActivityForResult(intent, PICK_FROM_FILE);
			} catch (Exception e1) {
				Toast.makeText(getApplicationContext(), getString(R.string.activity_not_found), Toast.LENGTH_LONG).show();
			}
		}
	}

	private void doTakeAudioAction(Uri uri) {
		// 외부 오디오는 권한 없이 시스템 파일 선택기 사용 (READ_MEDIA_AUDIO 정책 회피)
		if (uri == MediaStore.Audio.Media.EXTERNAL_CONTENT_URI) {
			Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
			intent.setType("audio/*");
			intent.addCategory(Intent.CATEGORY_OPENABLE);
			try {
				startActivityForResult(intent, PICK_FROM_FILE);
			} catch (Exception e) {
				Toast.makeText(getApplicationContext(), getString(R.string.activity_not_found), Toast.LENGTH_LONG).show();
			}
			return;
		}
		// 내부 시스템 사운드(벨소리/알람)는 권한 불필요 → 기존 커스텀 피커 유지
		Intent intent = new Intent(getApplicationContext(), ActionPickAudioActivity.class);
		intent.putExtra("uri", uri.toString());
		startActivityForResult(intent, PICK_FROM_AUDIO);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		int itemNo = getItemNo();

		Bundle extras = null;
		if (data != null) extras = data.getExtras();

		Log.i("ROBOATIS", "### onActivityResult : " + requestCode + " / " + resultCode);
		switch (requestCode) {
		case CROP_FROM_CAMERA:
			// 占쌈쏙옙占쏙옙占쏙옙 占쏙옙占쏙옙
			for (File file : new File(((ApplicationROBOTIS) getApplicationContext()).IMAGE_DIR).listFiles()) {
				if(!file.isDirectory()) {
					file.delete();
				}
			}

			if (resultCode != RESULT_OK) {
//                Toast.makeText(getApplicationContext(),item_isnt_added, Toast.LENGTH_SHORT).show();
                return;
            }

			// CropImage.class 占싱울옙 (Optimus G pro 占쏙옙占쏙옙 占쌩삼옙)
			if (extras != null) {
				String path = extras.getString("path");
				String fileName = extras.getString("filename");
				int dpi = extras.getInt("dpi");
				String etc = extras.getString("etc");
				Log.i("ROBOTIS", "path " + path);

				ContentValues values = new ContentValues();
				values.put(DB.MediaTable.PATH, path);
				values.put(DB.MediaTable.FILE_NAME, fileName);
				values.put(DB.MediaTable.TYPE, mMediaType);
				values.put(DB.MediaTable.DPI, dpi);
				values.put(DB.MediaTable.ETC, etc);

				if (mActionType == ID_ADD_ITEM) {
					values.put(DB.MediaTable.ITEM_NO, itemNo);
					insertItem(values);
				} else if (mActionType == QuickAction.ID_REPLACE_ITEM) {
					replaceItem(mClickedLineNo, values);
				}
			}

			break;
		case PICK_FROM_GALLERY:
		case PICK_FROM_FILE:
			if (resultCode != RESULT_OK) return;

			mMediaCaptureUri = data.getData();
			if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
				if (mMediaCaptureUri != null) {
					updateVideoItem(itemNo, getPathFromUri(mMediaCaptureUri));
				}
				break;
			} else if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
				updateAudioItem(itemNo, data);
			}
		case PICK_FROM_CAMERA:
			// INTENT_ACTION_STILL_IMAGE_CAMERA 占쏙옙 占싱울옙占싹댐옙 占쏙옙占� cancel 占쏙옙튼占쏙옙占쏙옙 占쏙옙占쏙옙 占쏙옙占쏙옙占실뤄옙 占쌍쇽옙처占쏙옙
			if (resultCode != RESULT_OK) return;

			if (requestCode == PICK_FROM_CAMERA) {
				Cursor cursor = null;

				if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
					String sortOrder = MediaStore.Video.Media.DATE_TAKEN + " ASC";
					cursor = getContentResolver().query(
						    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, new String[] {Media._ID, Media.DATA, Media.DATE_TAKEN}, null, null, sortOrder);
					if (cursor != null) {
						while (cursor.moveToNext()) {
							if (cursor.getLong(2) >= mCameraActionTime) {
								mMediaCaptureUri = Uri.parse(cursor.getString(1));

								if (mMediaCaptureUri != null && cursor.isLast()) {
									updateVideoItem(itemNo, mMediaCaptureUri.toString());
								}
							}
						}
					}

					if (cursor == null || cursor.getCount() < 1 || mMediaCaptureUri == null) {
						Toast.makeText(getApplicationContext(), getString(R.string.not_support_the_device), Toast.LENGTH_LONG).show();
					}
				} else {
					// CameraCaptureActivity 클占쏙옙占쏙옙 占싱울옙占싹므뤄옙 占쌩곤옙
					mSavedfilePath = data.getStringExtra("savedFilePath");
					if (mSavedfilePath != null) {
						mMediaCaptureUri = (data == null) ? null : Uri.fromFile(new File(((ApplicationROBOTIS) getApplicationContext()).IMAGE_DIR, mSavedfilePath));
					}

					if (mMediaCaptureUri == null) {
						Toast.makeText(getApplicationContext(), getString(R.string.not_support_the_device), Toast.LENGTH_LONG).show();
					}
				}

				if (cursor != null) cursor.close();
			}

			if (mMediaCaptureUri != null &&
					(mMediaType.equals(MEDIA_TYPE_BG_IMAGE) ||
							mMediaType.equals(MEDIA_TYPE_FG_IMAGE))) {
				// CropImage.class 占싱울옙
				Intent intent = new Intent(getApplicationContext(), CropImage.class);
				intent.setData(mMediaCaptureUri);

				intent.putExtra("path", (mMediaType.equals(MEDIA_TYPE_BG_IMAGE)) ? ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR : ((ApplicationROBOTIS) getApplicationContext()).IMAGE_FG_DIR);
				intent.putExtra("savedFilePath", mSavedfilePath);
				startActivityForResult(intent, CROP_FROM_CAMERA);
			}
			break;
		case PICK_FROM_AUDIO:
			if (resultCode != RESULT_OK) return;

			updateAudioItem(itemNo, data);
			break;
		case VOICE_RECORD:
			if (resultCode != RESULT_OK) return;

			// TODO 음성 녹음 추가 및 변경에 대한 처리 필요.
			if (extras != null) {
				String path = extras.getString("path");
				Log.i("ROBOATIS", "### onActivityResult path : " + path);
				updateAudioItem(itemNo, path);
			}
			break;
		}
	}

	public void initList() {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String selection = DB.MediaTable.TYPE + "=" + "'" + mMediaType + "'";
			String sortOrder = DB.MediaTable.ITEM_NO + " ASC";
			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(DB.MediaTable.TABLE_NAME);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					int id = cursor.getInt(cursor.getColumnIndex(DB.MediaTable._ID));
					int itemNo = cursor.getInt(cursor.getColumnIndex(DB.MediaTable.ITEM_NO));
					String path = cursor.getString(cursor.getColumnIndex(DB.MediaTable.PATH));
					String fileName = cursor.getString(cursor.getColumnIndex(DB.MediaTable.FILE_NAME));
					String type = cursor.getString(cursor.getColumnIndex(DB.MediaTable.TYPE));
					int dpi = cursor.getInt(cursor.getColumnIndex(DB.MediaTable.DPI));
					String description = cursor.getString(cursor.getColumnIndex(DB.MediaTable.DESCRIPTION));
					String etc = cursor.getString(cursor.getColumnIndex(DB.MediaTable.ETC));

					if (MediaListActivity.MEDIA_TYPE_AUDIO.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG;
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_VIDEO.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG;
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_BG_IMAGE.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG;
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName;
						}
					} else if (MediaListActivity.MEDIA_TYPE_FG_IMAGE.equals(type)) {
						path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_FG_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG;
						if (!new File(path).exists()) {
							path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_FG_DIR + "/" + fileName;
						}
					}

					mMediaList.add(new MediaRowModel(id, itemNo, path, fileName, type, dpi, description, etc));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void insertItem(ContentValues values) {
		try {
			int dpi = mPref.getInt(ApplicationROBOTIS.PREF_DPI, ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE);
			Integer dpiValue = values.getAsInteger(DB.MediaTable.DPI);
			if (dpiValue == null || dpiValue <= 0) {
				values.put(DB.MediaTable.DPI, dpi);
			} else {
				dpi = dpiValue;
			}

			int itemNo = values.getAsInteger(DB.MediaTable.ITEM_NO);
			String path = values.getAsString(DB.MediaTable.PATH);
			String fileName = values.getAsString(DB.MediaTable.FILE_NAME);
			String etc = values.getAsString(DB.MediaTable.ETC);

			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			long rowId = db.insert(DB.MediaTable.TABLE_NAME, null, values);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId >= 0) {
				mMediaList.add(new MediaRowModel((int) rowId, itemNo, /*uri, */path,
						fileName, mMediaType, dpi, null, etc));
				// list sorting
				Collections.sort(mMediaList);

				// update list on screen
				((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
                showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				File file = new File(path);
				deleteFromContentResolver(file);
				file.delete();

				Toast.makeText(getApplicationContext(),
						getString(item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void changeItemNo(int index, ContentValues values) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + mMediaList.get(index).id;
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mMediaList.get(index).itemNo = Integer.parseInt(values.get(DB.MediaTable.ITEM_NO).toString());

				// list sorting
				Collections.sort(mMediaList);
				// update list on screen
				((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
                showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_changed), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void replaceItem(int index, ContentValues values) {
		try {
			Integer dpiValue = values.getAsInteger(DB.MediaTable.DPI);
			if (dpiValue == null || dpiValue <= 0) {
				int dpi = mPref.getInt(ApplicationROBOTIS.PREF_DPI, ApplicationROBOTIS.PREF_DPI_DEFAULT_VALUE);
				values.put(DB.MediaTable.DPI, dpi);
			}

			File oldFile = new File(mMediaList.get(index).path);

			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + mMediaList.get(index).id;
			long rowId = db.update(DB.MediaTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				if (oldFile.getAbsolutePath().equals(values.getAsString(DB.MediaTable.PATH))) {
					// do nothing
				} else {
					deleteFromContentResolver(oldFile);
					oldFile.delete();
				}

				mMediaList.get(index).path = values.getAsString(DB.MediaTable.PATH);
				mMediaList.get(index).fileName = values.getAsString(DB.MediaTable.FILE_NAME);
				mMediaList.get(index).dpi = values.getAsInteger(DB.MediaTable.DPI);
				mMediaList.get(index).etc = values.getAsString(DB.MediaTable.ETC);
				mMediaList.get(index).bitmap = null;

				// list sorting
				Collections.sort(mMediaList);

				// update list on screen
				((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
                showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_changed), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void deleteItem(int index) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.MediaTable._ID + "=" + mMediaList.get(index).id;
			long rowId = db.delete(DB.MediaTable.TABLE_NAME, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				File file = new File(mMediaList.get(index).path);
				deleteFromContentResolver(file);
				file.delete();

				if (mMediaList.get(index).bitmap != null) {
					mMediaList.get(index).bitmap.recycle();
					mMediaList.get(index).bitmap = null;
				}
				mMediaList.remove(index);
				// list sorting
				Collections.sort(mMediaList);
				// update list on screen
				((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
                showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_deleted), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_deleted),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}

	public void deleteFromContentResolver(File file) {
		Uri uri = null;
		String where = MediaStore.Video.Media.DATA + "='" + file.getAbsolutePath() + "'";;
		if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
			uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
		} else if (mMediaType.equals(MEDIA_TYPE_AUDIO)) {
			uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
		} else {
			uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
		}
		if (uri != null) {
			getContentResolver().delete(uri, where, null);
		}
	}

	public void setMediaType(String type) {
		mMediaType = type;
	}

	public int getItemNo() {
		int itemNo = 1;
		if (mMediaList.size() > 0) {
			itemNo = mMediaList.get(mMediaList.size() - 1).itemNo + 1;
		}

		// 200 占싱삼옙 占쏙옙占쏙옙 占쏙옙占쏙옙처占쏙옙 (200 占쏙옙 占쏙옙占싱울옙 占쏙옙 占쏙옙占쏙옙 占쏙옙占쏙옙 占쏙옙占� 占쌓곤옙占쏙옙 占쏙옙占쏙옙)
		if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
			if (mMediaList.size() < ControlTable.MAX_CUSTOM_NUMBER) {
				itemNo = 1;
			}

			for (int index = 0; index < mMediaList.size(); index++) {
				if (mMediaList.get(index).itemNo == index + 1) {
					itemNo = mMediaList.get(index).itemNo + 1;
				}
			}
		}
		return itemNo;
	}

	public void dialogItemNo(ArrayList<String> itemNoList,
                                    final String[] items) {
		final ListView listView = new ListView(getApplicationContext());
		listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
		listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_single_choice, items));
		listView.setItemChecked(itemNoList.indexOf(Integer.toString(mMediaList.get(mClickedLineNo).itemNo)), true);
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);
//		listView.setSelection(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)));

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(MediaListActivity.this)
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
				values.put(DB.TextTable.ITEM_NO, items[i]);
				changeItemNo(mClickedLineNo, values);

				dialog.dismiss();
			}
		});
	}

	public String getPathFromUri(Uri uri) {
		String[] proj = { MediaStore.Video.Media.DATA };
		String path = null;

		Cursor cursor = managedQuery(uri, proj, null, null, null);
		if (cursor != null) {
			while (cursor.moveToNext()) {
				int index = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
				path = cursor.getString(index);
			}
		}

		return path;
	}
	
	public void updateVideoItem(int itemNo, String path) {
		File file = copyVideoFile(path);
		if (file == null) {
			Toast.makeText(getApplicationContext(), R.string.file_or_folder_not_found_on_sd, Toast.LENGTH_SHORT).show();
			return;
		}
		
    	ContentValues values = new ContentValues();
		values.put(DB.MediaTable.PATH, ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + file.getName());
		values.put(DB.MediaTable.FILE_NAME, file.getName().replace(ApplicationROBOTIS.HIDDEN_TAG, ""));
		values.put(DB.MediaTable.TYPE, mMediaType);

		if (mActionType == ID_ADD_ITEM) {
			values.put(DB.MediaTable.ITEM_NO, itemNo);
			insertItem(values);
		} else if (mActionType == QuickAction.ID_REPLACE_ITEM) {
			replaceItem(mClickedLineNo, values);
		}
	}
	
	private void updateAudioItem(int itemNo, Intent data) {
		File file = copyAudioFile(data);

		ContentValues values = new ContentValues();
		values.put(DB.MediaTable.PATH, ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + file.getName());
		values.put(DB.MediaTable.FILE_NAME, file.getName().replace(ApplicationROBOTIS.HIDDEN_TAG, ""));
		values.put(DB.MediaTable.DESCRIPTION, data.getStringExtra(MediaStore.Audio.Media.TITLE));
		values.put(DB.MediaTable.TYPE, mMediaType);

		if (mActionType == ID_ADD_ITEM) {
			values.put(DB.MediaTable.ITEM_NO, itemNo);
			insertItem(values);
		} else if (mActionType == QuickAction.ID_REPLACE_ITEM) {
			replaceItem(mClickedLineNo, values);
		}
	}

    private void updateAudioItem(int itemNo, String path) {
        File file = new File(path);

        ContentValues values = new ContentValues();
        values.put(DB.MediaTable.PATH, ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + file.getName());
        values.put(DB.MediaTable.FILE_NAME, file.getName().replace(ApplicationROBOTIS.HIDDEN_TAG, ""));
        values.put(DB.MediaTable.DESCRIPTION, file.getName().replace(ApplicationROBOTIS.HIDDEN_TAG, ""));
        values.put(DB.MediaTable.TYPE, mMediaType);

		Log.i("ROBOATIS", "### updateAudioItem : " + itemNo + " / " + mActionType);
        if (mActionType == ID_ADD_ITEM) {
            values.put(DB.MediaTable.ITEM_NO, itemNo);
            insertItem(values);
        } else if (mActionType == QuickAction.ID_REPLACE_ITEM) {
            replaceItem(mClickedLineNo, values);
        }
    }
		
	public File copyVideoFile(String path) {
		String srcPath = path;
		
		String hiddenTag = "";
		if (mPref.getBoolean(getString(R.string.setting_image_display_in_gallery), false)) {
		} else {
			hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
		}
		
		File srcFile = new File(srcPath);

		if (!srcFile.exists()) {
			return null;
		}

		File destFile = new File(((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR + "/" + srcFile.getName() + hiddenTag);
		
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
            new CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, srcFile.getName(), srcFile.getAbsolutePath(), destFile.getAbsolutePath(), ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR);
        else
            new CopyTask().execute(srcFile.getName(), srcFile.getAbsolutePath(), destFile.getAbsolutePath(), ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR);
		return copy(srcFile.getName(), srcFile, destFile, ((ApplicationROBOTIS) getApplicationContext()).VIDEO_DIR);
	}
	
	private File copyAudioFile(Intent data) {
		String hiddenTag = "";
		if (mPref.getBoolean(getString(R.string.setting_image_display_in_gallery), false)) {
		} else {
			hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
		}

		// ACTION_GET_CONTENT 결과 (content URI) 처리
		Uri contentUri = data.getData();
		if (contentUri != null && "content".equals(contentUri.getScheme())) {
			String fileName = queryDisplayName(contentUri);
			if (fileName == null) fileName = "audio_" + System.currentTimeMillis();
			File destFile = new File(((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName + hiddenTag);
			destFile = copy(fileName, new File(fileName), destFile, ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR);
			copyFromUri(contentUri, destFile);
			return destFile;
		}

		// 레거시: ActionPickAudioActivity 결과 (파일 경로)
		String srcPath = data.getStringExtra(MediaStore.Audio.Media.DATA);
		String fileName = data.getStringExtra(MediaStore.Audio.Media.DISPLAY_NAME);
		File srcFile = new File(srcPath);
		File destFile = new File(((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + "/" + fileName + hiddenTag);

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
            new CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, srcFile.getName(), srcFile.getAbsolutePath(), destFile.getAbsolutePath(), ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR);
        else
            new CopyTask().execute(srcFile.getName(), srcFile.getAbsolutePath(), destFile.getAbsolutePath(), ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR);
		return copy(fileName, srcFile, destFile, ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR);
	}

	private String queryDisplayName(Uri uri) {
		String name = null;
		android.database.Cursor cursor = null;
		try {
			cursor = getContentResolver().query(uri, new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null);
			if (cursor != null && cursor.moveToFirst()) {
				name = cursor.getString(0);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (cursor != null) cursor.close();
		}
		return name;
	}

	private void copyFromUri(Uri srcUri, File destFile) {
		java.io.InputStream in = null;
		java.io.FileOutputStream out = null;
		try {
			in = getContentResolver().openInputStream(srcUri);
			out = new java.io.FileOutputStream(destFile);
			byte[] buf = new byte[8192];
			int len;
			while ((len = in.read(buf)) > 0) {
				out.write(buf, 0, len);
			}
			out.flush();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try { if (in != null) in.close(); } catch (Exception ignore) {}
			try { if (out != null) out.close(); } catch (Exception ignore) {}
		}
		((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
		showEmptyView();
	}

	public File copy(String fileName, File srcFile, File destFile, String dir) {
		if (srcFile != null) {
			String hiddenTag = "";
			if (mPref.getBoolean(getString(R.string.setting_image_display_in_gallery), false)) {
			} else {
				hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
			}
			
			for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
				if (destFile.exists()) {
					try {
						String tempFileName = fileName.substring(0, fileName.lastIndexOf("."));
						String tempFileExt = fileName.substring(fileName.lastIndexOf("."));
						destFile = new File(dir + "/" + tempFileName + "-" + index + tempFileExt + hiddenTag);
					} catch (Exception e) {
						destFile = new File(dir + "/" + fileName + "-" + index + hiddenTag);
						break;
					}
				} else {
					break;
				}
			}
		}
		return destFile;
	}
	
	private class CopyTask extends AsyncTask<String, String, Void>
	{
		private AlertDialog dialog;
		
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
			
			if (mMediaType.equals(MEDIA_TYPE_VIDEO)) {
                if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
                    new VideoThumbnailTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, VideoThumbnailTask.REFRESH_NULL_ONLY);
                else
                    new VideoThumbnailTask().execute(VideoThumbnailTask.REFRESH_NULL_ONLY);
			} else {
				((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
                showEmptyView();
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
			
			dialog = new AlertDialog.Builder(MediaListActivity.this).create();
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
			dialog.setMessage(String.format(getString(R.string.completing_task_percent), (int)((Float.parseFloat(values[0]) / Long.parseLong(values[1])) * 100)));
		}

		@Override
		protected Void doInBackground(String... params)
		{
			String fileName = params[0];
			File srcFile = new File(params[1]);
			File destFile = new File(params[2]);
			String dir = params[3];
			
			String hiddenTag = "";
			if (mPref.getBoolean(getString(R.string.setting_image_display_in_gallery), false)) {
			} else {
				hiddenTag = ApplicationROBOTIS.HIDDEN_TAG;
			}
			
			if (srcFile != null) {
				try {
					for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
						if (destFile.exists()) {
							try {
								String tempFileName = fileName.substring(0, fileName.lastIndexOf("."));
								String tempFileExt = fileName.substring(fileName.lastIndexOf("."));
								destFile = new File(dir + "/" + tempFileName + "-" + index + tempFileExt + hiddenTag);
							} catch (Exception e) {
								destFile = new File(dir + "/" + fileName + "-" + index + hiddenTag);
								break;
							}
						} else {
							break;
						}
					}
					
					FileInputStream fis = new FileInputStream(srcFile);
					FileOutputStream fos = new FileOutputStream(dir + "/" + destFile.getName());
					
					byte[] buf = new byte[1024];
					int len;
					float read = 0;
					
					while ((len = fis.read(buf)) > 0) {
						fos.write(buf, 0, len);
						read += len;
						publishProgress(Float.toString(read), Long.toString(srcFile.length()));
					}
					fis.close();
					fos.close();
					
//					if (!new File(((ApplicationROBOTIS) getApplicationContext()).SMART_DIR + "/" + ".nomedia").exists()) {
						mCustomMediaScanner.scan(new File(((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR));
//					}
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			
			return null;
		}
	}
	
	// <kigate> 占쏙옙占쏙옙占쏙옙 占쏙옙占쏙옙占쏙옙 占쏙옙占싹댐옙 占쏙옙
	private class VideoThumbnailTask extends AsyncTask<Integer, String, Void>
	{
		public static final int REFRESH_ALL = 0;
		public static final int REFRESH_NULL_ONLY = 1;
		
		@Override
		protected void onPostExecute(Void result) {
			((MediaViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
            showEmptyView();
		}

		@Override
		protected void onPreExecute() {
		}

		@Override
		protected void onProgressUpdate(String... values) {
		}

		@Override
		protected Void doInBackground(Integer... params)
		{
			for (int index = 0; index < mMediaList.size(); index++) {
				MediaRowModel rowModel = mMediaList.get(index);
				
				if (params[0] == REFRESH_ALL) {
					Bitmap bm1 = ThumbnailUtils.createVideoThumbnail(rowModel.path, Video.Thumbnails.MINI_KIND);
					rowModel.bitmap = bm1;					
				} else if (params[0] == REFRESH_NULL_ONLY) {
					if (rowModel.bitmap == null) {
						Bitmap bm1 = ThumbnailUtils.createVideoThumbnail(rowModel.path, Video.Thumbnails.MINI_KIND);
						mMediaList.get(index).bitmap = bm1;
					}
				}
			}				
			
			return null;
		}
	}
	
	// <kigate> 占싱뱄옙占쏙옙 占쏙옙占쏙옙占쏙옙 占쏙옙占싹댐옙 占쏙옙
	public void setImageThumbnail(MediaRowWrapper wrapper, MediaRowModel rowModel) {
//        Bitmap bm = BitmapFactory.decodeFile(rowModel.path);
		Bitmap bm = decodeSampledBitmapFromResource(mScreenWidth, mScreenHeight, mMemSize, rowModel.path);
        if (bm != null) {
            int width = 48;
            int height = 48;
            if (bm.getWidth() > bm.getHeight()) {
                height = (int) (48 * (bm.getHeight() * 1.0 / bm.getWidth()));
            } else {
                width = (int) (48 * (bm.getWidth() * 1.0 / bm.getHeight()));
            }
            Bitmap bm1 = ThumbnailUtils.extractThumbnail(bm, width, height);
            if (bm1 != null) {
                wrapper.getThumnailImage().setImageBitmap(bm1);
                rowModel.bitmap = bm1;
            }

            bm.recycle();
        } else {
            wrapper.getThumnailImage().setImageResource(
                    R.drawable.ic_no_image);
        }
    }

	public Bitmap decodeSampledBitmapFromResource(/*Resources res, int resId,*/
												  int reqWidth, int reqHeight, long memSize, String path) {

		// First decode with inJustDecodeBounds=true to check dimensions
		final BitmapFactory.Options options = new BitmapFactory.Options();
		options.inJustDecodeBounds = true;
	    /*BitmapFactory.decodeResource(res, resId, options);*/
		BitmapFactory.decodeFile(path, options);

		// Calculate inSampleSize
		options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
		if (memSize <= 1000848640) {
			options.inSampleSize = options.inSampleSize * 2;
		}

		// Decode bitmap with inSampleSize set
		options.inJustDecodeBounds = false;
		options.inPreferredConfig = Bitmap.Config.RGB_565;
	    /*return BitmapFactory.decodeResource(res, resId, options);*/
		return BitmapFactory.decodeFile(path, options);
	}

	public static int calculateInSampleSize(
			BitmapFactory.Options options, int reqWidth, int reqHeight) {
		// Raw height and width of image
		final int height = options.outHeight;
		final int width = options.outWidth;
		int inSampleSize = 1;

		if (height > reqHeight || width > reqWidth) {

			final int halfHeight = height / 2;
			final int halfWidth = width / 2;

			// Calculate the largest inSampleSize value that is a power of 2 and keeps both
			// height and width larger than the requested height and width.
			while ((halfHeight / inSampleSize) >= reqHeight
					&& (halfWidth / inSampleSize) >= reqWidth) {
				inSampleSize *= 2;
			}
		}

//		Log.i("ROBOTIS", "### inSampleSize : " + inSampleSize);
		return inSampleSize;
	}

    private void showEmptyView() {
        if (mListView.getAdapter().getCount() > 0) {
            mEmptyView.setVisibility(View.GONE);
        } else {
            mEmptyView.setVisibility(View.VISIBLE);
        }
    }
}
