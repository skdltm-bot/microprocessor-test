# HYEON 최신 프로젝트 · v110 포획 실패 피에조 수정

**[v110 설치용 APK 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v110_PiezoFix_SharedKey.apk)** · **[Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v110_PiezoFix.zip)** · [빌드·서명 검증](V110_APK_VERIFICATION.md)

- v109에서 포획 실패 시 `/dev/fpga_piezo`가 쓰기 성공을 돌려줘도 실제 소리가 나지 않아 기존 부저 재생을 건너뛰는 문제가 있었습니다.
- 포획 실패음을 기존에 실제 소리가 확인된 `/dev/sm9s5422_piezo`로 고정했습니다. 장치 점검의 **포획 실패: 실제 피에조 소리** 버튼으로 같은 출력을 확인할 수 있습니다.
- 기본 부저의 한 음은 보드 드라이버에서 약 0.5초로 고정됩니다. 요청한 매우 빠른 리듬은 아직 실물에서 구현·검증되지 않았습니다.
- v109와 같은 서명이어서 기존 설치 앱을 업데이트할 수 있습니다. 보드에서 실패 시 피에조가 울리는지 확인이 필요합니다.

---

# HYEON 최신 프로젝트 · v109 야생 포켓몬과 포켓볼 (이전 버전 기록)

**[v109 설치용 APK 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v109_WildVariety_SharedKey.apk)** · **[Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v109_WildVariety.zip)** · [빌드·서명 검증](V109_APK_VERIFICATION.md)

- 물: 수뎅이·꼬부기, 불: 파이리·아차모, 풀: 이상해씨·치코리타. 속성마다 기본형 두 종류를 야생에서 포획할 수 있고, 여섯 종류가 각각 진화합니다.
- 성공한 구조 미션마다 출동 개체가 경험치 40을 얻습니다. 100 경험치로 Lv.2에 도달하면 진화하므로 처음 세 번 성공해야 합니다.
- 물 지역의 새 만남에서 드물게 전설의 스이쿤이 등장합니다. 카메라 포획 공은 빨강·흰색 포켓볼 모양으로 변경했습니다.
- 포획 실패 시 빠른 물리 부저 경로를 먼저 시도하고, 보드가 이를 지원하지 않으면 기존 부저로 재생합니다. 실물 속도는 보드에서 확인해야 합니다.
- v108과 같은 서명으로 빌드했으며 기존 보유 데이터는 유지됩니다.

---

# HYEON 최신 프로젝트 · v108 속성별 진화

**[v108 설치용 APK 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v108_Evolution_SharedKey.apk)** · **[Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v108_Evolution.zip)** · [빌드·서명 검증](V108_APK_VERIFICATION.md)

- 물: 수뎅이 → 쌍검자비, 불: 파이리 → 리자드, 풀: 이상해씨 → 이상해풀. 속성마다 두 형태가 있습니다.
- v108에서는 첫 구조 미션 성공 시 바로 진화했습니다. v109에서는 Lv.2에 도달하면 진화합니다. 개체 번호와 경험치는 이어집니다.
- 도감 화면과 버튼을 제거했습니다. 보유 개체 선택은 지도에서 지역을 누르면 열리는 목록으로 합니다. 기존 보유 데이터는 보존합니다.
- v108은 기존 v106 APK와 같은 서명으로 빌드했습니다. 실제 보드 장치 동작은 설치 후 확인해야 합니다.

---

# HYEON 최신 프로젝트 · v107 불꽃 신호와 레벨업

- **[v107 Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v107_FlameSignals.zip)** · 변경 소스는 `expedition-signals-v107/`에서 볼 수 있습니다.
- 파이리의 **불꽃 신호 맞추기**는 보드 방향 버튼으로 신호를 세 번 맞히면 성공합니다. 손잡이가 필요 없습니다.
- 성공·실패 결과의 **다음**은 출동 개체 상세를 다시 엽니다. 레벨업하면 개체 그림과 이전·현재 레벨을 표시합니다.
- 포획·미션·레벨업 효과음은 SM9 물리 부저로 재생합니다. 미션 실패는 세 음, 성공은 네 음을 추가 대기 없이 연결합니다.
- APK는 ZIP을 풀어 기존과 같은 팀 서명을 `local.properties`에 지정하고 `gradlew assembleDebug`로 빌드합니다.

---

