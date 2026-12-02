# SilverCare · 安伴守护

面向老年人的轻量健康监护与家庭协作系统。Flutter 老人端 + 家庭端，FastAPI 后端，全部功能零成本落地。

## 功能特性

- 用药提醒：定时提醒、服药记录、漏服提醒
- 家庭协作：多家庭成员共享老人状态、消息同步
- 电子围栏：出入安全区域自动通知家人
- 摔倒 SOS：一键求助 + 异常姿态检测
- 多老人看板：一个界面照看多位老人
- 健康报告：日常健康数据汇总与趋势
- 认知游戏：简单的小游戏保持大脑活跃
- TTS 广播：语音播报提醒与通知
- AI 解读：本地 Ollama 生成健康建议，无需外部付费服务

## 技术栈

- 客户端：Flutter（老人端 / 家庭端）
- 后端：FastAPI
- AI：本地 Ollama（http://localhost:11434/api/generate）

## 目录结构

- `SilverCareAPI/` — FastAPI 后端
- `SilverCareAPP/` — Flutter 应用
- `design_drafts/` — 设计草稿
- `design_extracted/` — 提取的设计资源

## 本地运行

1. 后端：进入 `SilverCareAPI/`，安装依赖并启动 FastAPI 服务
2. 客户端：进入 `SilverCareAPP/`，`flutter pub get` 后运行
3. AI 解读（可选）：本地启动 Ollama，后端会代理调用

## 说明

本项目为毕业设计作品，所有功能均可离线/本地部署，不依赖付费第三方服务。
