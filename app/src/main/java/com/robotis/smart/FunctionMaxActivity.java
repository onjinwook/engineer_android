package com.robotis.smart;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaActionSound;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.audioRecorder.AndroidAudioRecorder;
import com.robotis.audioRecorder.model.AudioChannel;
import com.robotis.audioRecorder.model.AudioSampleRate;
import com.robotis.audioRecorder.model.AudioSource;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.util.CustomMediaScanner;
import com.robotis.smart.util.Dir;
import com.robotis.smart.util.Utils;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

import android.net.Uri;

import static com.robotis.audioRecorder.AudioRecorderActivity.VOICE_FILE_DRR;

public class FunctionMaxActivity extends AppCompatActivity implements View.OnClickListener {
    private final int MSG_SHOW_TASK = 0;
    private final int MSG_NEW_TASK= 1;
    private final int MSG_DELETE_TASK = 2;

    // m.Motion
    private final int MSG_SHOW_MOTION = 10;
    private final int MSG_NEW_MOTION= 11;
    private final int MSG_DELETE_MOTION = 12;
    private final String PREF_SHOW_FUNCTION_CAN_ADD = "pref_show_function_can_add";

    private LinearLayout mItemAllLayout;
    private LinearLayout mItemEditableLayout;

    private int mMsgCurrent = 0;

    SharedPreferences mPref;

    CustomMediaScanner mCustomMediaScanner;

