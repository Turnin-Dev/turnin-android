# Turnin KMP 마이그레이션 작업 기록 (PK-171)

- 기간: 2026-10-10 ~ 2026-10-21
- 결과: V1(전체 KMP 전환)을 끝까지 만들어 본 뒤, V2(Android 네이티브 유지 + 공유 기능만 `:shared`)로 방향을 바꿔 완료. PR #183으로 `develop`에 머지.
- 이 문서는 "어떤 상황에서, 어떤 선택지 중에, 무엇을, 왜 골랐는지"를 시간 순으로 정리한 기록이다.

---

## 0. 한눈에 보는 흐름

| 날짜 | 단계 | 핵심 사건 |
|---|---|---|
| 10-10 | 시작 | 다른 세션에서 만든 전략 초안 검토, 코드와 대조. Kotlin 버전업 방향 결정 |
| 10-12 | V1 0단계 | Kotlin 2.3.21 / KSP 2.3.12 / Hilt 2.58 버전업, KMP convention plugin, `:data` 제거 |
| 10-13 | V1 설계 확정 | `:core:data` 플러그인 spike, 1·2단계 통합, UseCase 등록 위치(`:app`), KMP 먼저 vs 기능 모듈화 먼저 |
| 10-14 | V1 1단계 | `:domain`·`:core:domain` KMP 전환, `@Inject` 64개 제거, MockK → Mokkery, DI 브릿지 방식 결정 |
| 10-14~15 | V1 2·3단계 | `:core:data` KMP 전환, 공지 API를 Ktor(commonMain)로 전환, 네트워크 정책 일원화, 재시도 버그 수정 |
| 10-15~16 | V1 4단계 | `:shared`(iOS) + iosApp, Keychain, Facade + SKIE. 시뮬레이터에서 공지 확인 |
| 10-16 | **전환점** | 구조 이해 후 "최소안" 비교 → V2(A안) 결정, V1을 태그로 보관 |
| 10-16~17 | V2 1~3단계 | develop에서 새 브랜치, 유지할 커밋만 가져옴, `:shared` 구성 |
| 10-17 | V2 재구성 | 확장성·실수 방지를 위해 `:shared`를 domain/data/presentation 계층 모듈 + umbrella로 분리, 패키지 경계 테스트 |
| 10-17 | V2 4단계 | Android 공지를 `:shared`로 전환, `:app`에 Koin 브릿지, 이름 정리 |
| 10-19 | V2 5·6단계 | iosApp 복원, 전략 문서 v1 보관·v2 작성, CLAUDE.md 갱신. Android·iOS 기기 확인 |
| 10-19~20 | 마무리 | Result 중복 의사 결정 문서, PR 작성 |
| 10-21 | 정리 | 테스트 실행 방법 정리, README/CONTRIBUTING 재구성 |

---

## 1. 출발점

**상황**
- Android 네이티브 앱(Clean Architecture, 계층 단위 모듈: `:presentation`/`:domain`/`:data` + `:core:*`, Hilt, Retrofit, Room).
- 동기: 언젠가 iOS를 타깃해야 하고, KMP 공유 모델 경험을 요구하는 채용 공고도 있음(가볍게 고려).
- 다른 세션에서 만든 전략 초안이 있었고, "초안이니 유연하게, 바뀌는 점은 먼저 묻기"를 원칙으로 시작.

**초안과 실제 코드를 대조해서 나온 것**

| 항목 | 실제 상태 | 영향 |
|---|---|---|
| Kotlin 2.1.10 | Xcode 26과 호환되지 않음 | 버전업이 먼저 필요 |
| Xcode | 설치되지 않음 | iOS 확인 불가 → 설치 진행 |
| `javax.inject` | domain 쪽 64개 클래스 | JVM 전용이라 commonMain 불가. 가장 큰 결정 |
| MockK | domain 테스트 28개 파일 | commonTest에서 사용 불가 |
| JVM 전용 API | `java.time`, `UUID`, `javaClass` 등 소수 | 범위 작음 |
| Paging(미정 항목) | `paging-common`만 사용, 3.3부터 iOS 지원 | 미정 항목에서 제외 |
| 로깅(미정 항목) | `DomainLogger` 인터페이스 이미 존재 | Kermit 불필요 |

---

## 2. V1: 기존 모듈을 KMP로 전환

### 2.1 Kotlin 버전업
- **상황:** Kotlin 2.1.10은 Xcode 16까지만 지원. Hilt 2.59부터 AGP 9 필수.
- **선택지**
  - A. Kotlin 2.3.21 + KSP 2.3.12 + Hilt 2.58, AGP 8.13·Gradle 8.13 유지
  - B. Kotlin 2.4 + Hilt 2.60 + AGP 9 (kotlin.android 플러그인 제거, Gradle 9.1 등 동반)
