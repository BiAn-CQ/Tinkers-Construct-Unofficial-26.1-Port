# Tinkers' Construct Unofficial 26.1 Port

Tinkers' Construct 的 Minecraft 26.1 / NeoForge 非官方移植版，依赖
[Mantle Unofficial 26.1 Port](https://github.com/BiAn-CQ/Mantle-Unofficial-26.1-Port)。

## 运行环境

- Minecraft `26.1.2`
- NeoForge `26.1.2.95` 或更高的 26.1.2 兼容版本
- Java `25`
- Mantle `1.12.19` 或更高版本
- JEI `29.43.0.107` 或更高版本（可选）

安装上述 JEI 时，NeoForge 至少需要 `26.1.2.99`。

## 构建与测试

构建前将`Mantle-26.1.2-1.12.19.jar`和`JsonThings-26.1.2-0.18.5.jar`放入 `libs/`。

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
