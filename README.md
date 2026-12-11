# 몬스터 탐험 v11 — Diverse Rescue Missions

HBE-SM9-Smart / Android Java / API 19 이상. v10 통합본에서 구조 미션의 게임 규칙과 화면을 9종으로 개편한 버전입니다. 기존 AR 포획, 지도 원본, 도감, JNI, 물리 버튼, ADC, LED, 모터, FND 드라이버 제어 파일은 변경하지 않았습니다.

## ZIP 없이 함께 수정하기

이 저장소의 소스 파일을 직접 편집할 수 있습니다. 기존 ZIP은 이전 배포본으로 남겨 두며, 최신 코드는 저장소의 파일을 기준으로 합니다.

- **GitHub에서 바로 편집:** 파일을 열고 연필(Edit) 버튼을 누릅니다. 수정 후 새 브랜치에 커밋하고 Pull Request를 만드세요. 저장소 화면에서 점(`.`) 키를 누르면 웹 편집기로 여러 파일을 편집할 수도 있습니다.
- **Android Studio에서 개발:** 시작 화면의 Get from VCS/Clone Repository에서 `https://github.com/skdltm-bot/microprocessor-test.git`을 입력합니다. ZIP 대신 Git으로 코드를 받아 이후 변경분을 동기화합니다.
- **접근 권한:** 쓰기 권한이 있는 팀원은 브랜치를 push할 수 있습니다. 권한이 없으면 저장소 소유자가 Settings → Collaborators에서 초대하거나, 팀원이 Fork 후 Pull Request를 보내면 됩니다.
- 웹에서는 코드 편집이 가능하며, 앱 실행과 실제 보드 검증에는 Android Studio와 보드가 필요합니다.

## 팀원 빠른 시작

```sh
git clone https://github.com/skdltm-bot/microprocessor-test.git
cd microprocessor-test
```

- Android Studio에서 위 폴더를 열고 **Gradle JDK를 17**로 설정합니다. 소스의 Java 8 호환 설정과 Gradle 실행용 JDK는 별개입니다.
- SDK Manager에서 **Android SDK Platform 33**, **NDK 25.1.8937393**, **CMake 3.22.1**을 설치합니다. NDK/CMake 버전은 `Show Package Details`에서 선택합니다.
- `local.properties.example`을 참고해 개인 PC용 `local.properties`를 만듭니다. Android Studio가 SDK 경로를 자동 생성했다면 해당 경로를 유지합니다.
- 기존 보드 앱을 업데이트하려면 팀 공용 debug 키를 별도 전달받아 `rescue.debug.keystore`를 지정합니다. 새 설치에는 기본 debug 키를 사용할 수 있습니다.
- Gradle Sync 후 보드를 USB로 연결하고 Run 합니다. 일반 에뮬레이터에서는 물리 버튼/ADC 미션을 정상 플레이할 수 없습니다.

