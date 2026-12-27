# 개인정보 처리방침 — Board2Code

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**문의:** maanindersinghsidhu@gmail.com

## 1. 로컬 우선 처리
Board2Code는 화이트보드 사진, 원근 왜곡 보정, 반사광 제거, 표 군집화, Mermaid/Markdown/CSV 코드 생성을 기기에서 로컬로 처리합니다. 핵심 스캔 및 로컬 Room 아카이브 기능은 계정이 필요 없으며 외부 서버로 데이터를 전송하지 않습니다.

## 2. 카메라 및 사진 접근
카메라 권한(`android.permission.CAMERA`)은 화이트보드 사진을 명시적으로 촬영하기로 선택한 경우에만 사용됩니다. 갤러리에서 가져온 이미지는 명시적으로 내보내거나 동기화하지 않는 한 로컬 애플리케이션 캐시/저장소에 유지됩니다.

## 3. 선택적 Pro AI 및 클라우드 동기화
Board2Code Pro를 잠금 해제하고 **AI 토폴로지** 또는 **클라우드 동기화**를 실행하기로 선택한 경우:
- **Firebase AI Logic (Gemini 2.5 Flash):** 토폴로지 추출을 위해 제출한 보정된 화이트보드 이미지 만 전송합니다.
- **선택적 Google 로그인 및 Cloud Firestore:** 테넌트 격리된 인증(`board-2-code-3yq5p`)을 사용하여 비공개 사용자 레코드(`/users/{uid}/...`) 아래에 동기화된 보드를 저장합니다. 언제든지 로그아웃하거나 오프라인에서 앱을 사용할 수 있습니다.

## 4. 구독 및 결제
인앱 구독(`board2code_pro_monthly`, `board2code_pro_yearly`) 및 평생 소장(`board2code_pro_lifetime`)은 Google Play Billing을 통해서만독점 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 5. 데이터 삭제 및 연락처
저장된 보드 아카이브에서 언제든지 로컬 보드를 삭제하거나 `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 계정/데이터 삭제를 요청할 수 있습니다.
