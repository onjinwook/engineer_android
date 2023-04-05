package com.robotis.sdk.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public abstract class Connection {
	public abstract void close() throws Exception;
	
	public abstract void setUartService(UartService uartService);
	
	public abstract boolean isWriteAble() throws IOException;
	
	public abstract String getDeviceName();
	
	public abstract void write(byte[] buffer) throws IOException;
	
	public abstract int available() throws IOException;
	
	public abstract int read() throws IOException;
	
	public abstract boolean isTxBusy();
	
	public abstract InputStream getInputStream() throws IOException;
	
	public abstract OutputStream getOutputStream() throws IOException;

    public abstract void clearData();
}
