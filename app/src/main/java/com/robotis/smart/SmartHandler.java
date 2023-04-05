package com.robotis.smart;

import android.app.Activity;
import android.util.Log;

import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.sdk.connection.Dynamixel.PKT;
import com.robotis.smart.db.ControlTable;
import com.robotis.smart.db.ControlTable.Data;
import com.robotis.smart.util.DynamixelSmart;

import java.util.Calendar;

public class SmartHandler implements Runnable {
	final static int INS_READ = 2;
	final static int INS_WRITE = 3;

	private Activity mActivity;

	private ControlTable mTable;
	private Thread mThread;

	private long mRecvPacketTime = 0;

	private boolean ready = false;
	private boolean run = true;

	public static int tempCount = 0;

	private static SmartHandler mInstance = null;

	public static SmartHandler getInstance(Activity activity) {
		if (mInstance == null) {
			mInstance = new SmartHandler(activity);
		}

		return mInstance;
	}

	SmartHandler(Activity activity) {
		super();
		mRecvPacketTime = 0;
		this.mActivity = activity;
		mTable = new ControlTable(mActivity);
	}

	public void resetControlTable() {
		mTable = new ControlTable(mActivity);
	}

	public long getRecvPacketTime() {
		return  mRecvPacketTime;
	}

	public boolean isReady() {
		return ready;
	}

	public void setReady(boolean ready) {
		this.ready = ready;
	}

	public void allowCommunication() {
		mThread = new Thread(null, this, mActivity.getString(R.string.app_name));
		run = true;
//		mThread.setPriority(Thread.NORM_PRIORITY);
		mThread.start();
		Log.i("ROBOTIS", "### allowCommunication");
	}

	public void stop() {
		try {
			run = false;
			if (mThread != null) {
				mThread.interrupt();
			}
		} catch (Exception e) {
			e.printStackTrace();
			Log.i("ROBOTIS", e.toString());
		}
	}

	long recvTime = 0;

