# MC AI

`MC AI` 是一个面向 Minecraft 整合包游玩场景的客户端 AI 辅助 Mod。

当前目标版本：

- Minecraft `1.20.1`
- Forge `47.4.13`
- Java `17`

第一版目标：

- 提供 `/ai <question>`、`/ai_about`、`/ai_debug`
- 调用 OpenAI-compatible Chat Completions 接口
- 在聊天栏输出简短、可执行的建议

安全约束：

- 本仓库是公开仓库
- 任何 API Key、Token、`.minecraft/config` 中的真实敏感配置都不得提交
- 本地开发通过环境变量 `MCAIA_API_KEY` 或本地客户端配置提供密钥

后续开发遵循：

- `main` 作为发布分支
- `develop` 作为长期集成分支
- 功能开发使用短分支并通过 PR 合入 `develop`
