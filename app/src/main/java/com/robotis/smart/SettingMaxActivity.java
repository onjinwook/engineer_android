package com.robotis.smart;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.SparseBooleanArray;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.data.ProjectInfo;
import com.robotis.smart.util.CustomContentResolver;
import com.robotis.smart.util.CustomMediaScanner;
import com.robotis.smart.util.Utils;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.util.ArrayList;

//import static com.robotis.sdk.connection.ApplicationROBOTIS.SYSTEM_DIR;
import static com.robotis.smart.HomeActivity.getProjectInfos;
import static com.robotis.smart.R.string.setting_image_display_in_gallery;

public class SettingMaxActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String SETTING = "Setting";
    static final int DEFAULT_GESTURE_DISTANCE = 15;
    final int REQ_EXPLORER = 0;

    ArrayList<String> mProjectsToInit;
    CustomMediaScanner mCustomMediaScanner;
    Activity mActivity;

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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.setting);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);

        mActivity = this;

        findViewById(R.id.setting_bluetooth).setOnClickListener(this);
        findViewById(R.id.setting_init_example).setOnClickListener(this);
//        findViewById(R.id.setting_accessibility_service).setOnClickListener(this);
        findViewById(R.id.setting_gesture_distance).setOnClickListener(this);
        findViewById(R.id.setting_image_display_in_gallery).setOnClickListener(this);
        findViewById(R.id.setting_media_scan).setOnClickListener(this);

//        findViewById(R.id.setting_reference_3d_print).setOnClickListener(this);// kigate ENG2
//        findViewById(R.id.setting_reference_hw_upgrade).setOnClickListener(this);
////        findViewById(R.id.setting_max_lab_ar).setOnClickListener(this); // 사용하지 말 것. 라이센스 문제 발생 가능성.
//        findViewById(R.id.setting_max_lab_controller).setOnClickListener(this);

        ((TextView) findViewById(R.id.setting_version)).setText(getVersionName());

        if (getIntent() != null) {
            /*if (getString(R.string.setting_accessibility_service).equals(getIntent().getStringExtra(SETTING))) {
                openAccessibilityService();
            } else*/ if (getString(R.string.setting_gesture_distance).equals(getIntent().getStringExtra(SETTING))) {
                showGestureDistanceSettingDialog();
            } else if (getString(R.string.setting_bluetooth).equals(getIntent().getStringExtra(SETTING))) {
                openBTDeviceList();
            }
        }

        mProjectsToInit = new ArrayList<String>();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_EXPLORER && resultCode == RESULT_OK) {
            String path = data.getStringExtra(ExplorerActivity.RET_STRING_PATH);
            new CustomContentResolver().start(SettingMaxActivity.this, path);
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.setting_bluetooth: {
                openBTDeviceList();
                break;
            }
            case R.id.setting_init_example: {
                initExample();
                break;
            }
//            case R.id.setting_accessibility_service: {
//                openAccessibilityService();
//                break;
//            }
            case R.id.setting_gesture_distance: {
                showGestureDistanceSettingDialog();
                break;
            }
            case R.id.setting_image_display_in_gallery: {
                imageDisplayInGallery();
                break;
            }
            case R.id.setting_media_scan: {
                startActivityForResult(new Intent(this, ExplorerActivity.class), REQ_EXPLORER);
                break;
            }
//            case R.id.setting_reference_3d_print: {// kigate ENG2
//                Toast.makeText(getApplicationContext(), getString(R.string.comming_soon), Toast.LENGTH_SHORT).show();
//                break;
//            }
//            case R.id.setting_reference_hw_upgrade: {
//                Toast.makeText(getApplicationContext(), getString(R.string.comming_soon), Toast.LENGTH_SHORT).show();
//                break;
//            }
//            case R.id.setting_max_lab_ar: {
////                Toast.makeText(getApplicationContext(), getString(R.string.comming_soon), Toast.LENGTH_SHORT).show();
//                try {
//                    PackageManager pm = getPackageManager();
//                    Intent intent = pm.getLaunchIntentForPackage("com.robotis.pr2Sample");
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent);
//                } catch (Exception e) {
//                    Uri uri = Uri.parse("market://details?id=com.robotis.pr2Sample");
//
//                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent);
//                }
//                break;
//            }
//            case R.id.setting_max_lab_controller: {
//                Toast.makeText(getApplicationContext(), getString(R.string.comming_soon), Toast.LENGTH_SHORT).show();
//                break;
//            }
        }
    }

    private void imageDisplayInGallery() {
        int checkedItem = 0;
        if (PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean(getString(setting_image_display_in_gallery), false)) {
            checkedItem = 1;
        } else {
            checkedItem = 0;
        }


        final String[] items = new String[] {
                getString(R.string.setting_image_display_in_gallery_off),
                getString(R.string.setting_image_display_in_gallery_on),
        };
        final ListView listView = new ListView(getApplicationContext());
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_single_choice, items));
        listView.setItemChecked(checkedItem, true);
        listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
        listView.setDividerHeight(1);

        Utils.setListViewHeightBasedOnChildren(listView);

        final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingMaxActivity.this)
                .setTitle(setting_image_display_in_gallery)
