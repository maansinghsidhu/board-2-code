# 隐私政策 — Board2Code

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** maanindersinghsidhu@gmail.com

## 1. 本地优先处理
Board2Code 在您的设备上本地处理白板照片、透视矫正、去反光、表格聚类以及 Mermaid/Markdown/CSV 代码生成。核心扫描和本地 Room 归档功能无需账号，也不会向外部服务器发送任何数据。

## 2. 相机与照片访问
相机权限（`android.permission.CAMERA`）仅在您明确选择拍摄白板照片时使用。除非您主动导出或同步，否则从相册导入的图片将保留在本地应用缓存/存储中。

## 3. 可选的 Pro AI 与云端同步
如果您解锁了 Board2Code Pro 并选择运行**AI 拓扑**或**云端同步**：
- **Firebase AI Logic (Gemini 2.5 Flash)：** 仅发送您提交用于拓扑提取的矫正后白板图片。
- **可选的 Google 登录与 Cloud Firestore：** 使用租户隔离验证（`board-2-code-3yq5p`）将您的同步白板存储在私有用户记录（`/users/{uid}/...`）下。您可以随时退出登录或离线使用应用。

## 4. 订阅与计费
应用内订阅（`board2code_pro_monthly`、`board2code_pro_yearly`）和永久买断（`board2code_pro_lifetime`）专由 Google Play 计费处理。Northfield Software LTD 不会收集或存储支付卡明细。

## 5. 数据删除与联系方式
您随时可以在“已保存的白板归档”中删除本地白板，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端账号/数据。
