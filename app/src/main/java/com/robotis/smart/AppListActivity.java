package com.robotis.smart;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.robotis.smart.R.menu.item;
import static com.robotis.smart.R.string.add_app_item;
import static com.robotis.smart.R.string.select_new_item_no;

public class AppListActivity extends AppCompatActivity implements
		ListView.OnScrollListener {
	
	private final int TYPE_ADD = 1;
	private final int TYPE_REPLACE = 2;
	
	Activity mActivity;

	ListView mListView;
	TextView mEmptyView;
	private ArrayList<InstalledAppRowModel> mInstalledAppList;
	private ArrayList<AppRowModel> mAppList;

	private boolean mBusy = false;
	private int mClickedLineNo = -1;
	
	int oldPlayposition = -1;
	MaterialStyledDialog mAppListDialog;
	boolean mIsLoading;
	
	private class AppViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public AppViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mAppList.size();
		}

		public Object getItem(int position) {
			return position;
		}

		public long getItemId(int position) {
			return position;
		}

		public View getView(final int position, View convertView, ViewGroup parent) {
			View row = convertView;
			AppRowWrapper wrapper = null;

			if (row == null) {
				row = (LinearLayout) mInflater.inflate(
						R.layout.list_view_app_item, parent, false);
				wrapper = new AppRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (AppRowWrapper) row.getTag();
			}

			AppRowModel rowModel = mAppList.get(position);
			wrapper.getItemNo().setText(Integer.toString(rowModel.itemNo));
			wrapper.getItemNo().setTag(position);
			wrapper.getItemNo().setOnClickListener(this);
			
			wrapper.getTitle().setText(rowModel.title);

			if (!mBusy) {
				if (rowModel.icon == null) {
					setImageThumbnail(wrapper, rowModel);
				} else {
					wrapper.getThumnailImage().setImageDrawable(rowModel.icon);
				}
			} else {
				if (rowModel.icon == null) {
					wrapper.getThumnailImage().setImageResource(
							R.drawable.ic_no_image);
				} else {
					wrapper.getThumnailImage().setImageDrawable(rowModel.icon);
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
	
	Handler mHandler = new Handler(new Callback() {
		@Override
		public boolean handleMessage(Message msg) {
//			Toast.makeText(getApplicationContext(), getString(R.string.loading_list), Toast.LENGTH_SHORT).show();
			dialogAppList(msg.what);

			return false;
		}
	});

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

		mListView = (ListView) findViewById(R.id.listview);
		mEmptyView = (TextView) findViewById(android.R.id.empty);
		mAppList = new ArrayList<AppRowModel>();
		initList();

		mListView.setAdapter(new AppViewAdapter(this));
		mListView.setOnScrollListener(this);
		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				try {
					PackageManager pm = getPackageManager();
					Intent intent = pm.getLaunchIntentForPackage(mAppList.get(position).packageName);
					intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(intent);
				} catch (Exception e) {
					Toast.makeText(getApplicationContext(), getString(R.string.activity_can_not_be_run), Toast.LENGTH_SHORT).show();
				}
			}
		});

		mActivity = this;
		
		mInstalledAppList = new ArrayList<InstalledAppRowModel>();
		getInstalledAppList(mInstalledAppList);

		showEmptyView();
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				finish();;
				return true;
			case R.string.add_item:
				if (mIsLoading) {
					break;
				}

				// 200 �̻� ���� ����ó�� (200 �� ������ ��� ����)
				int itemNo = getItemNo();
				if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_cant_add),
							Toast.LENGTH_SHORT).show();
					break;
				}

//				if (mInstalledAppList == null) {
//					Toast.makeText(getApplicationContext(), getString(R.string.loading_list), Toast.LENGTH_SHORT).show();
//					mInstalledAppList = new ArrayList<InstalledAppRowModel>();
//					getInstalledAppList(mInstalledAppList, TYPE_ADD);
//				} else {
					mHandler.sendEmptyMessage(TYPE_ADD);
