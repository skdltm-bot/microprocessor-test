# v105 APK 빌드 및 서명 확인

- 소스: HYEON 브랜치 `987b607cc42ec12b5ac6b625f04316baa87fb5d8`의 `Monster_GameShell_v13_ExpeditionMap.zip` (blob `40ea346a7c618228be6a4003c64eb72df608dace`)
- Android 앱: `com.example.monster_game`, versionCode `105`, versionName `1.3.3-expedition-map`, minSdk `19`
- 빌드: `testDebugUnitTest assembleDebug lintDebug --offline` 성공, 단위 테스트 21개 통과, lint 오류 0개·경고 64개
- APK 크기: 9,721,030바이트; SHA-256 `b254555f08eab60accbde312a3b8f98eeb80d29fd7933f663618142ab0b46677`
- API 19 기준 `apksigner verify` 성공. v1 및 v2 서명 유효. 인증서 SHA-256 `c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7`로 기존 배포 v104와 일치
- 빌드에 사용한 개인 서명 키와 PC별 `local.properties`는 업로드하지 않음
- 보드에 설치하거나 모터·부저·버튼·LCD의 실물 동작을 이번 빌드에서 확인하지 않았음
