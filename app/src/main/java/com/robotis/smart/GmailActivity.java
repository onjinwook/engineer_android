package com.robotis.smart;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Point;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Handler.Callback;
import android.os.Message;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.smart.util.Mail;

public class GmailActivity extends AppCompatActivity implements Callback
{
	LinearLayout mLayout;
	
	Activity mActivity;
	
	Button mBtnSendTest;
	
	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		mActivity = this;

		setContentView(R.layout.preview_empty);

		Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setOverflowIcon(getResources().getDrawable(R.drawable.ico_menu));

		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
				WindowManager.LayoutParams.FLAG_FULLSCREEN);
		ActionBar actionBar = getSupportActionBar();
		actionBar.setDisplayHomeAsUpEnabled(true);

		mLayout = (LinearLayout) findViewById(R.id.root);
		mLayout.setGravity(Gravity.TOP);
		
		TextView desc = new TextView(getApplicationContext());
		desc.setGravity(Gravity.CENTER);
		desc.setText(R.string.send_gmail_desc);
		
		LinearLayout buttonLayout = new LinearLayout(getApplicationContext());
	    buttonLayout.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
	    buttonLayout.setGravity(Gravity.CENTER);
	    buttonLayout.setOrientation(LinearLayout.VERTICAL);
		
	    Button btnSecure = new Button(getApplicationContext());
//	    btnSecure.setBackgroundResource(R.drawable.gradient_white);
		btnSecure.setTextColor(Color.BLACK);
	    btnSecure.setGravity(Gravity.CENTER);
	    btnSecure.setText(getString(R.string.send_gmail_lesssecureapps));
	    btnSecure.setOnClickListener(new OnClickListener()
		{
			@Override
			public void onClick(View arg0)
			{
				String url = "https://www.google.com/settings/security/lesssecureapps";
				Intent intent = new Intent(Intent.ACTION_VIEW);
				intent.setData(Uri.parse(url));
				startActivity(intent);
			}
		});
	    
		Button btnSetting = new Button(getApplicationContext());
//		btnSetting.setBackgroundResource(R.drawable.gradient_white);
		btnSetting.setTextColor(Color.BLACK);
		btnSetting.setGravity(Gravity.CENTER);
		btnSetting.setText(getString(R.string.send_gmail_setting));
		btnSetting.setOnClickListener(new OnClickListener()
		{
			@Override
			public void onClick(View arg0)
			{
				SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
				dialogText(Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null)), Mail.decode(pref.getString(Mail.PREF_PASSWORD, null)), Mail.decode(pref.getString(Mail.PREF_TO, null)));
			}
		});
		
		mBtnSendTest = new Button(getApplicationContext());
