package com.robotis.sdk.connection.param;

public class BulkReadParam {
	public int id;
	public int address;
	public int lenthToRead;
	
	public BulkReadParam(int id, int address, int lenthToRead) {
		super();
		this.id = id;
		this.address = address;
		this.lenthToRead = lenthToRead;
	}
}