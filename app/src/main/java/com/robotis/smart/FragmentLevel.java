package com.robotis.smart;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.BTConnection;
import com.robotis.smart.data.ProjectInfo;
import com.robotis.smart.util.Dir;
import com.robotis.ui.connection.DeviceListActivity;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static com.robotis.smart.HomeActivity.BT_OUT;

public class FragmentLevel extends Fragment implements OnClickListener {
	private Context mContext;
	private Activity mActivity;

	View mRootView;

	SharedPreferences mPref;
	String mGroupName;
	String mLevelName;

	ArrayList<String> mProjectFolders = new ArrayList<String>();
	ArrayList<String> mProjectImages = new ArrayList<String>();
	ArrayList<String> mProjectNames = new ArrayList<String>();

	public void initProjectList() {
		mLevelName = getArguments().getString("levelName");

		mProjectFolders.clear();
		String[] folders = getArguments().getStringArray("folderNameList");
		for (int i = 0; i < folders.length; i++) {
			mProjectFolders.add(folders[i]);
		}

		mProjectImages.clear();
		String[] images = getArguments().getStringArray("folderNameList");
		for (int i = 0; i < images.length; i++) {
			mProjectImages.add(images[i] + ".image");
		}

		mProjectNames.clear();
		String[] titles = getArguments().getStringArray("titleNameList");
		for (int i = 0; i < images.length; i++) {
			mProjectNames.add(titles[i]);
		}
	}

	public FragmentLevel() {
		super();
	}

	@Override
	public void onAttach(Activity activity) {
		mActivity = activity;
		mContext = activity.getApplicationContext();
		mPref = PreferenceManager.getDefaultSharedPreferences(mContext);
		mGroupName = getString(R.string.label_smart_project_example);
//		mGroupName = getString(R.string.label_smart_project_custom);
		
		super.onAttach(activity);
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
	}

	@Override
	public void onResume() {
		super.onResume();
		
//		setLayout();
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
	}

	public static FragmentLevel newInstance(ProjectInfo projectInfo) {
		FragmentLevel f = new FragmentLevel();

		Bundle args = new Bundle();
		args.putString("levelName", projectInfo.levelName);
		args.putStringArray("folderNameList", Arrays.copyOf(projectInfo.folderNameList.toArray(), projectInfo.folderNameList.toArray().length,String[].class));
		args.putStringArray("titleNameList", Arrays.copyOf(projectInfo.titleNameList.toArray(), projectInfo.titleNameList.toArray().length,String[].class));
		f.setArguments(args);

		return f;
	}


	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
		mRootView = inflater.inflate(R.layout.list_view_level, null);

		// set layouts.
		setLayout();
		
