package com.robotis.smart.util;

import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.SocketException;
import java.net.UnknownHostException;

import it.sauronsoftware.ftp4j.FTPAbortedException;
import it.sauronsoftware.ftp4j.FTPClient;
import it.sauronsoftware.ftp4j.FTPDataTransferException;
import it.sauronsoftware.ftp4j.FTPDataTransferListener;
import it.sauronsoftware.ftp4j.FTPException;
import it.sauronsoftware.ftp4j.FTPIllegalReplyException;

public class FtpUtil {

    /**
     *
     //     * @param mIp
     * @param info
     * @param pass
     */
    public static FTPClient connnectingwithFTP(String ip, String info, String pass) {
//        boolean status = false;
//        Log.i("ROBOTIS", "### connnectingwithFTP : ");
        try {
//            FTPClient mFtpClient = new FTPClient();
//            mFtpClient.setConnectTimeout(10 * 1000);
//            mFtpClient.connect(InetAddress.getByName(mIp));
//            status = mFtpClient.login(userName, pass);

            FTPClient ftpClient = new FTPClient();
            ftpClient.setAutoNoopTimeout(2 * 1000);
            ftpClient.connect(ip);
            ftpClient.login(info, pass);
//            Log.i("ROBOTIS", "### mFtpClient : " + ftpClient.isConnected());

            return ftpClient;

            // FTPClient.TYPE_AUTO : 0, FTPClient.TYPE_TEXTUAL : 1, FTPClient.TYPE_BINARY : 2

//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01 / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01.json / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: CM-150a.V01.zip / 0
//            08-08 16:48:24.446 22620-30598/com.robotis.smartunited I/kigate: Update / 1
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (FTPException e) {
            e.printStackTrace();
        } catch (FTPIllegalReplyException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void downloadFile(FTPClient ftpClient, String remotePath, String localPath) {
        try {
            ftpClient.download(remotePath, new File(localPath), new FTPDataTransferListener() {
                @Override
                public void started() {
                    Log.i("ROBOTIS", "+++ started");
                }

                @Override
                public void transferred(int i) {
                    Log.i("ROBOTIS", "+++ transferred " + i);
                }

                @Override
                public void completed() {
                    Log.i("ROBOTIS", "+++ completed");
                }

                @Override
                public void aborted() {
                    Log.i("ROBOTIS", "+++ aborted");
                }

                @Override
                public void failed() {
                    Log.i("ROBOTIS", "+++ failed");
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        } catch (FTPIllegalReplyException e) {
            e.printStackTrace();
        } catch (FTPException e) {
            e.printStackTrace();
        } catch (FTPDataTransferException e) {
            e.printStackTrace();
        } catch (FTPAbortedException e) {
            e.printStackTrace();
        }
    }
}
