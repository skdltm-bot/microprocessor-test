# 몬스터 탐험 v11 — 팀 공유 프로젝트

HBE-SM9-Smart 보드용 Android 게임 프로젝트입니다. AR 포획·도감과 불/물/숲 지역의 구조 미션 9종이 포함되어 있습니다.

## 바로 다운로드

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