- **결정:** A. AGP 9는 "당분간 고려하지 않음".
- **이유:** Xcode 26을 공식 지원하면서 바꾸는 범위가 `libs.versions.toml` 세 줄 수준. B는 지금 하기엔 너무 큼.
- **부수 발견:** `build-logic`은 Gradle 내장 Kotlin(2.0)으로 컴파일돼서 Kotlin 2.3으로 빌드된 KSP jar를 읽지 못함 → 쓰지 않던 의존성 제거로 해결. 이후 convention plugin 작성 시에도 같은 제약을 의식.

### 2.2 브랜치 이름
- 에픽 단위로 한 브랜치에서 작업할 거라 `PK-171-kmp-migration` 유지(규칙상 `<type>/` 접두사는 없음). V2에서는 규칙대로 `feat/PK-171-kmp-shared-module` 사용.

### 2.3 비어 있는 `:data` 모듈
- **상황:** 템플릿 파일만 있는 빈 모듈. "기능 data 모듈이 필요한 예가 있나?"라는 질문에서 출발.
- **정리된 개념:** 기능 하나만 쓰는 Repository는 기능 data, 여러 기능이 쓰거나 인프라면 core:data. Repository **인터페이스는 domain**, 구현(Impl)만 data. 계층 단위 모듈에서는 `:data`를 따로 둬도 격리 이점이 없음.
- **V1 결정:** 삭제("필요할 때 `:feature:x:data`로 추가").
- **V2에서 번복:** "명시적으로 놔두기만 하자"로 유지. 기존 구조를 최대한 그대로 두는 V2 방향에 맞춤.

### 2.4 `:core:data` KMP 전환 방식 (spike)
- **선택지:** ① `kotlin.multiplatform` + `com.android.library` ② Android-KMP 라이브러리 플러그인 ③ 둘 다 안 되면 네트워크 전용 KMP 모듈 분리.
- **결과:** ①로 Hilt(KSP), Room, Robolectric 테스트 329개, BuildConfig·build type, iOS 컴파일 모두 정상. ②는 build type·BuildConfig를 지원하지 않아 설정 주입 리팩터링이 먼저 필요.
- **결정:** ①. 단, AGP 9에서는 ①을 쓸 수 없다는 한계를 문서에 기록.
- **절차 피드백:** spike를 convention plugin 없이 빌드 파일에 직접 넣었던 것을 지적함 → 규칙(raw AGP 설정 금지)과 어긋날 때는 미리 말하기로.

### 2.5 1·2단계 통합
- **상황:** `:core:domain`만 KMP로 바꾸면 순수 JVM인 `:domain`이 android 타깃 산출물을 쓸 수 없어 빌드가 깨짐.
- **선택지:** ① 과도기 androidMain ② 두 모듈 한 번에 전환 ③ 임시 jvm 타깃.
- **결정:** ② 한 번에. 대신 커밋 순서를 조정해 커밋마다 빌드가 통과하게 함.

### 2.6 UseCase 등록(`@Provides`) 위치
- **상황:** `@Inject`를 지우면 Hilt가 UseCase를 스스로 만들 수 없어 `@Provides`가 필요.
- **선택지와 평가**

| 위치 | 의존 방향 | 모듈 책임 |
|---|---|---|
| `:core:data` | ✗ (core → 기능 역방향) | ✗ |
| `:presentation/<feature>/di` | ✓ | ✗ UI 계층이 조립까지 맡음 |
| `:domain` androidMain | ✓ | △ domain이 Hilt를 알게 됨 |
| **`:app/di/<feature>`** | ✓ | ✓ composition root |

- **결정:** `:app/di/<feature>/`. 기능 모듈화 때 각 `:feature:x`로 이동.
- **근거:** Clean Architecture의 Main 컴포넌트, Android 공식 모듈화 가이드("usually in the app module"). "presentation이 data를 알게 되지 않나?"라는 우려는 `@Provides`가 Repository **인터페이스**만 알면 된다는 점으로 해소.

### 2.7 KMP 먼저 vs 기능 단위 모듈화 먼저
- **고민:** 막히는 질문들(등록 위치, 공지 구현 위치, `:data`)이 모두 계층 단위 모듈 때문이라 기능 모듈화가 먼저 아닌가?
- **선택지:** KMP 먼저 / 기능 모듈화 먼저 / notification 기능만 먼저 기능 모듈로.
- **결정:** KMP 먼저. iOS 확인까지 걸리는 시간 차이가 크고, 패키지 경계를 지키고 있어 나중에 기능 모듈화는 "패키지를 모듈로 옮기는" 수준.

