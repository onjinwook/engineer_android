package com.robotis.smart;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.Utils;

import java.util.ArrayList;
import java.util.Collections;

import static com.robotis.smart.R.string.select_new_item_no;

public class UserDataListActivity extends AppCompatActivity {
	Activity mActivity;

	ListView mListView;
	TextView mEmptyView;
	ArrayList<TextRowModel> mTextList;

	int mClickedLineNo = -1;

	class TextViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;
		
		public TextViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mTextList.size();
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
						R.layout.list_view_text_item, parent, false);
				wrapper = new TextRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (TextRowWrapper) row.getTag();
			}

			TextRowModel rowModel = mTextList.get(position);
			wrapper.getItemNo().setText(Integer.toString(rowModel.itemNo));
			wrapper.getItemNo().setTag(position);
			wrapper.getItemNo().setOnClickListener(this);
			wrapper.getItemNo().setTextColor(rowModel.color);
			
			wrapper.getText().setText(rowModel.text);
			wrapper.getText().setTextColor(rowModel.color);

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

		mTextList = new ArrayList<TextRowModel>();
		mListView = (ListView) findViewById(R.id.listview);
		mEmptyView = (TextView) findViewById(android.R.id.empty);
		mListView.setAdapter(new TextViewAdapter(this));
		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
//				Intent intent = new Intent(getApplicationContext(), PreViewActivity.class);
//				intent.putExtra("type", "text");
//				intent.putExtra("text", mTextList.get(position).text);
//				startActivity(intent);
			}
		});

		mActivity = this;

		showEmptyView();
		mEmptyView.setVisibility(View.GONE);
		Toast.makeText(getApplicationContext(), R.string.loading_list, Toast.LENGTH_SHORT).show();

		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				initList();
				Collections.sort(mTextList);
			}
		}, 100);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
//		getMenuInflater().inflate(item, menu);
//		menu.add(0, R.string.add_item, 0, R.string.add_item);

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
			case R.string.add_item:
				int itemNo = getItemNo();
				if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_cant_add),
							Toast.LENGTH_SHORT).show();
					return false;
				}

				dialogText(null);
				break;
		}

		return super.onOptionsItemSelected(item);
	}

	private void showItemMenu() {
//		final String[] items = new String[] {getString(R.string.change_item_no), getString(R.string.replace_item), getString(R.string.delete_item)};
		final String[] items = new String[] {getString(R.string.replace_item)};

		final ListView listView = new ListView(getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, items));
