package com.robotis.smart.db;

import android.content.Context;
import android.graphics.Color;

import java.util.HashMap;

public class ControlTable {
	
	public static int GRID_SIZE = 5;
	public static enum COLORS {
		RGB(-1, -1),
		UNKNOWN(0, 0),
		WHITE(1, Color.WHITE),
		BLACK(2, Color.BLACK),
		RED(3, Color.RED),
		GREEN(4, Color.GREEN),
		BLUE(5, Color.BLUE),
		YELLOW(6, Color.YELLOW),
		LTGRAY(7, Color.LTGRAY),
		GRAY(8, Color.GRAY),
		DKGRAY(9, Color.DKGRAY);
		
		public int index;
		public int value;
		
		COLORS(int index, int value) {
			this.index = index;
			this.value = value;
		}
		
		public static int getValue(int index) {
			for (COLORS color : COLORS.values()) {
				if (color.index == index) {
					return color.value;
				}
			}
			return COLORS.UNKNOWN.value;
		}
	};
	
	public final static String TYPE_RW = "R/W";
	public final static String TYPE_W = "W";
	public final static String TYPE_R = "R";
	
	public final static int DEVICE_ID 						= 100;
	public final static int MAX_SYSTEM_NUMBER			= 255;
	public final static int MAX_CUSTOM_NUMBER		= 199; //SMS, 카톡시 이벤트는 발생했으나 미등록 표시를 위해 255 사용하므로 200 까지만 아이템들을 등록 받음
	
	// 하위 비트부터 
	// 1 : 비전관련 위치, 색상
	// 2 : 센서 흔들림
	// 3 : 기울기 상하좌우
	// 4 : 조도
	// 5 : 자기장
	// 6 : 방향
	// 7 : 소음
	// 8 : 터치 영역 1, 2
	// 9 : 음성입력 결과
	// 10 : SMS 관련 전화번호, 내용
	// 11 : 상태바
	public final static int CT_DEBUG							= 10000; // 10000 ~ 10003 까지 사용
	public final static int CT_DEBUG_EXP_1				= 10001;
	public final static int CT_DEBUG_EXP_2				= 10002;
	public final static int CT_DEBUG_EXP_3				= 10003;
	
	public final static int CT_PHONE_ORIENTATION		= 10010;// 0:unspecified, 1:landscape, 2:portrait
	
	public final static int CT_CAMERA_DIRECTION 		= 10020;// 0:종료, 1:후면, 2:전면
	
	public final static int CT_CAMERA_ZOOM				= 10030;
	
	public final static int CT_CAMERA_FUNCTION 		= 10040;// 1: 얼굴 감지, 2: 색 감지, 3: 움직임 감지, 4: 라인감지, 5: 객체인식
	
	public final static int CT_SET_DETECT_COLOR 		= 10050;
	
	public final static int CT_CAMERA_RECORD 			= 10060;// 0:stop, 1:start
	
	public final static int CT_CAMERA_CAPTURE			= 10070;
	
	public final static int CT_FACE_DETECT_AREA 		= 10080;

	public final static int CT_DETECTED_COLOR	 		= 10090;
	
	public final static int CT_MOVEMENT_DETECT_AREA= 10100;

	public final static int CT_LINE_DETECT_AREA 			= 10110;
	
	public final static int CT_OBJECT_CLASSIFY_ID = 10120;

	public final static int CT_DISPLAY_BG 					= 10130;
	
	public final static int CT_DISPLAY_FG_ITEM 			= 10140;
	public final static int CT_DISPLAY_FG_AREA 			= 10141;
	public final static int CT_DISPLAY_FG_SIZE 			= 10142;
	
	public final static int CT_DISPLAY_FG_AUTO 			= 10145;
	
	public final static int CT_DISPLAY_SHAPE_ITEM 		= 10150;
	public final static int CT_DISPLAY_SHAPE_AREA 		= 10151;
	public final static int CT_DISPLAY_SHAPE_SIZE 		= 10152;
	public final static int CT_DISPLAY_SHAPE_COLOR 	= 10153;
	