### 2.8 `javax.inject`와 expect/actual
- `javax.inject`는 JVM 전용이라 commonMain에서 쓸 수 없음(jvm + iOS 타깃이어도 마찬가지, 걸리는 건 iOS).
- expect/actual `@Inject` 우회는 `@Provides` 64개를 없앨 수 있지만 Hilt(KSP2) 호환이 검증되지 않음.
- **결정:** 우회 없이 원래 계획(일반 생성자 + `:app`의 `@Provides`).

### 2.9 domain 타깃: android + iOS vs jvm + iOS
- "domain은 순수해야 하는데 KMP 라이브러리로 만들어도 되나?" → 순수성은 **소스가 무엇을 import할 수 있느냐**의 문제. commonMain은 Android·JVM API를 컴파일러가 막아서 오히려 더 순수해짐.
- jvm + iOS는 빌드에서 AGP를 빼는 장점만 있음. 현재 구성 유지.

### 2.10 테스트 도구
- **상황:** commonTest로 옮기려면 MockK·JUnit을 쓸 수 없음.
- **선택지**

| | MockK를 호스트 테스트에 유지 | MocKMP | **Mokkery** |
|---|---|---|---|
| iOS에서 실행 | ✗ | ✓ | ✓ |
| 현재 환경 | ✓ | ✗ (3.x가 AGP 8 비호환) | ✓ (Kotlin 2.3.x 지원) |
| 문법 | 그대로 | 다름 | MockK와 거의 같음 |

- **결정:** Mokkery + kotlin.test + coroutines-test로 commonTest. 139개 테스트를 Android·iOS 양쪽에서 통과.
- **부수 발견:** iOS에서만 드러난 문제(`toByteArray()`, 테스트 이름의 `()`), 서로 뒤바뀐 테스트 이름 2개 수정.

### 2.11 DI: Hilt ↔ Koin 브릿지
- **상황:** 사용자가 찾은 두 방식 비교 요청 — jacobras/KMP-shared-DI, ProAndroidDev "Bridging Two Worlds".
- **비교**

| | jacobras | ProAndroidDev 글 |
|---|---|---|
| 조회 | `KoinJavaComponent.get(Class)` | `KoinComponent` 브릿지 객체의 `get<T>()` (타입 안전) |
| Koin 시작 | `Application.onCreate`의 전역 `startKoin` | 글에 없음 |
| 성능 | 사실상 같음 | 같음 |

- **결정:** 브릿지 객체 방식 + **별도 Koin 컨텍스트**(`koinApplication`, 전역 `startKoin` 사용 안 함).
- **이유:** 성능 차이는 없고 안정성은 Koin을 언제·어디서 시작하느냐에서 갈림. 전역 시작은 시작 순서 크래시와 다른 Koin 사용처와의 충돌 위험이 있음.
- **이후 보완:** Hilt 재료(OkHttpClient, 서버 URL, IO 디스패처)를 넘겨야 해서 `object + lazy`가 아닌 **Hilt `@Singleton`이 소유하는 클래스**로 변경. 재료는 Hilt → Koin, 결과물은 Koin → Hilt 한 방향.
- **추가 결론:** 나중에 ViewModel까지 공유하면 공유 범위 DI는 KMP DI(Koin 등)로 옮기는 게 현실적. 지금 일반 생성자 방식이라 그때 발목을 잡지 않음.

### 2.12 CI 테스트 누락 발견
- 순수 JVM 모듈(`:domain`, `:core:domain`)은 `test` 태스크만 있어서 CI의 `testDebugUnitTest`에 원래부터 포함되지 않았음.
- **결정:** convention plugin에 같은 이름의 별칭 태스크 등록 → CI 설정 변경 없이 모든 테스트 실행.

### 2.13 공지 API 인증
- **선택지:** A. Ktor OkHttp 엔진에 기존 `@TokenOkHttpClient`를 `preconfigured`로 재사용 / B. Ktor `Auth` 플러그인을 공통으로.
- **결정:** A. Retrofit과 Ktor가 같은 토큰 갱신 Mutex를 써서 갱신이 한 번만 일어남. B는 refresh token이 1회용이면 동시 갱신 시 강제 로그아웃 위험. iOS만 Ktor bearer 인증 사용.

### 2.14 네트워크 정책 일원화와 재시도 버그
- **발견:** Retrofit과 Ktor가 재시도 횟수·대상 예외·지연 계산을 각자 선언, 이미 어긋나 있었음. Retrofit은 마지막 재시도 직전에 대기하지 않았음(`isLastAttempt` 이름과 조건이 반대).
- **버그 판단 근거:** 설계 문서와 다른 동작, 변수 의미 반전, 백오프 목적(서버 회복 시간)과 불일치. 업계 표준(AWS Exponential Backoff and Jitter, Ktor, gRPC)은 모든 재시도 전에 대기.
- **결정:** `NetworkPolicy` 한 곳에서 정의하고 Retrofit·Ktor가 함께 사용, "모든 재시도 전에 대기"로 통일.
- **함께 정리:** iOS 예외 분류를 NSURLError 코드로 Android와 같은 기준으로, IO 디스패처는 Hilt `@IO`를 받아 사용, Koin 컨테이너는 앱에 하나(재료가 늘면 인자를 늘림), Koin은 반환 타입으로 찾으므로 등록 시 타입 명시.

