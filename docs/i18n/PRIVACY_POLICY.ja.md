# プライバシーポリシー — Board2Code

**発効日：** 2026年12月27日  
**開発者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**お問い合わせ：** maanindersinghsidhu@gmail.com

## 1. ローカルファースト処理
Board2Codeは、ホワイトボードの写真、パースペクティブ補正、映り込み除去、テーブルクラスタリング、Mermaid/Markdown/CSVコード生成をデバイス上でローカルに処理します。コアスキャンおよびローカルRoomアーカイブ機能にはアカウントは不要であり、外部サーバーへデータを送信しません。

## 2. カメラと写真へのアクセス
カメラ権限（`android.permission.CAMERA`）は、ホワイトボードの写真を明示的に撮影することを選択した場合にのみ使用されます。ギャラリーからインポートされた画像は、明示的にエクスポートまたは同期しない限り、ローカルアプリケーションのキャッシュ/ストレージにとどまります。

## 3. オプショナルなPro AIとクラウド同期
Board2Code Proをアンロックし、**AIトポロジ**または**クラウド同期**を実行することを選択した場合：
- **Firebase AI Logic (Gemini 2.5 Flash)：** トポロジ抽出のために送信した補正済みホワイトボード画像のみを送信します。
- **オプショナルなGoogleサインイン & Cloud Firestore：** テナント分離された認証（`board-2-code-3yq5p`）を使用して、同期されたボードをプライベートユーザーレコード（`/users/{uid}/...`）の下に保存します。いつでもサインアウトしたり、オフラインでアプリを使用したりできます。

## 4. サブスクリプションと請求
アプリ内サブスクリプション（`board2code_pro_monthly`、`board2code_pro_yearly`）および買い切り（`board2code_pro_lifetime`）は、Google Play Billingによって排他的に処理されます。Northfield Software LTDは、支払いカードの詳細を収集または保存しません。

## 5. データ削除と連絡先
保存されたボードアーカイブからいつでもローカルボードを削除できます。また、クラウドアカウント/データの削除をリクエストするには `maanindersinghsidhu@gmail.com` までメールでお問い合わせください。
