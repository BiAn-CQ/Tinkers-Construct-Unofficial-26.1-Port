# Tinkers' Construct Unofficial 26.2 Port

Tinkers' Construct 的 Minecraft 26.2 / NeoForge 非官方移植版，依赖
[Mantle Unofficial 26.1 Port](https://github.com/BiAn-CQ/Mantle-Unofficial-26.1-Port)。

## 运行环境

- Minecraft `26.2`
- NeoForge `26.2.0.95`
- Java `25`
- Mantle `1.12.19` 或更高版本
- JEI `30.48.0.244` 或更高版本（可选）


## 构建与测试

使用 Java 25，将对应游戏版本的 `Mantle-26.2-1.12.19.jar` 放到 `libs/`，也可用 `-Pmantle_jar=<jar>` 指定路径。
编译 Json Things 集成还需添加 `libs/JsonThings-26.2-0.19.0.jar`，也可用 `-Pjsonthings_jar=<jar>` 指定。

联机时，客户端和服务端需同时使用同版匹配的 Mantle 和匠魂测试构建。

Windows：

```powershell
.\gradlew.bat clean test build
.\gradlew.bat runGameTestServer
```

Linux/macOS：

```bash
./gradlew clean test build
./gradlew runGameTestServer
```
## 上游与问题反馈

本项目基于 [SlimeKnights/TinkersConstruct](https://github.com/SlimeKnights/TinkersConstruct)和[zhuchuovo/TinkersConstruct-1.21.1](https://github.com/zhuchuovo/TinkersConstruct-1.21.1)
移植，不是 SlimeKnights 官方发布。请不要将本移植版的问题提交到上游仓库。

反馈问题时请附上 Minecraft、NeoForge、Mantle 和本模组的版本，以及复现步骤、
相关日志和截图。

## 许可证

Tinkers' Construct 及本移植版修改继续使用 [MIT License](LICENSE)。原项目版权归
SlimeKnights 及其贡献者所有。
