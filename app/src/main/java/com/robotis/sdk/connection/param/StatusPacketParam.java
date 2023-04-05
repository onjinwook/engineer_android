package com.robotis.sdk.connection.param;


public class StatusPacketParam {
	public int id = -1;
	public int[] data = null;
	public long value = -1;
//	
//	public StatusPacketParam(int id, long value) {
//		super();
//		this.id = id;
//		this.value = value;
//	}
	
	public StatusPacketParam(int id, int[] data) {
		super();
		this.id = id;
		this.data = data;
		
		if (data != null) {
			switch(data.length)
			{
				case 1:
					value = data[0];
					break;
				case 2:
					value = data[0] | (data[1] << 8);
					break;
				case 4:
					value = data[0] | (data[1] << 8) | (data[2] << 16) | (data[3] << 24);
					break;
				default:
					break;
			}
		}
	}
	
	public byte[] getByteData() {
		byte[] returnValue = null;
		
		if (data != null) {
			returnValue = new byte[data.length];
			
			for (int index = 0; index < data.length; index++) {
				returnValue[index] = (byte) data[index];
			}
		}		
		
		return returnValue; 
	}
}