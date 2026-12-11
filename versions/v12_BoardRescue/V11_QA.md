# v11 검증 및 인수인계

## 변경 범위

- `MissionDefinition.java`: 9개의 고유 Kind, 제목, 시간, 장치 사용 조건, 안내문. 기존 mission ID 보존.
- `RescueEngine.java`: Android에 의존하지 않는 공통 상태 머신 + 미션별 규칙 분리(실시간 자원 관리, 타이밍, 경로 연결, 피드백 제어, 얼음 미로, 움직이는 대상, 격자 확산, 열 제어, 안개 탐색).
- `RescueSceneView.java`: 미션별 Canvas 장면 및 계기판. 가상 조작 버튼/슬라이더 없음. 게임 화면 터치는 조작으로 취급하지 않음.
- `RescueMissionActivity.java`: 실제 물리 버튼 이벤트와 ADC를 공통 엔진에 전달. native 입력이 중복 Android DPAD 이벤트와 이중 처리되지 않도록 함. 보드 입력이 끊기면 해당 미션 정지. 안개 탐색은 ADC 없이도 실행 가능. 화면 갱신 최대 약 20회/초, 텍스트 HUD 주기 약 5회/초(입력/결과는 즉시). 미션 중 상단 준비 헤더 제거로 화면 공간 확보.
- `RescueBoardState.java`: 미션별 LED 힌트와 기존 모터/FND 출력용 상태 스냅샷.
- `activity_rescue_mission.xml`: 간결한 안내 영역, 넓은 게임 장면.
- 기존 AR/포획/도감/지도와 JNI 및 각 하드웨어 통신 파일 변경 없음.

## 장치/스레드

| 모드 | 작업 스레드 | 역할 |
|---|---|---|
| 포획 | SceneTracker | 카메라 위치/크기 추적 |
| 포획 | RegionClassifier | 카메라 색상 인식 |
| 미션 | RescueButtons | 실제 Push Switch 입력 |
| 미션 | RescueADC | 가변저항 ADC4 읽기 |
| 미션 | RescueBoardOutput | LED 출력 |
| 미션 | RescueMotor | 스텝 모터 출력 |
| 미션 | RescueFND | 7-Segment 출력 |
| 공통 | Main(UI) | 상태 전이, UI와 미션 시간 갱신 |

직접 생성하는 작업 스레드 7종류, Main 포함 8종류이며 모든 스레드가 동시에 실행되는 구조가 아닙니다. LED/모터/FND는 센서가 아니라 출력 장치입니다. 센서 입력 2개 이상(카메라, ADC, 버튼) 및 전용 스레드 요구를 코드상 충족하도록 설계되어 있습니다. 실제 보드 동작 검증이 최종적으로 필요합니다. 커널 드라이버 신규 개발은 필수 조건이 아닙니다.

## 실기 점검 순서

1. 기존 공용 서명 키로 업데이트하고 AR 캐릭터 터치 → 공 발사 → 도감 등록 확인.
2. 지도에서 FND 테스트: 123456, 888888, 000060 점등 확인. 안 보이면 `FND write` / `errno` 표시 확인. v10의 FND 통신 규격과 테스트는 변경하지 않았습니다.
3. 각 미션에서 출동 몬스터 선택, 미션 시작, UP/DN/LT/RT/CE/ADC 입력, LED 및 해당하는 모터 동작 확인.
4. 화재 진압에서 각 대상과 목표 수압을 맞추기. 바늘 타이밍에서 손잡이를 낮춰 연습하기. 대피로는 표시된 간선 길이에 손잡이를 맞추기.
5. 수문은 초기 수위 68에서 개방률을 높여 수위를 낮추고, 유입량이 변하면 조절해 40~60%를 유지. 수로 미로에서는 막힌 얼음 방향으로 한 번 이동을 시도한 후 CE를 누르고 다시 이동. 급류 구조는 대상 방향과 사거리 맞추기.
6. 산불은 화면 중앙의 열(세로줄) 한 줄 전체를 적시면 확산 방지 가능. 열 제어는 화력을 약 65%로 설정하고 CE를 눌러 적정 온도 유지. 탐색은 LED가 많이 켜지는 방향으로 이동하고 표시된 대상 칸에서 CE.
7. 시간 초과와 재도전, 앱 전환 후 일시정지/재개 확인. 완료 횟수가 두 번 기록되지 않는지 확인.

## 확인되지 않은 범위

- 이 환경에는 Android SDK/NDK 및 실제 보드가 없어 전체 Gradle APK 빌드, 실제 화면 렌더링, FND/LED/모터 점등과 전원 안정성, 실제 게임 플레이 체감을 검증하지 못했습니다.
- 보드 입력의 CE는 기존 press-only 드라이버 동작을 유지: 지속 기술은 시작/정지 토글, 단발 기술은 1회 발사. 물 수위 미션은 물리 가변저항으로 수문 개방률을 조절합니다.
- CdS, Text LCD, 물리 Piezo는 v10에서 직접 연동되지 않았으며 이번 버전도 변경하지 않았습니다. 소리는 기존 Android ToneGenerator 사용. FND는 v10의 전용 스레드/진단 기능을 유지하며 실제 표시 성공을 보장할 수 없습니다.
- 게임 미션 규칙은 완전한 9개의 별도 알고리즘이지만 공통 엔진 클래스 및 상태를 공유합니다. 무작위 테스트는 실제 하드웨어 전기적 검증이 아닙니다.

## 로직 테스트 결과

```text
PASS fire_water      win 17.85s, remaining resource 59.7, idle failure 60.00s
PASS fire_fire       win 8.70s, remaining resource 52.0, idle failure 55.00s
PASS fire_forest     win 1.20s, remaining resource 33.5, idle failure 60.00s
PASS water_water     win 13.00s, remaining resource 100.0, idle failure 3.10s
PASS water_fire      win 2.00s, remaining resource 80.0, idle failure 65.00s
PASS water_forest    win 1.95s, remaining resource 46.0, idle failure 60.00s
PASS forest_water    win 18.00s, remaining resource 16.0, idle failure 15.65s
PASS forest_fire     win 15.05s, remaining resource 67.9, idle failure 65.00s
PASS forest_forest   win 2.80s, remaining resource 100.0, idle failure 65.00s
PASS 9 rule-specific edge cases, pause/resume, serialization, long stalls
PASS 360 randomized physical-button/ADC sequences and output bounds
```

추가 교차 검사: v10 기존 파일 88개 바이트 일치, 변경 범위 9개 파일로 제한, 삭제 없음. 전체 XML 파싱 및 변경 Activity/View 리소스 참조 검사 통과. Java 8 호환 컴파일 및 간이 Android API 스텁을 사용한 9개 장면의 ready/running/terminal draw 분기 테스트 통과(실제 Android SDK 컴파일/렌더링은 아님).