    private Context functionContext;
    private Handler mHandler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            switch (msg.arg1) {
                // m.task ����. ��ġ���� ���� ��� �������� �̵�
                case MSG_SHOW_TASK:
                {
                    try {
                        Log.d("ROBOTIS", "파일 내용 넘기기 ");
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.addCategory(Intent.CATEGORY_DEFAULT);
                        intent.setComponent(new ComponentName("com.robotis.task3","com.robotis.task3.DirectlyLoadActivity"));
//                        intent.setAction(Intent.ACTION_SEND);

                        intent.putExtra("packageName", getPackageName());


                        if (msg.arg2 == 1) { // if new motion
                            intent.putExtra("new", true);
                        }

                        intent.setData(Uri.parse(msg.obj.toString()));
                        Log.i("ROBOTIS", "### Uri.parse(msg.obj.toString()) : " + msg.obj.toString());


                        //태스크 파일의 내용을 인텐트에 그대로 전송함. (Android 11 이상부터 사용 가능하도록.)
                        String path = msg.obj.toString();
                        String ext = path.substring(path.lastIndexOf(".") + 1);
                        if(ext.equals("py")) {
                            Toast.makeText(functionContext, "파이썬 코드는 PC에서만 지원합니다.", Toast.LENGTH_SHORT).show();
                            break;
                        }

                        File taskFile = new File(msg.obj.toString());
                        String line = null;
                        String lineResult = "";
                        try {
                            BufferedReader buf = new BufferedReader(new FileReader(taskFile));
                            while((line=buf.readLine())!=null){
                                lineResult += line;
                                lineResult += "\n";
                            }
                            buf.close();
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }

                        intent.putExtra("taskFileText", lineResult);
                        intent.putExtra("fixOpenPath", true);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        getApplicationContext().startActivity(intent);
                    } catch (Exception e) {
                        Uri uri = Uri.parse("market://details?id=com.robotis.task3");
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        getApplicationContext().startActivity(intent);

                        if (msg.arg1 == MSG_SHOW_TASK) {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_task_link_message), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_motion_link_message), Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;
                }
                case MSG_SHOW_MOTION:
                {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.addCategory(Intent.CATEGORY_DEFAULT);
                        intent.setComponent(new ComponentName("com.robotis.task3","com.robotis.task3.DirectlyLoadActivity"));
//                        intent.setAction(Intent.ACTION_SEND);

                        intent.putExtra("packageName", getPackageName());


                        if (msg.arg2 == 1) { // if new motion
                            intent.putExtra("new", true);
                        }

                        intent.setData(Uri.parse(msg.obj.toString()));
                        Log.i("ROBOTIS", "### Uri.parse(msg.obj.toString()) : " + msg.obj.toString());


                        //태스크 파일의 내용을 인텐트에 그대로 전송함. (Android 11 이상부터 사용 가능하도록.)
                        File taskFile = new File(msg.obj.toString());
                        String line = null;
                        String lineResult = "";
                        try {
                            BufferedReader buf = new BufferedReader(new FileReader(taskFile));
                            while((line=buf.readLine())!=null){
                                lineResult += line;
                                lineResult += "\n";
                            }
                            buf.close();
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }


                        //Uri uri = getUriFromFilePath(msg.obj.toString());
/*
                        try {
                            Uri contentUri = MediaStore.Files.getContentUri("external");

                            String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=?";

                            String[] selectionArgs = new String[0];    //must include "/" in front and end
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
                                selectionArgs = new String[]{Environment.DIRECTORY_DOWNLOADS + "/RobotisEngineer/"};
                            }

                            ContentResolver contentResolver = getContentResolver();
                            Cursor cursor = contentResolver.query(contentUri, null, selection, selectionArgs, null);

                            Uri uri = null;

                            if (cursor.getCount() == 0) {

                            } else {
                                long fileNum = -1;
                                while (cursor.moveToNext()) {
                                    String fileName = String.valueOf(cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME));
Log.d("ROBOTIS", "파일 이름 : " + cursor.getString(Integer.parseInt(fileName)));
                                    if (cursor.getString(Integer.parseInt(fileName)).equals("tmpMtn3.txt")) {                          //must include extension
                                        long id = cursor.getColumnIndex(MediaStore.MediaColumns._ID);
                                        fileNum = id;
                                        uri = ContentUris.withAppendedId(contentUri, id);
                                       int result = contentResolver.delete(contentUri, null, null);
Log.d("ROBOTIS", "URI : " + uri + ", " + result);
                                        break;
                                    }
                                }

                                try {
                                    if(uri != null) {
                                        Log.d("ROBOTIS", "지웁니다.");

                                        Uri deleteUri = ContentUris.withAppendedId(contentUri, fileNum);
                                        Log.d("ROBOTIS", "지우는 URI : " + deleteUri);
                                        contentResolver.delete(deleteUri, null, null);

                                        File fdelete = new File(uri.getPath());
                                        if (fdelete.exists()) {
                                            if (fdelete.delete()) {
                                                Log.d("ROBOTIS", "file Deleted :" + uri.getPath());
                                            } else {
                                                Log.d("ROBOTIS", "file not Deleted :" + uri.getPath());
                                            }
                                        } else {
                                            Log.d("ROBOTIS", "파일이 없네요.");
                                        }
                                    }
                                } catch (Exception e) {
Log.d("ROBOTIS", "지우기 에러 : " + e);
                                }
                            }

                            ContentValues values = new ContentValues();

                            values.put(MediaStore.MediaColumns.DISPLAY_NAME, "tmpMtn3");       //file name
                            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");        //file extension, will automatically add to file
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/RobotisEngineer/");     //end "/" is not mandatory
                            }

                            Uri uri2 = getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);      //important!

Log.d("ROBOTIS", "여기 실행 됨." + ", " + uri2.getAuthority());
                            OutputStream outputStream = getContentResolver().openOutputStream(uri2);

                            outputStream.write(lineResult.getBytes());

                            outputStream.close();

                            getContentResolver().acquireContentProviderClient(uri2);
                            Toast.makeText(functionContext, "File created successfully", Toast.LENGTH_SHORT).show();
                            intent.setData(uri2);
                        } catch (Exception e) {
                            Log.d("ROBOTIS", "에러 : " + e.toString());
                            Toast.makeText(functionContext, "Fail to create file", Toast.LENGTH_SHORT).show();
                        }
*/
                        intent.putExtra("motionFileText", lineResult);
                        intent.putExtra("fixOpenPath", true);
                        intent.putExtra("isFile", true);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        getApplicationContext().startActivity(intent);
                    } catch (Exception e) {
                        Uri uri = Uri.parse("market://details?id=com.robotis.task3");
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        getApplicationContext().startActivity(intent);

                        if (msg.arg1 == MSG_SHOW_TASK) {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_task_link_message), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.m_motion_link_message), Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;
                }
                // �� �½�ũ �ۼ�
                case MSG_NEW_TASK:
                case MSG_NEW_MOTION:
                {
                    final EditText fileName = new EditText(getApplicationContext());
                    fileName.setTextColor(Color.BLACK);
                    String title = "";
                    String description = "";
                    if (msg.arg1 == MSG_NEW_TASK) {
                        title = getString(R.string.m_task);
                        description = getString(R.string.input_new_task_name);
                    } else {
                        title = getString(R.string.m_motion);
                        description = getString(R.string.input_new_motion_name);
                    }

                    new MaterialStyledDialog.Builder(FunctionMaxActivity.this)
                            .setTitle(title)
                            .setStyle(Style.HEADER_WITH_TITLE)
                            .setCancelable(true)
                            .setDescription(description)
                            .setScrollable(true, 15)
                            .setCustomView(fileName, 10, 20, 10, 0)
                            .setNegativeText("Cancel")
                            .setPositiveText("Ok")
                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                    {
                                        if (fileName.getText().toString().replaceAll(" ", "").length() > 0) {
                                            File file = null;
                                            FileInputStream fis = null;
                                            FileOutputStream fos = null;

                                            try {
                                                if (mMsgCurrent == MSG_NEW_TASK) {
                                                    file = new File(((ApplicationROBOTIS) getApplicationContext().getApplicationContext()).TASK_DIR + "/" + fileName.getText().toString() + ".tsk3");
                                                } else {
                                                    file = new File(((ApplicationROBOTIS) getApplicationContext().getApplicationContext()).MOTION_DIR + "/" + fileName.getText().toString() + ".mtn3");
                                                }

                                                if (file.exists()) {
                                                    Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.file_exist), Toast.LENGTH_LONG).show();
                                                    return;
                                                }

                                                if (mMsgCurrent == MSG_NEW_TASK) {
                                                    if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk3").exists()) {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk3");
                                                    } else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tskx").exists()) {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tskx");
                                                    } else {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_task.tsk");
                                                    }
                                                } else {
                                                    if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn3").exists()) {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn3");
                                                    } else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtnx").exists()) {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtnx");
                                                    } else {
                                                        fis = new FileInputStream(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + "sample_motion.mtn");
                                                    }
                                                }

                                                fos = new FileOutputStream(file);
                                                byte[] buff = new byte[1024];
                                                int read = 0;

                                                while ((read = fis.read(buff)) > 0) {
                                                    fos.write(buff, 0, read);
                                                }
                                            } catch (Resources.NotFoundException e) {
                                            } catch (FileNotFoundException e) {
                                            } catch (IOException e) {
                                            } finally {
                                                try {
                                                    if (fis != null) {
                                                        fis.close();
                                                    }
                                                } catch (Exception e) {
                                                }
                                                try {
                                                    if (fos != null) {
                                                        fos.close();
                                                    }
                                                } catch (Exception e) {
                                                }
                                            }

                                            if (file.exists()) {
                                                Message msg = new Message();
                                                if (mMsgCurrent == MSG_NEW_TASK) {
                                                    msg.arg1 = MSG_SHOW_TASK;
                                                    msg.arg2 = 1; // 1 : new task
                                                } else {
                                                    msg.arg1 = MSG_SHOW_MOTION;
                                                    msg.arg2 = 1; // 1 : new motion
                                                }
                                                mMsgCurrent = msg.arg1;

                                                msg.obj = file.getAbsoluteFile();
                                                mHandler.sendMessage(msg);
                                            } else {
                                                if (mMsgCurrent == MSG_NEW_TASK) {
                                                    Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.error_new_task_name), Toast.LENGTH_LONG).show();
                                                } else {
                                                    Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.error_new_motion_name), Toast.LENGTH_LONG).show();
                                                }
                                            }
                                        }
                                    }
                                }
                            })
                            .show();
                    break;
                }
                // �½�ũ ����
                case MSG_DELETE_TASK:
                case MSG_DELETE_MOTION:
                {
                    final File file = new File(msg.obj.toString());

                    new MaterialStyledDialog.Builder(FunctionMaxActivity.this)
                            .setTitle(file.getName())
//							.setDescription("Description Here")
                            .setStyle(Style.HEADER_WITH_TITLE)
                            .setCancelable(true)
                            .setScrollable(true, 15)
//							.setCustomView(fileName, 10, 20, 10, 0)
                            .setNegativeText(R.string.label_cancel)
                            .setPositiveText(R.string.label_delete)
                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                    if (file.delete()) {
                                        if (mMsgCurrent == MSG_DELETE_TASK) {
                                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_deleted), Toast.LENGTH_LONG).show();
                                        } else {
                                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_deleted), Toast.LENGTH_LONG).show();
                                        }
                                    } else {
                                        if (mMsgCurrent == MSG_DELETE_TASK) {
                                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_LONG).show();
                                        } else {
                                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_cant_be_deleted), Toast.LENGTH_LONG).show();
                                        }
                                    }
                                }
                            })
                            .show();
                    break;
                }
            }
            return true;
        }
    });