		return mRootView;
	}

	@Override
	public void onDestroyView() {
		recycleImages();
		super.onDestroyView();
	}

	public void recycleImages() {
        Drawable drawable = ((ImageView) mRootView.findViewById(R.id.category_info_image)).getDrawable();
        if (drawable instanceof BitmapDrawable) {
            Bitmap b = ((BitmapDrawable)drawable).getBitmap();
            if (b != null) {
                b.recycle();
            }
        }

		LinearLayout viewP0 = ((LinearLayout) mRootView.findViewById(R.id.root));
		try {
			for (int idxP0 = 0; idxP0 < viewP0.getChildCount(); idxP0++) {
				LinearLayout viewP1 = ((LinearLayout) viewP0.getChildAt(idxP0));
				for (int idxP1 = 0; idxP1 < viewP1.getChildCount(); idxP1++) {
					FrameLayout viewExam0 = (FrameLayout) viewP1.getChildAt(idxP1);
					for (int idxExam0 = 0;  idxExam0 < viewExam0.getChildCount(); idxExam0++) {
						LinearLayout viewExam1 = ((LinearLayout) viewExam0.getChildAt(idxExam0));
						for (int idxExam1 = 0;  idxExam1 < viewExam1.getChildCount(); idxExam1++) {
							if (viewExam1.getChildAt(idxExam1) instanceof ImageView) {
								Drawable d = ((ImageView) viewExam1.getChildAt(idxExam1)).getDrawable();
								if (d instanceof BitmapDrawable) {
									Bitmap b = ((BitmapDrawable)d).getBitmap();
									if (b != null) {
										b.recycle();
//										Log.i("ROBOTIS", "### image is recycled in homeActivity.");
									}
								} // 현재로서는 BitmapDrawable 이외의 drawable 들에 대한 직접적인 메모리 해제는 불가능하다.

								if (d != null) {
									d.setCallback(null);
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		
		if (requestCode == DeviceListActivity.REQ_CODE && resultCode == Activity.RESULT_OK) {
//			Intent intent = new Intent(mContext, SmartActivity.class);
//			intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
//			startActivity(intent);
		}
	}

	public void setLayout() {
		recycleImages();
		initProjectList();
		
		// get folder list.
		ArrayList<String> projectList = new ArrayList<String>();
		if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mGroupName)) { // TODO 에러남 fragment (layout) 이 attach 안되었는데 호출?
//			Log.i("ROBOTIS", "### ApplicationROBOTIS.SYSTEM_DIR : " + ApplicationROBOTIS.SYSTEM_DIR);
			projectList = getProjectList(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR);
			for (int i = mProjectFolders.size() - 1; i >= 0; i--) {
				if (projectList.indexOf(mProjectFolders.get(i)) < 0) {
					mProjectFolders.remove(i);
					mProjectImages.remove(i);
					mProjectNames.remove(i);
				}
			}
			projectList.clear();
			projectList.addAll(mProjectFolders);
		} else {
			projectList = getProjectList(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR);
		}
		
		// to seta  button size.
		int rowLayoutpadding = 20;

		DisplayMetrics dm = new DisplayMetrics();
		getActivity().getWindowManager().getDefaultDisplay().getMetrics(dm);
		int winWidth = dm.widthPixels - rowLayoutpadding * 2;
		int winHeight = dm.heightPixels;
		// set a button size.

		int size = winWidth > winHeight ? winWidth / 3 : winWidth / 2;
		size = (int) (size * 0.95f);

		// set rowCount and columnCount.
		int rowCount = 0;
		int colCount = 0;
		
		if (winWidth > winHeight) {
			colCount = 3;
		} else {
			colCount = 2;
		}
		
		float itemCount = 0;
		
		itemCount = projectList.size();
		rowCount = (int) (Math.ceil(itemCount / colCount));
		
		((LinearLayout) mRootView.findViewById(R.id.root)).removeAllViews();
		mRootView.setPadding(rowLayoutpadding, rowLayoutpadding, rowLayoutpadding, rowLayoutpadding);

		for (int i = 0; i < rowCount; i++) {
			// for a line
			LinearLayout rowLayout = new LinearLayout(mContext);
			rowLayout.setOrientation(LinearLayout.HORIZONTAL);
			rowLayout.setGravity(Gravity.CENTER_HORIZONTAL);
//			rowLayout.setPadding(rowLayoutpadding, 0, rowLayoutpadding, 0);

			// layout params of a buton.
			LayoutParams paramsStepButtonLayout = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
//			paramsStepButtonLayout.weight = 1;
			paramsStepButtonLayout.width = size;
			paramsStepButtonLayout.height = (int) (size * 1.12f);

			paramsStepButtonLayout.setMargins(10, 10, 10, 10);
			
			for (int j = 0; j < colCount; j++) {
				String title = "";
				
				FrameLayout frameLayout = new FrameLayout(mContext);
				frameLayout.setLayoutParams(paramsStepButtonLayout);
				
				// set title and image.
				LinearLayout stepLayout = new LinearLayout(mContext);
				stepLayout.setOrientation(LinearLayout.VERTICAL);
				stepLayout.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

				TextView stepTitle = new TextView(mContext);
				stepTitle.setTextColor(Color.BLACK);

				ImageView stepImage = new ImageView(mContext);
				LayoutParams stepImageParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
				stepImageParams.weight = 1;
				stepImage.setLayoutParams(stepImageParams);
				stepImage.setScaleType(ScaleType.FIT_CENTER);
				
				if (itemCount > i * colCount + j) {
					if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mGroupName)) {
//						String titleTemp = getString(R.string.label_smart_project_example) + "/" + getString(getResources().getIdentifier(mProjectFolders.get(i * colCount + j), "string", mContext.getPackageName()));
						String titleTemp = getString(R.string.label_smart_project_example) + "/" + mProjectNames.get(i * colCount + j);
						title = titleTemp.split("/")[1];
						stepTitle.setText(title);
//						stepTitle.setBackgroundColor(Color.WHITE);
						stepTitle.setPadding(20, 0, 20, 20);

//						stepImage.setImageResource(mProjectImages.get(i * colCount + j));
						if (new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mProjectImages.get(i * colCount + j)).exists()) {
							stepImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeFile(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).SYSTEM_DIR + "/" + mProjectImages.get(i * colCount + j))));
						}
//						stepImage.setBackgroundColor(Color.WHITE);
//						stepImage.getBackground().setAlpha(215);
						
						stepLayout.setTag(new Tag(Tag.MODE_RUN, mProjectFolders.get(i * colCount + j), mProjectNames.get(i * colCount + j)));
					} else {
						title = projectList.get(i * colCount + j);
						stepTitle.setText(title);
//						stepTitle.setBackgroundColor(Color.WHITE);
						stepTitle.setPadding(20, 0, 20, 20);

//						stepImage.setImageResource(R.drawable.img_lesson_custom);
						stepImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.img_lesson_custom)));

						stepLayout.setTag(new Tag(Tag.MODE_RUN, title, title));
					}
					stepLayout.setOnClickListener(this);
				}

				stepLayout.addView(stepImage);
                stepLayout.addView(stepTitle);
                if (stepTitle.getText().toString().length() > 0) {
//					stepLayout.setBackgroundColor(Color.WHITE);
					stepLayout.setBackgroundResource(R.drawable.shadow);
				}

				frameLayout.addView(stepLayout);
				
				// set edit button.
				if (!getString(R.string.project_new).equalsIgnoreCase(title)) { // ������Ʈ �߰�
					LinearLayout empty = new LinearLayout(mContext);
					empty.setGravity(Gravity.TOP | Gravity.RIGHT);
					empty.setPadding(10, 30, 30, 10);
					
					if (itemCount > i * colCount + j) {
//						LayoutParams params = new LayoutParams(size / 2, size / 4);
						LayoutParams params = new LayoutParams(size / 6, size / 6);
						Button btnEdit = new Button(mContext);
						btnEdit.setLayoutParams(params);
//						btnEdit.setText(R.string.label_edit);
//						btnEdit.setBackgroundColor(Color.BLACK);
//						btnEdit.getBackground().setAlpha(150);
//						btnEdit.setTextColor(Color.LTGRAY);
						btnEdit.setBackgroundResource(R.drawable.btn_edit);
						
						Tag tag = null;
						if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mGroupName)) {
							tag = new Tag(Tag.MODE_EDIT, mProjectFolders.get(i * colCount + j), mProjectNames.get(i * colCount + j));
						} else {
							tag = new Tag(Tag.MODE_EDIT, title, title);
						}
						
						btnEdit.setTag(tag);
						btnEdit.setOnClickListener(this);
						
						empty.addView(btnEdit);
					}
					frameLayout.addView(empty);	
				}

