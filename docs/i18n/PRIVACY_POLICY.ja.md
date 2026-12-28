# プライバシーポリシー — StullGlaze

**発効日：** 2026年12月28日  
**開発者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**連絡先：** support@northfieldsoftware.co.uk

## 1. ローカルファーストのスタジオデータ
StullGlazeは100%オフラインで動作します。釉薬のレシピ、カスタム酸化物原料、窯の焼成ログ、テストタイルの写真参照は、すべてデバイス上のローカルストレージ（Room & DataStore）に保存されます。選択されたテストタイルの写真は、Androidの権限不要なフォトピッカーを使用します。

## 2. オプションのクラウド同期とGoogleサインイン
（スタジオ設定内で）Googleサインインを選択した場合、Firebase認証のIDは専用の `stull-glaze-qsq93` テナントにスコープされ、`stull-glaze` Cloud Firestoreデータベース内の個人の `/users/{uid}` レコードにのみ厳格に同期されます。いつでもサインアウトしたり、データをエクスポートしたりできます。

## 3. オプションのAI欠陥診断
スタジオプロユーザーがFirebase AI Logicを介してGemini 2.5 Flashテストタイル分析をリクエストした場合、その分析のために選択されたテストタイル画像と釉薬UMFの概要のみが送信されます。バックグラウンドのテレメトリー、広告SDK、サードパーティ製トラッカーは一切含まれていません。

## 4. 購入
アプリ内サブスクリプションおよび買い切り版は、Google Play Billing (`com.northfield.stullglaze`) によって安全に処理されます。Northfield Software LTDは支払いカード情報を保存しません。
