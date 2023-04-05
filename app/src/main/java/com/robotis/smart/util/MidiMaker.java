package com.robotis.smart.util;

import java.io.IOException;

/**
 * �̵� ������ �����س��� ���� Ŭ����
 *
 */
public class MidiMaker {
	
	public static final int OCTAVE_COUNT = 10; // ��Ÿ�� ��
	public static final String[] PITCHES = new String[]{"c", "c#", "d", "d#", "e", "f", "f#", "g", "g#", "a", "a#", "b"}; // Chromatic ������ ����
	public static final String[] PITCHES_DES = new String[]{"c\t(do)", "c#\t(do#)", "d\t(re)", "d#\t(re#)", "e\t(mi)", "f\t(pa)", "f#\t(pa#)", "g\t(sol)", "g#\t(sol#)", "a\t(ra)", "a#\t(ra#)", "b\t(si)"};
	
//	public static final String[] GM_PROGRAMS = new String[] {
//		"Acoustic Grand Piano", "Bright Acoustic Piano",
//		"Electric Grand Piano", "Honky-tonk Piano", "Electric Piano 1",
//		"Electric Piano 2", "Harpsichord", "Clavinet", "Celesta",
//		"Glockenspiel", "Music Box", "Vibraphone", "Marimba", "Xylophone",
//		"Tubular Bells", "Dulcimer", "Drawbar Organ", "Percussive Organ",
//		"Rock Organ", "Church Organ", "Reed Organ", "Accordion",
//		"Harmonica", "Tango Accordion", "Acoustic Guitar (nylon)",
//		"Acoustic Guitar (steel)", "Electric Guitar (jazz)",
//		"Electric Guitar (clean)", "Electric Guitar (muted)",
//		"Overdriven Guitar", "Distortion Guitar", "Guitar harmonics",
//		"Acoustic Bass", "Electric Bass (finger)", "Electric Bass (pick)",
//		"Fretless Bass", "Slap Bass 1", "Slap Bass 2", "Synth Bass 1",
//		"Synth Bass 2", "Violin", "Viola", "Cello", "Contrabass",
//		"Tremolo Strings", "Pizzicato Strings", "Orchestral Harp",
//		"Timpani", "String Ensemble 1", "String Ensemble 2",
//		"Synth Strings 1", "Synth Strings 2", "Choir Aahs", "Voice Oohs",
//		"Synth Choir", "Orchestra Hit", "Trumpet", "Trombone", "Tuba",
//		"Muted Trumpet", "French Horn", "Brass Section", "Synth Brass 1",
//		"Synth Brass 2", "Soprano Sax", "Alto Sax", "Tenor Sax",
//		"Baritone Sax", "Oboe", "English Horn", "Bassoon", "Clarinet",
//		"Piccolo", "Flute", "Recorder", "Pan Flute", "Blown Bottle",
//		"Shakuhachi", "Whistle", "Ocarina", "Lead 1 (square)",
//		"Lead 2 (sawtooth)", "Lead 3 (calliope)", "Lead 4 (chiff)",
//		"Lead 5 (charang)", "Lead 6 (voice)", "Lead 7 (fifths)",
//		"Lead 8 (bass + lead)", "Pad 1 (new age)", "Pad 2 (warm)",
//		"Pad 3 (polysynth)", "Pad 4 (choir)", "Pad 5 (bowed)",
//		"Pad 6 (metallic)", "Pad 7 (halo)", "Pad 8 (sweep)", "FX 1 (rain)",
//		"FX 2 (soundtrack)", "FX 3 (crystal)", "FX 4 (atmosphere)",
//		"FX 5 (brightness)", "FX 6 (goblins)", "FX 7 (echoes)",
//		"FX 8 (sci-fi)", "Sitar", "Banjo", "Shamisen", "Koto", "Kalimba",
//		"Bag pipe", "Fiddle", "Shanai", "Tinkle Bell", "Agogo",
//		"Steel Drums", "Woodblock", "Taiko Drum", "Melodic Tom",
//		"Synth Drum", "Reverse Cymbal", "Guitar Fret Noise",
//		"Breath Noise", "Seashore", "Bird Tweet", "Telephone Ring",
//		"Helicopter", "Applause", "Gunshot" };
	
