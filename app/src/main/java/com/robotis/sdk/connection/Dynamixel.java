package com.robotis.sdk.connection;

import android.util.Log;

import com.robotis.sdk.connection.param.BulkReadParam;
import com.robotis.sdk.connection.param.BulkWriteParam;
import com.robotis.sdk.connection.param.StatusPacketParam;
import com.robotis.sdk.connection.param.SyncWriteParam;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class Dynamixel
{
//	int readByte( int id, int address );
//	void writeByte( int id, int address, int value );
//	int readWord( int id, int address );
//	void writeWord( int id, int address, int value );
//	void ping(int id);
//	void reset(int id);
//	int getResult(void);
//	void setPosition(int ServoID, int Position, int Speed);
//	//Made by Martin S. Mason(Professor @Mt. San Antonio College)
//	/////// Methods for making a packet ////////
//	void setTxPacketId( int id );
//	void setTxPacketInstruction( int instruction );
//	void setTxPacketParameter( int index, int value );
//	void setTxPacketLength( int length );
//	int getRxPacketParameter( int index );
//	int getRxPacketLength(void);
//	int getRxPacketError( int errbit );
//	////////// utility methods for value ////////////
//	int makeWord( int lowbyte, int highbyte );
//	int getLowByte( int word );
//	int getHighByte( int word );
//	////////// packet communication methods ///////////////////////
//	void txPacket(void);
//	void rxPacket(void);
//	void txrxPacket(void);
	
	public static final int ERROR_NONE = 0;
	public static final int ERROR_RESULT_FAIL = 1;
	public static final int ERROR_INSTRUCTION_ERROR = 2;
	public static final int ERROR_CRC_ERROR = 3;
	public static final int ERROR_DATA_RANGE_ERROR = 4;
	public static final int ERROR_DATA_LENGTH_ERROR = 5;
	public static final int ERROR_DATA_LIMIT_ERROR = 6;
	
	public static enum PKT {
		HEADER0(0),
		HEADER1(1),
		HEADER2(2),
		RESERVED(3),
		ID(4),
		LENGTH_L(5),
		LENGTH_H(6),
		INSTRUCTION(7),
		PARAMETER(8);
		
		public int idx;
		PKT(int value) {
			this.idx = value;
		}
	};

	public static final int INST_PING = 1;
	public static final int INST_READ = 2;
	public static final int INST_WRITE = 3;
	public static final int INST_REG_WRITE = 4;
	public static final int INST_ACTION = 5;
	public static final int INST_RESET = 6;
	public static final int INST_STATUS = 85;				// 0x55
	public static final int INST_READ_STREAM = 114;	// 0x72
	public static final int INST_WRITE_STREAM = 115;	// 0x73
	public static final int INST_SYNC_READ = 130;		// 0x82
	public static final int INST_SYNC_WRITE = 131;		// 0x83
	public static final int INST_BULK_READ = 146;		// 0x92
	public static final int INST_BULK_WRITE = 147;		// 0x93

	public static final int MAXNUM_TXPARAM = 500;
	public static final int MAXNUM_RXPARAM = 500;

	public static final int ERRBIT_VOLTAGE = 1;
	public static final int ERRBIT_ANGLE = 2;
	public static final int ERRBIT_OVERHEAT = 4;
	public static final int ERRBIT_RANGE = 8;
	public static final int ERRBIT_CHECKSUM = 16;
	public static final int ERRBIT_OVERLOAD = 32;
	public static final int ERRBIT_INSTRUCTION = 64;
	
	static final int DEFAULT_STATUS_PACKET_LENTH = 11; // lenth of single status packet includes param0;
	
	private Connection mConnection;
//	int mDelay = 30;
//	int mDelay = 300; // Timeout error with BT210 made recently (2014.03.20)
	
	public static final int DEFAULT_DELAY = 500;
	int mTimeOut = 1000;
	int mDelay = DEFAULT_DELAY;
	boolean mNeedStatus = false;
	
	public Dynamixel() {
		super();
	}
	
	public Dynamixel(Connection connection) {
		super();
		mConnection = connection;
	}
	
	public void setConnection(Connection connection) {
		mConnection = connection;
	}
	
	/**
	 * Default delay is 30 milliseconds.
	 * Packet loss on a controller side can be happened under default delay.
	 * 
	 * @param milliseconds
	 */
	public void setDelay(int milliseconds) {
		mDelay = milliseconds;
		
		if (mDelay > mTimeOut) {
			mTimeOut = mDelay;
		}
	}
	
	public int getDelay() {
		return mDelay;
	}
	
	public void errorCheck(boolean checkError) {
		mNeedStatus = checkError;
	}
	
	public static byte getLowByte(int a) {// return 1 byte
		return (byte) (a & 0xff);
	}
	public static byte getHighByte(int a) {// return 1 byte
		return (byte) ((a >> 8) & 0xff);
	}
	
	public static int getLowWord(int a) {// return 2 byte
		return (int) (a & 0xffff);
	}
	public static int getHighWord(int a) {// return 2 byte
		return (int) ((a >> 16) & 0xffff);
	}
	public static int makeWord(byte a, byte b) {// 4 -> 1 -> return 2 byte
		return (int) ((a & 0xff) | ((b & 0xff) << 8));
	}
	
	public int writeByte(int id, int address, int value) throws IOException {
		byte[] buffer = writeBytePacket(id, address, value);
	    
	    return write(buffer);
    }

	public static byte[] writeBytePacket(int id, int address, int value) {
		byte[] buffer = new byte[13];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) id;
		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x06;
		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_WRITE;
		buffer[PKT.PARAMETER.idx]     	= (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx+1]   	= (byte) getHighByte(address);
		buffer[PKT.PARAMETER.idx+2]   	= (byte) value;
	    
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx+3]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx+4]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	public int writeWord(int id, int address, int value) throws IOException {
		byte[] buffer = writeWordPacket(id, address, value);
	    
	    return write(buffer);
	}

	public static byte[] writeWordPacket(int id, int address, int value) {
		byte[] buffer = new byte[14];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) id;
		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x07;
		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_WRITE;
		buffer[PKT.PARAMETER.idx]     	= (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx+1]   	= (byte) getHighByte(address);
		buffer[PKT.PARAMETER.idx+2]   	= (byte) getLowByte(value);;
		buffer[PKT.PARAMETER.idx+3]   	= (byte) getHighByte(value);
	    
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx+4]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx+5]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	public int writeDWord(int id, int address, int value) throws IOException {
		byte[] buffer = writeDWordPacket(id, address, value);
	    
	    return write(buffer);
	}

	public static byte[] writeDWordPacket(int id, int address, int value) {
		byte[] buffer = new byte[16];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) id;
		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x09;
		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_WRITE;
		buffer[PKT.PARAMETER.idx]     	= (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx+1]   	= (byte) getHighByte(address);
		buffer[PKT.PARAMETER.idx+2]   	= (byte) getLowByte(getLowWord(value));
		buffer[PKT.PARAMETER.idx+3]   	= (byte) getHighByte(getLowWord(value));
		buffer[PKT.PARAMETER.idx+4]   	= (byte) getLowByte(getHighWord(value));
		buffer[PKT.PARAMETER.idx+5]   	= (byte) getHighByte(getHighWord(value));
	    
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx+6]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx+7]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	public int write(int id, int address, int... values) throws IOException {
		byte[] buffer = writePacket(id, address, values);
	    
		return write(buffer);
	}

	public int write(int id, int address, byte... values) throws IOException {
		int[] valuesIntArray = new int[values.length];

		for (int i = 0; i < values.length; i++) {
			valuesIntArray[i] = values[i];
		}

		byte[] buffer = writePacket(id, address, valuesIntArray);

		return write(buffer);
	}

	public static byte[] writePacket(int id, int address, int... values) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += 2; // ���� parameters ����Ʈ ��
		basicBufferSize += values.length; // ���� parameters ����Ʈ ��
		
		byte[] buffer = new byte[basicBufferSize];
		
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) id;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x09;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_WRITE;
		
		int idx = 0;
		buffer[PKT.PARAMETER.idx + (idx++)]     	= (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(address);
		
		for (int value : values) {
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) value;
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);

	    Log.i("ROBOTIS", "### -----------------");
	    log(buffer);
	    
