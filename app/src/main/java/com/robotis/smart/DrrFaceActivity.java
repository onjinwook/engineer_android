package com.robotis.smart;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.bumptech.glide.Glide;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.db.DB;
import com.robotis.smart.db.DBHelper;
import com.robotis.smart.photoEditor.PhotoEditorViewCustom;
import com.robotis.smart.photoEditor.PropertiesBSFragment;
import com.robotis.smart.photoEditor.TextEditorDialogFragment;
import com.robotis.smart.util.Utils;

import java.io.File;
import java.io.IOException;

import ja.burhanrashid52.photoeditor.OnPhotoEditorListener;
import ja.burhanrashid52.photoeditor.PhotoEditor;
import ja.burhanrashid52.photoeditor.SaveSettings;
import ja.burhanrashid52.photoeditor.ViewType;

import static com.robotis.smart.MediaListActivity.MEDIA_TYPE_BG_IMAGE;

public class DrrFaceActivity extends AppCompatActivity implements OnPhotoEditorListener, PropertiesBSFragment.Properties {

	public static final String DRR_FACE_FILE = ".custom.png";

	private final int PICK_FROM_GALLERY = 1;

	PhotoEditorViewCustom mPhotoEditorView;
	PhotoEditor mPhotoEditor;

	private PropertiesBSFragment mPropertiesBSFragment;
	private ProgressDialog mProgressDialog;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// Android 16(API 36) 미만에서만 방향 고정 (Android 16+에서는 대형 화면 기기에서 무시됨)
		if (Build.VERSION.SDK_INT < 36) {
			setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
		}

		setContentView(R.layout.drr_face);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		Drawable d = BitmapDrawable.createFromPath(getBackgroundImage());
		ImageView bg = findViewById(R.id.backgroundImage);
		Glide.with(this).load(d).into(bg);

		ImageView checkerBoard = findViewById(R.id.checkerBoard);
		checkerBoard.setBackground(Utils.createCheckerBoard(getResources(), 16));
		checkerBoard.setAlpha(0.5f);

		mPhotoEditorView = findViewById(R.id.photoEditorView);
		mPhotoEditor = new PhotoEditor.Builder(this, mPhotoEditorView)
				.setPinchTextScalable(true)
//				.setDefaultTextTypeface(mTextRobotoTf)
//				.setDefaultEmojiTypeface(mEmojiTypeFace)
				.build();
		mPhotoEditor.setOnPhotoEditorListener(this);
		mPhotoEditorView.getSource().setImageResource(R.drawable.img_empty);

		mPhotoEditor.setBrushColor(Color.BLACK);
		mPhotoEditor.setBrushSize(10);
		mPhotoEditor.setBrushDrawingMode(true);