	//index:100, 104���� ����, 0x3C=���´�
	//index:89���� ��ġ ��ȣ, 0x01=standard grand piano, 0x21=electric bass guitar(finger)
//	public static final int[] DUMMY_BYTES = new int[]{
//			// Header
//			0x4d, 0x54, 0x68, 0x64, // Mthd
//			0x00, 0x00, 0x00, 0x06, // �׻� 6			
//			0x00, 0x01, 0x00, 0x02, 0x00, 0xc0, // �⺻ Ʈ�� ����
//			
//			0x4d, 0x54, 0x72, 0x6b, // MTrk
//			0x00, 0x00, 0x00, 0x0e, /*0x2e,*/ // Ʈ�� ���� 46
//			0x00, 0xff, 0x03, // Ʈ�� �̸� ��ɾ� 
//			0x02, // �̸� ���� 
//			0x61, 0x31, // a1
//			0x00, 0xff, 0x01, // �۰��� ��ɾ�
//			0x00, /*0x20, // �̸� ���� 32
//			0x47, 0x65, 0x6e, 0x65, 0x72, // Gener
//			0x61, 0x74, 0x65, 0x64, 0x20, // ated 
//			0x62, 0x79, 0x20, 0x4e, 0x6f, // by No
//			0x74, 0x65, 0x57, 0x6f, 0x72, // tewor
//			0x74, 0x68, 0x79, 0x20, 0x43, // thy C
//			0x6f, 0x6d, 0x70, 0x6f, 0x73, // ompos
//			0x65, 0x72, 				  // er
//*/			0x00, 0xff, 0x2f, 0x00, // Ʈ�� ���� ��ɾ�
//			// �Ǳ� ����
//
//			0x4d, 0x54, 0x72, 0x6b, // Mtrk 
//			0x00, 0x00, 0x00, 0x22, // Ʈ�� ���� 34
//			0x00, 0xff, 0x21, // �˼� ���� ��ɾ� (0 255 33)
//			0x01, // �̸� ���� 
//			0x00, 
//			0x00, 0xff, 0x03, // Ʈ�� �̸� ��ɾ�
//			0x02, // �̸� ����
//			0x61, 0x31, // a1
//			0x00, // �̸�����? 
//			0xc4, // Ÿ�� 76?
//			/*89*/0x01, // �Ǳ� 
//			0x00, 
//			0xb4, // Ÿ�� 180?
//			0x07, // �Ǻ�? 
//			0x7f, // ���� 127?
//			0x00, // �Ҹ�ũ��?
//			0xb4, 0x0a, 0x40, 
//			0x00, 
//			0x94, /*100*/0x39, 0x6e, 0x5e, 
//			0x94, /*104*/0x39, 0x00, // 
//			0x00, 0xff, 0x2f, 0x00 // Ʈ�� ���� ��ɾ�
//			// �� 110 ���� ����Ʈ (0 ~ 109)
//		};
	