//					.setDescription(select_new_item_no)
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setCustomView(listView, 10, 20, 10, 0)
                .show();

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long which) {
                dialog.dismiss();

                if (mCustomMediaScanner == null) {
                    mCustomMediaScanner = new CustomMediaScanner(mActivity, true, CustomMediaScanner.WAITING_LIMIT_TIME);
                }

                mCustomMediaScanner.stop();

                boolean display = false;
                if (which == 0) {
                    display = false;
                } else {
                    display = true;
                }

                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putBoolean(getString(setting_image_display_in_gallery), display).commit();

                doImageDisplayInGallery(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR), display);

                if (!display) {
                    String where = MediaStore.Video.Media.DATA + " LIKE " + "'%" + ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR + "/" + "%' AND " +
                            MediaStore.Video.Media.DATA + " NOT LIKE " + "'%" + "/Recorded/" + "%' AND " +
                            MediaStore.Video.Media.DATA + " NOT LIKE " + "'%" + "/Captured/" + "%'";
                    getContentResolver().delete(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, where, null);
                    getContentResolver().delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, where, null);
                    getContentResolver().delete(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, where, null);
                }

                mCustomMediaScanner.scan(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PRODUCT_DIR));
            }
        });
    }

    private void initExample() {
        ArrayList<ProjectInfo> projectInfoList = getProjectInfos(getApplicationContext(), true);
        int examplesCount = 0;
        for (int i = 0; i < projectInfoList.size(); i++) {
            examplesCount += projectInfoList.get(i).titleNameList.size();
        }

        final String[] items = new String[examplesCount];
        final String[] exampleFolders = new String[examplesCount];

        int index = 0;
        for (int i = 0; i < projectInfoList.size(); i++) {
            for (int j = 0; j < projectInfoList.get(i).titleNameList.size(); j++) {
                items[index] = "[" + projectInfoList.get(i).levelName + "] " + projectInfoList.get(i).titleNameList.get(j);
                exampleFolders[index] = projectInfoList.get(i).folderNameList.get(j);
                index++;
            }
        }

        final ListView listView = new ListView(getApplicationContext());
        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_multiple_choice, items));
        listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
        listView.setDividerHeight(1);

        Utils.setListViewHeightBasedOnChildren(listView);

        final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingMaxActivity.this)
                .setTitle(R.string.setting_init_example)