	public final static int CT_DISPLAY_TEXT_ITEM 		= 10160;
	public final static int CT_DISPLAY_TEXT_AREA 		= 10161;
	public final static int CT_DISPLAY_TEXT_SIZE 			= 10162;
	public final static int CT_DISPLAY_TEXT_COLOR 		= 10163;
	
	public final static int CT_DISPLAY_NUMBER_ITEM	= 10170;
	public final static int CT_DISPLAY_NUMBER_AREA 	= 10171;
	public final static int CT_DISPLAY_NUMBER_SIZE 	= 10172;
	public final static int CT_DISPLAY_NUMBER_COLOR 	= 10173;
	
	public final static int CT_TTS 							= 10180;
	
	public final static int CT_MUSICAL_INSTRUMENT_SCALE 	= 10190;	
	public final static int CT_MUSICAL_INSTRUMENT_OCTAVE 	= 10191;
	public final static int CT_MUSICAL_INSTRUMENT_ITEM 	= 10192;
	
	public final static int CT_PLAY_AUDIO_1 				= 10200;
	
	public final static int CT_PLAY_VIDEO 					= 10210;
	public final static int CT_PLAY_VIDEO_PAUSE			= 10410;
	
	public final static int CT_VOICE_INPUT 				= 10220;// 0:동작 안하는 상태, 1: 동작중인 상태
	
	public final static int CT_VOICE_INPUT_RESULT 		= 10230;// 인식된 리스트 값을 리턴
	
	public final static int CT_VOLUME 						= 10240;
	
//	public final static int CT_SENSOR_SPEED 				= 10230;
	
	public final static int CT_SENSOR_SHAKE				= 10250;
	
	public final static int CT_SENSOR_SLOPE_L 			= 10260;
	public final static int CT_SENSOR_SLOPE_R 			= 10261;
	public final static int CT_SENSOR_SLOPE_U 			= 10262;
	public final static int CT_SENSOR_SLOPE_D 			= 10263;
	
	public final static int CT_SENSOR_LIGHT				= 10270;
	
	public final static int CT_SENSOR_MAGNETIC_FIELD = 10280;
	
	public final static int CT_SENSOR_ORIENTATION 	= 10290;// N:0, E:90, S:180, W:270
	
	public final static int CT_SENSOR_DECIBEL	 		= 10300;
	
	public final static int CT_TOUCH_AREA_1 				= 10310;
	public final static int CT_TOUCH_AREA_2				= 10400;
	
	public final static int CT_SMS_NUMBER 				= 10320;
	public final static int CT_SMS_CONTEXT 				= 10321;
	
	public final static int CT_STATUSBAR_CONTEXT 		= 10330;
	
	public final static int CT_TIMER 						= 10340;// 최대:18시간
	
	public final static int CT_VIBRATION 					= 10350;// 진동 및 쉬는 시간 같이 적용
	
	public final static int CT_FLASH 							= 10360;
	
	public final static int CT_RUN_APP 						= 10370;
	
	public final static int CT_PLAY_AUDIO_2 				= 10380;
	
	public final static int CT_CURRENT_TIME				= 10390;// 분 환산 현재 시간 (예: 16:11 => 971)
	
	public final static int CT_SEND_GMAIL					= 10420;
	
	public final static int CT_PRINT							= 10430;
	public final static int CT_PRINT_EXP_1					= 10431;
	public final static int CT_PRINT_EXP_2					= 10432;
	public final static int CT_PRINT_EXP_3					= 10433;
	
	public final static int CT_PRINTLN						= 10440;
	public final static int CT_PRINTLN_EXP_1				= 10441;
	public final static int CT_PRINTLN_EXP_2				= 10442;
	public final static int CT_PRINTLN_EXP_3				= 10443;
	
	public final static int CT_GESTURE						= 10450;

	public final static int CT_SCREEN_WIDTH				= 10460;
	public final static int CT_SCREEN_HEIGHT 				= 10462;

	public final static int CT_TOUCH_X_1 					= 10470;
	public final static int CT_TOUCH_Y_1 					= 10472;
	public final static int CT_TOUCH_X_2					= 10474;
	public final static int CT_TOUCH_Y_2					= 10476;

