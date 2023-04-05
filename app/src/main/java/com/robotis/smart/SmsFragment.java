package com.robotis.smart;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.quickaction.QuickAction;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.util.Utils;

import java.util.ArrayList;
import java.util.Collections;

import static android.R.attr.type;
import static com.robotis.smart.R.string.select_new_item_no;

public final class SmsFragment extends Fragment {
    private static final String KEY_CONTENT = "TestFragment:Content";
    public static String[] CONTENT;
    
	private ArrayList<TextRowModel> mTextList;
	private TextViewAdapter mAdapter;

	private int mClickedLineNo = -1;
	
	private String mTableName;
	private String mColumnId;
	private String mColumnItemNo;
	private String mColumnValue;
	private String mColumnType;
	private String mColumnEtc;
	
	private TextView mEmptyView;
	
	private class TextViewAdapter extends BaseAdapter implements OnClickListener {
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
			
			wrapper.getText().setText(rowModel.text);
			wrapper.getText().setTextColor(rowModel.color);

			return row;
		}

		@Override
		public void notifyDataSetChanged() {
			super.notifyDataSetChanged();
			if (isEmpty())
				mEmptyView.setVisibility(View.VISIBLE);
			else 
				mEmptyView.setVisibility(View.GONE);
		}

		@Override
		public void onClick(View v) {
			mClickedLineNo = Integer.parseInt(v.getTag().toString());
			showItemMenu();
		}
	}

    public static SmsFragment newInstance(String content) {
        SmsFragment fragment = new SmsFragment();
        fragment.mContent = content;

        return fragment;
    }

    private String mContent = "???";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if ((savedInstanceState != null) && savedInstanceState.containsKey(KEY_CONTENT)) {
            mContent = savedInstanceState.getString(KEY_CONTENT);
        }
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    	mAdapter = new TextViewAdapter(getActivity());
    	mTextList = new ArrayList<TextRowModel>();
    	
    	if (mContent.equals(CONTENT[0])) {
    		mTableName = DB.PhoneTable.TABLE_NAME;
        	mColumnId = DB.PhoneTable._ID;
        	mColumnItemNo = DB.PhoneTable.ITEM_NO;
        	mColumnValue = DB.PhoneTable.PHONE_NO;
        	mColumnType = DB.PhoneTable.TYPE;
        	mColumnEtc = DB.PhoneTable.ETC;
    	} else {
    		mTableName = DB.TextTable.TABLE_NAME;
        	mColumnId = DB.TextTable._ID;
        	mColumnItemNo = DB.TextTable.ITEM_NO;
        	mColumnValue = DB.TextTable.TEXT;
        	mColumnType = DB.TextTable.TYPE;
        	mColumnEtc = DB.TextTable.ETC;
    	}
    	
    	initList();
    	Collections.sort(mTextList);

    	LinearLayout layout = new LinearLayout(getActivity());
    	layout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
		layout.setBackgroundColor(Color.BLACK);
    	
    	OnItemClickListener itemClickListener = new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
                                    long arg3) {
				Toast.makeText(getActivity(), getString(R.string.sms_description), Toast.LENGTH_SHORT).show();
			}
		};
    	
    	LinearLayout listLayout = (LinearLayout) inflater.inflate(R.layout.list_view_no_toolbar, null);
    	ListView listView = (ListView) listLayout.findViewById(R.id.listview);
    	listView.setAdapter(mAdapter);
    	listView.setOnItemClickListener(itemClickListener);
    	
    	mEmptyView = (TextView) listLayout.findViewById(android.R.id.empty);
    	if (mTextList.size() > 0) mEmptyView.setVisibility(View.GONE);
    	
    	layout.addView(listLayout);
    	
    	return layout;
    }
    
    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CONTENT, mContent);
    }

    private void showItemMenu() {
		final String[] items = new String[] {getString(R.string.change_item_no), getString(R.string.replace_item), getString(R.string.delete_item)};

		final ListView listView = new ListView(getActivity().getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getActivity().getApplicationContext(), R.layout.simple_list_item_1, items));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(getActivity())
				.setTitle("[" + mTextList.get(mClickedLineNo).itemNo + "] " + mTextList.get(mClickedLineNo).text)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//				Toast.makeText(getActivity(), items[i], Toast.LENGTH_SHORT).show();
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
			String language = ApplicationROBOTIS.isUserProject(getActivity().getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getActivity().getApplicationContext());
			DBHelper dbHelper = new DBHelper(getActivity().getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getReadableDB();
			String selection = null;
			String sortOrder = mColumnItemNo + " ASC";
			SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
			queryBuilder.setTables(mTableName);
			Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
					null, null, null, sortOrder);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					mTextList.add(new TextRowModel(cursor.getInt(cursor
							.getColumnIndex(mColumnId)), cursor
							.getInt(cursor.getColumnIndex(mColumnItemNo)),
							cursor.getString(cursor
									.getColumnIndex(mColumnValue)),
							cursor.getString(cursor
									.getColumnIndex(mColumnType)), cursor
									.getString(cursor
											.getColumnIndex(mColumnEtc))));
				}
				cursor.close();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getActivity().getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			getActivity().finish();
		}
	}
    
    public int size() {
    	return (mTextList != null) ? mTextList.size() : 0;
    }
    
    public TextRowModel getTextRowModel(int index) {
    	return mTextList.get(index);
    }
    
	public int getItemNo() {
		int itemNo = 1;
		if (mTextList.size() > 0) {
			itemNo = mTextList.get(mTextList.size() - 1).itemNo + 1;
		}

		// 200 �̻� ���� ����ó�� (200 �� ���̿� �� ������ ���� ��� �װ��� ����)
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
	
	public void notifyDataSetChanged() {
		mAdapter.notifyDataSetChanged();
	}
	
	public void insertItem(ContentValues values) {
		try {
			int itemNo = values.getAsInteger(mColumnItemNo);
			String text = values.getAsString(mColumnValue);

			String language = ApplicationROBOTIS.isUserProject(getActivity().getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getActivity().getApplicationContext());
			DBHelper dbHelper = new DBHelper(getActivity().getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			long rowId = db.insert(mTableName, null, values);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId >= 0) {
				mTextList.add(new TextRowModel((int) rowId, itemNo, text,
						null, null));
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
				mAdapter.notifyDataSetChanged();
				
				Toast.makeText(getActivity(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getActivity(),
						getString(R.string.item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getActivity().getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			getActivity().finish();
		}
	}
	
	public void changeItemNo(int index, ContentValues values) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getActivity().getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getActivity().getApplicationContext());
			DBHelper dbHelper = new DBHelper(getActivity().getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = mColumnId + "=" + mTextList.get(index).id;
			long rowId = db.update(mTableName, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.get(index).itemNo = Integer.parseInt(values.get(mColumnItemNo).toString());
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
				mAdapter.notifyDataSetChanged();
				
				Toast.makeText(getActivity(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getActivity(),
						getString(R.string.item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getActivity().getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			getActivity().finish();
		}
	}
	
	public void replaceItem(int index, ContentValues values) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getActivity().getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getActivity().getApplicationContext());
			DBHelper dbHelper = new DBHelper(getActivity().getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = mColumnId + "=" + mTextList.get(index).id;
			long rowId = db.update(mTableName, values, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.get(index).text = values.get(mColumnValue).toString();
				
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
				mAdapter.notifyDataSetChanged();
				
				Toast.makeText(getActivity(),
						getString(R.string.item_added), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getActivity(),
						getString(R.string.item_isnt_added),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getActivity().getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			getActivity().finish();
		}
	}
	
	public void deleteItem(int index) {
		try {
			String language = ApplicationROBOTIS.isUserProject(getActivity().getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getActivity().getApplicationContext());
			DBHelper dbHelper = new DBHelper(getActivity().getApplicationContext(), language);
			SQLiteDatabase db = dbHelper.getWritableDB();
			db.beginTransaction();
			String whereClause = mColumnId + "=" + mTextList.get(index).id;
			long rowId = db.delete(mTableName, whereClause, null);
			db.setTransactionSuccessful();
			db.endTransaction();
			if (rowId > 0) {
				mTextList.remove(index);
				// list sorting
				Collections.sort(mTextList);
				// update list on screen
				mAdapter.notifyDataSetChanged();
				
				Toast.makeText(getActivity(),
						getString(R.string.item_deleted), Toast.LENGTH_SHORT)
						.show();
			} else {
				Toast.makeText(getActivity(),
						getString(R.string.item_isnt_deleted),
						Toast.LENGTH_SHORT).show();
			}
			db.close();
		} catch (Exception e) {
			Toast.makeText(getActivity().getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
			getActivity().finish();
		}
	}
	
	public void dialogItemNo(ArrayList<String> itemNoList,
                                    final String[] items) {
		final ListView listView = new ListView(getActivity().getApplicationContext());
		listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
//        listView.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items));
		listView.setAdapter(new ArrayAdapter<String>(getActivity(), R.layout.simple_list_item_single_choice, items));
		listView.setItemChecked(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)), true);
//		listView.setSelection(itemNoList.indexOf(Integer.toString(mTextList.get(mClickedLineNo).itemNo)));

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(getActivity())
				.setTitle(getActivity().getTitle())
				.setDescription(select_new_item_no)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				Toast.makeText(getActivity(), items[i], Toast.LENGTH_SHORT).show();
				ContentValues values = new ContentValues();
				values.put(mColumnItemNo, items[i]);
				changeItemNo(mClickedLineNo, values);
				dialog.dismiss();
			}
		});
	}
	
	public void dialogText(final String oldText) {
		LayoutInflater inflater = getActivity().getLayoutInflater();
		View view = inflater.inflate(R.layout.dialog_single_edittext, null);

		Point size = new Point();
		getActivity().getWindowManager().getDefaultDisplay().getSize(size);

		final EditText editText = (EditText) view.findViewById(R.id.text);
		editText.setWidth(size.x);

		if (mContent.equals(CONTENT[0])) {
			editText.setInputType(InputType.TYPE_CLASS_PHONE);
		}
		if (oldText != null) {
			editText.setText(oldText);
			editText.setSelection(oldText.length());
		}

		String description = "";
		if (type == QuickAction.ID_ADD_ITEM_PHONE) {
			description = getString(R.string.add_phone_item);
			editText.setInputType(InputType.TYPE_CLASS_PHONE);
		} else {
			description = getString(R.string.add_text_item);
		}

		new MaterialStyledDialog.Builder(getActivity())
				.setTitle(getActivity().getTitle())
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
							ContentValues values = new ContentValues();
							if (oldText != null) {
								values.put(mColumnValue, text.toString());
								replaceItem(mClickedLineNo, values);
							} else {
								int itemNo = getItemNo();

								values.put(mColumnItemNo, itemNo);
								values.put(mColumnValue, text.toString());
								insertItem(values);
							}
						}
					}
				}).show();
	}
}
