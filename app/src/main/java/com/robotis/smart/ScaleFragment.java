package com.robotis.smart;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.app.Fragment;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import android.widget.Toast;

import com.robotis.smart.util.MidiMaker;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public final class ScaleFragment extends Fragment {
    private static final String KEY_CONTENT = "TestFragment:Content";
    public static String[] CONTENT;
    
	private ArrayList<TextRowModel> mTextList;
	private int mClickedLineNo = -1;
	private TextViewAdapter mAdapter;
	
	private TextView mEmptyView;
	
	private SharedPreferences mPref;
	private MediaPlayer mMediaPlayer;
	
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
			wrapper.getItemNo().setTag(-1);
			wrapper.getItemNo().setTextColor(rowModel.color);
			wrapper.getItemNo().setOnClickListener(this);
			
			wrapper.getText().setText(rowModel.text);
			wrapper.getText().setTag(position);
			wrapper.getText().setTextColor(rowModel.color);
			wrapper.getText().setOnClickListener(this);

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
			
			if (mClickedLineNo < 0) {
				Toast.makeText(getActivity(), getActivity().getString(R.string.can_not_edit_item), Toast.LENGTH_SHORT).show();
			} else {
				if (mContent.equals(CONTENT[0])) {//�Ǳ�
					for (TextRowModel rowModel : mTextList) {
						rowModel.color = Color.LTGRAY;
					}
					mPref.edit().putInt(getActivity().getString(R.string.musical_instrument), mClickedLineNo).commit();
					
					mTextList.get(mClickedLineNo).color = Color.YELLOW;
					notifyDataSetChanged();
		    	} else {//����
		    		try {
		    	        // create temp file that will hold byte array
		    	        File tempMp3 = File.createTempFile("tmp", "mid", getActivity().getCacheDir());
		    	        tempMp3.deleteOnExit();
		    	        FileOutputStream fos = new FileOutputStream(tempMp3);
		    	        fos.write(MidiMaker.createMidiByte(mPref.getInt(getActivity().getString(R.string.musical_instrument), 0) + 1, mPref.getInt(getActivity().getString(R.string.octave_scale), 3), mClickedLineNo + 1));
		    	        fos.close();
		    	        
//		    	        Log.i("ROBOTIS", "" + mPref.getInt(getActivity().getString(R.string.musical_instrument), 0) + "/" + mPref.getInt(getActivity().getString(R.string.octave_scale), 3) + "/" + mClickedLineNo);

		    	        // Tried reusing instance of media player
		    	        // but that resulted in system crashes...  
//		    	        MediaPlayer mediaPlayer = new MediaPlayer();

		    	        // Tried passing path directly, but kept getting 
		    	        // "Prepare failed.: status=0x1"
		    	        // so using file descriptor instead
		    	        FileInputStream fis = new FileInputStream(tempMp3);
		    	        mMediaPlayer.reset();
		    	        mMediaPlayer.setDataSource(fis.getFD());

		    	        mMediaPlayer.prepare();
		    	        mMediaPlayer.start();
		    	    } catch (IOException ex) {
		    	        ex.printStackTrace();
		    	    }
		    	}
			}
		}
	}

    public static ScaleFragment newInstance(String content) {
        ScaleFragment fragment = new ScaleFragment();
        fragment.mContent = content;

        return fragment;
    }

    private String mContent = "???";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mMediaPlayer = new MediaPlayer();
        mPref = PreferenceManager.getDefaultSharedPreferences(getActivity());

        if ((savedInstanceState != null) && savedInstanceState.containsKey(KEY_CONTENT)) {
            mContent = savedInstanceState.getString(KEY_CONTENT);
        }
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    	mAdapter = new TextViewAdapter(getActivity());
    	mTextList = new ArrayList<TextRowModel>();
    	
    	initList();

    	LinearLayout layout = new LinearLayout(getActivity());
    	layout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
    	layout.setOrientation(LinearLayout.VERTICAL);
		layout.setBackgroundColor(Color.BLACK);

    	if (mContent.equals(CONTENT[1])) {
	    	final TextView curValue = new TextView(getActivity());
			curValue.setText(String.format(getString(R.string.octave_description), mPref.getInt(getActivity().getString(R.string.octave_scale), 3)));
			curValue.setGravity(Gravity.CENTER);
			curValue.setPadding(0, 20, 0, 0);
			curValue.setTextColor(Color.WHITE);
			
			final SeekBar seekbar = new SeekBar(getActivity());
			seekbar.setProgress(mPref.getInt(getActivity().getString(R.string.octave_scale), 3));
			seekbar.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
			seekbar.setMax(MidiMaker.OCTAVE_COUNT);
			seekbar.setPadding(20, 0, 20, 20);
			seekbar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
				@Override
				public void onStopTrackingTouch(SeekBar seekBar) {
				}
				
				@Override
				public void onStartTrackingTouch(SeekBar seekBar) {
				}
				
				@Override
				public void onProgressChanged(SeekBar seekBar, int progress,
                                              boolean fromUser) {
					curValue.setText(String.format(getString(R.string.octave_description), progress));
					mPref.edit().putInt(getActivity().getString(R.string.octave_scale), progress).commit();
				}
			});
			
			LayoutParams params = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
			params.weight = 1;
			
			layout.addView(curValue);
			layout.addView(seekbar);
    	}
    	
    	LinearLayout listLayout = (LinearLayout) inflater.inflate(R.layout.list_view_no_toolbar, null);
//    	ListView listView = (ListView) listLayout.findViewById(android.R.id.list);
		ListView listView = (ListView) listLayout.findViewById(R.id.listview);
    	listView.setAdapter(mAdapter);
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
    
    public void initList() {
    	if (mContent.equals(CONTENT[0])) {
    		int selectedMusicalInstruemntItemNo = mPref.getInt(getActivity().getString(R.string.musical_instrument), 0);
    		
    		String[] instruments = getResources().getStringArray(R.array.musical_instrument);
    		for (int index = 0; index < instruments.length; index++) {
    			mTextList.add(new TextRowModel(index, index + 1, instruments[index], null, null));
    			if (index == selectedMusicalInstruemntItemNo) {
    				mTextList.get(index).color = Color.YELLOW;
    			}
    		}
    	} else {
    		for (int index = 0; index < MidiMaker.PITCHES_DES.length; index++) {
    			mTextList.add(new TextRowModel(index, index + 1, MidiMaker.PITCHES_DES[index], null, null));
    		}
    	}
	}
}
