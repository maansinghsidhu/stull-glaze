# StullGlaze — 陶瓷 UMF 与窑炉手记

**StullGlaze** (`com.northfield.stullglaze`) 是一款基于 Kotlin &amp; Jetpack Compose 构建的离线优先陶瓷化学计算器、交互式史托尔统一分子式图表绘图仪、可编辑氧化物数据库以及奥顿测温锥窑炉烧成记录仪。

## 核心功能
- **100% 离线配方转 UMF 引擎**：将可编辑原生原料之间的配方重量百分比转换为归一化摩尔当量 (`RO + R₂O = 1.00`)、`SiO₂ : Al₂O₃` 比例、`KNaO : RO` 助熔剂分配、Appen 热膨胀系数 (COE) 和烧失量 (LOI)。
- **交互式史托尔图 XY 画布**：在哑光、缎光、亮光、耐火和裂釉风险区进行缩放、平移和轻触交互，并配有实时的 `+5%` 原料向量箭头。
- **可编辑氧化物数据库**：针对本地长石和黏土替代品自定义二氧化硅、三氧化二铝、助熔剂和 LOI 百分比。
- **窑炉日志与安卓照片选择器**：记录多段奥顿测温锥烧成曲线，并在零存储权限下对比烧成试片。
- **工作室专业版 (Play Billing v8)**：解锁 Gemini 2.5 Flash 试片缺陷诊断、5步线性混合轨迹标绘、多设备 Cloud Firestore 数据库同步以及 PDF 釉料档案导出。

## 隐私与支持
- 零广告、零追踪器、零强制注册。
- 隐私政策：[PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
- 开发者：Northfield Software LTD · `support@northfieldsoftware.co.uk`