//				LinearLayout empty = new LinearLayout(mContext);
//				empty.setGravity(Gravity.BOTTOM | Gravity.LEFT);
//				empty.setPadding(40, 10, 10, 40);
//				empty.addView(stepTitle);
//				frameLayout.addView(empty);

				rowLayout.addView(frameLayout);

//				if (title.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null))) &&
//						mGroupName.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null)))) {
//					stepLayout.setBackgroundResource(R.drawable.border_white_bold);
//				} else {
//					stepLayout.setBackgroundResource(R.drawable.border_none_bold);
//				}
			}
			
			((LinearLayout) mRootView.findViewById(R.id.root)).addView(rowLayout);
		}

        LinearLayout categoryInfoLayout = (LinearLayout) mRootView.findViewById(R.id.category_info_layout);
		ImageView categoryInfoImage = (ImageView) mRootView.findViewById(R.id.category_info_image);
//		TextView categoryInfoTextFirst = (TextView) mRootView.findViewById(R.id.category_info_text_first);
//        TextView categoryInfoTextSecond = (TextView) mRootView.findViewById(R.id.category_info_text_second);
//
//        categoryInfoTextFirst.setText(mLevelName);
//        if ("Spoon".equalsIgnoreCase(mLevelName)) {
//            categoryInfoImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.img_spoon)));
//            categoryInfoTextSecond.setText(getString(R.string.category_spoon_desc));
//        } else if ("Chopstick".equalsIgnoreCase(mLevelName)) {
//            categoryInfoImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.img_chopstick)));
//            categoryInfoTextSecond.setText(getString(R.string.comming_soon));
//        } else if ("Education".equalsIgnoreCase(mLevelName)) {
//            categoryInfoImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.img_education)));
//            categoryInfoTextSecond.setText(getString(R.string.comming_soon));
//        } else {
//			categoryInfoLayout.setVisibility(View.GONE);
//        }

		categoryInfoImage.setImageDrawable(new BitmapDrawable(getResources(), BitmapFactory.decodeResource(getResources(), R.drawable.img_robotis_engineer_logo)));
		categoryInfoImage.setPadding(30, 0, 30, 0);
	}

	class Tag {
		public static final int MODE_RUN = 0;
		public static final int MODE_EDIT = 1;

		int mode;
		String projectFolder;
		String projectName;
		
		public Tag(int mode, String projectFolder, String projectName) {
			this.mode = mode;
			this.projectFolder = projectFolder;
			this.projectName = projectName;
		}
	}
	
	@Override
	public void setUserVisibleHint(boolean isVisibleToUser) {
		super.setUserVisibleHint(isVisibleToUser);
		
		if (this.isVisible()) {
			if (isVisibleToUser) {
//				Log.i("ROBOTIS", "visible to user");
			} else {
//				Log.i("ROBOTIS", "now visible to user");
			}
		}
	}
	
	@Override
	public void onClick(View v) {
		int mode = ((Tag) v.getTag()).mode;
		String projectFolder = ((Tag) v.getTag()).projectFolder;
		String projectName = ((Tag) v.getTag()).projectName;
		
		if (mode == Tag.MODE_RUN) {
			if (getString(R.string.project_new).equalsIgnoreCase(projectFolder)) {
				showAddProjectDialog();
			} else {
				changeDir(projectFolder, projectName);

				Intent intent = null;
				
				if (BTConnection.isEnableBluetooth()) {
					String address = PreferenceManager.getDefaultSharedPreferences(mContext).getString(DeviceListActivity.PREF_EXTRA_DEVICE_ADDRESS, null);
					
					if (address == null) {
						if (BT_OUT) {
							Toast.makeText(mContext, getString(R.string.connect_first), Toast.LENGTH_SHORT).show();
						} else {
							Toast.makeText(mContext, getString(R.string.no_connection_history), Toast.LENGTH_SHORT).show();
							intent = new Intent(mContext, DeviceListActivity.class);
							startActivityForResult(intent, DeviceListActivity.REQ_CODE);
							return;
						}
					} else {
						if (BT_OUT) {
							if (((ApplicationROBOTIS) mContext).mConnected) {
								intent = new Intent(mContext, SmartMaxActivity.class);
								intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
								startActivity(intent);
							} else {
								((HomeActivity) getActivity()).setActivityToRun(1);
                                if (((HomeActivity) getActivity()).doAutoConnection(true) == false) {
                                    Toast.makeText(mContext, getString(R.string.connect_first), Toast.LENGTH_SHORT).show();
                                }
							}
						} else {
							intent = new Intent(mContext, SmartActivity.class);
							intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
							startActivity(intent);
						}
					}
				} else {
					Toast.makeText(mContext, getString(R.string.enable_bluetooth_then_run_again), Toast.LENGTH_LONG).show();
					intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
					startActivity(intent);
				}
			}
		} else {
			if (getString(R.string.project_new).equalsIgnoreCase(projectFolder)) { // ������Ʈ �߰�
				showAddProjectDialog();
			} else {
				changeDir(projectFolder, projectName);

//				if (BT_OUT) {
					Intent intent = new Intent(mContext, FunctionMaxActivity.class);
					startActivity(intent);
//				} else {
//					Intent intent = new Intent(mContext, FunctionActivity.class);
//					startActivity(intent);
//				}
			}
		}
	}

	public void changeDir(String projectFolder, String projectName) {
		try {
			String projectGroup = getString(R.string.label_smart_project_custom);
			if (getString(R.string.label_smart_project_example).equalsIgnoreCase(mGroupName)) {
				projectGroup = getString(R.string.label_smart_project_example);
				Dir.changeDir(mContext,  projectFolder, projectGroup);
				
				String title = getString(R.string.label_smart_project_example) + "/" + projectName;
				mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, title.split("/")[1]).commit();
			} else {
				Dir.changeDir(mContext,  projectFolder, projectGroup);
				mPref.edit().putString(ApplicationROBOTIS.PREF_PROJECT_NAME, projectFolder).commit();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
//	private void changeLayoutBorder(View v) {
//		
//		LinearLayout rowLayout = (LinearLayout) mRootView.findViewById(R.id.root);
//		for (int i = 0; i < rowLayout.getChildCount(); i++) {
//			int stepLayoutCount = ((LinearLayout) rowLayout.getChildAt(i)).getChildCount();
//			for (int j = 0; j < stepLayoutCount; j++) {
//				((LinearLayout) rowLayout.getChildAt(i)).getChildAt(j).setBackgroundResource(R.drawable.border_none_bold);
//			}
//		}
//		
//		v.setBackgroundResource(R.drawable.border_yellow_bold);
//	}
	
	private void showAddProjectDialog() {
		final EditText editText = new EditText(getActivity().getApplicationContext());
		editText.setTextColor(Color.BLACK);

		new MaterialStyledDialog.Builder(mActivity)
				.setTitle(getString(R.string.name_project))
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setCustomView(editText, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("Ok")
				.onPositive(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						String newProjectName = editText.getText().toString().trim();
						if (newProjectName.length() > 0) {
							try {
								final ArrayList<String> projectList = new ArrayList<String>();

								File customDir = new File(((ApplicationROBOTIS)ApplicationROBOTIS.appContext).CUSTOM_DIR);
								for (File file : customDir.listFiles()) {
									if (file.isDirectory()) {
										projectList.add(file.getName());
									}
								}

								if (projectList.contains(newProjectName)) {
									Toast.makeText(mContext, getString(R.string.project_exist), Toast.LENGTH_SHORT).show();
									return;
								}

								Dir.makeDir(mContext, newProjectName);
								Toast.makeText(mContext, getString(R.string.project_added), Toast.LENGTH_SHORT).show();

								setLayout();
							} catch (Exception e) {
								Toast.makeText(mContext, getString(R.string.error_project_new), Toast.LENGTH_SHORT).show();
							}
						}
					}
				})
				.show();

//		LayoutInflater inflater = getActivity().getLayoutInflater();
//		View view = inflater.inflate(R.layout.dialog_single_edittext, null);
//
//		final EditText editText = (EditText) view.findViewById(R.id.text);
//		editText.setWidth(getActivity().getWindowManager().getDefaultDisplay().getWidth());
//
//		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//		builder.setTitle(getString(R.string.project_new));
//		builder.setView(view);
//
//		final AlertDialog dialog = builder.create();
//		dialog.setCanceledOnTouchOutside(true);
//		dialog.setOnDismissListener(new OnDismissListener() {
//			@Override
//			public void onDismiss(DialogInterface dialog) {
//				String newProjectName = editText.getText().toString().trim();
//				if (newProjectName.length() > 0) {
//					try {
//						final ArrayList<String> projectList = new ArrayList<String>();
//
//						File customDir = new File(ApplicationROBOTIS.CUSTOM_DIR);
//						for (File file : customDir.listFiles()) {
//							if (file.isDirectory()) {
//								projectList.add(file.getName());
//							}
//						}
//
//						if (projectList.contains(newProjectName)) {
//							Toast.makeText(mContext, getString(R.string.project_exist), Toast.LENGTH_SHORT).show();
//							return;
//						}
//
//						Dir.makeDir(mContext, newProjectName);
//						Toast.makeText(mContext, getString(R.string.project_added), Toast.LENGTH_SHORT).show();
//
//						setLayout();
//					} catch (Exception e) {
//						Toast.makeText(mContext, getString(R.string.error_project_new), Toast.LENGTH_SHORT).show();
//					}
//				}
//			}
//		});
//
//		editText.setOnKeyListener(new OnKeyListener() {
//			@Override
//			public boolean onKey(View v, int keyCode, KeyEvent event) {
//				if (KeyEvent.KEYCODE_ENTER == keyCode && KeyEvent.ACTION_UP == event.getAction()) {
//					dialog.dismiss();
//					return true;
//				}
//				return false;
//			}
//		});
//
//		dialog.show();
	}
	
	private ArrayList<String> getProjectList(String folder) {
		ArrayList<String> projects =  new ArrayList<String>();
		
		try {
			Dir.checkDir(folder);
			File dir = new File(folder);
			for (File file : dir.listFiles()) {
				if (file.isDirectory()) {
					projects.add(file.getName());
				}
			}
			
			Collections.sort(projects);
			projects.add(0, getString(R.string.project_new));
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return projects;
	}
}