package com.robotis.smart;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ImageView mImageView;
    public static boolean isFirstStart = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(getString(R.string.app_name));

        mImageView = new ImageView(getApplicationContext());
        setContentView(mImageView);

//        mImageView.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.loading_page)));
//        mImageView.setScaleType(ImageView.ScaleType.FIT_XY);

        Log.d("", "여기 먼저 들어오나.");
        //requestBtPermissionForAboveS();
        if (!hasPermission()) {
            requestPermission();
            //requestBtPermissionForAboveS();
        } else {
//            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
            startActivity(intent);

            finish();
        }
    }

    @Override
    protected void onDestroy() {
        try {
            ((BitmapDrawable) mImageView.getDrawable()).getBitmap().recycle();
        } catch (Exception e) {

        }

        super.onDestroy();
    }

    private static final int PERMISSIONS_REQUEST = 1;
    private static final String PERMISSION_CAMERA = Manifest.permission.CAMERA;
    private static final String PERMISSION_WRITE_EXTERNAL_STORAGE= Manifest.permission.WRITE_EXTERNAL_STORAGE;
    private static final String PERMISSION_RECORD_AUDIO = Manifest.permission.RECORD_AUDIO;
    private static final String PERMISSION_BLUETOOTH = Manifest.permission.BLUETOOTH;
    private static final String PERMISSION_BLUETOOTH_ADMIN = Manifest.permission.BLUETOOTH_ADMIN;
    private static final String PERMISSION_WAKE_LOCK = Manifest.permission.WAKE_LOCK;
    private static final String PERMISSION_INTERNET = Manifest.permission.INTERNET;
    private static final String PERMISSION_MODIFY_AUDIO_SETTINGS = Manifest.permission.MODIFY_AUDIO_SETTINGS;
//    private static final String PERMISSION_RECEIVE_SMS = Manifest.permission.RECEIVE_SMS;
//    private static final String PERMISSION_READ_SMS = Manifest.permission.READ_SMS;
    private static final String PERMISSION_VIBRATE = Manifest.permission.VIBRATE;
    private static final String PERMISSION_ACCESS_WIFI_STATE = Manifest.permission.ACCESS_WIFI_STATE;
    private static final String PERMISSION_ACCESS_NETWORK_STATE = Manifest.permission.ACCESS_NETWORK_STATE;
    private static final String PERMISSION_ACCESS_COARSE_LOCATION = Manifest.permission.ACCESS_COARSE_LOCATION;
    private static final String PERMISSION_ACCESS_FINE_LOCATION = Manifest.permission.ACCESS_FINE_LOCATION;
    private static final String PERMISSION_READ_PHONE_STATE = Manifest.permission.READ_PHONE_STATE;
    private static final String PERMISSION_READ_EXTERNAL_STORAGE = Manifest.permission.READ_EXTERNAL_STORAGE;
    private static final String PERMISSION_CHANGE_WIFI_STATE = Manifest.permission.CHANGE_WIFI_STATE;

