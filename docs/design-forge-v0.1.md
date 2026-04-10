# MC AI Forge V0.1 设计说明

## 正式基线

- Minecraft `1.20.1`
- Forge `47.4.13`
- Java `17`
- 纯客户端 Mod

## V0.1 范围

- `/ai <question>` 触发 AI 请求
- `/ai_about` 显示配置摘要
- `/ai_debug` 输出当前上下文与 prompt 预览
- OpenAI-compatible `POST /v1/chat/completions`
- 聊天栏回显
- 基础异常处理与并发控制

## 架构

1. `command/`
   负责客户端命令注册与入口分发。
2. `config/`
   负责 Forge CLIENT 配置、默认值和密钥优先级。
3. `context/`
   负责采集玩家最小上下文。
4. `prompt/`
   负责构建 system/user message。
5. `service/`
   负责 HTTP 调用、响应解析、并发控制。
6. `ui/`
   负责聊天回显和错误提示。

## 安全约束

- 仓库内不提交任何真实密钥。
- 运行时优先读取 `MCAIA_API_KEY`。
- `apiKey` 仅允许存在于本地 `.minecraft/config/mcaia-client.toml`。
