package com.robotis.smart.util;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.BitSet;

public class Offset {
	static final int MAX_JOINT_NUM = 26;

	public static byte[] makeOffsetStram(int[] offset26) throws UnsupportedEncodingException {
		byte[] page = new byte[512];
		
		for (int i = 0; i < page.length; i++) {
			page[i] = 0x00;
		}
		
		byte[] name = URLDecoder.decode("Offset", "UTF-8").getBytes();
		for (int ix = 0; ix < 14; ix++) {
			if (ix >= name.length)
				break;
			
			page[ix] = name[ix];
		}
		
        page[15] = 1; // Repeat;
        page[16] = 0x0a; // only time base
        page[20] = 2; // Steps.Count;
        page[22] = 32; //ispeed;
        page[24] = 32; // Accel;
        page[25] = 0; // Next;
        page[26] = 0; // Exit;
        
        for (int ix = 0; ix < MAX_JOINT_NUM; ix++) {
        	page[32 + ix] = 0x55;
        }
        page[63] = 0x55;
        
        for (int ix = 0; ix < 3; ix++)
        {
            if (ix == 2) // Offset
            {
                for (int jx = 0; jx < MAX_JOINT_NUM; jx++)
                {
                    int us_offset = offset26[jx];
                    page[64 + 64 * ix + 2 * jx] = (byte) (us_offset & 0x00FF);
                    page[64 + 64 * ix + 2 * jx + 1] = (byte) ((us_offset & 0xFF00) >> 8);
                }
            }
            else
            {
                for (int j = 0; j < MAX_JOINT_NUM; j++)
                {
                    page[64 + 64 * ix + 2 * j] = 0x00;
                    page[64 + 64 * ix + 2 * j + 1] = 0x02;
                }
            }

            page[64 + 64 * ix + 62] = 0x00;
            page[64 + 64 * ix + 63] = 0x00;
        }
        byte bytesum = 0;
        for (int i = 0; i < page.length; i++) {
        	bytesum += page[i];
        }
        
        page[31] = (byte)(0xff - bytesum);

//        stream.Write(page, 0, page.length);
//        stream.Flush();

        return page;
	}
	
	public static BitSet convert(int value) {
	    BitSet bits = new BitSet();
	    int index = 0;
	    while (value != 0) {
	      if (value % 2 != 0) {
	        bits.set(index);
	      }
	      ++index;
	      value = value >>> 1;
	    }
	    return bits;
	  }

	  public static int convert(BitSet bits) {
	    int value = 0;
	    for (int i = 0; i < bits.length(); ++i) {
	      value += bits.get(i) ? (1 << i) : 0;
	    }
	    return value;
	  }
}