//	    byte[] buffer = new byte[] {(byte)0xff, (byte)0xff, (byte)0xfd, (byte)0x00, (byte)0xc8, (byte)0x39, (byte)0x00, (byte)0x03, (byte)0x90, (byte)0x01, (byte)0x00, (byte)0x00, (byte)0x00, 
//	    		(byte)0x00, (byte)0xfd, (byte)0x04, (byte)0xf8, (byte)0x04, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x05, (byte)0x00, (byte)0x00, (byte)0x00, 
//	    		(byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, 
//	    		(byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, 
//	    		(byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x77, (byte)0xf4};
		return buffer;
	}
	
	synchronized public int write(byte[] buffer) throws IOException
	{
		int returnValue = -1;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
			return returnValue;
		}
		
		if (mNeedStatus) {
			clearInputStream();
		}
		
		mConnection.write(buffer);
		log(buffer);
//		try
//		{
//			Thread.sleep(mDelay);
//		} catch (InterruptedException e)
//		{
//			e.printStackTrace();
//		}
		sleep(mDelay);
		
		if (mNeedStatus) {
			returnValue = getCheckErrorCode(buffer);
		}
		
		return returnValue;
	}

	private int getCheckErrorCode(byte[] buffer) throws IOException {
		int returnValue = -1;
		
		sleep(mDelay); // BLE 에서 이벤트 발생하는 시간이 있어서 추가함
		int[] data = readInputStream(DEFAULT_STATUS_PACKET_LENTH);
//			int defaultDataLenth = 10;
//			int[] data = new int[defaultDataLenth];
//		    for (int index = 0; index < data.length; index++) {
//		    	data[index] = mConnection.getInputStream().read();
//		    }
		
//		log(data);
		if (data != null) {
			try {
				// header check
				if (data[PKT.HEADER0.idx] == 0xff &&
						data[PKT.HEADER1.idx] == 0xff &&
						data[PKT.HEADER2.idx] == 0xfd &&
						data[PKT.RESERVED.idx] == 0x00) {
					// id check
					if ((byte) data[PKT.ID.idx] == buffer[PKT.ID.idx]) {
						// instruction type check
						if (data[PKT.INSTRUCTION.idx] == INST_STATUS) {
							// error check
							returnValue = data[PKT.PARAMETER.idx];
						}
					}
				}
			} catch (IndexOutOfBoundsException e) {
				e.printStackTrace();
			}
		}
		return returnValue;
	}
	
	public void sendRC100Value(int value) throws IOException {
		byte[] buffer = sendRC100ValuePacket(value);
		
		write(buffer);
	}

	public static byte[] sendRC100ValuePacket(int value) {
		byte[] buffer = new byte[6];
		buffer[0] = (byte)0xFF;
		buffer[1] = (byte)0x55;
		buffer[2] = (byte)(value & 0xFF);
		buffer[3] = (byte)(~buffer[2]);
		buffer[4] = (byte)(value >> 8);
		buffer[5] = (byte)(~buffer[4]);
		return buffer;
	}
	
	public void sendRC100Value(char value) throws IOException {
		byte[] buffer = new byte[1];
		buffer[0] = (byte) value;
		
		write(buffer);
	}
	
	public int readByte(int id, int address) throws IOException
	{
		int[] data = read(id, address, 1); 
		
	    try {
			return data[0];
		} catch (Exception e) {
	    	e.printStackTrace();
			return -1;
		}
	}
	
	public int readWord(int id, int address) throws IOException
	{
		int[] data = read(id, address, 2); 
		
		try {
			return data[0] | (data[1] << 8);
		} catch (Exception e) {
			e.printStackTrace();
			return -1;
		}
	}

	public long readDword(int id, int address) throws IOException
	{
		int[] data = read(id, address, 4); 
		
		try {
			return data[0] | (data[1] << 8) | (data[2] << 16) | (data[3] << 24);
		} catch (Exception e) {
			e.printStackTrace();
			return -1;
		}
	}
	
	synchronized public int[] read(int id, int address, int lenthToRead) throws IOException {
		int[] returnValue = null;
		int readInputStreamLenth = DEFAULT_STATUS_PACKET_LENTH + lenthToRead;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
			return returnValue;
		}
		
	    byte[] buffer = readPacket(id, address, lenthToRead);

	    clearInputStream();
	    mConnection.write(buffer);

