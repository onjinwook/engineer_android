
package com.robotis.stickygridheaders;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;
import com.robotis.smart.FunctionRowModel;
import com.robotis.smart.ProjectRowModel;

import java.util.Arrays;
import java.util.List;

/**
 * @author Tonic Artos
 * @param <T>
 */
public class StickyGridHeadersSimpleArrayAdapter<T> extends BaseAdapter implements
        StickyGridHeadersSimpleAdapter, OnClickListener {
	private final int PADDING = 10;
	
	
	private SharedPreferences mPref;
	
    protected static final String TAG = StickyGridHeadersSimpleArrayAdapter.class.getSimpleName();

    private int mHeaderResId;

    private LayoutInflater mInflater;

    private int mItemResId;

    private List<T> mItems;
    
    private Context mContext;

    public StickyGridHeadersSimpleArrayAdapter(Context context, List<T> items, int headerResId,
                                               int itemResId) {
        init(context, items, headerResId, itemResId);
    }

    public StickyGridHeadersSimpleArrayAdapter(Context context, T[] items, int headerResId,
                                               int itemResId) {
        init(context, Arrays.asList(items), headerResId, itemResId);
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public int getCount() {
        return mItems.size();
    }

    @Override
    public String getHeaderId(int position) {
        T item = getItem(position);
        CharSequence value;
        if (item instanceof CharSequence) {
            value = (CharSequence)item;
        } else if (item instanceof ProjectRowModel) {
            value = ((ProjectRowModel) item).groupName;
        } else if (item instanceof FunctionRowModel) {
        	value = ((FunctionRowModel) item).groupName;
        } else {
        	value = item.toString();
        }

//        return value.subSequence(0, 1).charAt(0);
        return value.toString();
    }

    @Override
    @SuppressWarnings("unchecked")
    public View getHeaderView(int position, View convertView, ViewGroup parent) {
        HeaderViewHolder holder;
        boolean projectShow = true;
        
        if (convertView == null) {
            convertView = mInflater.inflate(mHeaderResId, parent, false);
            holder = new HeaderViewHolder();
            holder.textView = (TextView)convertView.findViewById(android.R.id.text1);
            convertView.setTag(holder);
        } else {
            holder = (HeaderViewHolder)convertView.getTag();
        }

        T item = getItem(position);
        CharSequence string;
        if (item instanceof CharSequence) {
            string = (CharSequence)item;
        } else if (item instanceof ProjectRowModel) {
        	string = ((ProjectRowModel) item).groupName;
        	projectShow = ((ProjectRowModel) item).show;
        	
        	if (projectShow) {
            	holder.textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_group_show, 0);
            } else {
            	holder.textView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_group_hide, 0);
            }
        } else if (item instanceof FunctionRowModel) {
        	string = ((FunctionRowModel) item).groupName;
        } else {
            string = item.toString();
        }

        // set header text as first char in string
//        holder.textView.setText(string.subSequence(0, 1));
        holder.textView.setText(string);

        return convertView;
    }

    @Override
    public T getItem(int position) {
        return mItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    @SuppressWarnings("unchecked")
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        String string;
        
        if (convertView == null) {
            convertView = mInflater.inflate(mItemResId, parent, false);
            holder = new ViewHolder();
            holder.label = (TextView)convertView.findViewById(R.id.label);
            holder.icon = (ImageView)convertView.findViewById(R.id.icon);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder)convertView.getTag();
        }

        T item = getItem(position);
        if (item instanceof CharSequence) {
//            holder.textView.setText((CharSequence)item);
			string = item.toString();
        } else if (item instanceof ProjectRowModel) {
        	string = ((ProjectRowModel) item).projectName;
        	String group = ((ProjectRowModel) item).groupName;
        	
			if (((ProjectRowModel) item).resid > 0) {
				Display display = ((WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
				int minSize = display.getWidth() < display.getHeight() ? display.getWidth() : display.getHeight();
				int numColumns = display.getWidth() < display.getHeight() ? 2 : 3;
				int rowWidth = minSize / numColumns - PADDING * numColumns; // ���ڸ� ���� ���� getPadding ���� 0 �� ���ϵǴ� ��찡 ���� (home_item.xml �� FrameLayout �� padding ���� x 2)
				convertView.setLayoutParams(new GridView.LayoutParams(rowWidth, rowWidth + PADDING));
				
				holder.icon.setVisibility(View.VISIBLE);
				holder.icon.setImageResource(((ProjectRowModel) item).resid);
				
				if (((ProjectRowModel) item).resid != R.drawable.img_lesson_custom) {
					holder.label.setBackgroundResource(R.color.label_background);
					holder.icon.setBackgroundResource(R.color.label_background);
				} else {
					holder.label.setBackgroundResource(android.R.color.transparent);
					holder.icon.setBackgroundResource(android.R.color.transparent);
				}
				
				// �Ѵ� setBackgroundResource �� �ϴ��� setBackgroundColor �ؾ���. �׷��� ������ �̹��� ũ�Ⱑ ����
				if (string.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null))) &&
						group.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null)))) {
					convertView.setBackgroundResource(R.drawable.border_yellow_bold);
//					convertView.setBackgroundColor(Color.YELLOW);
				} else {
					convertView.setBackgroundResource(R.drawable.border_none_bold);
//					convertView.setBackgroundColor(Color.BLACK);
				}
			} else {
				holder.icon.setVisibility(View.GONE);
			}
			
			if (((ProjectRowModel) item).show) {
				convertView.setVisibility(View.VISIBLE);
			} else {
				convertView.setLayoutParams(new GridView.LayoutParams(0, PADDING));
				convertView.setVisibility(View.GONE);
			}
        } else if (item instanceof FunctionRowModel) {
        	string = ((FunctionRowModel) item).functionName;
        	String group = ((FunctionRowModel) item).groupName;
        	
			if (((FunctionRowModel) item).resid > 0) {
				holder.icon.setVisibility(View.VISIBLE);
				holder.icon.setImageResource(((FunctionRowModel) item).resid);
				
				// �Ѵ� setBackgroundResource �� �ϴ��� setBackgroundColor �ؾ���. �׷��� ������ �̹��� ũ�Ⱑ ����
				if (string.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_NAME, null))) &&
						group.equalsIgnoreCase(String.valueOf(mPref.getString(ApplicationROBOTIS.PREF_PROJECT_GROUP, null)))) {
					convertView.setBackgroundResource(R.drawable.border_yellow_bold);
//					convertView.setBackgroundColor(Color.YELLOW);
				} else {
					convertView.setBackgroundResource(R.drawable.border_none_bold);
//					convertView.setBackgroundColor(Color.BLACK);
				}
			} else {
				holder.icon.setVisibility(View.GONE);
			}
        } else {
//            holder.textView.setText(item.toString());
			string = item.toString();
        }
        
		holder.label.setText(string);

        return convertView;
    }

    private void init(Context context, List<T> items, int headerResId, int itemResId) {
    	this.mContext = context;
        this.mItems = items;
        this.mHeaderResId = headerResId;
        this.mItemResId = itemResId;
        mInflater = LayoutInflater.from(context);
        
        mPref = PreferenceManager.getDefaultSharedPreferences(context);
    }

    protected class HeaderViewHolder {
        public TextView textView;
    }

    protected class ViewHolder {
        public TextView label;
    	public ImageView icon;
    }

    private setOnSubItemClickListener listener;
    public interface setOnSubItemClickListener {
        public void onSubItemClick(View view);
    }
    
    public void setOnSubItemClickListener(setOnSubItemClickListener listener) {
    	this.listener = listener;
    }
    
	@Override
	public void onClick(View v) {
		if (listener != null) {
			listener.onSubItemClick(v);			
		}
	}
}