### 2.15 Ktor 버전 고정
- Ktor 3.6.0 → OkHttp 5.5.0 → compileSdk 37 필요, AGP 8.13은 36까지. **Ktor 3.5.2(OkHttp 5.3.2)로 고정.**
- 영향: 앱 전체 OkHttp 5.0.0 → 5.3.2, kotlinx-serialization 1.8.1 → 1.11.0, OkHttp 내부 API 사용 제거.

### 2.16 빌드 환경 판단
- Gradle 메모리 4g 제안 → 기기 메모리 여유가 없어 **2g 유지**, 필요한 빌드만 단독 실행.
- 에뮬레이터 대신 실기기로 확인.

### 2.17 iOS 토큰 저장소
- **선택지:** DataStore(KMP) / Keychain / Keystore·Keychain 암호화 + DataStore(krypto 예제 방식).
- **분석:** DataStore는 암호화하지 않음. krypto 방식은 Android에서는 의미가 있지만(Keystore 키는 밖으로 나오지 않음) iOS에서는 AES 키가 결국 Keychain에 있고 앱 메모리로 나와서 **Keychain 직접 저장과 보호 수준이 같고 복잡도만 늘어남**. 예제 구현의 평문 반환, 무결성 검증 부재, 백업 복원 시 불일치 문제도 확인.
- **결정:** 공통 `TokenStorage` 인터페이스 + iOS는 Keychain 직접 저장(`AfterFirstUnlockThisDeviceOnly`, 설치 후 첫 실행 시 정리). Android는 기존 `DataStoreManager` 유지.

### 2.18 Swift 연동 방식
- **선택지:** 기본 Obj-C 내보내기 / 수동 Facade / KMP-NativeCoroutines / SKIE / Kotlin Swift export(실험 단계).
- **결정:** **Facade + SKIE.** Swift가 Koin을 직접 쓰지 않도록 Facade를 두고, SKIE가 `Flow` → `AsyncSequence`, sealed → Swift `enum`, `suspend` → `async`로 변환.
- **주의:** SKIE는 기본으로 빌드 통계를 외부로 보냄 → 민감 정보가 없는 것을 확인한 뒤 **수집 자체를 끔.** 이후 "외부 전송은 미리 경계" 원칙 유지(Crashlytics 매핑 업로드도 확인용 빌드에서 제외).

### 2.19 이름과 책임 정리
- 모든 책임이 섞인 진입점(`TurninShared`)을 해체: 생명주기·Koin(`SharedSdk`), 인증(`AuthFacade`), 기능별 Facade, 기능 모듈 목록, 플랫폼 재료 모듈.
- `Shared*` 이름이 `:shared` 모듈과 겹쳐서 `Common*`/`PlatformQualifier`로 변경. convention plugin 이름은 "kmp + android 느낌이 좋다"는 이유로 유지.
- 반환값이 항상 null인 함수가 토큰을 돌려줄 것처럼 보이는 문제 → 부수효과만 하는 함수로 정리.

### 2.20 iOS 앱과 보안 설정
- Xcode 프로젝트 직접 생성, Run Script(`embedAndSignAppleFrameworkForXcode`), User Script Sandboxing 해제, 서버 URL은 `Config.xcconfig`로 분리.
- `Config.xcconfig`는 git 제외 + 읽기·수정 차단, 예시 파일만 커밋. Debug/Release URL 분리.
- 시뮬레이터에서 목록, 읽음 처리, Keychain 유지 확인 → V1 완료.

---

## 3. 전환점: V1 → V2

**상황**
- V1을 끝까지 만든 뒤, iOS가 공지를 쓰기까지의 흐름을 다시 이해하면서 "Android 네이티브를 최대한 유지하고 shared 하나만 두는 최소안"을 검토.
- 결정적 이유: **Android 공고가 KMP 공고보다 훨씬 많아서, 전체 구조를 KMP로 바꾸는 건 리스크가 크다.**

**비교**

| 항목 | V1 (전체 KMP) | 최소안 |
|---|---|---|
| 기존 Android 코드 변경 | 큼 (`@Inject` 제거, Mokkery, androidMain 이동, 브릿지) | 거의 없음 |
| Android 개발자 경험 | KMP 규칙을 알아야 수정 가능 | 익숙한 Android 프로젝트 + KMP 모듈 |
| 빌드·CI | 모든 모듈에 iOS 타깃 | `:shared`만 영향 |
| 면접에서의 이야기 | "앱 전체를 KMP로 전환" (Android 직무엔 과할 수 있음) | "기존 앱에 KMP를 기능 단위로 점진 도입" (실무에서 흔함) |
| 되돌리기 | 어려움 | `:shared`만 지우면 됨 |