//	    log(buffer);
//		try
//		{
//			Thread.sleep(mDelay);
//		} catch (InterruptedException e)
//		{
//			e.printStackTrace();
//		}
		
		sleep(mDelay);
		
	    int[] data = readInputStream(readInputStreamLenth);
	    log(data);
	    
//		int defaultDataLenth = 11;
//		int[] data = new int[defaultDataLenth + lenthToRead];
//	    for (int index = 0; index < data.length; index++) {
//	    	data[index] = mConnection.getInputStream().read();
//	    }
	    if (data != null) {
			try {
				// header check
				if (data[PKT.HEADER0.idx] == 0xff &&
						data[PKT.HEADER1.idx] == 0xff &&
						data[PKT.HEADER2.idx] == 0xfd &&
						data[PKT.RESERVED.idx] == 0x00) {
					// id check
					if (data[PKT.ID.idx] == id) {
						// instruction type check
						if (data[PKT.INSTRUCTION.idx] == INST_STATUS) {
							// error check
							if (data[PKT.PARAMETER.idx] == 0) {
								int paramLenth = (data[PKT.LENGTH_L.idx] | (data[PKT.LENGTH_H.idx + 2] << 8)) - 4; // 4 : inst (1) + error (1) + crc (2)
								returnValue = new int[paramLenth];
								for (int index = 0; index < paramLenth; index++) {
									returnValue[index] = data[PKT.PARAMETER.idx + 1 + index];
								}
							}
						}
					}
				}
			} catch (IndexOutOfBoundsException e) {
				e.printStackTrace();
			}
		}
	    
	    return returnValue;
	}

	public static byte[] readPacket(int id, int address, int lenthToRead) {
		byte[] buffer = new byte[14];
	    buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
	    buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
	    buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
	    buffer[PKT.RESERVED.idx]			= (byte) 0x00;
	    buffer[PKT.ID.idx]            		= (byte) id;
	    buffer[PKT.LENGTH_L.idx]      		= (byte) 0x07;
	    buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
	    buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_READ;
	    buffer[PKT.PARAMETER.idx]     	= (byte) getLowByte(address);
	    buffer[PKT.PARAMETER.idx+1]   	= (byte) getHighByte(address);
	    buffer[PKT.PARAMETER.idx+2]   	= (byte) getLowByte(lenthToRead);
	    buffer[PKT.PARAMETER.idx+3]   	= (byte) getHighByte(lenthToRead);
	    
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx+4]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx+5]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	synchronized public void bulkWrite(BulkWriteParam... bulkWriteParams) throws IOException {
//		int returnValue = -1;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
//			return returnValue;
			return;
		}
		
		byte[] buffer = bulkWritePacket(bulkWriteParams);
	    
