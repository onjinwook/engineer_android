package com.robotis.smart;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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

import java.util.ArrayList;
import java.util.Collections;

public class ActionPickAudioActivity extends AppCompatActivity {
	private ArrayList<AudioRowModel> mAudioList;
	ListView mListView;
	
	MediaPlayer mPlayer;
	int oldPlayposition = -1;

	private class AudioViewAdapter extends BaseAdapter implements OnClickListener {
		private LayoutInflater mInflater;

		public AudioViewAdapter(Context context) {
			mInflater = (LayoutInflater) context
					.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		public int getCount() {
			return mAudioList.size();
		}

		public Object getItem(int position) {
			return position;
		}

		public long getItemId(int position) {
			return position;
		}

		public View getView(final int position, View convertView, ViewGroup parent) {
			View row = convertView;
			AudioRowWrapper wrapper = null;

			if (row == null) {
				row = (LinearLayout) mInflater.inflate(
						R.layout.list_view_audio_item, parent, false);
				wrapper = new AudioRowWrapper(row);
				row.setTag(wrapper);
			} else {
				wrapper = (AudioRowWrapper) row.getTag();
			}

			AudioRowModel rowModel = mAudioList.get(position);
			wrapper.getThumnailImage().setOnClickListener(this);
			wrapper.getThumnailImage().setTag(position);
			if (rowModel.isPlaying) {
				wrapper.getThumnailImage().setImageResource(R.drawable.ic_media_pause);	
			} else {
				wrapper.getThumnailImage().setImageResource(R.drawable.ic_media_play);
			}
			wrapper.getTitle().setText(rowModel.title);
			wrapper.getFileName().setText(rowModel.fileName);

			return row;
		}

		@Override
		public void onClick(View v) {
			int playPosition = Integer.parseInt(v.getTag().toString());
			try {
				if (playPosition == oldPlayposition) {
					mAudioList.get(playPosition).isPlaying = false;
					mPlayer.reset();
					
					oldPlayposition = -1;
				} else {
					if (oldPlayposition >= 0) {
						mAudioList.get(oldPlayposition).isPlaying = false;
					}
					mAudioList.get(playPosition).isPlaying = true;
					
					mPlayer.reset();
					mPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
					mPlayer.setDataSource(mAudioList.get(playPosition).path);
					mPlayer.prepare();
					mPlayer.start();
					
					oldPlayposition = playPosition;
				}
				((AudioViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
			} catch (Exception e) {
				if (oldPlayposition >= 0) {
					mAudioList.get(oldPlayposition).isPlaying = false;
				}
				mAudioList.get(playPosition).isPlaying = false;
				
				((AudioViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				e.printStackTrace();
			}
		}
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.preview_empty);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mListView = new ListView(getApplicationContext());
		mListView.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
		LinearLayout rootLayout = (LinearLayout) findViewById(R.id.root);
		rootLayout.addView(mListView);

		mPlayer = new MediaPlayer();
		mPlayer.setOnCompletionListener(new OnCompletionListener() {
			@Override
			public void onCompletion(MediaPlayer mp) {
				mAudioList.get(oldPlayposition).isPlaying = false;
				((AudioViewAdapter) mListView.getAdapter()).notifyDataSetChanged();
				
				oldPlayposition = -1;
			}
		});
		
		mAudioList = new ArrayList<AudioRowModel>();
		Uri uri = null;
		
		if (getIntent() == null) {
			uri = MediaStore.Audio.Media.INTERNAL_CONTENT_URI;
		} else {
			try {
				uri = Uri.parse(getIntent().getStringExtra("uri"));
			} catch (Exception e) {
				uri = MediaStore.Audio.Media.INTERNAL_CONTENT_URI;
			}
		}
		
		initList(uri);

		mListView.setAdapter(new AudioViewAdapter(this));
		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
				Intent intent = new Intent();
				intent.putExtra(MediaStore.Audio.Media.DATA, mAudioList.get(position).path);
				intent.putExtra(MediaStore.Audio.Media.TITLE, mAudioList.get(position).title);
				intent.putExtra(MediaStore.Audio.Media.DISPLAY_NAME, mAudioList.get(position).fileName);
				intent.putExtra(MediaStore.Audio.Media.MIME_TYPE, mAudioList.get(position).mimeType);

				setResult(RESULT_OK, intent);

				finish();
			}
		});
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
	protected void onDestroy() {
		super.onDestroy();
		if (mPlayer != null) mPlayer.release();
	}

	private void initList(Uri uri) {
		String prevTitle = "";
		String prevFileName = "";
		
		String[] projection = new String[] {
                MediaStore.Audio.Media.DATA, //path
                MediaStore.Audio.Media.TITLE, // title
                MediaStore.Audio.Media.DISPLAY_NAME, // fileName
                MediaStore.Audio.Media.MIME_TYPE, // mimeType
        };
		
		String orderby = MediaStore.Audio.Media.DISPLAY_NAME + ", " + MediaStore.Audio.Media.TITLE + " DESC";
		
		Cursor cursor = managedQuery(uri, projection, null, null, orderby);
		if (cursor != null) {
			while (cursor.moveToNext()) {
				if (prevTitle.equalsIgnoreCase(cursor.getString(1)) && prevFileName.equalsIgnoreCase(cursor.getString(2))) {
					// do nothing
				} else {
					mAudioList.add(new AudioRowModel(cursor.getString(0), cursor.getString(1), cursor.getString(2), cursor.getString(3)));
				}
				
				prevTitle = cursor.getString(1);
				prevFileName = cursor.getString(2);
			}
			cursor.close();
		}
		
		Collections.sort(mAudioList);
	}
}
