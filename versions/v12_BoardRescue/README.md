# 몬스터 탐험 v12 — 보드 구조 미션 개선판

팀원의 Monster_GameShell_v11_TeamReady.zip을 기반으로 만든 별도 개선판입니다. 원본 ZIP과 원본 프로젝트는 수정하지 않았습니다. GitHub에서는 versions/v12_BoardRescue 폴더에 별도 보관합니다.

## 무엇이 바뀌었나

- 불 지역 세 미션: UP/DN 대상 선택, LT/RT 조준, 손잡이 세기·길이, CE 실행으로 통일.
- 암석 제거: 타이밍 게임을 조준·권장 화력·과열·냉각 관리로 변경. 과열 시 자동 중지, 40 이하에서 재실행.
- 대피로: 대상 선택 외에 실제 조준 방향과 덩굴 길이 조건을 모두 판정. 실패하면 자원 소모.
- 불 지역 세 미션에서 모터가 현재 조준값을 반영. 48 step/revolution 가정이므로 회전값은 근사치.
- LED: 아래 6개는 남은 자원, LED6은 지속 기술 실행, LED7은 조준/연결 가능 상태. 자원 20% 이하, 과열, 연결 오류 때 전체 점멸.
- FND: 남은 시간을 전용 스레드로 반복 출력. 기존 6자리 숫자 규격 유지.
- Text LCD: BSP ioctl로 16자 두 줄을 실제 전송. 대상/자원/세기와 분사/과열/연결 상태 표시.
- 물리 Piezo: 실제 장치에 32비트 음 인덱스를 전송. Android 스피커를 부저로 대체하지 않음.
- 홈과 구조 지도에 '장치 점검' 진입 추가. 버튼 수신 횟수, ADC 원시값, 출력 경로/오류 번호 표시.
- 장치 점검에서 가변저항 채널 선택과 양 끝 값 보정 저장. 기본값은 기존 ADC4, 38→1956.
- 포획/도감 저장 구조와 물·숲 지역 여섯 미션 유지. 도감의 실제 보유 몬스터를 선택해야 출동 가능.
- 큰 게임 화면의 가상 방향키·발사 버튼·슬라이더 없음. 터치는 불 지역의 대상 선택 보조만 지원.

## Android Studio에서 열기

이 ZIP을 풀고 **settings.gradle.kts가 들어 있는 Monster_GameShell_v12_BoardRescue 폴더**를 Open 합니다. New Project를 만들 필요가 없습니다.

GitHub 저장소 전체를 받은 경우에는 **versions/v12_BoardRescue** 폴더를 Open 하세요. 저장소 최상위 소스는 이전 v11 비교용입니다.

- Gradle 실행 JDK 17, SDK 33
- NDK 25.1.8937393, CMake 3.22.1
- minSdk 19: Android 4.4.2 보드 지원
- applicationId: com.example.monster_game (기존 도감 데이터 경로 유지)
- versionCode 12, versionName 1.2-board. V1+V2 서명, 팀 공용 인증서는 유지.
- local.properties는 PC마다 설정. ZIP에는 포함하지 않습니다.
- 기존 앱 업데이트에는 동일한 팀 공용 서명 키를 지정해야 합니다. 키 파일은 별도 전달하며 ZIP에 포함하지 않습니다.

```properties
sdk.dir=C:/Users/사용자/AppData/Local/Android/Sdk_new
rescue.debug.keystore=C:/팀공유키/debug.keystore
```

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

APK: app/build/outputs/apk/debug/app-debug.apk

## 보드에서 첫 확인 순서

1. 홈 → 장치 점검. 게임이나 몬스터 보유 여부와 무관하게 실행 가능합니다.
2. 물리 UP/DN/LT/RT/CE를 각각 눌러 마지막 버튼과 수신 횟수 확인.
3. 손잡이를 돌려 ADC raw가 변하는지 확인. 안 변하면 채널을 바꿔 확인.
4. 왼쪽 끝에서 '왼쪽 끝 값 기록', 오른쪽 끝에서 '오른쪽 끝 기록 + 저장'.
5. LED 순서 점등 버튼으로 실제 8개 점등 확인.
6. FND 123456 / 888888 / 000060 실제 숫자 확인.
7. 모터 왼쪽 / 시작 위치 / 오른쪽 실행. 시작 위치는 점검 시작 당시의 상대 위치이며 절대 원점 센서는 없습니다.
8. Text LCD 두 줄과 물리 부저 소리를 각각 확인.
9. 구조 지도 → 불 → 미션 → 도감에서 해당 몬스터 선택 → 시작.
10. 화면 값 변화와 실물 장치 동작을 동시에 확인. 'write OK'만으로 실물 성공을 판정하지 않습니다.

