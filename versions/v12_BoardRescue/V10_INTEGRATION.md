# v10 통합본 (2026-12-11)

## 설치
팀원 Handoff 프로젝트를 베이스로 사용. applicationId=com.example.monster_game, minSdk=19, 팀원의 NDK/CMake 및 프로젝트 전용 서명 설정을 유지했다. 이전 보드 앱과 동일한 팀 debug.keystore를 사용하고, 필요한 경우 이 프로젝트의 local.properties에 기존 rescue.debug.keystore 경로를 복사한다. 키 자체와 local.properties는 ZIP에 포함하지 않는다. Gradle Sync 후 Run. 기존 도감 데이터를 보존하려면 앱을 삭제하지 않고 동일 키로 업데이트한다.

## FND 먼저 테스트
구조 미션 -> 지도에서 아무 지역 터치 -> 팝업의 FND 테스트 -> 123456, 888888, 000060 버튼. 카메라/LED/모터/입력 드라이버를 새로 열지 않는 독립 화면이다. 기본 BSP가 사용하는 숫자 6바이트(0~9)를 반복 write 한다. 팀원 코드의 LED/FND 공유 스레드 및 20ms 갭을 제거하고 FND 전용 스레드로 분리했다. 실제 write 반환값과 소요 시간, scan 누적 횟수를 화면과 RescueFND Logcat에 표시한다. write=0 또는 6은 기존 보드 프로토콜상 정상으로 처리하지만 실제 점등까지 보장하지 않는다. open/write errno나 short write가 나오면 그 수치를 기록한다. 단독 테스트도 무표시라면 드라이버/핀/하드웨어 문제 가능성이 남는다. 커널 모듈 교체나 임의 ioctl은 하지 않았다.

## 보존 및 통합
- v7 CameraPreview, MainActivity, CaptureActivity, SceneTracker, RegionClassifier 및 MonsterView 포획 로직 복원. MonsterView의 리소스 이름 조회만 직접 R ID로 변경했다. 지도 원본 바이트 동일. 터치 시 볼 비행, 캐릭터 축소, 포획 성공 후 동일 MonsterRepository에 종별 수량 등록. 포획 성공 100%의 기존 v7 규칙 유지.
- 팀원 RescueBoardInputs, ADC4 보정, 버튼/LED/모터 JNI 프로토콜 유지. CE 토글 또는 덩굴 단발 발사. 기존 화면 메뉴 및 보유 몬스터 출동 선택 유지.
- 기존 불 3개 + 물 3개 + 숲 3개, 공통 RescueEngine 및 MissionDefinition으로 구성. 지역별 배경과 대상, 진행 표현을 Canvas로 구분. 동일 속성 미션의 조작은 공유하고 대상/목표 세기/제한 시간/표시를 데이터로 설정. 물·숲 미션은 기존 규칙의 확장으로 구현했다.
- 실제 CdS, Text LCD, Piezo 드라이버는 팀원 인수인계에서 미연동 상태로 확인되며 그대로 유지. 부저는 팀원 코드의 시스템 오디오. 실제 LED/버튼/가변저항/모터 출력은 기존 코드를 유지했으나 수정본의 실물 검증은 필요하다.

## 검증 범위
호스트 javac로 공통 엔진, 정의, 출력 상태, 보정 및 지도 판정 클래스 컴파일. 독립 테스트에서 9종 전부 성공/시간 초과 실패 판정 확인. JNI C 문법 검사와 XML 파싱 통과. Android SDK/NDK 및 실습 보드가 없는 환경이라 전체 Gradle 빌드, 실물 FND 출력, AR/터치 실제 실행은 검증하지 않았다.