/*
    Uri getUriFromFilePath(String path) {
        try {
            Uri fileUri = Uri.parse(path);
            String filePath = fileUri.getPath();
//            Cursor c = getContentResolver().query( MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
//                    null, "_data = '" + path + "'", null, null );
            Cursor c = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                c = getContentResolver().query( MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        null, "_data = '" + path + "'", null, null );
            }

            c.moveToNext();

            int id = c.getColumnIndex("_id");
            Uri uri = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                uri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id);
            }
            Log.d("ROBOTIS", "변환 된 URI : " + uri.toString());
            return uri;
        } catch(Exception ex) {
            Log.d("ROBOTIS", "에러 발생함 : " + ex.toString());
            return null;
        }
    }
*/
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        functionContext = this;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.function);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);

        findViewById(R.id.function_drr_face).setOnClickListener(this);
        findViewById(R.id.function_drr_voice).setOnClickListener(this);

        findViewById(R.id.function_task).setOnClickListener(this);
        findViewById(R.id.function_motion).setOnClickListener(this);
        findViewById(R.id.function_motion_offset).setOnClickListener(this);

        findViewById(R.id.function_face_detection).setOnClickListener(this);
        findViewById(R.id.function_color_detection).setOnClickListener(this);
        findViewById(R.id.function_motion_detection).setOnClickListener(this);
        findViewById(R.id.function_line_detection).setOnClickListener(this);
        findViewById(R.id.function_object_classifier).setOnClickListener(this);

        findViewById(R.id.function_background).setOnClickListener(this);
        findViewById(R.id.function_foreground).setOnClickListener(this);
        findViewById(R.id.function_shape).setOnClickListener(this);
        findViewById(R.id.function_text).setOnClickListener(this);
        findViewById(R.id.function_number).setOnClickListener(this);

        findViewById(R.id.function_tts).setOnClickListener(this);
        findViewById(R.id.function_voice_recognition).setOnClickListener(this);
        findViewById(R.id.function_instrument).setOnClickListener(this);
        findViewById(R.id.function_volume).setOnClickListener(this);
        findViewById(R.id.function_audio_playback).setOnClickListener(this);
        findViewById(R.id.function_video_playback).setOnClickListener(this);
        findViewById(R.id.function_record_video).setOnClickListener(this);
        findViewById(R.id.function_take_picture).setOnClickListener(this);

        findViewById(R.id.function_shake).setOnClickListener(this);
        findViewById(R.id.function_gradient).setOnClickListener(this);
        findViewById(R.id.function_illumination).setOnClickListener(this);
        findViewById(R.id.function_magnetic_field).setOnClickListener(this);
        findViewById(R.id.function_direction).setOnClickListener(this);
        findViewById(R.id.function_noise_measurements).setOnClickListener(this);
        findViewById(R.id.function_touch).setOnClickListener(this);
        findViewById(R.id.function_gesture).setOnClickListener(this);

        findViewById(R.id.function_timer).setOnClickListener(this);
        findViewById(R.id.function_current_time).setOnClickListener(this);
        findViewById(R.id.function_vibration).setOnClickListener(this);
        findViewById(R.id.function_flash).setOnClickListener(this);
        findViewById(R.id.function_application).setOnClickListener(this);
        findViewById(R.id.function_send_email).setOnClickListener(this);
        findViewById(R.id.function_user_data).setOnClickListener(this);


        // 편집 가능한 아이템
        findViewById(R.id.function_background2).setOnClickListener(this);
        findViewById(R.id.function_foreground2).setOnClickListener(this);
        findViewById(R.id.function_text2).setOnClickListener(this);

        findViewById(R.id.function_tts2).setOnClickListener(this);
        findViewById(R.id.function_voice_recognition2).setOnClickListener(this);
        findViewById(R.id.function_audio_playback2).setOnClickListener(this);
        findViewById(R.id.function_video_playback2).setOnClickListener(this);

        findViewById(R.id.function_gesture2).setOnClickListener(this);

        findViewById(R.id.function_application2).setOnClickListener(this);
        findViewById(R.id.function_user_data2).setOnClickListener(this);


        mItemAllLayout = (LinearLayout) findViewById(R.id.item_all);
        mItemEditableLayout = (LinearLayout) findViewById(R.id.item_editable);


        mPref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        setTitle(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));

        boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
        if (isChecked) {
            mItemAllLayout.setVisibility(View.GONE);
            mItemEditableLayout.setVisibility(View.VISIBLE);
        } else {
            mItemAllLayout.setVisibility(View.VISIBLE);
            mItemEditableLayout.setVisibility(View.GONE);
        }

        mCustomMediaScanner = new CustomMediaScanner(getApplicationContext(), CustomMediaScanner.WAITING_LIMIT_TIME);
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();

        if (mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)).equalsIgnoreCase("Dr.R")) {
            findViewById(R.id.my_drr_layout).setVisibility(View.VISIBLE);
        }
    }

    private Menu mMenu;
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        // settings 삭제.
//        getMenuInflater().inflate(R.menu.main, menu);
        mMenu = menu;

        getMenuInflater().inflate(R.menu.function, mMenu);

        if (!getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
            mMenu.findItem(R.id.project_rename).setVisible(false);
            mMenu.findItem(R.id.project_delete).setVisible(false);
        }

        boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
        if (isChecked) {
            mMenu.findItem(R.id.modifiable_items).setTitle(R.string.all_items);
        } else {
            mMenu.findItem(R.id.modifiable_items).setTitle(R.string.modifiable_items);
        }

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
            case R.id.project_rename:
                showRenameProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.project_copy:
                showCopyProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.project_delete:
                showDeleteProjectDialog(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));
                break;
            case R.id.modifiable_items:
                boolean isChecked = Boolean.parseBoolean(mPref.getString(PREF_SHOW_FUNCTION_CAN_ADD, "false"));
                isChecked = !isChecked;
                mPref.edit().putString(PREF_SHOW_FUNCTION_CAN_ADD, Boolean.toString(isChecked)).commit();

                if (isChecked) {
                    item.setTitle(R.string.all_items);
                } else {
                    item.setTitle(R.string.modifiable_items);
                }

                if (isChecked) {
                    mItemAllLayout.setVisibility(View.GONE);
                    mItemEditableLayout.setVisibility(View.VISIBLE);
                } else {
                    mItemAllLayout.setVisibility(View.VISIBLE);
                    mItemEditableLayout.setVisibility(View.GONE);
                }

                break;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showRenameProjectDialog(final String projectName) {
        final EditText editText = new EditText(getApplicationContext());
        editText.setTextColor(Color.BLACK);
        editText.setHint(projectName);
        editText.setText(projectName);
        if (projectName != null)
            editText.setSelection(projectName.length());

        new MaterialStyledDialog.Builder(this)
                .setTitle(R.string.project_rename)
//				.setDescription("Description Here")
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setCustomView(editText, 10, 20, 10, 0)
                .setNegativeText("Cancel")
                .setPositiveText("Ok")
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        {
                            String srcProject = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name));
                            String destProject = editText.getText().toString();

                            if ("".equalsIgnoreCase(destProject.replaceAll(" ", "")) || destProject.equalsIgnoreCase(editText.getHint().toString())) {
                                Toast.makeText(getApplicationContext(), R.string.error_project_rename, Toast.LENGTH_SHORT).show();
                            } else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject).exists()) {
                                Toast.makeText(getApplicationContext(), R.string.error_project_rename_exist, Toast.LENGTH_SHORT).show();
                            } else {
                                File srcFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject);
                                if (srcFile.renameTo(new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject))) {
                                    try {
                                        Dir.changeDir(getApplicationContext(), destProject, getString(R.string.label_smart_project_custom));
                                        mPref.edit().putString(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PREF_PROJECT_NAME, destProject).commit();
                                        setTitle(mPref.getString(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).PREF_PROJECT_NAME, getString(R.string.app_name)));

//								if (!new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SMART_DIR + "/" + ".nomedia").exists()) {
                                        mCustomMediaScanner.scan(new File(((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR));
//								}
                                        Toast.makeText(getApplicationContext(), getString(R.string.project_changed), Toast.LENGTH_SHORT).show();
                                    } catch (Exception e) {
                                        Toast.makeText(getApplicationContext(), getString(R.string.project_rename_ok_but_error), Toast.LENGTH_SHORT).show();
                                        e.printStackTrace();
                                    }
                                } else {
                                    Toast.makeText(getApplicationContext(), getString(R.string.error_project_rename_invalid_src_project), Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
                })
                .show();
    }

    private void showDeleteProjectDialog(final String projectName) {
        new MaterialStyledDialog.Builder(this)
                .setTitle(R.string.project_delete)
//				.setDescription("Description Here")
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setNegativeText("Cancel")
                .setPositiveText("Ok")
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        try {
                            Dir.deleteDir(getApplicationContext(), projectName);
                            Toast.makeText(getApplicationContext(), getString(R.string.project_deleted), Toast.LENGTH_SHORT).show();

                            finish();
                        } catch (Exception e) {
                            Toast.makeText(getApplicationContext(), getString(R.string.error_project_delete), Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .show();
    }

    private void showCopyProjectDialog(final String projectName) {
        final EditText editText = new EditText(getApplicationContext());
        editText.setTextColor(Color.BLACK);
        editText.setHint(projectName);
        editText.setText(projectName);
        if (projectName != null)
            editText.setSelection(projectName.length());

        new MaterialStyledDialog.Builder(this)
                .setTitle(R.string.project_copy)
//				.setDescription("Description Here")
                .setStyle(Style.HEADER_WITH_TITLE)
                .setCancelable(true)
                .setScrollable(true, 15)
                .setCustomView(editText, 10, 20, 10, 0)
                .setNegativeText("Cancel")
                .setPositiveText("Ok")
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        String srcProject = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name));
                        String destProject = editText.getText().toString();

                        if ("".equalsIgnoreCase(destProject.replaceAll(" ", "")) || destProject.equalsIgnoreCase(editText.getHint().toString())) {
                            Toast.makeText(getApplicationContext(), R.string.error_project_copy, Toast.LENGTH_SHORT).show();
                        } else if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject).exists()) {
                            Toast.makeText(getApplicationContext(), R.string.error_project_copy_exist, Toast.LENGTH_SHORT).show();
                        } else {
                            if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
                                if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
                                    new FunctionMaxActivity.CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
                                else
                                    new FunctionMaxActivity.CopyTask().execute(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
                            } else if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
                                try {
                                    srcProject = ((ApplicationROBOTIS) getApplication()).PROJECT_NAME;
                                    if (srcProject != null) {
                                        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
                                            new FunctionMaxActivity.CopyTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
                                        else
                                            new FunctionMaxActivity.CopyTask().execute(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + srcProject, ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + destProject);
                                    } else {
                                        Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
                                    }
                                } catch (Resources.NotFoundException e) {
                                    Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(getApplicationContext(), getString(R.string.error_project_copy_invalid_src_project), Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                })
                .show();
    }

    private class CopyTask extends AsyncTask<String, String, Void>
    {
        private AlertDialog dialog;
        File mSrcFolder;
        File mDestFolder;
        long mReadLenth = 0;
        long mTotalLenth = 0;

        public void copyRecursive(File fileOrDirectory) {
            File file = null;

            if (fileOrDirectory.isDirectory()) {
                if (fileOrDirectory.getAbsolutePath().indexOf(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR) >= 0) {
//		    		Log.i("ROBOTIS", "mkDir " + fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file.mkdir();
                } else {
//		    		Log.i("ROBOTIS", "mkDir " + fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file.mkdir();
                }

                for (File child : fileOrDirectory.listFiles()) {
                    copyRecursive(child);
                }
            } else {
                if (fileOrDirectory.getAbsolutePath().indexOf(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR) >= 0) {
//		    		Log.i("ROBOTIS", "copy " + fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                } else {
//		    		Log.i("ROBOTIS", "copy " + fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                    file = new File(fileOrDirectory.getAbsolutePath().replace(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mSrcFolder.getName(), ((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR + "/" + mDestFolder.getName()));
                }

                try {
                    FileInputStream fis = new FileInputStream(fileOrDirectory);
                    FileOutputStream fos = new FileOutputStream(file);
                    byte[] buf = new byte[1024];
                    int len;
//					float read = 0;

                    while ((len = fis.read(buf)) > 0) {
                        fos.write(buf, 0, len);
//						read += len;
                        mReadLenth += len;
                        publishProgress(Float.toString(mReadLenth), Float.toString(mTotalLenth));
                    }
                    fis.close();
                    fos.close();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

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

            String projectGroup = getString(R.string.label_smart_project_custom);
            try {
                Dir.changeDir(getApplicationContext(), mDestFolder.getName(), projectGroup);
                mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, mDestFolder.getName()).commit();

                setTitle(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, getString(R.string.app_name)));

                mMenu.findItem(R.id.project_rename).setVisible(true);
                mMenu.findItem(R.id.project_delete).setVisible(true);

//				if (!new File(ApplicationROBOTIS.SMART_DIR + "/" + ".nomedia").exists()) {
                mCustomMediaScanner.scan(new File(((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR));
//				}
                Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.project_changed), Toast.LENGTH_SHORT).show();

                ApplicationROBOTIS.copyCustomFile(getApplicationContext());
            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.project_copy_ok_but_error), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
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

            dialog = new AlertDialog.Builder(FunctionMaxActivity.this).create();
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
            dialog.setMessage(String.format(getString(R.string.completing_task_percent), (int)((Float.parseFloat(values[0]) / Float.parseFloat(values[1])) * 100)));
        }

        @Override
        protected Void doInBackground(String... params)
        {
            mSrcFolder = new File(params[0]);
            mDestFolder = new File(params[1]);

            if (mSrcFolder != null && mDestFolder != null) {
//				Log.i("ROBOTIS", "" + getFolderSize(mSrcFolder) + " / " + mDestFolder.getName());
                mTotalLenth = getFolderSize(mSrcFolder);
                copyRecursive(mSrcFolder);
            }

            return null;
        }

        public long getFolderSize(File dir) {
            long size = 0;
            for (File file : dir.listFiles()) {
                if (file.isFile()) {
                    size += file.length();
                } else
                    size += getFolderSize(file);
            }
            return size;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == DeviceListActivity.REQ_CODE && resultCode == RESULT_OK) {
            String project = "";

            if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
                project = getString(R.string.label_smart_project_custom);
            } else {
                project = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null);
            }

            Intent intent = new Intent(getApplicationContext(), MotionOffsetActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(MotionOffsetActivity.PROJECT, project);
            startActivity(intent);
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onClick(View view) {
        Class<?> functionClass = null;
        switch (view.getId()) {
            case R.id.function_drr_face: {functionClass = DrrFaceActivity.class; break;}
            case R.id.function_drr_voice: {
//                String filePath = Environment.getExternalStorageDirectory() + "/recorded_audio.wav";
                String filePath = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + VOICE_FILE_DRR;
//                int color = getResources().getColor(R.color.black);
                int requestCode = 0;
                AndroidAudioRecorder.with(this)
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
                        .setPreviewUi(false)
                        // Start recording
                        .record();
                break;
            }

            case R.id.function_face_detection: {functionClass = VisionFaceDetectActivity.class; break;}
            case R.id.function_color_detection: {functionClass = VisionColorDetectActivity.class; break;}
            case R.id.function_motion_detection: {functionClass = VisionMovementDetectActivity.class; break;}
            case R.id.function_line_detection: {functionClass = VisionLineFollowertActivity.class; break;}
            case R.id.function_object_classifier: {functionClass = VisionObjectClassifyListActivity.class; break;}

            case R.id.function_background: case R.id.function_background2: {functionClass = BackgroundImageActivity.class; break;}
            case R.id.function_foreground: case R.id.function_foreground2: {functionClass = ForegroundImageActivity.class; break;}
            case R.id.function_shape: {functionClass = ShapeListActivity.class; break;}
            case R.id.function_text: case R.id.function_text2: {functionClass = TextListActivity.class; break;}
            case R.id.function_number: {functionClass = NumberActivity.class; break;}

            case R.id.function_tts: case R.id.function_tts2: {functionClass = TextToSpeechListActivity.class; break;}
            case R.id.function_voice_recognition: case R.id.function_voice_recognition2: {functionClass = SpeechToTextListActivity.class; break;}
            case R.id.function_instrument: {functionClass = MusicalInstrumentListActivity.class; break;}
            case R.id.function_volume: {functionClass = VolumeActivity.class; break;}
            case R.id.function_audio_playback: case R.id.function_audio_playback2: {functionClass = AudioActivity.class; break;}
            case R.id.function_video_playback: case R.id.function_video_playback2: {functionClass = VideoActivity.class; break;}
            case R.id.function_record_video: {functionClass = CameraRecordActivity.class; break;}
            case R.id.function_take_picture: {functionClass = CameraCaptureActivity.class; break;}

            case R.id.function_shake: {functionClass = SensorShakeActivity.class; break;}
            case R.id.function_gradient: {functionClass = SensorSlopeActivity.class; break;}
            case R.id.function_illumination: {functionClass = SensorLightActivity.class; break;}
            case R.id.function_magnetic_field: {functionClass = SensorMagneticFieldActivity.class; break;}
            case R.id.function_direction: {functionClass = SensorOrientationActivity.class; break;}
            case R.id.function_noise_measurements: {functionClass = SensorDecibelActivity.class; break;}
            case R.id.function_touch: {functionClass = TouchActivity.class; break;}
            case R.id.function_gesture: case R.id.function_gesture2: {functionClass = GestureListActivity.class; break;}

            case R.id.function_timer: {functionClass = TimerActivity.class; break;}
            case R.id.function_current_time: {functionClass = TimeActivity.class; break;}
            case R.id.function_vibration: {functionClass = VibrationActivity.class; break;}
            case R.id.function_flash: {functionClass = FlashActivity.class; break;}
            case R.id.function_application: case R.id.function_application2: {functionClass = AppListActivity.class; break;}
            case R.id.function_send_email: {functionClass = GmailActivity.class; break;}
            case R.id.function_user_data: case R.id.function_user_data2: {functionClass = UserDataListActivity.class; break;}

            case R.id.function_task: {
                // �½�ũ ��� ���̾�α� ǥ��
                String[] fileNames;

                File folder = new File(((ApplicationROBOTIS) getApplicationContext()).TASK_DIR);
                final File[] files = folder.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File pathname) {
                        if (pathname.getName().toLowerCase().endsWith(".tsk3") || pathname.getName().toLowerCase().endsWith(".tskx") || pathname.getName().toLowerCase().endsWith(".tsk") || pathname.getName().toLowerCase().endsWith(".py")) {
                            return true;
                        }
                        return false;
                    }
                });

                if (files == null) {
                    Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
                    break;
                }

                Arrays.sort(files);
                fileNames = new String[files.length + 1];

                for (int i = 1; i <= files.length; i++) {
                    fileNames[i] = files[i - 1].getName();
                }

                // for test
//			fileNames = new String[5];
//			for (int i = 1; i < fileNames.length; i++) {
//				fileNames[i] = "file " + i;
//			}

                fileNames[0] = getApplicationContext().getString(R.string.new_task);

                ListView listView = new ListView(getApplicationContext());
                listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_1, fileNames));
                Utils.setListViewHeightBasedOnChildren(listView);

                final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(FunctionMaxActivity.this)
                        .setTitle(R.string.m_task)
                        .setDescription(R.string.delete_with_long_click)
                        .setStyle(Style.HEADER_WITH_TITLE)
                        .setCancelable(true)
                        .setScrollable(true, 15)
                        .setCustomView(listView, 10, 20, 10, 0)