//	    log(buffer);
//	    if (mNeedStatus) {
//			clearInputStream();
//		}
	    mConnection.write(buffer);
		
		sleep(mDelay);
		
//		if (mNeedStatus) {
//			returnValue = getCheckErrorCode(buffer);
//		}
//		
//		return returnValue;
	}

	public static byte[] bulkWritePacket(BulkWriteParam... bulkWriteParams) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		for (BulkWriteParam param : bulkWriteParams) {
			basicBufferSize += 5; // ���� parameters ����Ʈ ��
			basicBufferSize += param.data.length; // ���� parameters ����Ʈ ��
		}
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) 0xfe;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_BULK_WRITE;
		
		int idx = 0;
		for (BulkWriteParam param : bulkWriteParams) {
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) param.id;
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(param.address);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(param.address);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(param.data.length);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(param.data.length);
			for (int data : param.data) {
				buffer[PKT.PARAMETER.idx + (idx++)] = (byte) data;
			}
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}

	static int readInputStreamLenth = 0;
	synchronized public StatusPacketParam[] bulkRead(BulkReadParam... bulkReadParams) throws IOException {
		StatusPacketParam[] returnValue = null;
		readInputStreamLenth = 0;
		ArrayList<StatusPacketParam> statusPacketParameter = null;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
			return returnValue;
		}
		
		byte[] buffer = bulkReadPacket(bulkReadParams);
	    
//	    log(buffer);
	    clearInputStream();
	    mConnection.write(buffer);
		
		sleep(mDelay);
		
	    int[] data = readInputStream(readInputStreamLenth);//TODO 테스트 해봐야 함
