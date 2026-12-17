# 计算器 (iOS)

原生 SwiftUI 计算器，iOS 17+。

## 功能
加减乘除、连续运算、重复按 `=`、正负号、百分比、小数、AC/C 切换、除零报错、选中运算符高亮、VoiceOver 标签。

## 结构
- `Calculator/CalculatorEngine.swift` 纯逻辑（可单测）
- `Calculator/ContentView.swift` 界面
- `CalculatorTests/` 单元测试
- `project.yml` XcodeGen 配置

## 构建（需要 macOS + Xcode）
```bash
brew install xcodegen
xcodegen generate
open Calculator.xcodeproj
```

## 导出 IPA
`.github/workflows/build.yml` 会在 macOS runner 上跑测试并产出**未签名** ipa。
安装到真机需用自己的 Apple 开发者证书重签（如 Sideloadly / AltStore），或在 Xcode 里 Archive。
