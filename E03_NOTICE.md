# DiPlay-CN for Lynk & Co E03 (Open-Source Build)

本仓库基于以下 GPL-3.0 开源项目整合构建，用于领克 E03 车机 CarPlay 适配与 GitHub Actions 云编译：

- 上游主程序：[DiPlay](https://github.com/shihabal3amri/DiPlay) / [DiPlay-CN](https://github.com/serein-morii/DiPlay-CN)（`v0.2.23-cn.1`，GPL-3.0）
- 领克 E03 适配层（`com.e03.bridge`）：移植自 [Carplay-for-LynkCo-E03](https://github.com/stellarding/Carplay-for-LynkCo-E03)（GPL-3.0），包含：
  - `DimBridge`：领克 E03 仪表盘 DIM 导航/媒体投屏、亿咖通方向盘按键接管、蓝牙音频释放、自动无线重连；
  - `ReviveJobService`：开机自启与后台保活调度。
- 构建方式：通过 GitHub Actions `.github/workflows/build-e03.yml` 自动拉取官方公开运行资产并编译签名产出 `DiPlay-CN-E03.apk`，仓库本身不包含任何凭证或 MFi 私有材料。