//					.setNegativeText(R.string.label_cancel)
//					.setPositiveText(label_delete)
                        .show();

                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                        Message msg = new Message();
                        if (position == 0) {
                            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                Toast.makeText(functionContext, R.string.cannot_use_upper_android_11, Toast.LENGTH_SHORT).show();
                                return;
                            }
                            msg.arg1 = MSG_NEW_TASK;
                        } else {
                            msg.arg1 = MSG_SHOW_TASK;
                            msg.obj = files[position - 1].getAbsolutePath();
                        }
                        mMsgCurrent = msg.arg1;

                        mHandler.sendMessage(msg);

                        dialog.dismiss();
                    }
                });

                listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                    @Override
                    public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
                        Message msg = new Message();
                        if (position == 0) {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.task_cant_be_deleted), Toast.LENGTH_SHORT).show();
                        } else {
                            msg.arg1 = MSG_DELETE_TASK;
                            mMsgCurrent = msg.arg1;

                            msg.obj = files[position - 1].getAbsolutePath();
                            mHandler.sendMessage(msg);

                            dialog.dismiss();
                        }

                        return true;
                    }
                });

                break;
            }
            case R.id.function_motion: {
                String[] fileNames;

                File folder = new File(((ApplicationROBOTIS) getApplicationContext()).MOTION_DIR);
                final File[] files = folder.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File pathname) {
                        if (pathname.getName().toLowerCase().endsWith(".mtn3") || pathname.getName().toLowerCase().endsWith(".mtnx") || pathname.getName().toLowerCase().endsWith(".mtn")) {
                            return true;
                        }
                        return false;
                    }
                });

                if (files == null) {
                    Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
                    break;
                }

                Arrays.sort(files);
                fileNames = new String[files.length + 1];

                for (int i = 1; i <= files.length; i++) {
                    fileNames[i] = files[i - 1].getName();
                }

                // for test