//		mBtnSendTest.setBackgroundResource(R.drawable.gradient_white);
		mBtnSendTest.setTextColor(Color.BLACK);
		mBtnSendTest.setOnClickListener(new OnClickListener()
		{
			
			@Override
			public void onClick(View arg0)
			{
				mBtnSendTest.setEnabled(false);
				if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.HONEYCOMB)
					new ProcessGmailTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, null, null, null);
				else
					new ProcessGmailTask().execute(null, null, null);
			}
		});
		mBtnSendTest.setText(getString(R.string.send_gmail_test));
		
		buttonLayout.addView(btnSecure);
		buttonLayout.addView(btnSetting);
		buttonLayout.addView(mBtnSendTest);
		
		mLayout.addView(desc);
		mLayout.addView(buttonLayout);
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
	
	public void dialogText(final String oldEmailAddress, final String oldPassword, final String oldTo) {
		LayoutInflater inflater = mActivity.getLayoutInflater();
		View view = inflater.inflate(R.layout.dialog_gmail_setting, null);

		Point size = new Point();
		getWindowManager().getDefaultDisplay().getSize(size);

		final EditText address = (EditText) view.findViewById(R.id.text1);
		address.setWidth(size.x);
		address.setHint(getString(R.string.send_gmail_address));
		
		final EditText password = (EditText) view.findViewById(R.id.text2);
		password.setTransformationMethod(new PasswordTransformationMethod());
		password.setWidth(size.x);
		password.setHint(getString(R.string.send_gmail_password));
		
		final EditText to = (EditText) view.findViewById(R.id.text3);
		to.setWidth(size.x);
		to.setHint(getString(R.string.send_gmail_address));
		
		if (oldEmailAddress != null) {
			address.setText(oldEmailAddress);
			address.setSelection(oldEmailAddress.length());
		}
		
		if (oldPassword != null) {
			password.setText(oldPassword);
			password.setSelection(oldPassword.length());
		}
		
		if (oldTo != null) {
			to.setText(oldTo);
			to.setSelection(oldTo.length());
		}

		new MaterialStyledDialog.Builder(GmailActivity.this)
				.setTitle(getString(R.string.send_gmail_setting))
				.setStyle(Style.HEADER_WITH_TITLE)
				.setCancelable(false)
				.setScrollable(true, 15)
				.setCustomView(view, 10, 20, 10, 0)
				.setNegativeText("Cancel")
				.setPositiveText("OK")
				.onNegative(new MaterialDialog.SingleButtonCallback() {
					@Override
					public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(Mail.PREF_ACCOUNT, Mail.encrypt(address.getText().toString().trim())).commit();
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(Mail.PREF_PASSWORD, Mail.encrypt(password.getText().toString().trim())).commit();
						PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).edit().putString(Mail.PREF_TO, Mail.encrypt(to.getText().toString().trim())).commit();
					}
				})
				.show();
	}
	
	Handler mGmailHandler = new Handler(this);
	
	@Override
	public boolean handleMessage(Message msg)
	{
		switch (msg.what)
		{
			case Mail.MAIL_STATUS_ING:
				Toast.makeText(getApplicationContext(), getString(R.string.send_gmail_ing), Toast.LENGTH_LONG).show();
				break;
			case Mail.MAIL_STATUS_ERROR:
				mBtnSendTest.setEnabled(true);
				Toast.makeText(getApplicationContext(), getString(R.string.send_gmail_error), Toast.LENGTH_LONG).show();
				break;
			case Mail.MAIL_STATUS_OK:
				mBtnSendTest.setEnabled(true);
				Toast.makeText(getApplicationContext(), getString(R.string.send_gmail_ok), Toast.LENGTH_LONG).show();
				break;
			default:
				break;
		}
		return true;
	}
	
	private class ProcessGmailTask extends AsyncTask<String, Void, Void>
	{

		@Override
		protected Void doInBackground(String... params)
		{
			try {
				mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_ING);
				SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
				Mail m = new Mail(Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null)) + Mail.GMAIL_ADDRESS, Mail.decode(pref.getString(Mail.PREF_PASSWORD, null)));
				
				String to = Mail.decode(pref.getString(Mail.PREF_TO, null));
				if (to == null || to.length() < 1) {
					to = Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null));
				}
				
				String[] toArr = {to + Mail.GMAIL_ADDRESS};
				m.setTo(toArr);
				m.setFrom(Mail.decode(pref.getString(Mail.PREF_ACCOUNT, null)) + Mail.GMAIL_ADDRESS);
				m.setSubject(getString(R.string.send_gmail_title));
				m.setBody(getString(R.string.send_gmail_body));
				if (params != null && params[0] != null) {
					if (params[1] == null) {
						m.addAttachment(params[0], params[0]);
					} else {
						m.addAttachment(params[0], params[1]);						
					}
				}
				
				if (m.send()) {
					mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_OK);
				} else {
					mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_NONE);
				}
			} catch (Exception e) {
				mGmailHandler.sendEmptyMessage(Mail.MAIL_STATUS_ERROR);
				e.printStackTrace();
			}
			return null;
		}
	}
}
