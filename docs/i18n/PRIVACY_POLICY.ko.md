# 개인정보 처리방침 — StullGlaze

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**연락처:** support@northfieldsoftware.co.uk

## 1. 로컬 우선 스튜디오 데이터
StullGlaze는 100% 오프라인으로 작동합니다. 유약 레시피, 사용자 정의 산화물 원료, 가마 소성 로그, 테스트 타일 사진 참조는 기기 내 로컬 저장소(Room 및 DataStore)에 안전하게 보관됩니다. 선택된 테스트 타일 사진은 Android의 권한이 필요 없는 포토 피커를 사용합니다.

## 2. 선택적 클라우드 동기화 및 Google 로그인
(스튜디오 설정 내에서) Google 로그인을 선택하면, Firebase 인증 ID가 전용 `stull-glaze-qsq93` 테넌트로 범위가 지정되며 `stull-glaze` Cloud Firestore 데이터베이스 내의 개인 `/users/{uid}` 레코드에만 엄격하게 동기화됩니다. 언제든지 로그아웃하거나 데이터를 내보낼 수 있습니다.

## 3. 선택적 AI 결함 검사
스튜디오 프로 사용자가 Firebase AI Logic을 통해 Gemini 2.5 Flash 테스트 타일 분석을 요청하는 경우, 해당 분석을 위해 선택된 테스트 타일 이미지와 유약 UMF 요약본만 전송됩니다. 백그라운드 텔레메트리, 광고 SDK 또는 제3자 추적기는 포함되지 않습니다.

## 4. 구매
앱 내 구독 및 평생 이용권은 Google Play Billing (`com.northfield.stullglaze`)을 통해 안전하게 처리됩니다. Northfield Software LTD는 결제 카드 번호를 저장하지 않습니다.
