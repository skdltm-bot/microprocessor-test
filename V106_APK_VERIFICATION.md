# v106 APK 빌드 및 서명 확인

- 소스: HYEON 브랜치 `b285c8250a2fed1e7d1303844dbc53cefe2af26f`의 `Monster_GameShell_v106_ExpeditionParty.zip` (blob `5fe5aca111d823042b90b3663e66b9bf8cdf803d`)
- Android 앱: `com.example.monster_game`, versionCode `106`, versionName `1.3.4-expedition-party`, minSdk `19`
- 빌드: `testDebugUnitTest assembleDebug lintDebug --offline` 성공, 단위 테스트 24개 통과, lint 오류 0개·경고 67개
- APK 크기: 9,821,476바이트; SHA-256 `7c446acf537e77277c514909d758173417a72c08e8ceab01770094367285cd0b`
- API 19 기준 `apksigner verify` 성공. v1 및 v2 서명 유효. 인증서 SHA-256 `c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7`로 기존 배포 v105와 일치
- 빌드에 사용한 개인 서명 키와 PC별 `local.properties`는 업로드하지 않음
- 보드에 설치하거나 모터·부저·버튼·LCD의 실물 동작을 이번 빌드에서 확인하지 않았음
