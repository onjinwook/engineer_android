package com.robotis.smart;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.TextView;

import com.robotis.viewpagerindicator.TabPageIndicator;

import java.util.ArrayList;

public class MusicalInstrumentListActivity extends AppCompatActivity {
	
	private MusicalInstrumentAdapter mAdapter;
	
	class MusicalInstrumentAdapter extends FragmentPagerAdapter {
    	
    	ArrayList<ScaleFragment> list = new ArrayList<ScaleFragment>();
    	
        public MusicalInstrumentAdapter(FragmentManager fm) {
            super(fm);
            ScaleFragment.CONTENT = new String[] { getString(R.string.musical_instrument), getString(R.string.octave_scale) };
        }

        @Override
        public Fragment getItem(int position) {
        	ScaleFragment scaleFragment = ScaleFragment.newInstance(ScaleFragment.CONTENT[position % ScaleFragment.CONTENT.length]);
        	list.add(scaleFragment);
            return scaleFragment;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return ScaleFragment.CONTENT[position % ScaleFragment.CONTENT.length].toUpperCase();
        }

        @Override
        public int getCount() {
          return ScaleFragment.CONTENT.length;
        }
        
        public ScaleFragment getScaleFragment(int position) {
        	return list.get(position);
        }
    }

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.list_view_fragment_item);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mAdapter = new MusicalInstrumentAdapter(getSupportFragmentManager());

        ViewPager pager = (ViewPager)findViewById(R.id.pager);
        pager.setAdapter(mAdapter);

        TabPageIndicator indicator = (TabPageIndicator)findViewById(R.id.indicator);
        indicator.setViewPager(pager);

		// ���� ǥ��
		if (PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean("musical_instrument_description", true)) {
			final TextView help = (TextView) findViewById(R.id.help);
			help.setText(getString(R.string.musical_instrument_description));
			help.setVisibility(View.VISIBLE);
			help.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					help.setVisibility(View.GONE);
					PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putBoolean("musical_instrument_description", false).commit();
				}
			});
		}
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
	}
}
