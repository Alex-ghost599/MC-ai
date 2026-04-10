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

当前后端默认按阿里云 DashScope 的 OpenAI-compatible 端点设计，但实现本身不绑定特定提供商，只要接口兼容 `POST /v1/chat/completions` 即可。

## 构建要求

- Java `17`
- Forge `47.4.13`
- Minecraft `1.20.1`

本仓库使用 Gradle Wrapper，推荐命令：

```bash
./gradlew build
./gradlew test
./gradlew runClient
```

## 安装方式

1. 执行 `./gradlew build`
2. 取出 `build/libs/mcaia-<version>.jar`
3. 放入目标实例的 `mods/` 目录
4. 启动 Forge `1.20.1 / 47.4.13`

## 配置方式

首次启动后，Forge 会生成：

```text
.minecraft/config/mcaia-client.toml
```

关键字段：

- `enabled`
- `baseUrl`
- `model`
- `connectTimeoutMs`
- `requestTimeoutMs`
- `temperature`
- `maxTokens`
- `debug`
- `allowConcurrentRequest`
- `apiKey`
- `systemPrompt`

密钥读取优先级：

1. 环境变量 `MCAIA_API_KEY`
2. 本地 `mcaia-client.toml` 中的 `apiKey`

## 命令

- `/ai <问题>`：发起 AI 提问
- `/ai_about`：查看当前配置摘要
- `/ai_debug`：查看当前采集到的上下文和 prompt 预览

安全约束：

- 本仓库是公开仓库
- 任何 API Key、Token、`.minecraft/config` 中的真实敏感配置都不得提交
- 本地开发通过环境变量 `MCAIA_API_KEY` 或本地客户端配置提供密钥

后续开发遵循：

- `main` 作为发布分支
- `develop` 作为长期集成分支
- 功能开发使用短分支并通过 PR 合入 `develop`