	public final static int CT_DISPLAY_POSITION_X			= 10480;
	public final static int CT_DISPLAY_POSITION_Y			= 10482;

	public final static int CT_FACE_EYES_DISTANCE			= 10590;

	public final static int CT_PLAY_AUDIO_1_PITCH 		= 10600;
	public final static int CT_PLAY_AUDIO_1_SPEED 		= 10601;
	public final static int CT_PLAY_AUDIO_2_PITCH 		= 10610;
	public final static int CT_PLAY_AUDIO_2_SPEED 		= 10611;

	public final static int CT_RPI_CAMERA = 10700;

	public final static int CT_FACE_DETECT_DIRECTION 	= 10800;
	public final static int CT_FACE_DETECT_LEFT_EYE_OPEN 	= 10801;
	public final static int CT_FACE_DETECT_RIGHT_EYE_OPEN 	= 10802;
	public final static int CT_FACE_DETECT_SMILE 			= 10803;

	public final static int CT_USER_DATA					= 20001;

	public final static int CT_HEART_BEAT					= 60000;
	
	HashMap<Integer, Data> mMap;
	
	Context context;
	
	public class Data {
		public int address;
		public String description;
		public String rw;
		public int defaultValue;
		public int currentValue;
		public int min;
		public int max;
		public int lenth;
		
		public Data(int address, String description, String rw, int defaultValue, int min,
                    int max, int lenth) {
			this.address = address;
			this.description = description;
			this.rw = rw;
			this.defaultValue = defaultValue;
			this.currentValue = defaultValue;
			this.min = min;
			this.max = max;
			this.lenth = lenth;
		}
	}

	public ControlTable(Context context) {
		this.context = context;
		mMap = new HashMap<Integer, Data>();
		init();
	}
	
	public Data getData(int address) {
		return mMap.get(address);
	}
	
	public void setValue (int address, int value) {
		if (mMap.get(address) == null) {
			return;
		}
		
		if (value < mMap.get(address).min) {
			mMap.get(address).currentValue = mMap.get(address).min;
		} else if (value > mMap.get(address).max) {
			mMap.get(address).currentValue = mMap.get(address).max;
		} else {
			mMap.get(address).currentValue = value;
		}
	}
	
	public void resetValue (int address) {
		if (mMap.get(address) == null) {
			return;
		}
		mMap.get(address).currentValue = mMap.get(address).defaultValue;
	}
	
