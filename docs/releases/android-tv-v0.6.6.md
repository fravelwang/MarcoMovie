# Marco Movie Android 电视 / 盒子 0.6.6

发布日期：2026-12-02。应用版本 `0.6.6`（版本代码 `103`）；最低 Android 6 / API 23。本次为详情页兜底的标题校验修复，避免把另一部作品的分享线路并进当前详情。

## 本次更新

- **详情页兜底按标题校验来源页（`NetdiskShareLines` / `TvDetailHost`）**：
  - 页面兜底取回站点页后，比较页面 `<title>` / `og:title` 与请求标题；去掉站点后缀、空白与标点后互不包含时，不合并该页面的分享线路，只记一行 `page title mismatch` 日志；
  - 分享线路缓存键加入标题，避免同一页面在不同标题下复用错误结果；
  - 正常页面、分类页、网盘中心与既有播放链路不变。

## 验证范围与构建记录

- **全量构建**：`bash 14-master/agent-use/tmp/20261124/build-tv.sh` → `EXIT=0`；`git_dirty: false`；精确构建提交 `e3c549032a3fbed14ba265f57486ae536b34e5ae`（`release(tv): 0.6.6`）；`signature_verified=true`、`zipalign_verified=true`。
- **盒子实测（`192.168.3.126:5555`，Android 11 / API 30）**：
  - `dumpsys package` 显示 `versionName=0.6.6`、`versionCode=103`；
  - 对触发问题的详情页与一个正常详情页做标题比对：页面标题不一致时返回空线路，页面标题一致时保持原并线行为；
  - 应用日志可见 `page title mismatch` 守卫记录。
- **未覆盖**：来源自身返回的线路是否也错仍需按来源单独校验；本次只验证页面兜底标题守卫，未逐部回归所有标题。`device_install_tested: false`、`device_playback_tested: false`。

## 安装与校验

- **正式包名**：`com.pilipala.marcomovie`（TV edition，`minSdk 23` / `targetSdk 28`）。
- **TV APK**：`MarcoMovie-0.6.6-android-tv.apk`（`57514182` B）— `00faf2c91105010197f97b2d7fda6cbce38319a8e9ec3a69d33186410583db4a`。
- **签名证书 SHA-256**：`128de37b2bb0ef6106cf5317bd40a737bc5809f2c728ed1343cc7dcab9d40451`（本地开发签名；覆盖安装保留配置、收藏与观看记录）。
- **精确构建提交**：`e3c549032a3fbed14ba265f57486ae536b34e5ae`。
- **跨端隔离**：本次仅独立发布 Android 电视/盒子 `0.6.6`；Android 手机/平板、Android Lite、Windows、macOS、iOS/iPadOS、Apple TV 与 HarmonyOS NEXT 版本不变。