# HYEON 최신 프로젝트 · v106 지도 탐험과 개체 성장

**[v106 설치용 APK 바로 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v106_ExpeditionParty_SharedKey.apk)** · [서명·빌드 검증 기록](V106_APK_VERIFICATION.md)

- **[v106 Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v106_ExpeditionParty.zip)** · 변경 파일은 `expedition-party-v106/`에 있습니다.
- 지도 이름이나 핀 → 같은 속성의 보유 개체 선택 → 개체 설명 → 미션 조작·성공 조건 → 시작. 미션 화면의 **홈**은 지도로 돌아갑니다.
- 미션을 성공하면 출동한 개체에만 경험치 40이 쌓이며, 100마다 레벨이 올라갑니다. 기존 도감 데이터로 개체 목록을 구성합니다.
- 실패 시 스피커로 빠른 알림 네 번, 재생 오류 시 SM9 부저 네 번을 사용합니다. 성공음은 네 음, 레벨업 시 별도 상승 효과음을 재생합니다.
- v106 APK는 기존 v105와 같은 팀 서명으로 빌드했습니다. 소스를 직접 수정하려면 ZIP을 Android Studio에서 열 수 있습니다. 보드 실물 동작은 별도 확인이 필요합니다.

---

# HYEON 최신 프로젝트 · v13 지도 탐험판 105

**[v105 설치용 APK 바로 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v105_ExpeditionMap_SharedKey.apk)** · [서명·빌드 검증 기록](V105_APK_VERIFICATION.md)

- **[Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v13_ExpeditionMap.zip)**
- 지도를 눌러 탐험하고, 포획 성공 후 **다음**으로 돌아오면 보유 몬스터의 지역이 컬러로 열립니다. 색이 돌아온 지역이나 몬스터 핀을 누르면 해당 몬스터로 구조 미션에 입장합니다.
- `expedition-map-v13/`에는 v104 기준 변경 파일을 모았습니다. 기존 도감과 전체 구조 미션은 홈 **메뉴**에서 열 수 있습니다.
- 포획 성공과 실패에 장치 점검과 같은 SM9 부저를 사용합니다. 성공 시 상승음 세 번, 실패 시 같은 음 세 번을 재생합니다.
- v105 APK는 기존 v103·v104와 같은 서명으로 빌드했습니다. 보드 실물 동작은 별도 확인이 필요합니다.

---

**[v104 설치용 APK 바로 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/HYEON/Pokemon_Game_v104_CaptureFeedback_SharedKey.apk)**

기존 보드에 설치했던 v103 APK와 같은 서명으로 빌드했습니다. [서명·빌드 검증 기록](V104_APK_VERIFICATION.md)을 참고하세요. APK 설치에는 키 파일이 필요하지 않습니다.

# HYEON 최신 게임 · v13 포획 피드백 수정판 104

- **[Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v13_CaptureFeedback.zip)**
- ZIP을 영문 경로에 풀고 `Monster_GameShell_v13_CaptureFeedback` 폴더를 엽니다. 설정 및 확인 순서는 ZIP 안의 README를 참고하세요.
- `capture-feedback-v13/`에는 v103에서 변경한 파일을 모았습니다.
- 포획 실패 시 FPGA 부저 짧은 음 3회와 짧은 모터 왕복, 성공 시 모터 정방향 48스텝, 등장·포획 결과의 Text LCD 문구를 적용했습니다.

---

# 최신 게임: v13 모터 수정판 103

보드에서 모터 회전을 확인한 수정판입니다. HYEON v13 UI에 실습에서 확인한 `/dev/sm9s5422_step` 4바이트 코일 신호와 20ms 간격을 적용했습니다. 사용자 확인으로 게임에서도 모터가 회전했습니다. 모든 미션과 다른 출력 장치의 검증이 완료됐다는 뜻은 아닙니다.

