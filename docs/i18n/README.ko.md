# Board2Code: 화이트보드 OCR

손으로 그린 화이트보드 순서도, ERD, 표 그리드를 분할 창 필드 클립보드에서 직접 검증된 **Mermaid.js**, **Markdown**, **RFC-4180 CSV**, **PlantUML**로 변환하세요.

## 주요 기능

- **4점 원근 투영 왜곡 보정기**: 마그네틱 코너 레티클 및 적응형 반사광 제거 픽셀 보정이 포함된 인터랙티브 Compose Canvas.
- **오프라인 우선 OCR 및 표 군집화**: 온디바이스 ML Kit 텍스트 블록 군집화, 그리드선 교차 감지, 강제 로그인 없는 결정론적 구문 검증.
- **분할 창 코드 및 시각적 편집기**: 실시간 구문 강조 기능이 있는 `JetBrains Mono` 편집기 및 인라인 노드/엣지 및 표 셀 빠른 편집기.
- **Pro AI 및 워크페이스 동기화**: Gemini 2.5 Flash 멀티모달 토폴로지 파서, 선택적 테넌트 범위 Google 로그인 + Cloud Firestore 동기화, 일괄 ZIP 내보내기, 렌더링된 아키텍처 검토 PDF 보고서.
- **네이티브 Android 통합**: 앱 바로 가기(`보드 스캔`, `표 스캔`), 빠른 설정 타일, 들어오는 이미지 공유 대상, Jetpack Glance 홈 화면 위젯.

## 빌드 및 검증

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## 개인정보 보호 및 지원

발행: **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). [PRIVACY_POLICY.md](PRIVACY_POLICY.md)를 참조하세요.
