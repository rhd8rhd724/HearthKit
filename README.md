# HearthKit

Kotlin으로 만든 가벼운 [Paper](https://papermc.io) 서버 플러그인입니다.
야생 서버에서 자주 쓰는 편의 기능 세 가지를 하나로 묶었습니다.

## 기능

| 기능 | 설명 |
| --- | --- |
| 🏠 **홈** | `/sethome`으로 위치를 저장하고 `/home`으로 이동합니다. 플레이어당 개수 제한이 있습니다. |
| 🌾 **자동 재배** | 다 자란 작물을 우클릭하면 수확하고 그 자리에 다시 심습니다. 씨앗은 수확물에서 하나 빠집니다. |
| 💀 **사망 좌표** | 리스폰할 때 죽은 위치를 알려주고, `[copy]`를 누르면 좌표가 복사됩니다. |

자동 재배는 밀, 당근, 감자, 비트, 네더 사마귀를 지원합니다. 웅크린 채로 우클릭하면 원래 동작을 그대로 씁니다.
보호 플러그인(땅 보호, 리전 등)이 블록 파괴를 막는 곳에서는 작동하지 않습니다.

## 명령어

| 명령어 | 설명 |
| --- | --- |
| `/sethome [이름]` | 현재 위치를 홈으로 저장합니다. 이름을 생략하면 `home`입니다. |
| `/home [이름]` | 저장한 홈으로 이동합니다. 탭 자동완성을 지원합니다. |
| `/delhome <이름>` | 홈을 삭제합니다. |
| `/homes` | 내 홈 목록을 봅니다. |

홈 이름에는 영문 소문자, 숫자, `_`, `-`만 쓸 수 있고 최대 16자입니다.

## 권한

| 권한 | 기본값 | 설명 |
| --- | --- | --- |
| `hearthkit.home` | 모두 | 홈 명령어 사용 |
| `hearthkit.home.unlimited` | OP | 홈 개수 제한 무시 |
| `hearthkit.replant` | 모두 | 자동 재배 사용 |
| `hearthkit.deathlocation` | 모두 | 사망 좌표 알림 받기 |

## 설정 (`plugins/HearthKit/config.yml`)

```yaml
homes:
  max-per-player: 3
auto-replant:
  enabled: true
death-location:
  enabled: true
```

## 빌드

Java 21과 Gradle 8.x가 필요합니다.

```bash
gradle build
```

`build/libs/HearthKit-<버전>.jar`가 만들어지면 서버의 `plugins/` 폴더에 넣으면 됩니다.
Kotlin 표준 라이브러리는 jar에 넣지 않고, Paper가 `plugin.yml`의 `libraries` 항목을 보고 실행할 때 내려받습니다.

GitHub에 push하면 Actions가 자동으로 빌드하고, 결과 jar를 아티팩트로 올립니다.

## 구조

```
src/main/kotlin/dev/hearthkit/
├── HearthKit.kt              # 플러그인 진입점
├── Messages.kt               # MiniMessage 기반 메시지 포맷
├── home/
│   ├── HomeCommands.kt       # /sethome, /home, /delhome, /homes
│   ├── HomeLocation.kt       # 저장용 좌표 데이터
│   ├── HomeRules.kt          # 이름 검사와 개수 제한 (단위 테스트 있음)
│   └── HomeStorage.kt        # homes.yml 읽기/쓰기
├── replant/
│   └── AutoReplantListener.kt
└── death/
    └── DeathLocationListener.kt
```

## 지원 버전

Paper 1.21.4 이상

## 라이선스

[MIT](LICENSE)
