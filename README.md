# v13 모터 수정판 103

- [Android Studio 전체 프로젝트 ZIP](Monster_GameShell_v13_MotorVerified.zip): 압축을 풀고 내부 `Monster_GameShell_v13_MotorVerified` 폴더를 엽니다.
- [수정 내용·보드 검증 순서](motor-fix-v13/MOTOR_FIX_103.md), [검사 결과](motor-fix-v13/MOTOR_VERIFICATION_103.txt)
- HYEON v13 기준. 실습에서 회전을 확인한 `/step` 4바이트 코일 제어와 20ms 간격을 포획·구조 모터 공통 경로에 적용했습니다. 장치 점검에 정/역 48스텝 버튼을 추가했습니다.
- 테스트 16개 / APK 빌드 / lint 오류 0 / API19 서명 검증 통과. 게임 통합 후 실제 회전은 추가 확인이 필요합니다.
- `motor-fix-v13/`는 변경 파일 검토용입니다. 빌드할 전체 소스는 위 ZIP에 있습니다. 설치된 게임과 같은 팀 서명 키로 빌드하세요.

---

# 몬스터 탐험 — 팀 공유 프로젝트

HBE-SM9-Smart 보드용 Android 게임 프로젝트입니다. AR 포획·도감과 불/물/숲 지역의 구조 미션 9종이 포함되어 있습니다.

## v13 현장 탐사 UI

- [Android Studio 프로젝트 ZIP](Monster_GameShell_v13_Field_UI.zip)을 풀고 내부의 `Monster_GameShell_UI` 폴더를 엽니다.
- [개발용 설치 APK](Monster_GameShell_v13_Field_UI.apk)는 새 설치에 사용할 수 있습니다. 보드의 기존 앱을 업데이트할 때는 팀 공용 서명 키가 필요합니다.
- 팀 v12 BoardRescue의 실물 I/O 및 구조 미션과 HYEON의 스와이프 포획을 합쳤습니다. 포획과 구조 UI를 개편했으며, 가로 화면에서는 구조 장면과 상태를 나란히 표시합니다.
- Android 빌드와 단위 테스트 16개를 확인했습니다. 실물 보드 출력은 연결 후 확인이 필요합니다.

## v12 포획 및 보드 출력

- [v12 프로젝트 ZIP](Monster_GameShell_v12_TeamReady.zip)을 풀고, `Monster_GameShell_v12` 폴더를 Android Studio에서 엽니다.
- 화면 아래 공을 위로 스와이프해 조준 범위에 명중시키면 도감에 등록되고 스텝모터가 회전합니다. Text LCD 연동과 보드 모듈 설치 문서는 ZIP 안 `board/README.md`에 있습니다.
- Android APK 빌드, 단위 테스트 9개, ARM 모듈 교차 빌드를 확인했습니다. 실물 LCD·스텝모터는 보드에서 확인해야 합니다.
- [발표 구성과 시연 체크리스트](발표_정리.md)

## v11 배포 기록

**[프로젝트 ZIP 다운로드](https://github.com/skdltm-bot/microprocessor-test/raw/refs/heads/main/Monster_GameShell_v11_TeamReady.zip)**

이 저장소는 프로젝트 ZIP 배포용입니다. 소스 코드, 이미지, Gradle Wrapper, 테스트와 상세 README가 ZIP 안에 들어 있습니다. 저장소 루트 자체는 Android Studio 프로젝트가 아닙니다.

1. 위 ZIP을 다운로드하고 압축을 풉니다.
2. Android Studio에서 압축 안의 `Monster_GameShell_v11_DiverseMissions` 폴더를 엽니다. `settings.gradle.kts`가 있는 폴더입니다.
3. Gradle JDK는 **17**로 설정합니다. SDK Manager에서 **Android SDK Platform 33**, **NDK 25.1.8937393**, **CMake 3.22.1**을 설치합니다.
4. `local.properties.example`을 참고해 PC에 맞는 SDK 경로를 설정합니다. Android Studio가 만든 SDK 경로가 있다면 유지합니다.
5. Gradle Sync 후 보드를 연결하고 Run 합니다.

기존 보드 앱을 업데이트할 때는 팀 공용 debug 서명 키를 별도로 전달받아 `local.properties`의 `rescue.debug.keystore`를 지정하세요. 서명이 다르면 업데이트가 실패합니다. 앱을 삭제하면 도감 데이터가 지워질 수 있습니다. 키 파일과 개인 PC 설정은 GitHub에 올리지 마세요.

## 실행과 검증

압축을 푼 프로젝트 폴더에서 실행합니다.

```powershell
# Windows
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
# Android SDK 없이 게임 로직만 검증 (JDK 필요)
.\tools\verify_missions.bat
```

macOS/Linux에서는 `sh gradlew assembleDebug`, `sh gradlew testDebugUnitTest`, `sh tools/verify_missions.sh`를 사용합니다.

APK 위치: `app/build/outputs/apk/debug/app-debug.apk`

구조 미션은 실제 보드의 버튼과 가변저항으로 조작합니다. 일반 에뮬레이터만으로 정상 플레이할 수 없습니다. 조작표, 파일 구조 및 오류 해결법은 ZIP 내부 `README.md`, 실기 점검은 `V11_QA.md`를 확인하세요.

업로드 준비 과정에서 기존 Java 검증기를 실행하여 **9종 미션, 경계 조건, 무작위 입력 360개 시퀀스 통과**를 확인했습니다. 전체 APK 빌드와 실제 보드 동작은 이번 업로드 과정에서 검증하지 않았습니다.

## 팀원이 수정할 때

현재는 ZIP 배포 구조이므로 변경 코드는 각자 압축을 푼 프로젝트에서 관리합니다. 파일을 전달할 때 변경 파일과 테스트 결과를 함께 남겨 주세요. ZIP 안 README의 Git 브랜치 협업 절차는 소스를 저장소 루트에 직접 등록한 후 적용하는 절차입니다.

원본 게임 코드와 리소스는 유지했으며, 팀원용 안내·설정 예시·줄바꿈 설정을 보완했습니다.