//					.setDescription(select_new_item_no)
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setNegativeText("Cancel")
                .setPositiveText(R.string.label_init)
                .setCustomView(listView, 10, 20, 10, 0)
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        SparseBooleanArray checkedItems = listView.getCheckedItemPositions();
                        for (int i = 0; i < listView.getCount(); i++) {
                            if (checkedItems.get(i)) {
                                mProjectsToInit.add(exampleFolders[i]);
                            }
                        }

                        if (mProjectsToInit.size() <= 0) {
                            return;
                        }

                        unZipXAPKZipFiles();
                    }
                })
                .show();
    }

    private String getVersionName() {
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (packageInfo != null) {
            return packageInfo.versionName;
        }

        return "";
    }

    private void showGestureDistanceSettingDialog() {
        TextView description = new TextView(getApplicationContext());
        description.setText(R.string.setting_gesture_distance_description);
        description.setTextColor(Color.BLACK);
        description.setPadding(30, 30, 30, 30);
        final SeekBar seekbar = new SeekBar(getApplicationContext());
        seekbar.setMax(30);
        seekbar.setPadding(0, 10, 0, 10);
        seekbar.setProgress(PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(getString(R.string.setting_gesture_distance), DEFAULT_GESTURE_DISTANCE));
        final TextView currentValue = new TextView(getApplicationContext());

//		description.setText(getString(R.string.setting_gesture_distance_description));
        seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
                currentValue.setText(String.format(getString(R.string.label_current_value), "" + progress));
            }
        });
        currentValue.setText(String.format(getString(R.string.label_current_value), "" + seekbar.getProgress()));
        currentValue.setTextColor(Color.BLACK);

        LinearLayout layout = new LinearLayout(getApplicationContext());
        layout.setPadding(10, 10, 10, 10);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(description);
        layout.addView(seekbar);
        layout.addView(currentValue);

        MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SettingMaxActivity.this)
                .setTitle(R.string.setting_gesture_distance)
//                .setDescription(R.string.setting_gesture_distance_description)
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCustomView(layout)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setNegativeText("Cancel")
                .setPositiveText("OK")
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putInt(getString(R.string.setting_gesture_distance), seekbar.getProgress()).commit();
                    }
                })
                .show();
    }

    private void openAccessibilityService() {
        Intent intent = new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
        startActivity(intent);
    }

    private void openBTDeviceList() {
        Intent intent = new Intent(getApplicationContext(), DeviceListActivity.class);
        startActivity(intent);
    }

    void unZipXAPKZipFiles() {
        AsyncTask<Object, Object, Boolean> unzipTask = new AsyncTask<Object, Object, Boolean>() {
            ProgressDialog mDlg;

            @Override
            protected void onPreExecute() {
                mDlg = new ProgressDialog(SettingMaxActivity.this, R.style.MyProgressDialogStyle);
                mDlg.setMessage(getString(R.string.project_example_loading_start));
                mDlg.show();
//	            	Toast.makeText(getApplicationContext(), getString(R.string.project_example_loading_start), Toast.LENGTH_SHORT).show();
                super.onPreExecute();
            }

            @Override
            protected Boolean doInBackground(Object... params) {
                boolean success = true;

                for (int i = 0; i < mProjectsToInit.size(); i++) {
//					Log.i("ROBOTIS", "########### projectsToInit : " + mProjectsToInit.get(i) + ".zip");
                    if (!HomeActivity.unZip(getApplicationContext(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mProjectsToInit.get(i) + ".zip")) {
                        success = false;
                        break;
                    }
                }
                return success;
            }

            @Override
            protected void onPostExecute(Boolean result) {
                mDlg.dismiss();
                if (result) {
                    Toast.makeText(getApplicationContext(), getString(R.string.project_example_loading_done), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getApplicationContext(), getString(R.string.error_communication), Toast.LENGTH_SHORT).show();
                }
                super.onPostExecute(result);
            }

        };
        unzipTask.execute(new Object());
    }

    public void doImageDisplayInGallery(File fileOrDirectory, boolean display) {
        if (fileOrDirectory.isDirectory())
            for (File child : fileOrDirectory.listFiles())
                doImageDisplayInGallery(child, display);

        if (fileOrDirectory.getParent().endsWith("Bg") ||
                fileOrDirectory.getParent().endsWith("Fg") ||
                fileOrDirectory.getParent().endsWith("Audio") ||
                fileOrDirectory.getParent().endsWith("Video")) {
            if (display) {
                if (fileOrDirectory.getName().endsWith(ApplicationROBOTIS.HIDDEN_TAG)) {
                    // TODO need to change replace file only.
                    String newPath = fileOrDirectory.getAbsolutePath();
                    newPath = newPath.substring(0, newPath.length() - ApplicationROBOTIS.HIDDEN_TAG.length());
                    fileOrDirectory.renameTo(new File(newPath));
                }
            } else {
                if (!fileOrDirectory.getName().endsWith(ApplicationROBOTIS.HIDDEN_TAG)) {
                    fileOrDirectory.renameTo(new File(fileOrDirectory.getAbsolutePath() + ApplicationROBOTIS.HIDDEN_TAG));
                }
            }
        }
    }
}