- **[최신 Android Studio 전체 프로젝트 다운로드](Monster_GameShell_v13_MotorVerified.zip)**
- 압축 해제 후 **`Monster_GameShell_v13_MotorVerified` 폴더**(`settings.gradle.kts` 포함)를 엽니다. Windows에서는 영문 경로를 사용하세요.
- [모터 변경 내용·검증 순서](motor-fix-v13/MOTOR_FIX_103.md) · [빌드/테스트 결과](motor-fix-v13/MOTOR_VERIFICATION_103.txt)
- 포획 성공 시 짧은 왕복 회전, 구조 미션 LT/RT 조준 연동, 장치 점검 정/역방향 48스텝 버튼을 포함합니다.
- 버전 103 / 1.3.1-motor20ms. 테스트 16개, APK 4개 ABI 빌드, lint 오류 0, API19 서명 검증을 통과했습니다.
- 저장소 루트의 `app/`은 이전 v11 비교용입니다. 최신 게임은 위 전체 프로젝트 ZIP으로 여세요. `motor-fix-v13/`는 변경 파일 검토용입니다.
- 기존 도감을 보존하려면 같은 팀 서명 키로 업데이트하세요. 키와 PC별 local.properties는 ZIP에 포함하지 않습니다.

기존 v11/v12 소스와 자료는 아래에 보존했습니다.

---

# 몬스터 탐험 — v12 보드 구조 미션 개선판

**모터·Text LCD가 동작하지 않을 때:** [진단 ZIP 다운로드](SM9_ReadOnly_Diagnostics.zip) → 압축 풀기 → 보드가 연결된 컴퓨터에서 `START-DIAGNOSTICS.cmd` 더블클릭 → 생성된 TXT를 채팅에 전달. [자세한 사용법](tools/board-diagnostics/README.md)

**v12 코드는 [versions/v12_BoardRescue](versions/v12_BoardRescue)에 있습니다.** 저장소 최상위의 기존 소스와 v11 ZIP은 비교·공동 작업을 위해 그대로 보존했습니다.

## Android Studio에서 열기

- 이 저장소 전체를 받았다면 **File → Open → `versions/v12_BoardRescue`**를 선택하세요.
- 아래 소스 ZIP을 받았다면 압축을 풀고 **`Monster_GameShell_v12_BoardRescue`** 폴더를 여세요.
- `settings.gradle.kts`와 `app`이 함께 있는 폴더가 프로젝트 루트입니다. APK는 보드 설치용입니다.

| 파일 | 용도 |
|---|---|
| [v12 전체 소스 ZIP](Monster_GameShell_v12_BoardRescue_TeamReady.zip) | 팀원 공유 및 Android Studio에서 열기 |
| [v12 설치용 APK](Monster_GameShell_v12_BoardRescue.apk) | 보드에 업데이트 설치 |
| [v12 사용법](versions/v12_BoardRescue/README.md) | 개발 환경, 조작, 장치 점검 순서 |
| [변경 파일·인수인계](versions/v12_BoardRescue/V12_HANDOFF.md) | 팀 작업 분담과 검증 범위 |
| [장치 통신 규격](versions/v12_BoardRescue/HARDWARE_PROTOCOLS.md) | Text LCD/Piezo BSP 규격과 한계 |

## v12에서 개선한 내용

- 불 지역 세 미션을 대상 선택·조준·세기/길이·CE 실행 방식으로 통일.
- 암석 제거에 조준·화력·과열·냉각 적용, 대피로에 방향과 길이 조건 적용.
- 모터/LED 피드백 개선, FND 전용 출력 유지, **실제 Text LCD 및 Piezo 출력 코드 추가**.
- 홈/구조 지도에서 장치 점검 화면 진입. 개별 출력 테스트, 입력 수신 확인, ADC 채널 선택과 양 끝 보정 저장.
- 기존 포획·도감·보유 몬스터 출동 및 물/숲 여섯 미션 유지.
- 게임 조작 화면에 가상 방향키·발사 버튼·세기 슬라이더를 추가하지 않음. 별도 장치 점검 화면에서만 출력 테스트 버튼 제공.

**검증:** JUnit 13개, 9개 미션 성공·실패 경로와 360개 무작위 입력 시나리오, APK 빌드, lint(오류 0), V1/V2 및 API19 서명 검사 통과. **이번 작업 중 연결된 보드가 없어 실제 점등·회전·소리·실기 플레이는 미확인**입니다. 보드에서 홈 → 장치 점검부터 확인하세요.

개인 `local.properties`와 서명 키는 포함하지 않았습니다. 기존 앱 업데이트에는 같은 팀 공용 키가 필요합니다. v12 APK의 applicationId는 `com.example.monster_game`, minSdk 19, versionCode 12입니다.

<details>
<summary>기존 v11 안내 — 이전 버전 기록</summary>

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

</details>