//    private static final String PERMISSION_BLUETOOTH_CONNECT = Manifest.permission.BLUETOOTH_CONNECT;

    private boolean hasPermission() {
        // OJW5014_20250902 - 삭제
        /*
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean permissionCheckResult = checkSelfPermission(PERMISSION_CAMERA) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_BLUETOOTH) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_BLUETOOTH_ADMIN) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_WAKE_LOCK) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_INTERNET) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_MODIFY_AUDIO_SETTINGS) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_VIBRATE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_WIFI_STATE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_NETWORK_STATE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_CHANGE_WIFI_STATE) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED ;
//            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                boolean permissionForBluetoothNew = checkSelfPermission(Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED&&
//                        checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
//                permissionCheckResult = permissionCheckResult && permissionForBluetoothNew;
//            }
            return permissionCheckResult;
        } else {
            return true;
        }
        */
        // OJW5014_20250902 - 대체
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean permissionCheckResult = checkSelfPermission(PERMISSION_CAMERA) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    checkSelfPermission(PERMISSION_READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;

            // Android 13 (API 33) 이상에서는 미디어 권한 확인
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionCheckResult = permissionCheckResult &&
                        checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED &&
                        checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                        checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED &&
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            } else {
                // Android 13 미만에서는 기존 스토리지 권한 확인
                permissionCheckResult = permissionCheckResult &&
                        checkSelfPermission(PERMISSION_WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                        checkSelfPermission(PERMISSION_READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
            }

            // Android 12 (API 31) 이상에서는 새로운 Bluetooth 권한 확인
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionCheckResult = permissionCheckResult &&
                        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                        checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
            }

            return permissionCheckResult;
        } else {
            return true;
        }
    }

    private void requestPermission() {
        // OJW5014_20250902 - 삭제
        /*
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ArrayList<String> permissionList = new ArrayList<String>() {
                {
                    add(PERMISSION_CAMERA);
                    add(PERMISSION_WRITE_EXTERNAL_STORAGE);
                    add(PERMISSION_RECORD_AUDIO);
                    add(PERMISSION_BLUETOOTH);
                    add(PERMISSION_BLUETOOTH_ADMIN);
                    add(PERMISSION_WAKE_LOCK);
                    add(PERMISSION_INTERNET);
                    add(PERMISSION_MODIFY_AUDIO_SETTINGS);
                    add(PERMISSION_VIBRATE);
                    add(PERMISSION_ACCESS_WIFI_STATE);
                    add(PERMISSION_ACCESS_NETWORK_STATE);
                    add(PERMISSION_ACCESS_COARSE_LOCATION);
                    add(PERMISSION_ACCESS_FINE_LOCATION);
                    add(PERMISSION_READ_PHONE_STATE);
                    add(PERMISSION_READ_EXTERNAL_STORAGE);
                    add(PERMISSION_RECORD_AUDIO);
                    add(PERMISSION_CHANGE_WIFI_STATE);
                }
            };

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionList.add(Manifest.permission.BLUETOOTH_CONNECT);
                permissionList.add(Manifest.permission.BLUETOOTH_SCAN);
            }

            String[] permissionArray = new String[permissionList.size()];
            int size = 0;
            for(String tmp:permissionList) {
                permissionArray[size++] = tmp;
            }

            requestPermissions(permissionArray, PERMISSIONS_REQUEST);

//            requestPermissions(new String[] {
//                    PERMISSION_CAMERA, PERMISSION_WRITE_EXTERNAL_STORAGE,
//                    PERMISSION_RECORD_AUDIO, PERMISSION_BLUETOOTH,
//                    PERMISSION_BLUETOOTH_ADMIN, PERMISSION_WAKE_LOCK,
//                    PERMISSION_INTERNET, PERMISSION_MODIFY_AUDIO_SETTINGS,
////                    PERMISSION_RECEIVE_SMS, PERMISSION_READ_SMS,
//                    PERMISSION_VIBRATE, PERMISSION_ACCESS_WIFI_STATE,
//                    PERMISSION_ACCESS_NETWORK_STATE, PERMISSION_ACCESS_COARSE_LOCATION,
//                    PERMISSION_ACCESS_FINE_LOCATION, PERMISSION_READ_PHONE_STATE,
//                    PERMISSION_READ_EXTERNAL_STORAGE, PERMISSION_RECORD_AUDIO,
//                    PERMISSION_CHANGE_WIFI_STATE
//            }, PERMISSIONS_REQUEST);
        }
        */

        // OJW5014_20250902 - 대체
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // dangerous permission만 요청 (normal permission은 자동 부여됨)
            ArrayList<String> permissionList = new ArrayList<String>() {
                {
                    add(PERMISSION_CAMERA);
                    add(PERMISSION_RECORD_AUDIO);
                    add(PERMISSION_ACCESS_COARSE_LOCATION);
                    add(PERMISSION_ACCESS_FINE_LOCATION);
                    add(PERMISSION_READ_PHONE_STATE);
                }
            };

            // Android 13 (API 33) 이상에서는 새로운 미디어 권한과 알림 권한 사용
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionList.add(Manifest.permission.READ_MEDIA_IMAGES);
                permissionList.add(Manifest.permission.READ_MEDIA_AUDIO);
                permissionList.add(Manifest.permission.READ_MEDIA_VIDEO);
                permissionList.add(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                // Android 13 미만에서는 기존 스토리지 권한 사용
                permissionList.add(PERMISSION_WRITE_EXTERNAL_STORAGE);
                permissionList.add(PERMISSION_READ_EXTERNAL_STORAGE);
            }

            // Android 12 (API 31) 이상에서는 새로운 Bluetooth 권한 추가
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionList.add(Manifest.permission.BLUETOOTH_CONNECT);
                permissionList.add(Manifest.permission.BLUETOOTH_SCAN);
            }

            String[] permissionArray = new String[permissionList.size()];
            int size = 0;
            for(String tmp:permissionList) {
                permissionArray[size++] = tmp;
            }

            requestPermissions(permissionArray, PERMISSIONS_REQUEST);
        }
    }

    private void requestBtPermissionForAboveS() {
//        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            requestPermissions(new String[] {
//                    PERMISSION_BLUETOOTH_CONNECT,
//                    Manifest.permission.BLUETOOTH_SCAN,
//            }, PERMISSIONS_REQUEST);
//        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (hasPermission()) {
            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
            startActivity(intent);
            finish();
        } else {
            AlertDialog.Builder localBuilder = new AlertDialog.Builder(this);

            final AlertDialog dialog = localBuilder.setTitle(R.string.permission_settings)
                    .setMessage(R.string.permission_settings_desc)
                    .setCancelable(false)
                    .setPositiveButton(R.string.permission_ok, new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface paramAnonymousDialogInterface, int paramAnonymousInt){
                            try {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                        .setData(Uri.parse("package:" + getPackageName()));
                                startActivity(intent);
                                finish();
                            } catch (ActivityNotFoundException e) {
                                e.printStackTrace();
                                Intent intent = new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
                                startActivity(intent);
                                finish();
                            }
                        }})
                    .setNegativeButton(R.string.permission_cancel, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface paramAnonymousDialogInterface, int paramAnonymousInt) {
                            Toast.makeText(getApplication(),R.string.permission_cancel_desc,Toast.LENGTH_SHORT).show();
                            finish();
                        }})
                    .create();
            dialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface arg) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.BLACK);
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.BLACK);
                }
            });

            dialog.show();
        }
    }
}