**최소안 안에서의 선택**
- A. Android 공지도 `:shared`를 사용 (진짜 공유, Result가 두 벌 생기는 비용)
- B. `:shared`는 iOS만 사용 (공지 로직 두 벌, 공유라고 말하기 어려움)
- **결정: A.**

**V1 처리**
- 브랜치를 고치지 않고 develop에서 새로 시작. V1은 **태그 `archive/kmp-migration-v1`** 로 원격에 보관(브랜치로 올리면 PR 배너가 뜨고 목록이 지저분해짐).
- 커밋 분류: 버전업, convention plugin, 테스트 별칭은 그대로 / 재시도 버그 수정, 테스트 이름, gitignore, Config 차단은 다시 적용 / Ktor·인증·Facade·Keychain·iosApp은 `:shared`로 옮겨 재사용 / `@Inject` 제거·domain KMP·Mokkery 전환·`:core:data` KMP·JVM API 교체는 버림.
- 전략 문서는 v1으로 그대로 보관하고 v2를 새로 작성("V1과 다른 점과 이유" 포함).

---

## 4. V2: Android 네이티브 유지 + 공유 기능만 `:shared`

### 4.1 `:core:data` → `:shared` 의존 허용
- `:shared`는 프로젝트의 다른 모듈에 의존하지 않는 가장 아래층이라 서드파티 라이브러리를 쓰는 것과 같은 방향. `NetworkPolicy` 값을 재사용하기 위해 허용.

### 4.2 DI 브릿지: 없앨까, 유지할까
- 처음 제안: 공유 범위가 공지 하나라 Android는 Hilt로 직접 만들고 브릿지 제거.
- 사용자 판단: "앞으로 기능을 더 옮길 거니까 확장성 있게."
- **결정:** 브릿지 유지. 조립 코드는 공유 Koin 모듈에 한 벌, 브릿지는 `:app`에 하나. 기능을 추가할 때는 Koin 모듈 + 목록 한 줄 + `@Provides` 한 개 + Facade.

### 4.3 Result 중복은 나중에
- 영향 범위가 공지 화면 하나이고, 직접 써 본 뒤 판단하는 게 정확하다고 보고 보류.

### 4.4 브랜치 전환 사고
- sandbox가 `.claude/` 파일 쓰기를 막아 `git switch`가 중간에 멈춤 → 추적 파일이 develop과 같은지 정확히 확인한 뒤, 사용자가 `git switch -f`로 직접 전환. 남은 V1 잔여물은 사용자가 정리.
- 교훈: 확실하지 않은 상태에서 진행하지 않고 "완벽히 develop과 같은지"부터 검증.

### 4.5 테스트 실행 누락 재확인
- V1에서 domain 테스트 누락을 고쳤던 경험을 기억해, V2에서도 JVM 모듈 별칭을 추가.

### 4.6 V1에서 없던 오류
- iOS 테스트가 매번 실패: 닫지 않은 Koin 컨테이너 때문에 `Module` 안에 이전 `single`이 남음.
- V1에서는 관련 테스트가 서로 다른 모듈(별도 프로세스)에 있어서 숨어 있었고, V2에서 같은 모듈에 모이면서 드러남.
- **규칙:** Koin 컨테이너는 플랫폼마다 하나, 다시 만들 때는 반드시 닫기(테스트 포함).

### 4.7 공통 코드는 어디서 관리하나
- 두 플랫폼이 실제로 함께 쓰는 코드만 `:shared`. "언젠가 쓸 것 같은" 코드는 미리 옮기지 않음(YAGNI).
- `Result` 통합을 위해 `:core:domain → :shared`를 제안했으나, **`:shared` 안에 Ktor·Koin·data 계층이 함께 있어 domain이 의존하면 안 된다**는 지적 → 제안 철회.

### 4.8 핵심 결정: `:shared`를 계층 모듈로 분리
- **사용자 기준:** "공지 하나가 아니라 기능을 계속 옮겨 오는 구조여야 하고, iOS 개발자와 함께 기능을 하나씩 공유하게 되는 상황을 상상. 경험이 부족할수록 모듈 간 의존성은 확실해야 한다. 도메인에서 모르고 데이터 계층에 접근하는 실수를 하면 안 된다."
- **문제:** `:shared` 하나 + `internal`은 같은 모듈 안에서 domain 코드가 Ktor나 DataSource를 import해도 컴파일됨 → 실수를 막지 못함.
- **선택지**
  - 제안: `:shared:core:domain`, `:shared:core:data`, `:shared:domain`, `:shared:data`, umbrella (5개)
  - 사용자 제안: `:shared:domain`, `:shared:data`, `:shared:presentation` (3개)
