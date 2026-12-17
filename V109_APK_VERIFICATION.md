# v109 APK 검증

- 프로젝트: `Monster_GameShell_v109_WildVariety.zip` (146 files, SHA-256 `b4566416687c4e2046d982da1a1372bc91346efe79e34021fa0d6c607fd2ad`)
- 설치 파일: `Pokemon_Game_v109_WildVariety_SharedKey.apk` (11,075,098 bytes, SHA-256 `507d1e0e201ce63bc5f1b8e16befc77894566fea982e2b9b6989fe9f1aba244c`)
- Android `versionCode 109`, `versionName 1.3.7-wild-variety`, 최소 API 19.
- `testDebugUnitTest assembleDebug lintDebug --offline`: BUILD SUCCESSFUL. 단위 테스트 29개, 실패 0개.
- APK Signature Scheme v1 및 v2 검증 성공. v108 APK와 같은 서명 인증서 SHA-256: `c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7`.
- 소스 ZIP에 `local.properties`, keystore, 빌드 캐시가 없습니다. 팀 키는 GitHub에 올리지 않았습니다.
- 보드가 연결되어 있지 않아 실물 부저 속도, 포획, 모터 등은 이번 빌드에서 확인하지 못했습니다. 빠른 포획 실패음은 `/dev/fpga_piezo`를 우선 시도하며 장치가 없으면 `/dev/sm9s5422_piezo`를 사용합니다. 이 BSP에서 기본 부저는 음마다 약 0.5초여서 빠른 리듬이 보장되지 않습니다.
- 추가 포켓몬 그림: [PokeAPI sprites](https://github.com/PokeAPI/sprites) official-artwork 7, 8, 255, 256, 152, 153, 245. Pokémon 관련 이름과 그림 권리는 각 권리자에게 있습니다.
