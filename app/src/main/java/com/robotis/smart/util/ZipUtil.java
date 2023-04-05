package com.robotis.smart.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipUtil {

    private static final int COMPRESSION_LEVEL = 0;

    private static final int BUFFER_SIZE = 1024 * 2;

    public static void zip(String srcPath, String destPath) throws Exception {
        File srcFile = new File(srcPath);
        
        if (!srcFile.isFile() && !srcFile.isDirectory()) {
            throw new Exception("Can't find srcFile.");
        }

        if (!destPath.substring(destPath.lastIndexOf(".") + 1).equalsIgnoreCase("zip")) {
            throw new Exception("Check exp of file.");
        }

        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        ZipOutputStream zos = null;

        try {
            fos = new FileOutputStream(destPath);
            bos = new BufferedOutputStream(fos);
            zos = new ZipOutputStream(bos);
            zos.setLevel(COMPRESSION_LEVEL);
            zipEntry(srcFile, srcPath, zos);
            zos.finish();
        } finally {
            if (zos != null) {
                zos.close();
            }
            if (bos != null) {
                bos.close();
            }
            if (fos != null) {
                fos.close();
            }
        }
    }

    private static void zipEntry(File srcFile, String srcPath, ZipOutputStream zos) throws Exception {
        if (srcFile.isDirectory()) {
            if (srcFile.getName().equalsIgnoreCase(".metadata")) { // .metadata ���丮 return
                return;
            }
            File[] fileArray = srcFile.listFiles();
            if (fileArray.length == 0) {
            	String filePath = srcFile.getPath();
                String zipEntryName = filePath.substring(srcPath.length() + 1, filePath.length()) + "/"; // "/" means directory
            	
            	add(srcFile, zos, zipEntryName);
            } else {
	            for (int i = 0; i < fileArray.length; i++) {
	                zipEntry(fileArray[i], srcPath, zos);
	            }
            }
        } else {
        	String filePath = srcFile.getPath();
            String zipEntryName = filePath.substring(srcPath.length() + 1, filePath.length());
        	
            add(srcFile, zos, zipEntryName);
        }
    }

	private static void add(File srcFile, ZipOutputStream zos,
                            String zipEntryName) throws FileNotFoundException, IOException
	{
		BufferedInputStream bis = null;
		
		try {
		    ZipEntry zentry = new ZipEntry(zipEntryName);
		    zentry.setTime(srcFile.lastModified());
		    zos.putNextEntry(zentry);

		    byte[] buffer = new byte[BUFFER_SIZE];
		    int count = 0;
		    bis = new BufferedInputStream(new FileInputStream(srcFile));
		    while ((count = bis.read(buffer, 0, BUFFER_SIZE)) != -1) {
		        zos.write(buffer, 0, count);
		    }
		    zos.closeEntry();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
		    if (bis != null) {
		        bis.close();
		    }
		}
	}

    public static void unzip(String zipFile, String targetDir, boolean fileNameToLowerCase) throws Exception {
        FileInputStream fis = null;
        ZipInputStream zis = null;
        ZipEntry zentry = null;

        try {
            fis = new FileInputStream(zipFile);
            zis = new ZipInputStream(fis);

            while ((zentry = zis.getNextEntry()) != null) {
                String fileNameToUnzip = zentry.getName();
                if (fileNameToLowerCase) {
                    fileNameToUnzip = fileNameToUnzip.toLowerCase();
                }

                File targetFile = new File(targetDir, fileNameToUnzip);

                if (zentry.isDirectory()) {
                	targetFile.mkdir();
                } else {
                	new File(targetFile.getParent()).mkdir();
                    unzipEntry(zis, targetFile);
                }
            }
        } finally {
            if (zis != null) {
                zis.close();
            }
            if (fis != null) {
                fis.close();
            }
        }
    }
    protected static File unzipEntry(ZipInputStream zis, File targetFile) throws Exception {
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(targetFile);

            byte[] buffer = new byte[BUFFER_SIZE];
            int len = 0;
            while ((len = zis.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
        } finally {
            if (fos != null) {
                fos.close();
            }
        }
        return targetFile;
    }
}