package com.robotis.sdk.connection.param;

public class BulkWriteParam {
	public int id;
	public int address;
	public byte[] data;
	
	public BulkWriteParam(int id, int address, byte... data) {
		super();
		this.id = id;
		this.address = address;
		this.data = data;
	}
}