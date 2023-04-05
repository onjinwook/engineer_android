package com.robotis.smart;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ShapeListActivity extends AppCompatActivity {
	
	public static String SHAPE_TYPE = "shape";
	public static String SHAPE_TYPE_CIRCLE = "circle";
	public static String SHAPE_TYPE_RECTANGLE = "rectangle";
	public static String SHAPE_TYPE_TRIANGLE = "triangle";
	public static String[] SHAPE_TYPE_ARRAY = new String[] {null, SHAPE_TYPE_CIRCLE, SHAPE_TYPE_RECTANGLE, SHAPE_TYPE_TRIANGLE};
	
	Activity mAactivity;

	private class ShapeRowModel {
		int itemNo;
		String text;
		String type;
		
		public ShapeRowModel(int itemNo, String text, String type) {
			super();
			this.itemNo = itemNo;
			this.text = text;
			this.type = type;
		}
	}

	ListView mListView;
	TextView mEmptyView;
	private ArrayList<ShapeRowModel> mShapeList;
	
	
	private class ShapeViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public ShapeViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mShapeList.size();
		}

		public Object getItem(int position) {
			return position;
		}

		public long getItemId(int position) {
			return position;
		}

		public View getView(final int position, View convertView, ViewGroup parent) {View row = convertView;
			MediaRowWrapper wrapper = null;
	
			if (row == null) {
				row = (LinearLayout) mInflater.inflate(
						R.layout.list_view_media_item, parent, false);
				wrapper = new MediaRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (MediaRowWrapper) row.getTag();
			}
	
			ShapeRowModel rowModel = mShapeList.get(position);
			wrapper.getItemNo().setText(Integer.toString(rowModel.itemNo));
			wrapper.getItemNo().setOnClickListener(this);
			wrapper.getThumnailImage().setVisibility(View.GONE);
			wrapper.getFileName().setText(rowModel.text);
	
			return row;
		}

		@Override
		public void onClick(View v) {
			Toast.makeText(getApplicationContext(), getString(R.string.can_not_edit_item), Toast.LENGTH_SHORT).show();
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
		
		mShapeList = new ArrayList<ShapeRowModel>();
		initList();

		mListView = (ListView) findViewById(R.id.listview);
		mEmptyView = (TextView) findViewById(android.R.id.empty);
		mListView.setAdapter(new ShapeViewAdapter(this));

		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				Intent intent = new Intent(getApplicationContext(), PreViewActivity.class);
				intent.putExtra("type", SHAPE_TYPE);
				intent.putExtra(SHAPE_TYPE, mShapeList.get(position).type);
				startActivity(intent);
			}
		});

		mAactivity = this;
		showEmptyView();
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
		}

		return super.onOptionsItemSelected(item);
	}
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
	}
	
	public void initList() {
		mShapeList.add(new ShapeRowModel(1, getString(R.string.shape_circle), SHAPE_TYPE_CIRCLE));
		mShapeList.add(new ShapeRowModel(2, getString(R.string.shape_rectangle), SHAPE_TYPE_RECTANGLE));
		mShapeList.add(new ShapeRowModel(3, getString(R.string.shape_triangle), SHAPE_TYPE_TRIANGLE));
	}

	private void showEmptyView() {
		if (mListView.getAdapter().getCount() > 0) {
			mEmptyView.setVisibility(View.GONE);
		} else {
			mEmptyView.setVisibility(View.VISIBLE);
		}
	}
}