//		int defaultDataLenth = 11;
//		int[] data = new int[(defaultDataLenth + lenthToRead) * ids.length];
//	    for (int index = 0; index < data.length; index++) {
//	    	data[index] = mConnection.getInputStream().read();
//	    }
		if (data != null) {
			for (int index = 0; index < data.length; index++) {
				try {
					// header check
					if (data[PKT.HEADER0.idx + index] == 0xff &&
							data[PKT.HEADER1.idx + index] == 0xff &&
							data[PKT.HEADER2.idx + index] == 0xfd &&
							data[PKT.RESERVED.idx + index] == 0x00) {

						// instruction type check
						if (data[PKT.INSTRUCTION.idx + index] == INST_STATUS) {
							// error check
							if (data[PKT.PARAMETER.idx + index] == 0) {
								if (statusPacketParameter == null) {
									statusPacketParameter = new ArrayList<StatusPacketParam>();
								}
								
								int paramLenth = (data[PKT.LENGTH_L.idx + index] | (data[PKT.LENGTH_H.idx + index] << 8)) - 4; // 4 : inst (1) + error (1) + crc (2)
								int[] paramPacket = new int[paramLenth];
								for (int indexDataPacket = 0; indexDataPacket < paramLenth; indexDataPacket++) {
									paramPacket[indexDataPacket] = data[PKT.PARAMETER.idx + 1 + index + indexDataPacket];
								}
								statusPacketParameter.add(new StatusPacketParam(data[PKT.ID.idx + index], paramPacket));
								
								// header (3) + reserved (1) + id (1) + lenth (2) + ins(1) + after lenth (n) + crc (2) 
								index += 3 + 1 + 1 + 2 + 1 + paramLenth + 2;
							}
						}
					}
				} catch (IndexOutOfBoundsException e) {
					e.printStackTrace();
				}
			}
			
			if (statusPacketParameter != null) {
				returnValue = new StatusPacketParam[statusPacketParameter.size()];
				for (int index = 0; index < returnValue.length; index++) {
					returnValue[index] = statusPacketParameter.get(index);
				}
			}
		}
	    
	    return returnValue;
	}

	public static byte[] bulkReadPacket(BulkReadParam... bulkReadParams) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += bulkReadParams.length * 5; // ���� parameters ����Ʈ ��
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) 0xfe;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_BULK_READ;
		
		int idx = 0;
		
		for (BulkReadParam param : bulkReadParams) {
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) param.id;
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(param.address);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(param.address);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(param.lenthToRead);
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(param.lenthToRead);
			
			readInputStreamLenth += DEFAULT_STATUS_PACKET_LENTH + param.lenthToRead;
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	synchronized public void syncWrite(int address, SyncWriteParam... syncWriteParams) throws IOException {
//		int returnValue = -1;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
//			return returnValue;
			return;
		}
		
		byte[] buffer = syncWritePacket(address, syncWriteParams);
	    
//	    log(buffer);
//	    if (mNeedStatus) {
//			clearInputStream();
//		}
	    mConnection.write(buffer);
		
		sleep(mDelay);
		
//		if (mNeedStatus) {
//			returnValue = getCheckErrorCode(buffer);
//		}
//		
//		return returnValue;
	}

	public static byte[] syncWritePacket(int address,
			SyncWriteParam... syncWriteParams) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += 4; // ���� parameters ����Ʈ ��
		for (SyncWriteParam param : syncWriteParams) {
			basicBufferSize += 1; // ���� parameters ����Ʈ ��
			basicBufferSize += param.data.length; // ���� parameters ����Ʈ ��
		}
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) 0xfe;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_SYNC_WRITE;
		
		int idx = 0;
		
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(address);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(syncWriteParams[0].data.length);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(syncWriteParams[0].data.length);
		
		for (SyncWriteParam param : syncWriteParams) {
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) param.id;
			for (int data : param.data) {
				buffer[PKT.PARAMETER.idx + (idx++)] = (byte) data;
			}
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	synchronized public StatusPacketParam[] syncRead(int address, int lenthToRead, int... ids) throws IOException {
		StatusPacketParam[] returnValue = null;
		int readInputStreamLenth = 0;
		ArrayList<StatusPacketParam> statusPacketParameter = null;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
			return returnValue;
		}
		
		byte[] buffer = syncReadPacket(address, lenthToRead, ids);
	    
