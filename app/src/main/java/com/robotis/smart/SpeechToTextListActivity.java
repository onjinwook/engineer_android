package com.robotis.smart;

import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.DB;
import com.robotis.smart.util.Utils;

import java.util.ArrayList;

public class SpeechToTextListActivity extends TextListActivity {

	CustomRecognizerDialog mRecognizerDlg;
	boolean mTrainMode = false;

	class TextViewAdapter extends BaseAdapter implements View.OnClickListener {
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
			wrapper.getItemNo().setTag(position);
			wrapper.getItemNo().setOnClickListener(this);
			wrapper.getItemNo().setTextColor(rowModel.color);

			wrapper.getText().setText(rowModel.text);
			wrapper.getText().setTextColor(rowModel.color);

			return row;
		}

		@Override
		public void onClick(View v) {
			mClickedLineNo = Integer.parseInt(v.getTag().toString());
			showItemMenu();
		}
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		super.setMode(getString(R.string.stt));

		mRecognizerDlg = new CustomRecognizerDialog(this);
		mRecognizerDlg.setOnDismissListener(new OnDismissListener() {
			@Override
			public void onDismiss(DialogInterface dialog) {
				ArrayList<String> results = mRecognizerDlg.getResultList();
				boolean found = false;

				if (mTrainMode) { // 占싣뤄옙 占쏙옙占쏙옙占� 占쏙옙占�
					String[] trainings = mTextList.get(mClickedLineNo).etc != null ? mTextList.get(mClickedLineNo).etc.split(",") : new String[1];

					// 占싱뱄옙 占쏙옙溝占� 占쏙옙占쏙옙占쏙옙 占쌍댐옙占쏙옙 占쏙옙占싹몌옙 占쏙옙占� 占쏙옙占쏙옙 占쏙옙占쏙옙
					for (int indexA = results.size() - 1; indexA >= 0; indexA--) {
						for (int indexB = trainings.length - 1; indexB >= 0; indexB--) {
							try {
								if (results.get(indexA).replace(" ", "").equalsIgnoreCase(trainings[indexB].replace(" ", ""))) {
									results.remove(indexA);
									break;
								}
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					}

					if (results.size() == 0) {
						Toast.makeText(getApplicationContext(), getString(R.string.no_train_list_description), Toast.LENGTH_SHORT).show();
					} else {
//						final String result = results.toString().replace("[", "").replace("]", "");
//						TextView textView = new TextView(getApplicationContext());
//						textView.setPadding(20, 0, 20, 0);
//						textView.setText(getString(R.string.train_list_description) + "\n\n" + result);
//						AlertDialog.Builder builder = new AlertDialog.Builder(SpeechToTextListActivity.this);
//						builder.setTitle(mTextList.get(mClickedLineNo).text);
//						builder.setView(textView);
//						builder.setPositiveButton(getApplicationContext().getString(R.string.label_confirm), new DialogInterface.OnClickListener() {
//							@Override
//							public void onClick(DialogInterface dialog, int which) {
//								// 占쏙옙占쏙옙占� 占쏙옙占쏙옙 占쏙옙占쏙옙占쏙옙트 占쏙옙
//								ContentValues values = new ContentValues();
//								values.put(DB_DIR.TextTable.TEXT, mTextList.get(mClickedLineNo).text);
//								if (mTextList.get(mClickedLineNo).etc == null) {
//									// 처占쏙옙 占쏙옙占쏙옙求占� 占쏙옙占�, .etc 占쏙옙 null 占싱므뤄옙 result 占쏙옙 占쏙옙占�
//									values.put(DB_DIR.TextTable.ETC, result);
//								} else {
//									values.put(DB_DIR.TextTable.ETC, mTextList.get(mClickedLineNo).etc + "," + result);
//								}
//
//								replaceItem(mClickedLineNo, values);
//							}
//						});
//						builder.setNegativeButton(getApplicationContext().getString(R.string.label_cancel), null);
//					    builder.create().show();

						final String result = results.toString().replace("[", "").replace("]", "");
						TextView textView = new TextView(getApplicationContext());
						textView.setPadding(20, 0, 20, 0);
						textView.setTextColor(Color.BLACK);
						textView.setText(getString(R.string.train_list_description) + "\n\n" + result);

						new MaterialStyledDialog.Builder(SpeechToTextListActivity.this)
								.setTitle(mTextList.get(mClickedLineNo).text)
								.setStyle(Style.HEADER_WITH_TITLE)
								.setCancelable(true)
								.setScrollable(true, 15)
								.setCustomView(textView, 10, 20, 10, 0)
								.setNegativeText("Cancel")
								.setPositiveText("OK")
								.onPositive(new MaterialDialog.SingleButtonCallback() {
									@Override
									public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
										// 占쏙옙占쏙옙占� 占쏙옙占쏙옙 占쏙옙占쏙옙占쏙옙트 占쏙옙
										ContentValues values = new ContentValues();
										values.put(DB.TextTable.TEXT, mTextList.get(mClickedLineNo).text);
										if (mTextList.get(mClickedLineNo).etc == null) {
											// 처占쏙옙 占쏙옙占쏙옙求占� 占쏙옙占�, .etc 占쏙옙 null 占싱므뤄옙 result 占쏙옙 占쏙옙占�
											values.put(DB.TextTable.ETC, result);
										} else {
											values.put(DB.TextTable.ETC, mTextList.get(mClickedLineNo).etc + "," + result);
										}

										replaceItem(mClickedLineNo, values);
									}
								})
								.show();
					}
				} else {
					for (TextRowModel rowModel : mTextList) {
						rowModel.color = Color.LTGRAY;
					}

					// 占쎌선 占쌔쏙옙트占쏙옙 占쏙옙
					for (String result : results) {
						for (TextRowModel rowModel : mTextList) {
							if (result.trim().replace(" ", "")
									.equalsIgnoreCase(rowModel.text.trim().replace(" ", ""))) {
								rowModel.color = Color.YELLOW;
								found = true;
								break;
							}
						}

						if (found) {
							break;
						}
					}

					// 占쏙옙 찾占쏙옙 占쏙옙占� .etc 占쏙옙占쏙옙 ",占쏙옙占쏙옙占�," 占쏙옙占승뤄옙 占쏙옙환占싹울옙 占쏙옙
					if (!found) {
						for (String result : results) {
							for (TextRowModel rowModel : mTextList) {
								if (rowModel.etc != null) {
									if (("," + rowModel.etc.trim().replace(" ", "") + ",").indexOf(("," + result.trim().replace(" ", "") + ",")) >= 0) {
										rowModel.color = Color.YELLOW;
										found = true;
										break;
									}
								}
							}

							if (found) {
								break;
							}
						}
					}

					((TextViewAdapter) mListView.getAdapter()).notifyDataSetChanged();

					if (!found) {
						Toast.makeText(getApplicationContext(), getString(R.string.not_mached), Toast.LENGTH_SHORT).show();
					}
				}

				mTrainMode = false;
			}
		});

//		TextView microphone = (TextView) findViewById(R.id.microphone);
//		microphone.setVisibility(View.VISIBLE);
//		microphone.setOnClickListener(new OnClickListener() {
//
//			@Override
//			public void onClick(View v) {
//				mRecognizerDlg.show();
//			}
//		});

		mListView.setAdapter(new TextViewAdapter(this));

		mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int posotion, long id) {
				Toast.makeText(getApplicationContext(), getString(R.string.stt_description), Toast.LENGTH_SHORT).show();
				new Handler().postDelayed(new Runnable() {
					@Override
					public void run() {
						mRecognizerDlg.show();
					}
				}, 1000);
//				mRecognizerDlg.show();
			}
		});
	}

	private void showItemMenu() {
		final String[] items = new String[] {getString(R.string.change_item_no), getString(R.string.replace_item), getString(R.string.delete_item), getString(R.string.train_item)};

		final ListView listView = new ListView(getApplicationContext());
		listView.setAdapter(new ArrayAdapter<String>(getApplicationContext(), R.layout.simple_list_item_1, items));
		listView.setDivider(new ColorDrawable(getResources().getColor(R.color.home_activity_divider)));
		listView.setDividerHeight(1);

		Utils.setListViewHeightBasedOnChildren(listView);
//		DisplayMetrics metrics = new DisplayMetrics();
//		getActivity().getWindowManager().getDefaultDisplay().getMetrics(metrics);
//		ViewGroup.LayoutParams params = new LinearLayoutCompat.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, metrics.heightPixels / 2);
//		listView.setLayoutParams(params);

		final MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(SpeechToTextListActivity.this)
				.setTitle("[" + mTextList.get(mClickedLineNo).itemNo + "] " + mTextList.get(mClickedLineNo).text)
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(true)
				.setScrollable(true, 15)
				.setCustomView(listView, 10, 20, 10, 0)
				.show();

		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
				if (items[i].equals(getString(R.string.change_item_no))) {
					ArrayList<String> itemNoList = new ArrayList<String>();
					for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
						itemNoList.add(Integer.toString(index));
					}

					for (int index = 0; index < mTextList.size(); index++) {
						if (index != mClickedLineNo) {
							int located = itemNoList.indexOf(Integer.toString(mTextList.get(index).itemNo));
							if (located >= 0) {
								itemNoList.remove(located);
							}
						}
					}

					final String[] items = new String[itemNoList.size()];
					itemNoList.toArray(items);

					dialogItemNo(itemNoList, items);
				} else if (items[i].equals(getString(R.string.replace_item))) {
					dialogText(mTextList.get(mClickedLineNo).text);
				} else if (items[i].equals(getString(R.string.delete_item))) {
					deleteItem(mClickedLineNo);
				} else if (items[i].equals(getString(R.string.train_item))) {
					new Handler().postDelayed(new Runnable() {
						@Override
						public void run() {
							mRecognizerDlg.show();
						}
					}, 1000);
//					mRecognizerDlg.show();
					mTrainMode = true;
				}
				dialog.dismiss();
			}
		});
	}