- **결정:** 사용자 제안 3개 + **umbrella**.
  - core는 별도 모듈이 아니라 각 계층 모듈 안의 패키지(지키고 싶은 경계는 domain ↔ data이고 모듈 2개로 충분히 강제됨).
  - `:shared:presentation`에는 iOS Facade와 Swift용 UI 모델(추후 공유 ViewModel).
  - umbrella는 꼭 필요: 모든 계층을 알고 조립하는 composition root(iOS의 `:app`)이자, iOS 프레임워크를 하나로 내보내는 곳(여러 개면 Kotlin 런타임 중복·타입 비호환).
- **Android 쪽 의존 규칙:** `:presentation`/`:core:presentation` → `:shared:domain`, `:core:data` → `:shared:data`, `:app` → `:shared`. `:domain`·`:core:domain`은 `:shared`에 의존하지 않음.
- **패키지:** `com.turnin.shared.<계층>.core.*`, `com.turnin.shared.<계층>.feature.<기능>.*` → 나중에 기능 단위 모듈화는 "폴더 이동 + build.gradle + 가시성 몇 개" 수준.

### 4.9 패키지 경계 검사 테스트
- Gradle이 막지 못하는 두 규칙(기능끼리 import 금지, core → feature import 금지)을 `SharedPackageBoundaryTest`로 검사. 위반 파일을 넣어 실패하는 것까지 확인.
- 실무 구조(JetBrains 문서, Tivi, Now in Android)와 Turnin 구조를 비교한 노트 작성.

### 4.10 이름 결정

| 대상 | 선택지 | 결정과 이유 |
|---|---|---|
| `androidHostTest` | `androidTest`로 통일? | 유지. 플러그인이 정한 이름이고 `androidTest`는 기기 테스트를 뜻해 오해 소지 |
| `SharedSdk` | 유지 / `SharedEntryPoint` / `IosAppGraph` | **`SharedEntryPoint`**. "SDK"는 외부 라이브러리처럼 읽힘. iOS가 가장 먼저 거치는 진입점이라는 역할을 드러냄 |
| `SharedEntryPoint`가 object | 일반 클래스로 바꾸기 / 예외 | **규칙 예외로 승인.** Swift가 Kotlin에 들어오는 유일한 진입점. 기능 코드는 생성자 주입만 사용. KDoc에 이유 기록 |
| `AnnouncementFacade` | Adapter? | **Facade 유지.** 호출하는 쪽에서 본 역할이 "기능 창구"이고 타입 변환은 내부 구현. GoF Adapter가 전제하는 "클라이언트가 먼저 정한 인터페이스"가 없음 |
| `PlatformQualifier` | `Common`/`Shared`/`Koin` 접두사 | **`SharedQualifier`.** 플랫폼별 코드가 아니라 공유 Koin 모듈이 플랫폼에 요구하는 재료를 구분하는 용도 |
| `NetworkErrorType` 위치 | data 계층? | **domain 유지.** 요청이 "왜 실패했는지"의 의미는 도메인이 알아야 하고, HTTP·Ktor 변환은 data가 맡음. KDoc에 명시 |
| iOS UI 모델 | `AnnouncementItem`, `AnnouncementsState` | **`UiAnnouncement`, `AnnouncementUiState`.** Android 관례와 통일 |

### 4.11 Android 전환에 함께 필요했던 일
- `:core:presentation`에 `NetworkErrorType` → `CommonErrorType` 1:1 변환(기존 에러 문구 재사용).
- R8 빌드 확인(규칙 추가 없이 통과), 재시도 흐름 문서 이름 수정.
- ViewModel에서 두 `Result`를 `import ... as SharedResult` alias로 구분.
- Ktor 엔진 생성은 `:shared:data` androidMain 함수로 → `:app`은 Ktor를 몰라도 됨.

### 4.12 iOS 복원과 문서
- V1 iosApp을 태그에서 복원하고 새 API 이름에 맞게 수정(Xcode 설정은 V1 것이 프로젝트 파일에 그대로 남아 있었음).
- `xcodebuild`의 generic 시뮬레이터 destination이 x86_64까지 빌드해서 SKIE 타입을 못 찾음 → 특정 시뮬레이터 지정으로 해결.
- 전략 문서 v1 보관, v2 작성(방향, V1과 다른 점, 모듈 구조, 기술 결정, 기능 이동 체크리스트, 추후 검토). CLAUDE.md 갱신.
- Android(debug, releaseTest)·iOS(시뮬레이터, 기기)에서 공지 기능 확인.