	public void run() {
		mRecvPacketTime = 0;
		tempCount = 0;

		Log.i("ROBOTIS", "### SmartHandler : " + run + " / " + ready);
		while (run) {
			if (ready) {
				try {
					int[] tempBuffer = new int[PKT.LENGTH_H.idx + 1];
					tempBuffer[PKT.HEADER0.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
					mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//					Dynamixel.log(new int[] {tempBuffer[PKT.HEADER0.idx]});

					if (tempBuffer[PKT.HEADER0.idx] == 0xff) {
						tempBuffer[PKT.HEADER1.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
						mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//						Dynamixel.log(new int[] {tempBuffer[PKT.HEADER1.idx]});

						if (tempBuffer[PKT.HEADER1.idx] == 0xff) {
							tempBuffer[PKT.HEADER2.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
							mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//							Dynamixel.log(new int[] {tempBuffer[PKT.HEADER2.idx]});

							if (tempBuffer[PKT.HEADER2.idx] == 0xfd) {
								tempBuffer[PKT.RESERVED.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
								mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//								Dynamixel.log(new int[] {tempBuffer[PKT.RESERVED.idx]});
								tempBuffer[PKT.ID.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
								mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//								Dynamixel.log(new int[] {tempBuffer[PKT.ID.idx]});

								if (tempBuffer[PKT.ID.idx] == ControlTable.DEVICE_ID) {
									tempBuffer[PKT.LENGTH_L.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
									mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//									Dynamixel.log(new int[] {tempBuffer[PKT.LENGTH_L.idx]});
									tempBuffer[PKT.LENGTH_H.idx] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
									mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//									Dynamixel.log(new int[] {tempBuffer[PKT.LENGTH_H.idx]});
									int len = tempBuffer[PKT.LENGTH_L.idx] | (tempBuffer[PKT.LENGTH_H.idx] << 8);
									int[] buffer = new int[tempBuffer.length + len];

									System.arraycopy(tempBuffer, 0, buffer, 0, tempBuffer.length);

									for (int index = PKT.INSTRUCTION.idx; index < buffer.length; index++) {
										buffer[index] = ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.read();
										mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//										Dynamixel.log(new int[] {buffer[index]});
									}

//									Log.i("ROBOTIS", "### packet success...........................................");
									tempCount++;

									try {
										mRecvPacketTime = Calendar.getInstance().getTimeInMillis();
//										Log.i("ROBOTIS", "### mRecvTime..........................................." + mRecvPacketTime);

										int address = buffer[PKT.PARAMETER.idx] | (buffer[PKT.PARAMETER.idx + 1] << 8);
//										if (address == ControlTable.CT_DISPLAY_POSITION_X || address == ControlTable.CT_DISPLAY_NUMBER_ITEM) {
//											Log.i("ROBOTIS", "### address : " + address + " / " + buffer[PKT.INSTRUCTION.idx]);
//										}
										if (address != ControlTable.CT_HEART_BEAT) {
											if (buffer[PKT.INSTRUCTION.idx] == INS_READ) {
												switch (address) {
													case ControlTable.CT_DEBUG:
													case ControlTable.CT_DISPLAY_BG:
													case ControlTable.CT_DISPLAY_FG_ITEM:
													case ControlTable.CT_DISPLAY_FG_AUTO:
													case ControlTable.CT_DISPLAY_TEXT_ITEM:
													case ControlTable.CT_DISPLAY_NUMBER_ITEM:
													case ControlTable.CT_DISPLAY_SHAPE_ITEM:
													case ControlTable.CT_PLAY_VIDEO:
													case ControlTable.CT_PLAY_VIDEO_PAUSE:
													case ControlTable.CT_VOICE_INPUT:
													case ControlTable.CT_CAMERA_DIRECTION:
//														ph.processReply(mReadHandlerMain, buffer);
														mPacketListener.onReadPacket(buffer);
														break;
													default:
//														ph.processReply(mReadHandlerLooper, buffer);
														mPacketListener.onReadPacket(buffer);
														break;
												}
											} else if (buffer[PKT.INSTRUCTION.idx] == INS_WRITE) {
												switch (address) {
													case ControlTable.CT_DEBUG:
													case ControlTable.CT_DISPLAY_BG:
													case ControlTable.CT_DISPLAY_FG_ITEM:
													case ControlTable.CT_DISPLAY_FG_AUTO:
													case ControlTable.CT_DISPLAY_TEXT_ITEM:
													case ControlTable.CT_DISPLAY_NUMBER_ITEM:
													case ControlTable.CT_DISPLAY_SHAPE_ITEM:
													case ControlTable.CT_PLAY_VIDEO:
													case ControlTable.CT_PLAY_VIDEO_PAUSE:
													case ControlTable.CT_VOICE_INPUT:
													case ControlTable.CT_CAMERA_DIRECTION:
//														ph.processReply(mWriteHandlerMain, buffer);
														mPacketListener.onWritePacket(buffer);
														break;
													default:
//														ph.processReply(mWriteHandlerLooper, buffer);
														mPacketListener.onWritePacket(buffer);
														// 아래코드 제대로 동작하지 않음. 화면 전환 후 패킷 놓치는 것 확인하기 위해 테스트함.
														if (address == ControlTable.CT_PHONE_ORIENTATION) {
//															try {
//																Thread.sleep(1000);
//															} catch (InterruptedException e) {
//																e.printStackTrace();
//															}
														}
														break;
												}
											}
										}
									} catch (Exception e) {
//										Log.i("ROBOTIS", "### packet error.....end Exception");
//										Log.i("ROBOTIS", "### Exception : " + e.toString());
									}
								} else {
//									Log.i("ROBOTIS", "### packet error.....1");
								}
							} else {
//								Log.i("ROBOTIS", "### packet error.....2");
							}
						} else {
//							Log.i("ROBOTIS", "### packet error.....3");
						}
					} else {
						Log.i("ROBOTIS", "### packet error.....4");
					}
				} catch (Exception e) {
					Log.i("ROBOTIS",  "### packet error.....start Exception" + " and " + e.toString());
					e.printStackTrace();
				}
			} else {
			}
		}
	}

	public Data getData(int address) {
		return mTable.getData(address);
	}

	public void setValue (int address, int value) {
		mTable.setValue(address, value);
	}

	public void resetValue (int address) {
		mTable.resetValue(address);
	}

	public void sendStatusPacket(int address, int length, Data data, boolean reset) {
		byte[] buffer = DynamixelSmart.readStatusPacket(ControlTable.DEVICE_ID, address, mTable, length, 0);

		if (buffer == null) {
			return;
		}

		if (reset) {
			for (int index = 0; index < length; index++) {
				mTable.resetValue(address + index);
			}
		}

		try {
//			Log.i("ROBOTIS", "### return packet .......");
//			Dynamixel.log(buffer);
			((ApplicationROBOTIS) mActivity.getApplication()).mConnection.write(buffer);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void sendWritePacket(int address, int value) {
		byte[] writeBuffer = null;

		if (value <= 255) {
			writeBuffer = Dynamixel.writeBytePacket(200, address, value);
		} else if (value <= 65535) {
			writeBuffer = Dynamixel.writeWordPacket(200, address, value);
		} else {
			writeBuffer = Dynamixel.writeDWordPacket(200, address, value);
		}

		if (writeBuffer == null) {
			return;
		}

		try {
			((ApplicationROBOTIS) mActivity.getApplication()).mConnection.write(writeBuffer);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

    public void clearData() {
        ((ApplicationROBOTIS) mActivity.getApplication()).mConnection.clearData();
    }

    public interface OnPacketListener {
		public void onWritePacket(int[] buffer);
		public void onReadPacket(int[] buffer);
	}
	private OnPacketListener mPacketListener;
	public void setOnWritePacketListener(OnPacketListener listener) {
		mPacketListener = listener;
	}
}