//				}
				break;
		}
		return super.onOptionsItemSelected(item);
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
	protected void onDestroy() {
		super.onDestroy();
	}

	private void showItemMenu() {
		final String[] items = new String[] {getString(R.string.change_item_no), getString(R.string.replace_item), getString(R.string.delete_item)};

		final ListView listView = new ListView(getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, items));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(AppListActivity.this)
				.setTitle("[" + mAppList.get(mClickedLineNo).itemNo + "] " + mAppList.get(mClickedLineNo).title)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				if (items[i].equals(getString(R.string.change_item_no))) {
					ArrayList<String> itemNoList = new ArrayList<String>();
					for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
						itemNoList.add(Integer.toString(index));
					}

					for (int index = 0; index < mAppList.size(); index++) {
						if (index != mClickedLineNo) {
							int located = itemNoList.indexOf(Integer.toString(mAppList.get(index).itemNo));
							if (located >= 0) {
								itemNoList.remove(located);
							}
						}
					}

					final String[] items = new String[itemNoList.size()];
					itemNoList.toArray(items);

					dialogItemNo(itemNoList, items);
				} else if (items[i].equals(getString(R.string.replace_item))) {
					mHandler.sendEmptyMessage(TYPE_REPLACE);
				} else if (items[i].equals(getString(R.string.delete_item))) {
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
			
			int first = view.getFirstVisiblePosition();
			int count = view.getChildCount();
			
			for (int i = 0; i < count; i++) {
				LinearLayout row = (LinearLayout) view.getChildAt(i);
				
				if (mAppList.get(first + i).icon == null) {
					try {
						PackageManager packageManager = getPackageManager();
						ApplicationInfo appInfo = packageManager.getApplicationInfo(mAppList.get(first + i).packageName, PackageManager.PERMISSION_GRANTED);
						Drawable icon = packageManager.getApplicationIcon(appInfo);
						
						if (icon != null) {
							((ImageView) row.findViewById(R.id.thumbnailImage)).setImageDrawable(icon);
							mAppList.get(first + i).icon = icon;
						}
					} catch (NameNotFoundException e) {
						e.printStackTrace();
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

	public void initList() {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String selection = null;
			String sortOrder = DB.AppTable.ITEM_NO + " ASC";
			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(DB.AppTable.TABLE_NAME);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					mAppList.add(new AppRowModel(cursor.getInt(cursor
							.getColumnIndex(DB.AppTable._ID)), cursor
							.getInt(cursor.getColumnIndex(DB.AppTable.ITEM_NO)),
							cursor.getString(cursor
									.getColumnIndex(DB.AppTable.TITLE)),
							cursor.getString(cursor
									.getColumnIndex(DB.AppTable.PACKAGE_NAME)),
							cursor.getString(cursor
									.getColumnIndex(DB.AppTable.ETC))));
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
			int itemNo = values.getAsInteger(DB.AppTable.ITEM_NO);
			String title = values.getAsString(DB.AppTable.TITLE);
			String packageName = values.getAsString(DB.AppTable.PACKAGE_NAME);

			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			long rowId = db.insert(DB.AppTable.TABLE_NAME, null, values);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId >= 0) {
					mAppList.add(new AppRowModel((int) rowId, itemNo, title, 
							packageName, null));
				// list sorting
				Collections.sort(mAppList);
				// update list on screen
				((AppViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added),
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
			String whereClause = DB.AppTable._ID + "=" + mAppList.get(index).id;
			long rowId = db.update(DB.AppTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mAppList.get(index).itemNo = Integer.parseInt(values.get(DB.AppTable.ITEM_NO).toString());
				
				// list sorting
				Collections.sort(mAppList);
				// update list on screen
				((AppViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();
				
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added),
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
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.AppTable._ID + "=" + mAppList.get(index).id;
			long rowId = db.update(DB.AppTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mAppList.get(index).icon = null;
				mAppList.get(index).title = values.get(DB.AppTable.TITLE).toString();
				mAppList.get(index).packageName = values.get(DB.AppTable.PACKAGE_NAME).toString();
				
				// list sorting
				Collections.sort(mAppList);
				// update list on screen
				((AppViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();
				
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added),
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
			String whereClause = DB.AppTable._ID + "=" + mAppList.get(index).id;
			long rowId = db.delete(DB.AppTable.TABLE_NAME, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mAppList.remove(index);
				// list sorting
				Collections.sort(mAppList);
				// update list on screen
				((AppViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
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
	
	public int getItemNo() {
		int itemNo = 1;
		if (mAppList.size() > 0) {
			itemNo = mAppList.get(mAppList.size() - 1).itemNo + 1;
		}

		// 200 �̻� ���� ����ó�� (200 �� ���̿� �� ������ ���� ��� �װ��� ����)
		if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
			if (mAppList.size() < ControlTable.MAX_CUSTOM_NUMBER) {
				itemNo = 1;
			}
			
			for (int index = 0; index < mAppList.size(); index++) {
				if (mAppList.get(index).itemNo == index + 1) {
					itemNo = mAppList.get(index).itemNo + 1;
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
		listView.setItemChecked(itemNoList.indexOf(Integer.toString(mAppList.get(mClickedLineNo).itemNo)), true);
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);
//		listView.setSelection(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)));

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(AppListActivity.this)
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
	
	public void dialogAppList(final int type) {
		LayoutInflater inflater = mActivity.getLayoutInflater();
		View view = inflater.inflate(R.layout.list_view_installed_app, null);

		ListView listView = (ListView) view.findViewById(R.id.installedAppList);
		listView.setAdapter(new InstalledAppListAdapter(mActivity, mInstalledAppList));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		if (mAppListDialog != null && mAppListDialog.isShowingCustom()) {
			return;
		}

		mAppListDialog = new MaterialStyledDialog.Builder(AppListActivity.this)
				.setTitle(getTitle())
				.setDescription(add_app_item)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(view, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				if (type == TYPE_ADD) {
					int itemNo = getItemNo();

					ContentValues values = new ContentValues();
					values.put(DB.AppTable.ITEM_NO, itemNo);
					values.put(DB.AppTable.TITLE, mInstalledAppList.get(position).title);
					values.put(DB.AppTable.PACKAGE_NAME, mInstalledAppList.get(position).packageName);

					insertItem(values);
				} else if (type == TYPE_REPLACE) {
					ContentValues values = new ContentValues();
					values.put(DB.AppTable.TITLE, mInstalledAppList.get(position).title);
					values.put(DB.AppTable.PACKAGE_NAME, mInstalledAppList.get(position).packageName);
					replaceItem(mClickedLineNo, values);
				}

				mAppListDialog.dismiss();
			}
		});
	}
	
	public void setImageThumbnail(AppRowWrapper wrapper, AppRowModel rowModel) {
		try {
			PackageManager packageManager = getPackageManager();
			ApplicationInfo appInfo = packageManager.getApplicationInfo(rowModel.packageName, PackageManager.PERMISSION_GRANTED);
			Drawable icon = packageManager.getApplicationIcon(appInfo);
			
			if (icon != null) {
				wrapper.getThumnailImage().setImageDrawable(icon);
				rowModel.icon = icon;
			}
		} catch (NameNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	private void getInstalledAppList(final ArrayList<InstalledAppRowModel> installedAppList/*, final int type*/) {
		new Thread(new Runnable() {
			@Override
			public void run() {
				mIsLoading = true;
				
				PackageManager packageManager = getPackageManager();
				Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
				mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

				List<ResolveInfo> resolveInfos= packageManager.queryIntentActivities(mainIntent, 0);
				Collections.sort(resolveInfos, new ResolveInfo.DisplayNameComparator(packageManager));

				for(ResolveInfo info : resolveInfos) {
				     ApplicationInfo appInfo = info.activityInfo.applicationInfo;
				     mInstalledAppList.add(new InstalledAppRowModel(packageManager.getApplicationIcon(appInfo), String.valueOf(packageManager.getApplicationLabel(appInfo)), appInfo.packageName));
				}
				
				Collections.sort(installedAppList);
				
//				mHandler.sendEmptyMessage(type);
				
				mIsLoading = false;
			}
		}).start();
	}
	
	public class InstalledAppListAdapter extends ArrayAdapter<InstalledAppRowModel> {

		private Activity _activity;

		public InstalledAppListAdapter(Activity context, ArrayList<InstalledAppRowModel> list) {
			super(context, R.layout.list_view_installed_app_item, list);
			this._activity = context;
		}

		@Override
		public View getView(final int position, View convertView, ViewGroup parent) {
			View row = convertView;
			InstalledAppWrapper wrapper = null;
			InstalledAppRowModel model = mInstalledAppList.get(position);
			
			if (row == null) {
				LayoutInflater inflater = _activity.getLayoutInflater();
				row = inflater.inflate(R.layout.list_view_installed_app_item, null);
				wrapper = new InstalledAppWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (InstalledAppWrapper) row.getTag();
			}
			
			if (model.icon != null) {
				try {
					wrapper.getIcon().setImageDrawable(model.icon);
				} catch (OutOfMemoryError e) {
				}
			}
			
			wrapper.getTitle().setText(model.title);
			wrapper.getPackageName().setText(model.packageName);
			
			return row;
		}
	}
	
	class InstalledAppRowModel implements Comparable<Object> {
		Drawable icon;
		String title;
		String packageName;
		
		public InstalledAppRowModel(Drawable icon, String title, String packageName) {
			this.icon = icon;
			this.title = title;
			this.packageName = packageName;
		}
		
		public int compareTo(Object another) {
			String name1 = "";
			String name2 = "";
			if (this.title != null) name1 = this.title;
			if (((InstalledAppRowModel)another).title != null) name2 = ((InstalledAppRowModel)another).title;
			return name1.compareToIgnoreCase(name2);
		}
	}

	class InstalledAppWrapper {
		View base;
		ImageView icon;
		TextView title;
		TextView pacakgeName;
		
		InstalledAppWrapper(View base) {
			this.base = base;
		}
		
		ImageView getIcon() {
			if (icon == null) {
				icon=(ImageView)base.findViewById(R.id.icon);
			}
			
			return icon;
		}
		
		TextView getTitle() {
			if (title == null) {
				title = (TextView)base.findViewById(R.id.appName);
			}		
			return title;
		}
		
		TextView getPackageName() {
			if (pacakgeName == null) {
				pacakgeName = (TextView)base.findViewById(R.id.packageName);
			}		
			return pacakgeName;
		}
	}

	private void showEmptyView() {
		if (mListView.getAdapter().getCount() > 0) {
			mEmptyView.setVisibility(View.GONE);
		} else {
			mEmptyView.setVisibility(View.VISIBLE);
		}
	}
}
