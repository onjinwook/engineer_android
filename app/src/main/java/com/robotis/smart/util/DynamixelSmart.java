package com.robotis.smart.util;

import com.robotis.sdk.connection.CRC16;
import com.robotis.sdk.connection.Dynamixel;
import com.robotis.sdk.connection.Dynamixel.PKT;
import com.robotis.smart.db.ControlTable;

// unsigned char (0 to 255) => int (2,147,483,647)
// unsigned short (0 to 65,535) => int
// unsigned int (��,147,483,648 to 2,147,483,647 at 32bit) => int
// unsigned long (0 to 4,294,967,295) => long (9,223,372,036,854,775,807)
// long long (��,223,372,036,854,775,808 to 9,223,372,036,854,775,807) => long

// unsigned long (DWORD, 0 to 4,294,967,295) => long;
// unsigned short int (WORD, 0 to 65,535) => int;

public class DynamixelSmart {
	public static byte[] readStatusPacket ( int id, int address, ControlTable controlTable, int length, int error )
	{
	    byte[] txpacket = new byte[11 + length];
	    int paramIndex = 1;
	    int addressIndex = address;
	    
	    txpacket[PKT.HEADER0.idx]       	= (byte) 0xff;
	    txpacket[PKT.HEADER1.idx]       	= (byte) 0xff;
	    txpacket[PKT.HEADER2.idx]       	= (byte) 0xfd;
//	    txpacket[PKT.RESERVED.idx]		= (byte) 0x00;
		txpacket[PKT.RESERVED.idx]		= (byte) ((address % 252) + 1);//kigate 20190821 스마트에서 상태값 보낼 때 ID 를 부여.
	    txpacket[PKT.ID.idx]            		= (byte) id;
	    txpacket[PKT.LENGTH_L.idx]      	= (byte) 0x05;
	    txpacket[PKT.LENGTH_H.idx]      	= (byte) 0x00;
	    txpacket[PKT.INSTRUCTION.idx]   = (byte) Dynamixel.INST_STATUS;
	    txpacket[PKT.PARAMETER.idx]     = (byte) error;
	    
		if (length == 2) {
			txpacket[PKT.LENGTH_L.idx]      	= (byte) 0x06;
			if (controlTable.getData(addressIndex) != null && controlTable.getData(addressIndex + 1) != null) {
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
			} else {
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex).currentValue);
			}
		} else if (length == 4) {
			txpacket[PKT.LENGTH_L.idx]      	= (byte) 0x08;
			if (controlTable.getData(addressIndex) != null && controlTable.getData(addressIndex + 2) != null) {
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex+2).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex+2).currentValue);
			} else {
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
			}
		} else if (length == 8) {
			txpacket[PKT.LENGTH_L.idx]      	= (byte) 0x0C;
			if (controlTable.getData(addressIndex) != null && controlTable.getData(addressIndex + 2) != null && controlTable.getData(addressIndex + 4) != null && controlTable.getData(addressIndex + 6) != null) {
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex+2).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex+2).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex+4).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex+4).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(controlTable.getData(addressIndex+6).currentValue);
				txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(controlTable.getData(addressIndex+6).currentValue);
			} else {
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
				txpacket[PKT.PARAMETER.idx + paramIndex++] = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
			}
		} else {
			txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) (controlTable.getData(addressIndex) != null ? controlTable.getData(addressIndex++).currentValue : (byte) 0x00);
		}
	    
		int crc = CRC16.update_crc(0, txpacket, Dynamixel.makeWord(txpacket[PKT.LENGTH_L.idx], txpacket[PKT.LENGTH_H.idx])+PKT.LENGTH_H.idx+1-2);  // -2 : except CRC16
	    txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getLowByte(crc);
	    txpacket[PKT.PARAMETER.idx+paramIndex++]   = (byte) Dynamixel.getHighByte(crc);
	    
	    return txpacket;
	}
}