//		listView.setDivider(new ColorDrawable(R.color.home_activity_divider));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(UserDataListActivity.this)
				.setTitle("[" + mTextList.get(mClickedLineNo).itemNo + "] " + mTextList.get(mClickedLineNo).text)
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

					for (int index = 0; index < mTextList.size(); index++) {
						if (index != mClickedLineNo) {
							int located = itemNoList.indexOf(Integer.toString(mTextList.get(index).itemNo));
							if (located >= 0) {
								itemNoList.remove(located);
							}
						}
					}

					final String[] items = new String[itemNoList.size()];
					itemNoList.toArray(items);

					dialogItemNo(itemNoList, items);
				} else if (items[i].equals(getString(R.string.replace_item))) {
					dialogText(mTextList.get(mClickedLineNo).text);
				} else if (items[i].equals(getString(R.string.delete_item))) {
					deleteItem(mClickedLineNo);
				}
				dialog.dismiss();
			}
		});
	}

	public void initList() {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String selection = null;
			String sortOrder = DB.UserDataTable.ITEM_NO + " ASC";
			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(DB.UserDataTable.TABLE_NAME);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					mTextList.add(new TextRowModel(cursor.getInt(cursor
							.getColumnIndex(DB.UserDataTable._ID)), cursor
							.getInt(cursor.getColumnIndex(DB.UserDataTable.ITEM_NO)),
							cursor.getString(cursor
									.getColumnIndex(DB.UserDataTable.TEXT)),
							cursor.getString(cursor
									.getColumnIndex(DB.UserDataTable.TYPE)), cursor
									.getString(cursor
											.getColumnIndex(DB.UserDataTable.ETC))));
				}
				cursor.close();
			}
			db.close();

			Log.e("ROBOTIS", "### Loading.. DB. end. " + mTextList.size());

			for (int i = mTextList.size(); i < ControlTable.MAX_CUSTOM_NUMBER; i++) {
				Log.e("ROBOTIS", "### adding.. DB. " + i);
				ContentValues values = new ContentValues();
				int itemNo = getItemNo();

				values.put(DB.UserDataTable.ITEM_NO, itemNo);
				values.put(DB.UserDataTable.TEXT, "0");
				insertItem(values, false);
			}
		} catch (Exception e) {
			Log.e("ROBOTIS", "### 01 : " + e.toString());
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}

		((BaseAdapter) mListView.getAdapter()).notifyDataSetChanged();
	}
	
	public void insertItem(ContentValues values, boolean showToast) {
		try {
			int itemNo = values.getAsInteger(DB.UserDataTable.ITEM_NO);
			String text = values.getAsString(DB.UserDataTable.TEXT);

			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			long rowId = db.insert(DB.UserDataTable.TABLE_NAME, null, values);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId >= 0) {
				mTextList.add(new TextRowModel((int) rowId, itemNo, text, null, null));
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
//				((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				((BaseAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();

				if (showToast) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_added), Toast.LENGTH_SHORT)
							.show();
				}
			} else {
				if (showToast) {
					Toast.makeText(getApplicationContext(),
							getString(R.string.item_isnt_added),
							Toast.LENGTH_SHORT).show();
				}
			}
			db.close();
		} catch (Exception e) {
			Log.e("ROBOTIS", "02 : " + e.toString());
			if (showToast) {
				Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			}

			finish();
		}
	}
	
	public void changeItemNo(int index, ContentValues values) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
			DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = DB.UserDataTable._ID + "=" + mTextList.get(index).id;
			long rowId = db.update(DB.UserDataTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.get(index).itemNo = Integer.parseInt(values.get(DB.UserDataTable.ITEM_NO).toString());
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
//				((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				((BaseAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();
				
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_changed), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Log.e("ROBOTIS", "03 : " + e.toString());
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
			String whereClause = DB.UserDataTable._ID + "=" + mTextList.get(index).id;
			long rowId = db.update(DB.UserDataTable.TABLE_NAME, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.get(index).text = values.get(DB.UserDataTable.TEXT).toString();
				if (values.get(DB.UserDataTable.ETC) != null) {
					mTextList.get(index).etc = values.get(DB.UserDataTable.ETC).toString();
				}
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
//				((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				((BaseAdapter) mListView.getAdapter()).notifyDataSetChanged();
				showEmptyView();

				Toast.makeText(getApplicationContext(),
						getString(R.string.item_changed), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getApplicationContext(),
						getString(R.string.item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Log.e("ROBOTIS", "04 : " + e.toString());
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
			String whereClause = DB.UserDataTable._ID + "=" + mTextList.get(index).id;
			long rowId = db.delete(DB.UserDataTable.TABLE_NAME, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.remove(index);
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
//				((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				((BaseAdapter) mListView.getAdapter()).notifyDataSetChanged();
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
			Log.e("ROBOTIS", "05 : " + e.toString());
			Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			finish();
		}
	}
	
	public int getItemNo() {
		int itemNo = 1;
		if (mTextList.size() > 0) {
			itemNo = mTextList.get(mTextList.size() - 1).itemNo + 1;
		}

		// 200 占싱삼옙 占쏙옙占쏙옙 占쏙옙占쏙옙처占쏙옙 (200 占쏙옙 占쏙옙占싱울옙 占쏙옙 占쏙옙占쏙옙占쏙옙 占쏙옙占쏙옙 占쏙옙占� 占쌓곤옙占쏙옙 占쏙옙占쏙옙)
		if (itemNo > ControlTable.MAX_CUSTOM_NUMBER) {
			if (mTextList.size() < ControlTable.MAX_CUSTOM_NUMBER) {
				itemNo = 1;
			}
			
			for (int index = 0; index < mTextList.size(); index++) {
				if (mTextList.get(index).itemNo == index + 1) {
					itemNo = mTextList.get(index).itemNo + 1;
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
		listView.setItemChecked(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)), true);
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);
//		listView.setSelection(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)));

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(UserDataListActivity.this)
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
				values.put(DB.UserDataTable.ITEM_NO, items[i]);
				changeItemNo(mClickedLineNo, values);

				dialog.dismiss();
			}
		});
	}
	
	public void dialogText(final String oldText) {
		final EditText editText = new EditText(getApplicationContext());
		editText.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {

			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {

			}

			@Override
			public void afterTextChanged(Editable s) {
				if (s.length() > 0) {
					try {
						int userData = Integer.parseInt(s.toString());
						if (userData < 0) {
							editText.setText("0");
							editText.setSelection("0".length());
						} else if (userData > 255) {
							editText.setText("255");
							editText.setSelection("255".length());
						}
					} catch (NumberFormatException e) {
						e.printStackTrace();
						editText.setText("");
					}
				}
			}
		});
		editText.setTextColor(Color.BLACK);
		editText.setInputType(InputType.TYPE_CLASS_NUMBER);
		if (oldText != null) {
			editText.setText(oldText);
			editText.setSelection(oldText.length());
		}

		String description = getString(R.string.add_user_data_item);

		MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(UserDataListActivity.this)
			.setTitle(getTitle())
			.setDescription(description)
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
						ContentValues values = new ContentValues();
						if (oldText != null) {
							values.put(DB.UserDataTable.TEXT, text.toString());
							replaceItem(mClickedLineNo, values);
						} else {
							int itemNo = getItemNo();

							values.put(DB.UserDataTable.ITEM_NO, itemNo);
							values.put(DB.UserDataTable.TEXT, text.toString());
							insertItem(values, true);
						}
					}
				}
			}).show();
	}
	
	public ArrayList<TextRowModel> getList() {
		return mTextList;
	}
	
	private void showEmptyView() {
		if (mListView.getAdapter().getCount() > 0) {
			mEmptyView.setVisibility(View.GONE);
		} else {
			mEmptyView.setVisibility(View.VISIBLE);
		}
	}
}