//			fileNames = new String[5];
//			for (int i = 1; i < fileNames.length; i++) {
//				fileNames[i] = "file " + i;
//			}

                fileNames[0] = getApplicationContext().getString(R.string.new_motion);

                ListView listView = new ListView(getApplicationContext());
                listView.setAdapter(new ArrayAdapter<String>(this, R.layout.simple_list_item_1, fileNames));
                Utils.setListViewHeightBasedOnChildren(listView);

                final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(FunctionMaxActivity.this)
                        .setTitle(R.string.m_motion)
                        .setDescription(R.string.delete_with_long_click)
                        .setStyle(Style.HEADER_WITH_TITLE)
                        .setCancelable(true)
                        .setScrollable(true, 15)
                        .setCustomView(listView, 10, 20, 10, 0)
//					.setNegativeText(R.string.label_cancel)
//					.setPositiveText(label_delete)
                        .show();

                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                        Message msg = new Message();
                        if (position == 0) {
                            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                Toast.makeText(functionContext, R.string.cannot_use_upper_android_11, Toast.LENGTH_SHORT).show();
                                return;
                            }
                            msg.arg1 = MSG_NEW_MOTION;
                        } else {
                            msg.arg1 = MSG_SHOW_MOTION;
                            msg.obj = files[position - 1].getAbsolutePath();
                        }
                        mMsgCurrent = msg.arg1;

                        mHandler.sendMessage(msg);

                        dialog.dismiss();
                    }
                });

                listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                    @Override
                    public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
                        Message msg = new Message();
                        if (position == 0) {
                            Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_cant_be_deleted), Toast.LENGTH_SHORT).show();
                        } else {
                            msg.arg1 = MSG_DELETE_MOTION;
                            mMsgCurrent = msg.arg1;

                            msg.obj = files[position - 1].getAbsolutePath();
                            mHandler.sendMessage(msg);

                            dialog.dismiss();
                        }

                        return true;
                    }
                });

                break;
            }
            case R.id.function_motion_offset: {
                String project = null;

                if (getString(R.string.label_smart_project_custom).equalsIgnoreCase(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null))) {
                    project = getString(R.string.label_smart_project_custom);
                } else {
                    project = mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null);