### 4.13 Result 중복 의사 결정
- 사용자가 직접 의사 결정 문서 작성 → 검토.
- **사실 정정:** `SharedResult`는 클래스 이름이 아니라 import alias.
- **보완한 근거:** `:core:domain`은 순수 JVM이라 iOS 타깃이 기술적으로 의존할 수 없음. 하나로 합치려면 `:shared:domain`에 jvm 타깃 추가나 `:core:domain` 형태 변경이 먼저 필요.
- **결정:** alias 유지(클래스 이름을 바꾸면 나중에 되돌려야 하고 Swift 이름도 바뀜). 전환 조건은 CMP 도입 또는 alias를 쓰는 ViewModel이 늘어날 때.
- **확인한 함정:** 다른 쪽 Result를 잘못 쓰면 대부분 컴파일 에러·경고로 잡히지만, `Loading` 같은 object를 `==`나 `when` 분기로 비교하면 경고 없이 항상 false → `else` 없이 `when` 분기를 빠짐없이 작성.

### 4.14 테스트 실행 구조
- `testDebugUnitTest`는 AGP가 Android 모듈에 만드는 태스크. JVM·KMP 모듈에는 같은 이름의 별칭을 등록해 CI 한 번으로 모든 단위 테스트 실행.
- 대안 검토: 별칭을 지우고 전체 실행용 새 이름(`unitTest`)을 만드는 방식 → Android 모듈만 실행하는 명령은 깔끔해지지만 CI·문서·스킬을 바꿔야 하고, 새 Android 모듈은 지금 방식에서 별칭이 필요 없음.
- **결정:** 현재 구조 유지, 범위별 실행 명령을 표로 정리.

### 4.15 README 재구성
- README는 처음 보는 사람용(소개, 기능, 기술 스택 핵심, 단순화한 아키텍처 다이어그램, 빌드 타입·테스트 표, CI/CD 요약), CONTRIBUTING은 팀원용(환경 설정, 규칙)으로 분리.
- iOS SwiftUI는 확인용 UI이고 나중에 CMP를 고려하므로 기술 스택에서 제외. "기술적 도전"은 README가 아니라 포트폴리오에서 다루기로.

---

## 5. 도구·라이브러리 선택 요약

| 영역 | 선택 | 검토한 대안 | 선택 이유 |
|---|---|---|---|
| 버전 | Kotlin 2.3.21 / KSP 2.3.12 / Hilt 2.58 / AGP 8.13 | Kotlin 2.4 + AGP 9 + Hilt 2.60 | Xcode 26 지원, 변경 범위 최소 |
| KMP 플러그인 | Android-KMP 라이브러리 플러그인(`turnin.kmp.library`) | `kotlin.multiplatform` + `com.android.library` (V1 `:core:data`) | V2의 `:shared`는 build type·BuildConfig가 필요 없음 |
| 네트워크(공유) | Ktor 3.5.2 + kotlinx.serialization | Ktor 3.6 | compileSdk 36 제약(OkHttp 5.4+는 36/37 필요) |
| Android 엔진 | OkHttp `preconfigured`(기존 클라이언트 재사용) | Ktor Auth 공통 | 토큰 갱신 Mutex 공유, 동시 갱신 로그아웃 방지 |
| DI(공유) | Koin(별도 컨테이너) + `:app` Hilt 브릿지 | 전역 `startKoin`, 브릿지 없이 Hilt 직접 생성 | 시작 순서·충돌 위험 제거, 기능 추가 시 확장성 |
| 테스트 | Mokkery + kotlin.test + coroutines-test + Ktor MockEngine | MockK 유지, MocKMP | iOS 실행 가능, AGP 8 호환, MockK와 유사한 문법 |
| Swift 연동 | Facade + SKIE | Obj-C 기본, 수동 Facade만, KMP-NativeCoroutines, Swift export | 어노테이션 없이 Flow/sealed/suspend를 Swift 친화적으로 변환 |
| iOS 토큰 | Keychain 직접 저장 | DataStore, Keychain 키 + DataStore 암호문 | iOS에서는 보호 수준이 같고 복잡도만 늘어남 |
| 재시도 | 지수 백오프 + Full Jitter, 모든 재시도 전 대기 | 기존(마지막 재시도 대기 없음) | 업계 표준, 기존 동작은 버그 |
| 보관 | 태그 | 원격 브랜치 | PR 배너·브랜치 목록 노이즈 없음 |

---

## 6. 트러블슈팅 기록

