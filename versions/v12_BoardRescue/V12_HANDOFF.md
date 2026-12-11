# v12 팀 인수인계 — 2026-12-11

## 출발점

팀원이 공유한 Monster_GameShell_v11_TeamReady.zip의 소스를 별도 폴더에 복사하여 개선했습니다. AR/포획/도감 알고리즘은 변경하지 않았습니다. 포획은 현재 터치 후 성공 애니메이션 방식이며 스와이프/확률 시스템은 이번 범위가 아닙니다.

## 수정 파일과 역할

| 파일 | 내용 |
|---|---|
| MissionDefinition.java | 불 지역 공통 조작과 안내 |
| RescueEngine.java | 암석 조준·화력·과열·냉각, 대피로 조준 조건, LED/자원 경고 |
| RescueSceneView.java | 암석 장면/온도계/불꽃, 대피 애니메이션, 터치 대상 선택 보조 |
| RescueBoardState.java | 모터·LED·FND·LCD 상태 스냅샷, 16자 ASCII 두 줄 |
| RescueBoardController.java | LED/모터/LCD/Piezo 전용 작업, 오류 번호, 재연결, 소리 요청 제한 |
| BoardHardware.java / rescue_board.c | 실제 장치 open/write/ioctl, 경로와 errno |
| BoardSoundPattern.java | 물리 부저의 경고·완료·결과 패턴 |
| BoardInputSettings.java / RescueBoardInputs.java | ADC 채널/보정 저장, 원시값·실물 버튼 진단 |
| BoardDiagnosticsActivity.java | 게임과 분리한 실물 장치 점검 |
| HomeActivity.java / MissionActivity.java | 홈/지도에서 점검 화면 진입 |
| RescueMissionActivity.java | 새 출력/입력 연결, Android 스피커 대체음 제거 |
| BoardRescueV12Test.java / RescueMissionVerification.java | 새 조작·과열·출력 범위 회귀 검증 |

## 확인한 결과

- JDK 17 / SDK 33 / NDK 25.1.8937393 / CMake 3.22.1 사용.
- testDebugUnitTest, assembleDebug, lintDebug 성공.
- JUnit 13개 실패 0. 9개 미션 각각 성공/실패 경로, 360개 무작위 입력 시퀀스 포함.
- Android 4.4.2용 minSdk 19 유지. 기존 applicationId/도감 저장 키 유지.
- APK는 기존 프로젝트에서 지정한 팀 공용 키로 서명. 키 파일/개인 local.properties는 소스 ZIP에서 제외.
- V1+V2 서명 검증 및 API 19 한정 서명 검증 통과. 공용 인증서 SHA-256은 c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7.

## 아직 확인할 것

이번 작업 중 ADB 목록에 보드가 없어서 물리 모터/부저/손잡이/FND/LED/Text LCD 및 실제 화면 플레이는 미확인입니다. 소프트웨어 빌드 성공과 실제 보드 성공은 구분해야 합니다.

1. v12 APK를 동일 서명으로 업데이트 설치.
2. 홈 → 장치 점검에서 버튼 5개 수신, ADC 값 변화/보정부터 확인.
3. LED, FND, 모터, Text LCD, 물리 부저 각각 눈/귀로 확인. 문제가 있으면 해당 상태/errno 기록.
4. 불 지역 세 미션을 실제 잡은 몬스터로 시작하여 성공/실패/재도전/앱 전환을 점검.

CE는 BSP의 press-only 제약 때문에 지속 기술 ON/OFF 토글입니다. Text LCD/Piezo는 HARDWARE_PROTOCOLS.md에 기록한 BSP 명령 규격을 사용하므로 보드에 다른 드라이버가 올라가 있으면 규격 확인이 먼저 필요합니다.
