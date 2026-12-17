# v108 APK 및 프로젝트 검증

- 기반 소스: HYEON v107 커밋 `3e3c7e637f25f5b465f2c21501cdfb36fbe93d90`의 `Monster_GameShell_v107_FlameSignals.zip`.
- 변경: 세 속성의 기본형/진화형 6종, 개체별 첫 미션 성공 진화, 진화 결과 화면, 지도 기반 보유 목록 유지, 도감 화면 제거.
- 저장 호환: 기존 `monster_inventory_v1`의 `count_001/002/003` 및 개체별 XP 키를 그대로 사용합니다. 진화형은 같은 개체의 XP로 결정하며 별도 복제하지 않습니다. 기존에 성공 경험치가 있던 개체는 업데이트 후 진화형으로 표시될 수 있습니다.
- Android 앱: `com.example.monster_game`, versionCode `108`, versionName `1.3.6-evolution`, minSdk `19`.
- 빌드: `testDebugUnitTest assembleDebug lintDebug --offline` 성공, 단위 테스트 26개 통과, lint 오류 0개·경고 65개. 네 ABI용 native library 포함.
- APK: 10,132,027바이트, SHA-256 `be228642c44af7480e0e4f7a3e86cdd0d41b46960fa6eae45cbceb8ea25cad66`.
- API 19 기준 v1·v2 서명 유효. 서명 인증서 SHA-256 `c3569f6de139481f66dd5f2f380fd3a6c891ee67b65bc8de1bd42ee50b0a4fc7`로 기존 v106 배포 APK와 일치합니다.
- 프로젝트 ZIP: 4,501,676바이트, SHA-256 `82a0fc7af5a5a83725589266a289df47ab9304e2f603e11a727cf497694323d7`. 개인 서명 키, `local.properties`, 빌드 캐시를 포함하지 않습니다.
- 진화형 그림: [PokeAPI sprites](https://github.com/PokeAPI/sprites)의 official-artwork [502](https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/502.png), [5](https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/5.png), [2](https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/2.png). Pokémon의 이름과 그림 권리는 각 권리자에게 있습니다.
- 보드 설치 및 실물 장치 동작은 이 빌드에서 확인하지 않았습니다.
