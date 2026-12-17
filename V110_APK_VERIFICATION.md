# v110 APK 검증

- 프로젝트: `Monster_GameShell_v110_PiezoFix.zip` (146 files, SHA-256 `8cd655464a22b55089c99801d207a47627d34892e4a9885792433995518bded6`)
- 설치 파일: `Pokemon_Game_v110_PiezoFix_SharedKey.apk` (11,072,186 bytes, SHA-256 `b84f8f3459f6b79b3db709ab1fdfa1ba1a1dd97b6b9cd049f0fa4228d4022a97`)
- Android `versionCode 110`, `versionName 1.3.8-piezo-fix`, 최소 API 19.
- `testDebugUnitTest assembleDebug lintDebug --offline`: BUILD SUCCESSFUL. 단위 테스트 29개, 실패 0개.
- APK Signature Scheme v1·v2 검증 성공. v109와 같은 인증서 SHA-256: `c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7`.
- 소스 ZIP에는 `local.properties`, keystore, 빌드 캐시가 포함되지 않습니다.
- 포획 실패음이 `/dev/sm9s5422_piezo`로 직접 출력되도록 코드를 수정했습니다. 보드 연결이 없어 이번 빌드에서 실제 소리 확인은 못 했습니다.
