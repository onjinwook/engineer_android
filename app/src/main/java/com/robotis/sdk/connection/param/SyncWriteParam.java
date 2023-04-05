package com.robotis.sdk.connection.param;

public class SyncWriteParam {
	public int id;
	public byte[] data;
	
	public SyncWriteParam(int id, byte... data) {
		super();
		this.id = id;
		this.data = data;
	}
}