//	    log(buffer);
	    clearInputStream();
	    mConnection.write(buffer);
		
		sleep(mDelay);
		
		readInputStreamLenth = (DEFAULT_STATUS_PACKET_LENTH + lenthToRead) * ids.length;
	    int[] data = readInputStream(readInputStreamLenth);//TODO 펌웨어 단에서 구현 안됨 (2014.03.21)
//		int defaultDataLenth = 11;
//		int[] data = new int[(defaultDataLenth + lenthToRead) * ids.length];
//	    for (int index = 0; index < data.length; index++) {
//	    	data[index] = mConnection.getInputStream().read();
//	    }
		if (data != null) {
			for (int index = 0; index < data.length; index++) {
				try {
					// header check
					if (data[PKT.HEADER0.idx + index] == 0xff &&
							data[PKT.HEADER1.idx + index] == 0xff &&
							data[PKT.HEADER2.idx + index] == 0xfd &&
							data[PKT.RESERVED.idx + index] == 0x00) {

						if (data[PKT.INSTRUCTION.idx + index] == INST_STATUS) {
							// error check
							if (data[PKT.PARAMETER.idx + index] == 0) {
								if (statusPacketParameter == null) {
									statusPacketParameter = new ArrayList<StatusPacketParam>();
								}
								
								int paramLenth = (data[PKT.LENGTH_L.idx + index] | (data[PKT.LENGTH_H.idx + index] << 8)) - 4; // 4 : inst (1) + error (1) + crc (2)
								int[] paramPacket = new int[paramLenth];
								for (int indexDataPacket = 0; indexDataPacket < paramLenth; indexDataPacket++) {
									paramPacket[indexDataPacket] = data[PKT.PARAMETER.idx + 1 + index + indexDataPacket];
								}
								statusPacketParameter.add(new StatusPacketParam(data[PKT.ID.idx + index], paramPacket));
								
								// header (3) + reserved (1) + id (1) + lenth (2) + ins(1) + after lenth (n) + crc (2) 
								index += 3 + 1 + 1 + 2 + 1 + paramLenth + 2;
							}
						}
					}
				} catch (IndexOutOfBoundsException e) {
					e.printStackTrace();
				}
			}
			
			if (statusPacketParameter != null) {
				returnValue = new StatusPacketParam[statusPacketParameter.size()];
				for (int index = 0; index < returnValue.length; index++) {
					returnValue[index] = statusPacketParameter.get(index);
				}
			}		}
	    
	    return returnValue;
	}

	public static byte[] syncReadPacket(int address, int lenthToRead, int... ids) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += 4; // ���� parameters ����Ʈ ��
		basicBufferSize += ids.length; // ���� parameters ����Ʈ ��
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) 0xfe;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_SYNC_READ;
		
		int idx = 0;
		
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(address);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(address);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(lenthToRead);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(lenthToRead);
		
		for (int id : ids) {
			buffer[PKT.PARAMETER.idx + (idx++)] = (byte) id;
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	synchronized public int writeStream(int id, byte[] address4byte, byte[] params) throws IOException {
		int returnValue = -1;
		
		if (mConnection == null || !mConnection.isWriteAble() || address4byte == null || address4byte.length != 4) {
			return returnValue;
		}
		
		byte[] buffer = writeStreamPacket(id, address4byte, params);
	    
//	    log(buffer);
	    if (mNeedStatus) {
			clearInputStream();
		}
	    mConnection.write(buffer);
		
	    //FIXED 리턴 패킷 발생 이벤트가 BT-210 에 비해 늦어 딜레이를 더 줘야 함.
	    //getCheckErrorCode 에서 한번더 sleep 실행
		sleep(mDelay);
		
		if (mNeedStatus) {
			returnValue = getCheckErrorCode(buffer);
			sleep(mDelay);// must set. streamWrite takes about 500ms to return status packet.
			
//			int[] data = readInputStream(0);
//			log(data);
//			if (data != null) {
//				try {
//					// header check
//					if (data[PKT.HEADER0.idx] == 0xff &&
//							data[PKT.HEADER1.idx] == 0xff &&
//							data[PKT.HEADER2.idx] == 0xfd &&
//							data[PKT.RESERVED.idx] == 0x00) {
//						// id check
//						if (data[PKT.ID.idx] == id) {
//							// instruction type check
//							if (data[PKT.INSTRUCTION.idx] == INST_STATUS) {
//								// error check
//								if (data[PKT.PARAMETER.idx] == 0) {
////									returnValue = data[PKT.PARAMETER.idx + 1] | (data[PKT.PARAMETER.idx + 2] << 8);
//									returnValue = data[PKT.PARAMETER.idx];
//								}
//							}
//						}
//					}
//				} catch (IndexOutOfBoundsException e) {
//					e.printStackTrace();
//				}
//			} else {
////				Log.i("ROBOTIS", "writeStream return null");
//			}
		}
		
		return returnValue;
	}

	public static byte[] writeStreamPacket(int id, byte[] address4byte, byte[] params) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += 4; // ���� parameters ����Ʈ ��
		basicBufferSize += params.length; // ���� parameters ����Ʈ ��
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) id;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_WRITE_STREAM;
		
		int idx = 0;
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[0];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[1];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[2];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[3];
		
		for (byte param : params) {
			buffer[PKT.PARAMETER.idx + (idx++)] = param;
		}
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}
	
	synchronized public byte[] readStream(int id, byte[] address4byte, int lenthToRead) throws IOException {
		byte[] returnValue = null;
		int readInputStreamLenth = DEFAULT_STATUS_PACKET_LENTH + lenthToRead;
		
		if (mConnection == null || !mConnection.isWriteAble()) {
			return returnValue;
		}
		
		byte[] buffer = readStreamPacket(address4byte, lenthToRead);
	    
//	    log(buffer);
	    clearInputStream();
	    mConnection.write(buffer);
		
		sleep(mDelay);
		
	    int[] data = readInputStream(readInputStreamLenth);//TODO 직접 테스트 해야함
		if (data != null) {
			try {
				// header check
				if (data[PKT.HEADER0.idx] == 0xff &&
						data[PKT.HEADER1.idx] == 0xff &&
						data[PKT.HEADER2.idx] == 0xfd &&
						data[PKT.RESERVED.idx] == 0x00) {

					returnValue = new byte[data.length];
					for (int index = 0; index < data.length; index++) {
						returnValue[index] = (byte) data[index];
					}
				}
			} catch (IndexOutOfBoundsException e) {
				e.printStackTrace();
			}
		}
	    
	    return returnValue;
	}

	public static byte[] readStreamPacket(byte[] address4byte, int lenthToRead) {
		int basicBufferSize = 10;  // parameter�� ������ ����Ʈ �� (CRC �� ����)
		basicBufferSize += 6; // ���� parameters ����Ʈ ��
		
		byte[] buffer = new byte[basicBufferSize];
		buffer[PKT.HEADER0.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER1.idx]       	= (byte) 0xff;
		buffer[PKT.HEADER2.idx]       	= (byte) 0xfd;
		buffer[PKT.RESERVED.idx]			= (byte) 0x00;
		buffer[PKT.ID.idx]            		= (byte) 0xfe;
//		buffer[PKT.LENGTH_L.idx]      		= (byte) 0x11;
//		buffer[PKT.LENGTH_H.idx]      	= (byte) 0x00;
		buffer[PKT.INSTRUCTION.idx]   	= (byte) INST_READ_STREAM;
		
		int idx = 0;
		
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[0];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[1];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[2];
		buffer[PKT.PARAMETER.idx + (idx++)] = address4byte[3];
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getLowByte(lenthToRead);
		buffer[PKT.PARAMETER.idx + (idx++)] = (byte) getHighByte(lenthToRead);
		
		// 3 : instruction 1 byte + crc 2 byte
		buffer[PKT.LENGTH_L.idx]      		= (byte) getLowByte(idx + 3);
		buffer[PKT.LENGTH_H.idx]      	= (byte) getHighByte(idx + 3);
		
	    int crc = CRC16.update_crc(0, buffer, makeWord(buffer[PKT.LENGTH_L.idx], buffer[PKT.LENGTH_H.idx])+ PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getLowByte(crc);
	    buffer[PKT.PARAMETER.idx + (idx++)]   	= (byte) getHighByte(crc);
		return buffer;
	}

	public void clearInputStream() throws IOException
	{
		if (mConnection == null) {
			return;
		}
		
		// clear inputstream
		int size = mConnection.available();
		int[] buffer = null;
		
		long startTime = System.currentTimeMillis();
		while (size > 0) {
			if (System.currentTimeMillis() - startTime > mTimeOut) {
				break;
			}
			
			buffer = new int[size];
			for (int index = 0; index < size; index++) {
				buffer[index] = mConnection.read();
			}
			
			sleep(200);
			
			size = mConnection.available();
		}
	}
	public int[] readInputStream() throws IOException
	{
		ArrayList<Integer> buffer = new ArrayList<Integer>();
		
		int size = mConnection.available();
		int[] data = null;
		
		while (size > 0) {
			for (int index = 0; index < size; index++) {
				buffer.add(mConnection.read());
			}
			
			sleep(mDelay);
			
			size = mConnection.available();
		}
		
		if (buffer.size() > 0) {
			data = new int[buffer.size()];
			for (int index = 0; index < buffer.size(); index++) {
				data[index] = buffer.get(index);
			}
		}
		
		return data;
	} 
	
	public int[] readInputStream(int lenthToRead) throws IOException
	{
		if (mConnection == null) {
			return null;
		}
		
		ArrayList<Integer> buffer = new ArrayList<Integer>();
		
		int size = mConnection.available();
		int[] data = null;
		
		long startTime = System.currentTimeMillis();

		while (size > 0) {
			if (System.currentTimeMillis() - startTime > mTimeOut) {
				break;
			}
			
			for (int index = 0; index < size; index++) {
				buffer.add(mConnection.read());
			}

			if (lenthToRead > 0 && lenthToRead <= buffer.size()) {
				break;
			}
			
			sleep(mDelay);
			
			size = mConnection.available();
		}

		if (buffer.size() > 0) {
			data = new int[buffer.size()];
			for (int index = 0; index < buffer.size(); index++) {
				data[index] = buffer.get(index);
			}
		}
		
//			Log.d("ROBOTIS", "ACTION_DATA_AVAILABLE UartService " + Arrays.toString(mReceivedData.toArray()));
//			log(data);
		return data;
	} 
	
//	private void sleep() throws IOException {
//		long startTime = System.currentTimeMillis();
//		while (System.currentTimeMillis() - startTime < mDelay) {
//			if (mConnection.getInputStream().available() > 0) {
////				startTime = System.currentTimeMillis();
//				break;
//			}
//		}
//	}
	
	private void sleep(int delay) throws IOException {
		if (mConnection == null) {
			return;
		}
		
		long startTime = System.currentTimeMillis();
		while (System.currentTimeMillis() - startTime < delay) {
			if (mConnection.available() > 0) {
//				startTime = System.currentTimeMillis();
//				Log.i("ROBOTIS", "break...");
				break;
			}
		}
//		Log.i("ROBOTIS", "sleep...");
	}
	
	public boolean isTxBusy() {
		if (mConnection == null) {
			return false;
		} else {
			return mConnection.isTxBusy();
		}
	}
	
	public Connection getConnection() {
		return mConnection;
	}
	
	public void close() {
		if (mConnection == null) {
			return;
		}
		
		try {
			mConnection.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static void log (byte[] buffer) {
		String buf = "";
	    for (int b : buffer) {
	        buf += String.format("%02x", (0xFF & b)).toUpperCase() + " ";
	    }
	    Log.i("ROBOTIS", "### " + buf);
//	    Log.i("ROBOTIS", "" + Arrays.toString(buffer));
	    
	    int[] bufferInt = new int[buffer.length];
	    for (int index = 0; index <  buffer.length; index++) {
	    	bufferInt[index] = buffer[index] & 0xff;
	    }
//	    Log.i("ROBOTIS", "### " + Arrays.toString(bufferInt));
	}

    public static String packetToString(byte[] buffer) {
        String buf = "";
        for (int b : buffer) {
            buf += String.format("%02x", (0xFF & b)).toUpperCase() + " ";
        }
        return buf;
    }

    public static String packetToString(int[] buffer) {
        String buf = "";
        for (int b : buffer) {
            buf += String.format("%02x", (0xFF & b)).toUpperCase() + " ";
        }
        return buf;
    }

	public static void log (int[] buffer) {
		if (buffer != null) {
			Log.i("ROBOTIS", "### " + String.format("%02x", (0xFF & buffer[0])).toUpperCase() + " / " + Arrays.toString(buffer));
		} else {
			Log.i("ROBOTIS", "### " + "buffer is null.");
		}
	}
}