		mPropertiesBSFragment = new PropertiesBSFragment();
        mPropertiesBSFragment.setPropertiesChangeListener(this);
	}

	public String getBackgroundImage() {
	    String path = null;
        try {
            String language = ApplicationROBOTIS.isUserProject(getApplicationContext()) ? "" : "-" + ApplicationROBOTIS.getLanguageByDbFile(getApplicationContext());
            DBHelper dbHelper = new DBHelper(getApplicationContext(), language);
            SQLiteDatabase db = dbHelper.getReadableDB();
            String selection = DB.MediaTable.TYPE + "=" + "'" + MEDIA_TYPE_BG_IMAGE + "'" + " AND " + DB.MediaTable.ITEM_NO + "=" + "100";
            String sortOrder = DB.MediaTable.ITEM_NO + " ASC";
            SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
            queryBuilder.setTables(DB.MediaTable.TABLE_NAME);
            Cursor cursor = queryBuilder.query(db, new String[] {}, selection,
                    null, null, null, sortOrder);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String fileName = cursor.getString(cursor.getColumnIndex(DB.MediaTable.FILE_NAME));
                    path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName + ApplicationROBOTIS.HIDDEN_TAG;
                    if (!new File(path).exists()) {
                        path = ((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR + "/" + fileName;
                    }
                }
                cursor.close();
            }
            db.close();
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), getString(R.string.error_db), Toast.LENGTH_SHORT).show();
        }

        return path;
    }

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case android.R.id.home:
				onBackPressed();
				return true;
			case R.id.brush:
				mPropertiesBSFragment.show(getSupportFragmentManager(), mPropertiesBSFragment.getTag());
				break;
			case R.id.text:
                TextEditorDialogFragment textEditorDialogFragment = TextEditorDialogFragment.show(this);
                textEditorDialogFragment.setOnTextEditorListener(new TextEditorDialogFragment.TextEditor() {
                    @Override
                    public void onDone(String inputText, int colorCode) {
                        mPhotoEditor.addText(inputText, colorCode);
                    }
                });
				break;
			case R.id.eraser:
				mPhotoEditor.brushEraser();
				break;
			case R.id.sticker:
				Intent intent=new Intent(Intent.ACTION_PICK);

				try {
					intent.setType(android.provider.MediaStore.Images.Media.CONTENT_TYPE);
					String[] mimeTypes = {"image/png"};
					intent.putExtra(Intent.EXTRA_MIME_TYPES,mimeTypes);
					startActivityForResult(intent, PICK_FROM_GALLERY);
				} catch (Exception e) {
					try {
						intent.setType("images/*");
						String[] mimeTypes = {"image/png"};
						intent.putExtra(Intent.EXTRA_MIME_TYPES,mimeTypes);
						startActivityForResult(intent, PICK_FROM_GALLERY);
					} catch (Exception e1) {
						Toast.makeText(getApplicationContext(), getString(R.string.activity_not_found), Toast.LENGTH_LONG).show();
					}
				}
				break;
			case R.id.undo:
				mPhotoEditor.undo();
				break;
			case R.id.redo:
				mPhotoEditor.redo();
				break;
			case R.id.save:
				saveImage();
				break;
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);

		switch (requestCode) {
			case PICK_FROM_GALLERY: {
				if (resultCode != RESULT_OK) return;
				Uri mediaCaptureUri = data.getData();
				Bitmap bitmap = null;
				try {
					bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), mediaCaptureUri);
					mPhotoEditor.addImage(bitmap);
				} catch (IOException e) {
					e.printStackTrace();
					Toast.makeText(getApplicationContext(), R.string.error_communication, Toast.LENGTH_SHORT).show();
				}
			}
		}
	}

	@SuppressLint("MissingPermission")
	private void saveImage() {
		if (requestPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
//			mPhotoEditorView.test();
			showLoading("Saving...");

			File file = new File(((ApplicationROBOTIS) getApplicationContext()).IMAGE_BG_DIR
					+ File.separator + DRR_FACE_FILE);
			try {
				file.createNewFile();

				SaveSettings saveSettings = new SaveSettings.Builder()
						.setClearViewsEnabled(false)
						.setTransparencyEnabled(false)
						.build();

				mPhotoEditor.saveAsFile(file.getAbsolutePath(), saveSettings, new PhotoEditor.OnSaveListener() {
					@Override
					public void onSuccess(@NonNull String imagePath) {
						hideLoading();
						showSnackbar("Saved Successfully");
//						mPhotoEditorView.getSource().setImageURI(Uri.fromFile(new File(imagePath)));
					}

					@Override
					public void onFailure(@NonNull Exception exception) {
						hideLoading();
						showSnackbar("Failed to save");
					}
				});
			} catch (IOException e) {
				e.printStackTrace();
				hideLoading();
				showSnackbar(e.getMessage());
			}
		}
	}

	protected void showLoading(@NonNull String message) {
		mProgressDialog = new ProgressDialog(this);
		mProgressDialog.setMessage(message);
		mProgressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
		mProgressDialog.setCancelable(false);
		mProgressDialog.show();
	}

	protected void hideLoading() {
		if (mProgressDialog != null) {
			mProgressDialog.dismiss();
		}
	}

	protected void showSnackbar(@NonNull String message) {
		View view = findViewById(android.R.id.content);
		if (view != null) {
			Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show();
		} else {
			Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
		}
	}

	public boolean requestPermission(String permission) {
		boolean isGranted = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
		if (!isGranted) {
			ActivityCompat.requestPermissions(
					this,
					new String[]{permission},
					52);
		}
		return isGranted;
	}

	@Override
	public void onBackPressed() {
		MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(DrrFaceActivity.this)
				.setTitle(R.string.exit_smart_activity_title)
				.setDescription(R.string.do_you_want_save_it)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setNegativeText(R.string.msg_exit)
				.setPositiveText(R.string.msg_save)
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						saveImage();
						new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                finish();
                            }
                        },2000);
					}
				})
                .onNegative(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        finish();
                    }
                })
				.show();
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);

		Rect rect = new Rect();
		Window window = getWindow();
	    window.getDecorView().getWindowVisibleDisplayFrame(rect);

		int width;
		int height;
		if (Build.VERSION.SDK_INT >= 30) {
			android.view.WindowMetrics metrics = getWindowManager().getCurrentWindowMetrics();
			android.graphics.Insets insets = metrics.getWindowInsets()
					.getInsetsIgnoringVisibility(android.view.WindowInsets.Type.systemBars());
			width = metrics.getBounds().width() - insets.left - insets.right;
			height = metrics.getBounds().height() - insets.top - insets.bottom;
		} else {
			Point size = new Point();
			getWindowManager().getDefaultDisplay().getSize(size);
			width = size.x;
			height = size.y;
		}
		height = height - PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getInt(HomeActivity.PREF_TITLEBAR_HEIGHT, HomeActivity.TITLEBAR_HEIGHT_VALUE);
	}

	@Override
	public void onEditTextChangeListener(View rootView, String text, int colorCode) {

	}

	@Override
	public void onAddViewListener(ViewType viewType, int numberOfAddedViews) {

	}


	/////////////////////////////////////////////////
	// OJW5014_20250901 - 삭제
	/////////////////////////////////////////////////
	/*
	@Override
	public void onRemoveViewListener(int numberOfAddedViews) {

	}
	*/
	/////////////////////////////////////////////////

	@Override
	public void onRemoveViewListener(ViewType viewType, int numberOfAddedViews) {

	}

	@Override
	public void onStartViewChangeListener(ViewType viewType) {

	}

	@Override
	public void onStopViewChangeListener(ViewType viewType) {

	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.drr_face, menu);

		return super.onCreateOptionsMenu(menu);
	}

	@Override
	public void onColorChanged(int colorCode) {
		mPhotoEditor.setBrushColor(colorCode);
	}

	@Override
	public void onOpacityChanged(int opacity) {
		mPhotoEditor.setOpacity(opacity);
	}

	@Override
	public void onBrushSizeChanged(int brushSize) {
		mPhotoEditor.setBrushSize(brushSize);
	}
}