//				Log.i("ROBOTIS", "### " + PRODUCT_NAME + " : " + project + " : " + ((ApplicationROBOTIS) getApplicationContext()).PROJET_DIR + " : " + ((ApplicationROBOTIS) getApplicationContext()).PROJECT_NAME);
                }

                boolean hasAllOffsetImages = true;
                for (int i = 0; i < 4; i++) {
                    File offsetFile = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + ((ApplicationROBOTIS) getApplicationContext()).PROJECT_NAME + "_0" + (i + 1) + ".offset");
                    if (!offsetFile.exists()) {
                        hasAllOffsetImages = false;
                        break;
                    }
                }

                if (!hasAllOffsetImages) {
                    Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.motion_offset_not_support), Toast.LENGTH_SHORT).show();
                    break;
                }

                Intent intent = null;
                String address = PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);

                if (address == null) {
                    Toast.makeText(getApplicationContext(), getApplicationContext().getString(R.string.no_connection_history) + " 04", Toast.LENGTH_SHORT).show();
                    intent = new Intent(getApplicationContext(), DeviceListActivity.class);
                    startActivityForResult(intent, DeviceListActivity.REQ_CODE);
                } else {
                    intent = new Intent(getApplicationContext(), MotionOffsetActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    intent.putExtra(MotionOffsetActivity.PROJECT, project);
                    startActivity(intent);
                }
                break;
            }
        }

        if (functionClass != null) {
            Intent intent = new Intent(getApplicationContext(), functionClass);
            startActivity(intent);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
