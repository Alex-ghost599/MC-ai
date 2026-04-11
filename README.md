# MC AI

`MC AI` 是一个面向 Minecraft 整合包游玩场景的客户端 AI 辅助 Mod。

当前目标版本：

- Minecraft `1.20.1`
- Forge `47.4.13`
- Java `17`

当前能力：

- 提供 `/ai <question>`、`/ai_about`、`/ai_debug`
- 调用 OpenAI-compatible Chat Completions 接口
- 在聊天栏输出简短、可执行的建议
- 在 Mods -> MC AI -> `Config` 中提供游戏内配置界面
- 支持 provider 预设、自定义端点、采样参数、上下文采集开关、tool 相关开关
- 支持连接 / 鉴权 / 模型 / tool 能力探测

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

首次启动后，Forge 会生成并维护：

```text
.minecraft/config/mcaia-client.toml
```

除了直接编辑 TOML，也可以在游戏内通过：

```text
Mods -> MC AI -> Config
```

进入配置界面。

主要配置项：

- `enabled`
- `providerPreset`
- `baseUrl`
- `model`
- `connectTimeoutMs`
- `requestTimeoutMs`
- `temperature`
- `maxTokens`
- `topP`
- `presencePenalty`
- `frequencyPenalty`
- `seed`
- `debug`
- `allowConcurrentRequest`
- `apiKey`
- `systemPrompt`
- `toolsEnabled`
- `toolChoiceMode`
- `includePlayerIdentity`
- `includeDimension`
- `includePosition`
- `includeVitals`
- `includeEquipment`
- `includeTarget`
- `contextMaxChars`

内置 provider 预设：

- `ALIYUN_CODING`
- `OPENAI`
- `OPENROUTER`
- `OLLAMA`
- `CUSTOM`

密钥读取优先级：

1. 环境变量 `MCAIA_API_KEY`
2. 本地 `mcaia-client.toml` 中的 `apiKey`

说明：

- 游戏内界面允许编辑并保存本地 key，但默认掩码显示
- 如果检测到 `MCAIA_API_KEY`，运行时和验证流程都会优先使用环境变量中的 key

## 配置验证

配置界面的 `验证连接` 会按当前表单值执行：

1. 本地参数合法性检查
2. `GET /models` 读取模型列表
3. `POST /chat/completions` 最小 completion 探测
4. `tools` / `tool_choice` 能力探测

验证失败不会阻止你保存本地配置，但界面会明确标记当前状态。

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