//	@Override
//	public void setQuickAction() {
//		super.setQuickAction();
//
//		ActionItem trainingItem = new ActionItem(QuickAction.ID_TRAIN_ITEM, getString(R.string.train_item), getResources().getDrawable(R.drawable.ic_train));
//		mEditItem.addActionItem(trainingItem);
//		mEditItem.setOnActionItemClickListener(new OnActionItemClickListener() {
//			@Override
//			public void onItemClick(QuickAction source, int pos, int actionId) {
//				switch (actionId) {
//					case QuickAction.ID_EDIT_ITEM:
//
//						ArrayList<String> itemNoList = new ArrayList<String>();
//						for (int index = 1; index <= ControlTable.MAX_CUSTOM_NUMBER; index++) {
//							itemNoList.add(Integer.toString(index));
//						}
//
//						for (int index = 0; index < mTextList.size(); index++) {
//							if (index != mClickedLineNo) {
//								int located = itemNoList.indexOf(Integer.toString(mTextList.get(index).itemNo));
//								if (located >= 0) {
//									itemNoList.remove(located);
//								}
//							}
//						}
//
//						final String[] items = new String[itemNoList.size()];
//						itemNoList.toArray(items);
//
//						dialogItemNo(itemNoList, items);
//						break;
//					case QuickAction.ID_REPLACE_ITEM:
//						dialogText(mTextList.get(mClickedLineNo).text);
//						break;
//					case QuickAction.ID_DELETE_ITEM:
//						deleteItem(mClickedLineNo);
//						break;
//					case QuickAction.ID_TRAIN_ITEM:
//						mRecognizerDlg.show();
//						mTrainMode = true;
//						break;
//					default:
//						break;
//				}
//			}
//		});
//	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}
}