	public static final int[] DUMMY_BYTES = new int[]{
		// Header
		0x4d, 0x54, 0x68, 0x64, // Mthd
		0x00, 0x00, 0x00, 0x06, // �׻� 6			
		0x00, 0x01, 0x00, 0x02, 0x00, 0xc0, // �⺻ Ʈ�� ����
		
		0x4d, 0x54, 0x72, 0x6b, // MTrk
		0x00, 0x00, 0x00, 0x0e, /*0x2e,*/ // Ʈ�� ���� 46
		0x00, 0xff, 0x03, // Ʈ�� �̸� ��ɾ� 
		0x02, // �̸� ���� 
		0x61, 0x31, // a1
		0x00, 0xff, 0x01, // �۰��� ��ɾ�
		0x00, /*0x20, // �̸� ���� 32
		0x47, 0x65, 0x6e, 0x65, 0x72, // Gener
		0x61, 0x74, 0x65, 0x64, 0x20, // ated 
		0x62, 0x79, 0x20, 0x4e, 0x6f, // by No
		0x74, 0x65, 0x57, 0x6f, 0x72, // tewor
		0x74, 0x68, 0x79, 0x20, 0x43, // thy C
		0x6f, 0x6d, 0x70, 0x6f, 0x73, // ompos
		0x65, 0x72, 				  // er
*/			0x00, 0xff, 0x2f, 0x00, // Ʈ�� ���� ��ɾ�
		// �Ǳ� ����

		0x4d, 0x54, 0x72, 0x6b, // Mtrk 
		0x00, 0x00, 0x00, 0x22, // Ʈ�� ���� 34
		0x00, 0xff, 0x21, // �˼� ���� ��ɾ� (0 255 33)
		0x01, // �̸� ���� 
		0x00, 
		0x00, 0xff, 0x03, // Ʈ�� �̸� ��ɾ�
		0x02, // �̸� ����
		0x61, 0x31, // a1
		
		0x00, // ��Ÿ Ÿ�� 
		0xc4, // �Ǳ�16��
		/*89*/0x00, // �Ǳ� - �⺻ �ǾƳ� 
		
		0x00, // ��Ÿ Ÿ�� 
		0xb4, // �Ǻ�16��
		0x07, // ���� 
		0x7f, // �Ҹ�ũ��
		
		0x00, // ��ŸŸ��
		0xb4, 
		0x0a, 
		0x40,
		
		0x00, // ��ŸŸ��
		0x94, 
		/*100*/0x39, 
		0x7f,
		
		0x5e, // ��ŸŸ��
		0x94, 
		/*104*/0x39, 
		0x00, // 
		
		0x00, 0xff, 0x2f, 0x00 // Ʈ�� ���� ��ɾ�
		// �� 110 ���� ����Ʈ (0 ~ 109)
	};
	
	public MidiMaker() {
		super();
	}

	/**
	 * ���躰 �̵� ������ ����.
	 * 
	 * @param patch
	 * @param octaveShift
	 * @throws IOException
	 */
//	public void createMidiFiles(int patch, int octaveShift) throws IOException {
//		int pitch = 0x3c - 36 + (octaveShift * 12); // 24 (0x18)
//
//		int[] bytes = DUMMY_BYTES;
//		String[] pitches = PITCHES;
//
//		String dir = Dir.TEMP_DIR;
//
//		for (int i = 1; i <= OCTAVE_COUNT; i++) {
//			for (int j = 0; j < pitches.length; j++) {
//				File file = new File(dir + File.separator + String.format("%02d", i) + pitches[j] + ".mid");
//				
//				if (!file.exists()) {
//					file.createNewFile();
//				}
//				
//				FileOutputStream fos = new FileOutputStream(file);
//				bytes[100 - 32] = pitch;
//				bytes[104 - 32] = pitch;
//				bytes[89 - 32] = patch;
//
//				for (int c = 0; c < bytes.length; c++) {
//					fos.write(bytes[c]);
//				}
//				fos.close();
//
//				pitch++;
//			}
//		}
//	}
	
	public static byte[] createMidiByte(int patch, int octave, int scale) throws IOException {
//		int pitch = 0x3c - 36 + (0 * 12); // 24 (0x18)
		int pitch = 0;

		int[] bytes = DUMMY_BYTES;
		byte[] results = new byte[DUMMY_BYTES.length];
		
		patch -= 1;
		scale -= 1;

		pitch = pitch + (PITCHES.length * octave) + scale;
		bytes[100 - 32] = pitch;
		bytes[104 - 32] = pitch;
		bytes[89 - 32] = patch;

		for (int index = 0; index < bytes.length; index++) {
			results[index] = (byte) bytes[index];
		}
		
		return results;
	}
}