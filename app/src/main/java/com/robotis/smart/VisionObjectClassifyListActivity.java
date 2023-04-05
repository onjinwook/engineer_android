package com.robotis.smart;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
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

import com.robotis.sdk.connection.ApplicationROBOTIS;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

import static com.robotis.smart.CameraDataView.TF_OC_LABEL_FILE;

public class VisionObjectClassifyListActivity extends AppCompatActivity {

	Activity mAactivity;

	ListView mListView;
	TextView mEmptyView;
	private ArrayList<TextRowModel> mOblectClassifyList;

	private class ShapeViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public ShapeViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mOblectClassifyList.size();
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

			TextRowModel rowModel = mOblectClassifyList.get(position);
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
		
		mOblectClassifyList = new ArrayList<TextRowModel>();
		initList();

		mListView = (ListView) findViewById(R.id.listview);
		mEmptyView = (TextView) findViewById(android.R.id.empty);
		mListView.setAdapter(new ShapeViewAdapter(this));

		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				Intent intent = new Intent(getApplicationContext(), VisionObjectClassifyActivity.class);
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
		File modelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_MODEL);
		File labelFile = new File(((ApplicationROBOTIS) getApplicationContext()).DB_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).TF_OC_LABEL);

		if (modelFile.exists() && labelFile.exists()) {
			// 사용자 모델 사용
			try {
				boolean isBlocked = false;
				String line;
				int itemNo = 1;
				BufferedReader in = new BufferedReader(new FileReader(labelFile));
				while(in.ready()) {
					line = in.readLine();
					mOblectClassifyList.add(new TextRowModel(itemNo, itemNo, line, null, null));
					itemNo++;
				}
				in.close();
			} catch (Exception e) {
				throw new RuntimeException("Problem reading label file!" , e);
			}
		} else {
			// 기본 모델 사용
			String actualFilename = TF_OC_LABEL_FILE.split("file:///android_asset/")[1];
			InputStream is = null;

			String language = "";
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
				language = getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
			} else {
				language = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
			}

			try {
				is = getApplicationContext().getAssets().open(actualFilename + "-" + language);
			} catch (IOException e) {
				try {
					is = getApplicationContext().getAssets().open(actualFilename + "-" + "en");
				} catch (IOException e1) {
					e1.printStackTrace();
					try {
						is = getApplicationContext().getAssets().open(actualFilename);
					} catch (IOException e2) {
						e1.printStackTrace();
					}
				}
			}
			Log.i("ROBOTIS", "Reading labels from: " + actualFilename);
			BufferedReader br = null;
			try {
				String line;
				int itemNo = 1;
				br = new BufferedReader(new InputStreamReader(is));
				while ((line = br.readLine()) != null) {
					mOblectClassifyList.add(new TextRowModel(itemNo, itemNo, line, null, null));
					itemNo++;
				}
				br.close();
			} catch (IOException e) {
				throw new RuntimeException("Problem reading label file!" , e);
			}
		}
//		mOblectClassifyList.add(new TextRowModel(1, 1/*아이템넘버*/, "이름", "타입", "ETC"));
	}

	private void showEmptyView() {
		if (mListView.getAdapter().getCount() > 0) {
			mEmptyView.setVisibility(View.GONE);
		} else {
			mEmptyView.setVisibility(View.VISIBLE);
		}
	}
}