장치 점검의 화면 버튼은 실물 출력 테스트용이며, 구조 미션의 조작 버튼이 아닙니다.

## 불 지역 조작과 플레이

| 미션 | 손잡이 | CE | 판단 요소 |
|---|---|---|---|
| 수뎅이 화재 진압 | 수압 | 시작/정지 토글 | 대상, 조준, 적정 수압, 제한된 물 |
| 파이리 암석 제거 | 화력 | 시작/정지 토글 | 대상, 조준, 권장 화력, 과열·냉각 |
| 이상해씨 대피로 | 덩굴 길이 | 한 번 발사 | 대피 지점, 조준 방향, 길이, 남은 덩굴 |

현재 BSP 버튼 드라이버는 눌림 이벤트만 제공하므로 '누르고 있는 동안만 분사'로 표시하지 않습니다. 길게 누름 방식으로 바꾸려면 release 상태를 전달하는 입력 드라이버가 필요합니다.

모터는 장식용 연속 회전이 아닌 현재 조준 방향의 물리 표시입니다. 목표 조준값에 변화가 없으면 계속 돌지 않는 것이 정상입니다.

## 장치가 안 될 때

- JNI 로딩 실패: armeabi-v7a 네이티브 라이브러리가 APK에 포함됐는지 확인.
- errno=2: 장치 경로가 없음. 실제 보드 장치 목록 및 로드된 모듈 확인.
- errno=13: 앱이 장치를 읽거나 쓸 권한 없음.
- errno=16: 다른 앱/드라이버가 장치를 점유했는지 확인.
- Text LCD errno=25: 현재 보드 드라이버의 ioctl 규격이 이 BSP와 다를 가능성.
- FND 쓰기가 성공해도 안 켜짐: 실제 로드된 segment 드라이버의 규격, 보드 주변장치 전원/스캔/핀 연결을 확인. 추측으로 데이터 형식을 바꾸지 않습니다.
- 손잡이 raw가 고정: 잘못된 ADC 채널 또는 보드 연결 문제부터 확인.

읽기 전용 점검 예시:

```powershell
.\adb.exe devices
.\adb.exe shell ls -l /dev/sm9s5422_led /dev/sm9s5422_segment /dev/sm9s5422_step /dev/sm9s5422_textlcd /dev/sm9s5422_piezo
.\adb.exe shell cat /sys/devices/12d10000.adc/iio:device0/in_voltage4_raw
.\adb.exe logcat -s RescueBoard RescueFND RescueInput
```

기존 앱을 삭제하면 도감이 지워질 수 있습니다. 업데이트 설치를 사용하고, 서명 오류는 팀 공용 키 설정부터 확인합니다. 다른 motor/step 드라이버를 무작정 중복 로드하지 않습니다.

## 검증 상태

- 2026-12-11: Gradle testDebugUnitTest / assembleDebug / lintDebug 통과.
- JUnit 13개 통과. 전체 9개 미션 성공·실패 경로, 360개 무작위 입력 시나리오, 과열 잠금, 방향/길이 조건, CE 토글, 출력 범위와 LCD 길이 검사 포함.
- lint: 오류 0, 경고 72 (기존 코드 포함).
- 이번 작업 중 연결된 ADB 보드가 없었습니다. 실제 모터 회전, LED/FND 점등, 부저 소리, Text LCD 문자, UI 배치와 실기 플레이는 미검증입니다.
- 기존 V11_QA.md와 FIRE_RESCUE.md는 이전 버전 기록입니다. 현재판 설명은 이 README와 HARDWARE_PROTOCOLS.md를 기준으로 보세요.