| 문제 | 원인 | 해결 |
|---|---|---|
| `build-logic` 컴파일 실패 (metadata 2.3.0 vs 2.0.0) | build-logic은 Gradle 내장 Kotlin 2.0으로 컴파일 | 쓰지 않던 KSP Gradle 플러그인 의존성 제거 |
| Gradle `Operation not permitted` | sandbox 안에서 뜬 daemon | sandbox 밖에서 daemon 재시작 |
| iOS 컴파일 에러(`JvmInline`, `javaClass`, `toByteArray`) | commonMain에서 JVM 전용 API | import 추가, 타입 검사·`encodeToByteArray`로 교체 |
| Ktor 갱신 요청에서 refresh token 누락 | Ktor가 갱신 요청의 Authorization 헤더를 지움 | 갱신 요청을 bearer 첨부 대상에서 제외 |
| Koin 정의를 찾지 못함 | Koin은 반환 타입으로 정의를 찾음 | 플랫폼 재료를 타입 명시로 등록 |
| iOS 테스트가 함께 돌 때만 실패 | 닫지 않은 Koin이 `Module`에 `single`을 남김 | 테스트에서 close, 컨테이너 하나 원칙 |
| Gradle daemon 메모리 부족 | 모듈·타깃 증가 | 메모리는 유지, 필요한 빌드만 단독 실행 |
| `git switch` 중간 중단 | sandbox가 `.claude/` 파일 쓰기 차단 | 상태 검증 후 사용자가 `git switch -f` |
| `cannot find type 'AnnouncementErrorReason'` | generic destination이 x86_64까지 빌드 | 특정 시뮬레이터 destination 지정 |
| 커밋이 섞임 | zsh가 변수 안의 경로 목록을 나누지 않음 | push 전 soft reset 후 경로를 직접 지정. 경로 목록을 변수에 담지 않기 |
| 확인용 빌드에서 외부 업로드 시도 | releaseTest에 Crashlytics 매핑 업로드 포함 | `-x :app:uploadCrashlyticsMappingFileReleaseTest` 상시 사용 |

---

## 7. 작업 방식으로 정한 원칙

- 수정이나 달라지는 점은 먼저 묻고 진행한다. 규칙을 어겨야 하면 이유와 대안을 설명하고 결정을 받는다(예외는 KDoc에 기록).
- 커밋은 수정이 끝난 뒤 매번 승인을 받고 한다. 계획 승인이 커밋 승인은 아니다.
- 커밋 형식은 `[PK-<n>] <type>: <한국어 제목>` (기존 이력 172건 기준으로 규칙화).
- 전략 문서에는 진행 표시나 날짜를 적지 않는다. 결정과 근거만 적는다.
- 민감 파일(`local.properties`, `google-services.json`, `Config.xcconfig`)은 읽지도 수정하지도 않는다.
- 외부로 데이터가 나가는 작업(분석 수집, 업로드)은 미리 경계하고 끈다.
- 임시 파일은 사용 후 바로 정리한다.

---

## 8. 커밋 이력

**V1 (태그 `archive/kmp-migration-v1`, 22개)**
버전업 → 전략 문서 → convention plugin → `:data` 제거 → spike·DI 결정 문서 → JVM API 교체 → `@Inject` 제거와 `:app` 등록 → domain KMP 전환 → 테스트 별칭 → 브릿지·Mokkery 결정 문서 → Mokkery 전환 → 테스트 이름 수정 → `:core:data` KMP 전환 → 공지 Ktor 전환 → gitignore → DI 이름 변경 → iosApp 연동 → Config 차단 → iosApp README → 스킬 문서 수정

**V2 (`feat/PK-171-kmp-shared-module`, 18개, PR #183으로 develop 머지)**
1. Config.xcconfig 차단, gitignore
2. 버전업 (V1에서 가져옴)
3. screen-analytics 파일명 변경 (V1에서 가져옴)
4. KMP convention plugin (V1에서 가져옴)
5. KMP 호스트 테스트 별칭 (V1에서 가져옴)
6. Retrofit 재시도 버그 수정
7. 테스트 이름 수정
8. JVM 모듈 테스트 별칭
9. Ktor·Koin·Mokkery·SKIE 추가, 버전업
10. `:shared` 모듈 추가
11. `:shared` 계층 모듈 + umbrella 분리
12. 아키텍처 규칙, 모듈 구조 비교 문서
13. Retrofit을 공유 `NetworkPolicy`로 통일
14. Android 공지를 `:shared`로 전환
15. iOS UI 모델 이름 정리
16. iosApp 복원
17. 전략 문서 v1 보관, v2 작성
18. CLAUDE.md 갱신

---

## 9. 남은 과제 (추후 검토)

- Result·에러 타입 통합: CMP 도입 또는 alias 사용 ViewModel이 늘어날 때
- presentation 공유(CMP): ViewModel을 `:shared:presentation` commonMain으로, Facade 역할 재정의
- Android가 공유 인증을 쓰게 되면 `DataStoreManager`를 감싸는 `TokenStorage` 구현
- `iosX64`: Intel Mac 시뮬레이터가 필요할 때
- Kotlin 2.4 + AGP 9 + Hilt 2.60: 별도 작업
- 기능 단위 모듈화: 공유 기능이 3개 이상이거나 담당자가 나뉠 때
- CI가 `main` 대상 PR에서만 실행되는 설정 확인