Windows 터미널에서 빌드/테스트:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\tools\verify_missions.bat
```

macOS/Linux에서는 각각 `sh gradlew assembleDebug`, `sh gradlew testDebugUnitTest`, `sh tools/verify_missions.sh`를 실행합니다. APK 위치는 `app/build/outputs/apk/debug/app-debug.apk`입니다.

## 실행

1. 이 저장소를 clone하거나 **Code → Download ZIP**으로 받아 압축을 풀고, `settings.gradle.kts`가 있는 폴더를 Android Studio에서 Open.
2. 기존 팀 SDK, NDK, CMake, 공용 debug 서명 설정을 그대로 사용. `local.properties`는 개인 PC의 SDK 및 팀 키 경로에 맞게 설정합니다.
3. Gradle Sync 후 Run. 기존 앱과 서명이 동일하면 삭제 없이 업데이트하여 도감 데이터를 유지할 수 있습니다.
4. 포획 → 몬스터를 터치하여 포획 → 도감 등록 → 구조 미션 지도 → 지역/미션 선택 → 도감에서 출동 몬스터 선택 → 미션 시작.
5. 플레이는 보드 물리 버튼과 가변저항으로만 조작합니다. 화면은 메뉴/출동 선택과 결과 표시용입니다.

| 지역 | 몬스터 | 미션 | 조작 |
|---|---|---|---|
| 불 | 수댕이 | 화재 3곳 진압 | UP/DN 대상, LT/RT 조준, 손잡이 수압, CE 분사 토글 |
| 불 | 파이리 | 화산 암석 녹이기 | 손잡이로 바늘 속도, CE 초록 영역 타이밍 |
| 불 | 이상해씨 | 대피로 만들기 | 방향 버튼으로 연결 후보 선택, 손잡이 길이, CE 연결 |
| 물 | 수댕이 | 침수 수문 조절 | 손잡이 개방률, CE 수문 토글. 40~60% 12초 유지 |
| 물 | 파이리 | 얼어붙은 수로 녹이기 | 방향 버튼 이동, 손잡이 화력, CE 앞 얼음 제거 |
| 물 | 이상해씨 | 급류 속 구조 | UP/DN 대상, LT/RT 조준, 손잡이 길이, CE 덩굴 발사 |
| 숲 | 수댕이 | 산불 방화선 만들기 | 방향 버튼 이동, 손잡이 수압, CE 칸 적시기. 18초 방어 |
| 숲 | 파이리 | 쓰러진 나무 제거 | 손잡이 화력, CE 가열 토글. 온도 55~75 유지 |
| 숲 | 이상해씨 | 길 잃은 몬스터 찾기 | 방향 버튼 이동, CE 현재 칸 구조, LED 거리 힌트 |

## 개발 환경 (v10과 동일)

- applicationId `com.example.monster_game` / namespace `com.example.famous_camera`
- minSdk 19 / compileSdk 33 / targetSdk 33 / Java 8
- NDK 25.1.8937393 / CMake 3.22.1
- `local.properties` 예시 (팀 키는 공개 저장소에 올리지 마세요):

```properties
sdk.dir=C:/YOUR_ANDROID_SDK
rescue.debug.keystore=C:/YOUR_PRIVATE_FOLDER/debug.keystore
```

## 검증

`tools/verify_missions.bat` (Windows) 또는 `sh tools/verify_missions.sh` (Linux/macOS)로 Android SDK 없이 Java 게임 로직 테스트를 재현할 수 있습니다. JDK 필요. Android Studio의 `testDebugUnitTest`에도 같은 검증을 연결했습니다.

상세 결과 및 실제 보드 점검 항목: [V11_QA.md](V11_QA.md). 기존 인수인계 문서 `HANDOFF_2026-12-04.md`, `FIRE_RESCUE.md`, `V10_INTEGRATION.md`는 이전 버전의 기록이며 최신 동작은 이 README와 V11_QA를 참고하세요.

## 팀 협업과 문제 해결

- 작업 전에 `git pull`로 최신 내용을 받고 `git switch -c feature/작업이름`으로 작업 브랜치를 만듭니다. 변경 사항을 push한 뒤 Pull Request에서 함께 확인합니다.
- `local.properties`, 공용 서명 키, `.idea`, 빌드 결과물은 Git에 포함하지 않습니다. `.gitignore`에 제외 규칙이 있습니다.
- `SDK location not found`: Android Studio에서 SDK 경로를 확인하고 `local.properties`의 `sdk.dir`를 수정합니다.
- NDK/CMake 버전 오류: 위에 지정된 버전을 SDK Manager에서 설치합니다.
- `JAVA_HOME`/JDK 오류: JDK 17을 지정합니다. Android Studio의 Gradle JDK 설정과 터미널의 `JAVA_HOME`은 별도입니다.
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: 기존 앱과 서명 키가 다릅니다. 먼저 팀 공용 키를 맞추세요. 앱 삭제 시 도감 데이터가 지워질 수 있습니다.
- 보드 입력이나 출력이 동작하지 않으면 [실기 점검 순서](V11_QA.md)를 확인합니다. PC 로직 테스트 통과는 실제 보드 동작을 보장하지 않습니다.

## 주요 파일

| 위치 | 내용 |
|---|---|
| `app/src/main/java/com/example/famous_camera/` | 포획·도감·미션 Java 코드 |
| `app/src/main/cpp/` | JNI 및 보드 장치 연결 |
| `app/src/main/res/` | 화면 구성과 이미지 |
| `app/src/test/` | 게임 로직 테스트 |
| `tools/` | Android SDK 없이 실행하는 로직 검증 |

저장소 업로드 준비 시 기존 검증기를 재실행하여 9종 미션, 경계 조건 및 360개 무작위 입력 시퀀스의 통과를 확인했습니다. 실제 보드 플레이는 별도 점검이 필요합니다.
