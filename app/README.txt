[기본 설명]

폴더나 파일명에 #, !, @ 임의 사용 금지. (아래 기능을 위해 사용되고 있음)
# : 무시, ! : 테스트 업데이트 용, @ : 기존 폴더 강제 삭제 (예정)

+ 는 폴더를 의미.
다국어 지원시 필요한 파일.
	notice.txt-xx, products.txt-xx, examples.txt.xx, Smart.gst-xx, Smart.db-xx, (tf_oc_system.txt-xx)
	예제에서 다국어를 지원하지 않더라도 다국어 사용자를 지원하기 위해서는 () 를 제외하고 지원 언어중 대표 언어를 복사하여 -en 을 추가해야 함.


[예제 추가]

사용자 프로젝트로 만든 예제의 Smart.gst, Smart.db 파일을 이용하여 예제의 다국어 지원의 경우 -en, 특정 언어 지원의 경우 -xx(한글 -ko, 일어 -ja 등) 을 추가 해야함.
	예제의 경우 -xx 가 사용되며 사용자가 만든 예제에서는 -xx 가 사용되지 않음.
	예) 예제: smart.db-ko, Smart.gst-ko / 사용자: smart.db, Smart.gst
예제명의 폴더를 levelx.example_xx 형태로 변경. png 준비.
	levelx.example_xx 는 폴더 구조를 정리하기 위함. example.txt-xx 파일 정의에 따름으로 A, B, C 와 같이 해도 무관.
levelx.example_xx 형태로 변경된 폴더를 zip 으로 무압축 
	압축률을 지정하지 않음.
	Audio, Capture, Db... 폴더만 압축하는 것이 아니고 상위 폴더를 같이 압축해야 함.
	levelx.example_xx 하위에 Audio, Capture, Db... 폴더가 위치한다면 levelx.example_xx 를 포함하여 압축.
ftp 에서 해당 제품의 examples.txt-xx 를 다운받아 추가된 내용을 기입 후 png, zip 파일과 함께 업로드.


[폴더 구조]

+R+SmartU
	+Update 									
		+yyyymmdd00								폴더에 업데이트 일자 (년월일XX) 폴더를 만들어 업데이트 정보 저장. (예: 2018013001)
			notice.txt-xx 							공지사항. (다국어 지원 예: notice.txt-en, notice.txt-ko, 기타 언어는 개발자 문의)
			products.txt-xx							제품목록. (다국어 지원 예: products.txt-en, products.txt-ko, 기타 언어는 개발자 문의)
												#메뉴 표시명:실제 폴더명 으로 구분하여 내용 표기. 기존 내용 참조.
												다른 업데이트 폴더로부터 목록을 다운받아 편집. 목록이 누적되야 함.
												신규 제품만 기입하는 경우 기입된 제품만 앱에서 표시됨.
			+products 							폴더의 하위에 제품명에 대한 예제가 위치.	
				+제품명							products.txt 의 실제 폴더명 기입 (예, IoT, Play700)
					+System						예제 제공 폴더
						examples.txt-xx				예제목록. (다국어 지원 예: examples.txt-en, examples.txt-ko, 기타 언어는 개발자 문의)
												#단계명:실제 폴더명:예제명 으로 구분하여 표기. 기존 내용 참조.
												다국어 지원 여부를 판단하는 기준 파일. 해당언어의 examples.txt 파일이 없으면 다국어 지원시 필요한 Smart.xx-xx 파일은 무시됨.
												다른 업데이트 폴더로부터 목록을 다운받아 편집. 목록이 누적되야 함.
												신규 예제만 기입하는 경우 기입된 예제만 앱에서 표시됨.
						levelx.example_xx.image			예제 목록에 표시될 이미지 (실제 폴더명 사용), 256x256
						levelx.example_xx.zip			예제 목록에 사용되는 정보 (실제 폴더명 사용), 무압축 zip
						levelx.example_xx.offset			옵셋 조정에 사용되는 이미지 (실제 폴더명 사용), 480x800
												_xx 는 01, 02, 03, 04 네개를 png 이미지를 준비. offset 으로 변경.
												현재는 스마트 8 개 모터 예제만 지원. 추가 지원시 프로그래밍 필요.
												각 모터의 현재 위치에서 - 512 한 값을 offset 으로 지정.
				
				
[기타]

패치파일이 너무 많아서 시작이 느려진 경우
	2018010101 ... 2018030101, 2018030201 과 같이 폴더 구조가 되어있을 때
	#2018010101 ... #2018030101, 2018030102, 2018030102 과 같이 앞의 폴더는 # 으로 무시시키고 새로운 폴더를 추가해서 가장 최근 파일을 저장시킴.

테스트용 폴더를 만들고 싶은 경우 yyyymmdd00 폴더 대신 !yyyymmdd00 같이 입력