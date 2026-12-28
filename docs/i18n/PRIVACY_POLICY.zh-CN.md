# 隐私政策 — StullGlaze

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** support@northfieldsoftware.co.uk

## 1. 本地优先的工作室数据
StullGlaze 100% 离线运行。您的釉料配方、自定义氧化物原料、窑炉烧成日志以及测试试片照片引用均保存在设备本地存储（Room &amp; DataStore）中。选定的测试试片照片使用安卓系统零权限的照片选择器（Photo Picker）。

## 2. 可选的云端同步与谷歌登录
如果您选择通过谷歌账号登录（可在工作室设置中操作），您的 Firebase 认证身份将限定在专用的 `stull-glaze-qsq93` 租户中，并严格同步至 `stull-glaze` Cloud Firestore 数据库中的私有 `/users/{uid}` 记录。您可随时退出登录或导出您的数据。

## 3. 可选的 AI 缺陷检测
当工作室专业版用户通过 Firebase AI Logic 请求 Gemini 2.5 Flash 测试试片分析时，仅会发送所选的测试试片图像和釉料 UMF 摘要用于该项分析。不包含任何后台遥测、广告 SDK 或第三方追踪器。

## 4. 购买
应用内订阅和永久买断由 Google Play 结算 (`com.northfield.stullglaze`) 安全处理。Northfield Software LTD 不存储任何支付卡号。