	private void init() {
		mMap.put(CT_DEBUG,							new Data(CT_DEBUG,							"CT_DEBUG",								TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DEBUG_EXP_1,					new Data(CT_DEBUG_EXP_1,					"CT_DEBUG_EXP_1",						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DEBUG_EXP_2,					new Data(CT_DEBUG_EXP_2,					"CT_DEBUG_EXP_2",						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DEBUG_EXP_3,					new Data(CT_DEBUG_EXP_3,					"CT_DEBUG_EXP_3",						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PHONE_ORIENTATION,		new Data(CT_PHONE_ORIENTATION,		"CT_PHONE_ORIENTATION",			TYPE_RW	, 0, 0, 2, 1));
		mMap.put(CT_CAMERA_DIRECTION,			new Data(CT_CAMERA_DIRECTION,			"CT_CAMERA_DIRECTION", 			TYPE_RW	, 0, 0, 2, 1));
		mMap.put(CT_CAMERA_ZOOM,				new Data(CT_CAMERA_ZOOM,				"CT_CAMERA_ZOOM", 					TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_CAMERA_FUNCTION,			new Data(CT_CAMERA_FUNCTION,			"CT_CAMERA_FUNCTION", 			TYPE_RW	, 0, 0, 5, 1));
		mMap.put(CT_SET_DETECT_COLOR,			new Data(CT_SET_DETECT_COLOR,			"CT_SET_DETECT_COLOR", 				TYPE_RW	, 0, 0, 5, 1));
		mMap.put(CT_CAMERA_RECORD,				new Data(CT_CAMERA_RECORD,				"CT_CAMERA_RECORD", 				TYPE_RW	, 0, 0, 1, 1));
		mMap.put(CT_CAMERA_CAPTURE,			new Data(CT_CAMERA_CAPTURE,				"CT_CAMERA_CAPTURE",				TYPE_RW	, 0, 0, 1, 1));
		mMap.put(CT_FACE_DETECT_AREA,			new Data(CT_FACE_DETECT_AREA,			"CT_FACE_DETECT_AREA", 				TYPE_R	, 0, 0, 25, 1));
		mMap.put(CT_FACE_EYES_DISTANCE,			new Data(CT_FACE_EYES_DISTANCE,			"CT_FACE_EYES_DISTANCE", 				TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_DETECTED_COLOR,				new Data(CT_DETECTED_COLOR,				"CT_DETECTED_COLOR", 				TYPE_R	, 0, 0, 5, 1));
		mMap.put(CT_MOVEMENT_DETECT_AREA,	new Data(CT_MOVEMENT_DETECT_AREA,	"CT_MOVEMENT_DETECT_AREA", 	TYPE_R	, 0, 0, 25, 1));
		mMap.put(CT_LINE_DETECT_AREA,			new Data(CT_LINE_DETECT_AREA,			"CT_LINE_DETECT_AREA", 				TYPE_R	, 0, 0, 25, 1));
//		mMap.put(CT_LANE_DETECT_DIRECTION,	new Data(CT_LANE_DETECT_DIRECTION,	"CT_LANE_DETECT_DIRECTION",	 	TYPE_R	, 0, 0, 180, 1));
		mMap.put(CT_OBJECT_CLASSIFY_ID,	new Data(CT_OBJECT_CLASSIFY_ID,	"CT_OBJECT_CLASSIFY_ID",	 	TYPE_R	, 0, 0, 1000, 2));
		mMap.put(CT_DISPLAY_BG,					new Data(CT_DISPLAY_BG,						"CT_DISPLAY_BG", 						TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_DISPLAY_FG_ITEM,				new Data(CT_DISPLAY_FG_ITEM,				"CT_DISPLAY_FG_ITEM", 				TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_DISPLAY_FG_AREA,				new Data(CT_DISPLAY_FG_AREA,				"CT_DISPLAY_FG_AREA",				TYPE_RW	, 0, 0, 25, 1));
		mMap.put(CT_DISPLAY_FG_SIZE,				new Data(CT_DISPLAY_FG_SIZE,				"CT_DISPLAY_FG_SIZE",					TYPE_RW	, 1, 1, 20, 1));
		mMap.put(CT_DISPLAY_FG_AUTO,			new Data(CT_DISPLAY_FG_AUTO,				"CT_DISPLAY_FG_AUTO",				TYPE_RW	, 0, 0, 199, 1));
		mMap.put(CT_DISPLAY_SHAPE_ITEM,			new Data(CT_DISPLAY_SHAPE_ITEM,			"CT_DISPLAY_SHAPE_ITEM", 			TYPE_RW	, 0, 0, 3, 1));
		mMap.put(CT_DISPLAY_SHAPE_AREA,		new Data(CT_DISPLAY_SHAPE_AREA,			"CT_DISPLAY_SHAPE_AREA", 			TYPE_RW	, 0, 0, 25, 1));
		mMap.put(CT_DISPLAY_SHAPE_SIZE,			new Data(CT_DISPLAY_SHAPE_SIZE,			"CT_DISPLAY_SHAPE_SIZE", 			TYPE_RW	, 50, 0, 255, 1));
		mMap.put(CT_DISPLAY_SHAPE_COLOR,		new Data(CT_DISPLAY_SHAPE_COLOR,		"CT_DISPLAY_SHAPE_COLOR", 		TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DISPLAY_TEXT_ITEM,			new Data(CT_DISPLAY_TEXT_ITEM,			"CT_DISPLAY_TEXT_ITEM", 				TYPE_RW	, 0, 0, 200, 1));		
		mMap.put(CT_DISPLAY_TEXT_AREA,			new Data(CT_DISPLAY_TEXT_AREA,			"CT_DISPLAY_TEXT_AREA", 			TYPE_RW	, 0, 0, 25, 1));
		mMap.put(CT_DISPLAY_TEXT_SIZE,			new Data(CT_DISPLAY_TEXT_SIZE,			"CT_DISPLAY_TEXT_SIZE", 				TYPE_RW	, 50, 0, 255, 1));
		mMap.put(CT_DISPLAY_TEXT_COLOR,		new Data(CT_DISPLAY_TEXT_COLOR,			"CT_DISPLAY_TEXT_COLOR", 			TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DISPLAY_NUMBER_ITEM,		new Data(CT_DISPLAY_NUMBER_ITEM,		"CT_DISPLAY_NUMBER_ITEM",			TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_DISPLAY_NUMBER_AREA,		new Data(CT_DISPLAY_NUMBER_AREA,		"CT_DISPLAY_NUMBER_AREA", 		TYPE_RW	, 0, 0, 25, 1));
		mMap.put(CT_DISPLAY_NUMBER_SIZE,		new Data(CT_DISPLAY_NUMBER_SIZE,		"CT_DISPLAY_NUMBER_SIZE", 		TYPE_RW	, 50, 0, 255, 1));
		mMap.put(CT_DISPLAY_NUMBER_COLOR,	new Data(CT_DISPLAY_NUMBER_COLOR,	"CT_DISPLAY_NUMBER_COLOR", 		TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_TTS,								new Data(CT_TTS,								"CT_TTS", 								TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_MUSICAL_INSTRUMENT_SCALE,		new Data(CT_MUSICAL_INSTRUMENT_SCALE,		"CT_PLAY_INSTRUMENT_SCALE", 		TYPE_RW	, 0, 0, 12, 1));
		mMap.put(CT_MUSICAL_INSTRUMENT_ITEM,		new Data(CT_MUSICAL_INSTRUMENT_ITEM,		"CT_MUSICAL_INSTRUMENT_ITEM",	TYPE_RW	, 0, 0, 128, 1));
		mMap.put(CT_MUSICAL_INSTRUMENT_OCTAVE,	new Data(CT_MUSICAL_INSTRUMENT_OCTAVE,	"CT_PLAY_INSTRUMENT_OCTAVE",	TYPE_RW	, 0, 0, 10, 1));
		mMap.put(CT_PLAY_AUDIO_1,					new Data(CT_PLAY_AUDIO_1,					"CT_PLAY_AUDIO_1",					TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_PLAY_AUDIO_2,					new Data(CT_PLAY_AUDIO_2,					"CT_PLAY_AUDIO_2",					TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_PLAY_VIDEO,					new Data(CT_PLAY_VIDEO,						"CT_PLAY_VIDEO", 						TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_PLAY_VIDEO_PAUSE,			new Data(CT_PLAY_VIDEO_PAUSE,			"CT_PLAY_VIDEO_PAUSE", 				TYPE_RW	, 0, 0, 1, 1));
		mMap.put(CT_VOICE_INPUT,					new Data(CT_VOICE_INPUT,					"CT_VOICE_INPUT", 						TYPE_RW	, 0, 0, 1, 1));
		mMap.put(CT_VOICE_INPUT_RESULT,			new Data(CT_VOICE_INPUT_RESULT,			"CT_VOICE_INPUT_RESULT", 			TYPE_R	, 0, 0, 200, 1));
		mMap.put(CT_VOLUME,						new Data(CT_VOLUME,							"CT_VOLUME", 							TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_SENSOR_SHAKE,				new Data(CT_SENSOR_SHAKE,				"CT_SENSOR_SHAKE", 					TYPE_R	, 0, 0, 255, 1));
		mMap.put(CT_SENSOR_SLOPE_L,				new Data(CT_SENSOR_SLOPE_L,				"CT_SENSOR_SLOPE_L", 				TYPE_R	, 0, 0, 90, 1));
		mMap.put(CT_SENSOR_SLOPE_R,				new Data(CT_SENSOR_SLOPE_R,				"CT_SENSOR_SLOPE_R", 				TYPE_R	, 0, 0, 90, 1));
		mMap.put(CT_SENSOR_SLOPE_U,				new Data(CT_SENSOR_SLOPE_U,				"CT_SENSOR_SLOPE_U", 				TYPE_R	, 0, 0, 90, 1));
		mMap.put(CT_SENSOR_SLOPE_D,				new Data(CT_SENSOR_SLOPE_D,				"CT_SENSOR_SLOPE_D", 				TYPE_R	, 0, 0, 90, 1));
		mMap.put(CT_SENSOR_LIGHT,					new Data(CT_SENSOR_LIGHT,					"CT_SENSOR_LIGHT", 					TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_SENSOR_MAGNETIC_FIELD,	new Data(CT_SENSOR_MAGNETIC_FIELD,	"CT_SENSOR_MAGNETIC_FIELD", 		TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_SENSOR_ORIENTATION,		new Data(CT_SENSOR_ORIENTATION,		"CT_SENSOR_ORIENTATION",			TYPE_R	, 0, 0, 359, 2));
		mMap.put(CT_SENSOR_DECIBEL,				new Data(CT_SENSOR_DECIBEL,				"CT_SENSOR_DECIBEL", 				TYPE_R	, 0, 0, 255, 1));
		mMap.put(CT_TOUCH_AREA_1,				new Data(CT_TOUCH_AREA_1,				"CT_TOUCH_AREA_1", 					TYPE_R	, 0, 0, 25, 1));
		mMap.put(CT_TOUCH_AREA_2,				new Data(CT_TOUCH_AREA_2,				"CT_TOUCH_AREA_2", 					TYPE_R	, 0, 0, 25, 1));
		mMap.put(CT_SMS_NUMBER,					new Data(CT_SMS_NUMBER,					"CT_SMS_NUMBER", 					TYPE_R	, 0, 0, 255, 1));
		mMap.put(CT_SMS_CONTEXT,					new Data(CT_SMS_CONTEXT,					"CT_SMS_CONTEXT", 					TYPE_R	, 0, 0, 255, 1));
		mMap.put(CT_STATUSBAR_CONTEXT,		new Data(CT_STATUSBAR_CONTEXT,			"CT_STATUSBAR_CONTEXT", 			TYPE_R	, 0, 0, 255, 1));
		mMap.put(CT_TIMER,							new Data(CT_TIMER,							"CT_TIMER", 								TYPE_RW	, 0, 0, 65535, 2));
		mMap.put(CT_VIBRATION,						new Data(CT_VIBRATION,						"CT_VIBRATION", 						TYPE_RW	, 0, 0, 255, 1));	
		mMap.put(CT_FLASH,							new Data(CT_FLASH,							"CT_FLASH", 								TYPE_RW	, 0, 0, 1, 1));
		mMap.put(CT_RUN_APP,						new Data(CT_RUN_APP,						"CT_RUN_APP", 							TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_CURRENT_TIME,				new Data(CT_CURRENT_TIME,					"CT_CURRENT_TIME", 					TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_SEND_GMAIL,					new Data(CT_SEND_GMAIL,					"CT_SEND_GMAIL", 						TYPE_RW	, 0, 0, 3, 1));
		mMap.put(CT_PRINT,							new Data(CT_PRINT,							"CT_PRINT", 								TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINT_EXP_1,					new Data(CT_PRINT_EXP_1,					"CT_PRINT_EXP_1", 						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINT_EXP_2,					new Data(CT_PRINT_EXP_2,					"CT_PRINT_EXP_2", 						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINT_EXP_3,					new Data(CT_PRINT_EXP_3,					"CT_PRINT_EXP_3", 						TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINTLN,						new Data(CT_PRINTLN,							"CT_PRINTLN", 							TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINTLN_EXP_1,				new Data(CT_PRINTLN_EXP_1,					"CT_PRINTLN_EXP_1", 					TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINTLN_EXP_2,				new Data(CT_PRINTLN_EXP_2,					"CT_PRINTLN_EXP_2", 					TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_PRINTLN_EXP_3,				new Data(CT_PRINTLN_EXP_3,					"CT_PRINTLN_EXP_3", 					TYPE_RW	, 0, 0, 255, 1));
		mMap.put(CT_GESTURE,						new Data(CT_GESTURE,							"CT_GESTURE", 							TYPE_RW	, 0, 0, 200, 1));
		mMap.put(CT_SCREEN_WIDTH,				new Data(CT_SCREEN_WIDTH,					"CT_SCREEN_WIDTH", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_SCREEN_HEIGHT,				new Data(CT_SCREEN_HEIGHT,					"CT_SCREEN_HEIGHT", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_TOUCH_X_1,					new Data(CT_TOUCH_X_1,						"CT_TOUCH_X_1", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_TOUCH_Y_1,					new Data(CT_TOUCH_Y_1,						"CT_TOUCH_Y_1", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_TOUCH_X_2,					new Data(CT_TOUCH_X_2,						"CT_TOUCH_X_2", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_TOUCH_Y_2,					new Data(CT_TOUCH_Y_2,						"CT_TOUCH_Y_2", 							TYPE_R	, 0, 0, 65535, 2));
		mMap.put(CT_DISPLAY_POSITION_X,			new Data(CT_DISPLAY_POSITION_X,				"CT_DISPLAY_POSITION_X",				TYPE_RW	, 0, 0, 65535, 2));
		mMap.put(CT_DISPLAY_POSITION_Y,			new Data(CT_DISPLAY_POSITION_Y,				"CT_DISPLAY_POSITION_Y",				TYPE_RW	, 0, 0, 65535, 2));
		mMap.put(CT_PLAY_AUDIO_1_PITCH,			new Data(CT_PLAY_AUDIO_1_PITCH,				"CT_PLAY_AUDIO_1_PITCH",				TYPE_W	, 0, -8, 8, 1));
		mMap.put(CT_PLAY_AUDIO_1_SPEED,			new Data(CT_PLAY_AUDIO_1_SPEED,				"CT_PLAY_AUDIO_1_SPEED",				TYPE_W	, 0, -8, 8, 1));
		mMap.put(CT_PLAY_AUDIO_2_PITCH,			new Data(CT_PLAY_AUDIO_2_PITCH,				"CT_PLAY_AUDIO_2_PITCH",				TYPE_W	, 0, -8, 8, 1));
		mMap.put(CT_PLAY_AUDIO_2_SPEED,			new Data(CT_PLAY_AUDIO_2_SPEED,				"CT_PLAY_AUDIO_2_SPEED",				TYPE_W	, 0, -8, 8, 1));
		mMap.put(CT_RPI_CAMERA,				new Data(CT_RPI_CAMERA,					"CT_RPI_CAMERA", 					TYPE_RW	, 0, 0, 1, 1));

		mMap.put(CT_FACE_DETECT_DIRECTION,			new Data(CT_FACE_DETECT_DIRECTION,			"CT_FACE_DETECT_DIRECTION",				TYPE_R	, 0, 0, 19, 1));
		mMap.put(CT_FACE_DETECT_LEFT_EYE_OPEN,		new Data(CT_FACE_DETECT_LEFT_EYE_OPEN,		"CT_FACE_DETECT_LEFT_EYE_OPEN", 		TYPE_R	, 0, 0, 10, 1));
		mMap.put(CT_FACE_DETECT_RIGHT_EYE_OPEN,	new Data(CT_FACE_DETECT_RIGHT_EYE_OPEN,	"CT_FACE_DETECT_RIGHT_EYE_OPEN", 		TYPE_R	, 0, 0, 10, 1));
		mMap.put(CT_FACE_DETECT_SMILE,				new Data(CT_FACE_DETECT_SMILE,				"CT_FACE_DETECT_SMILE", 					TYPE_R	, 0, 0, 10, 1));

		for (int i = 0; i < MAX_CUSTOM_NUMBER; i++) {
			mMap.put(CT_USER_DATA + i, new Data(CT_USER_DATA + i, "CT_USER_DATA", TYPE_RW, 0, 0, 255, 1));
		}

		mMap.put(CT_HEART_BEAT,					new Data(CT_HEART_BEAT,						"CT_HEART_BEAT", 						TYPE_RW	, 0, 0, 255, 1));
	}
}