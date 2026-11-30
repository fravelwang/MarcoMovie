# Marco Movie Android 电视 / 盒子 0.6.5

发布日期：2026-11-30。应用版本 `0.6.5`（版本代码 `102`）；最低 Android 6 / API 23。本次更新补齐阿里云盘原生浏览与多盘选择，修正阿里分享目录漏集与转存账号头，并修复搜索合并卡点到目录卡时空页的问题。

## 本次更新

- **阿里云盘原生浏览与播放（`AliDriveClient` / `NetdiskScreen`）**：
  - 网盘中心「阿里」不再只显示登录状态：已登录后可列自己的盘、进目录、点视频播直链；
  - 同一账号下可能有多个 drive，token 的 `default_drive_id` 可能是空的 backup 盘；现在会列账号全部盘，当前盘为空时选 `Default` / `resource` 里已用空间最大的一个并写回 `ali.json`。实测账号的「来自分享」目录在 resource 盘，旧版读的是空 backup 盘；
  - `AliLogin.session()` 优先复用未过期的已存 `access_token`，不再每次进程启动都强制刷新；auth 域名瞬断不会把可用会话误判成登录失败。
- **阿里分享目录与转存（`AliShareProvider` / `AliShareResolver`）**：
  - 分享目录遍历改成单目录/单页失败只跳过这一支，兄弟目录继续；限速、超时、连接重置按 250ms/500ms 退避重试 3 次，限速另用 800ms/1600ms。修掉「一个子目录失败导致整棵子树丢集、线路缓存 10 分钟」的问题；
  - 转存 `/adrive/v2/batch` 同时带账号 `Authorization` 与 `x-share-token`。旧版只带 share token，服务端 401 被翻成「登录已失效」，分享文件无法转存。
- **搜索合并卡点到目录卡（`SourceLedger` / `MainActivity` / `GlobalSearchScreen`）**：
  - 搜索合并卡默认来源如果是 `folder` / `action` / `msearch:` 这类非详情 listing，默认站解析会跳过它，改选第一个真详情站；
  - 所有来源都是目录/动作卡时，`openTitle` 改走同名匹配页，不再打开「第 1 页 · 这一页没有影片」；
  - 单来源筛选后的卡也走同一标题解析入口。

## 验证范围与构建记录

- **全量构建**：`bash 14-master/agent-use/tmp/20261124/build-tv.sh` → `EXIT=0`；`git_dirty: false`；精确构建提交 `f049e3274ccddbbeb588969aef8a60f05174a4aa`（`release(tv): 0.6.5`）；`signature_verified=true`、`zipalign_verified=true`。
- **盒子实测（`192.168.3.126:5555`，Android 11 / API 30）**：
  - 阿里网盘：`AliLogin: drive switch: 90248437 -> 788864763 used=26074955153`，根目录出现「来自分享」，进入后 2 个文件夹；
  - 阿里分享目录：公开分享 `https://www.alipan.com/s/QxY7q48shFt`，`AliShareProvider.lines` 连续 3 次 15/15，`failed=0`；限速触发时重试成功；
  - 阿里分享转存：公开分享 `https://www.alipan.com/s/niDFDxBn89V` 的 11MB epub，`AliShareResolver.resolve` 返回直链，`media=206 type=application/oct-stream`；测试目录已删除，根目录与回收站回到 `items: []`；
  - 搜索：搜「欢迎来龙餐馆」，搜索结束 `全部 539`、87 个来源处理完、43 个有结果；第一张合并卡「木偶4K · 12 源」点开为正常详情页，显示 `来自 23 个站点`、2026 / 140 分钟 / 4K / WEB-DL / DTS 5.1 / HEVC、豆瓣 8.7；
  - 版本：`dumpsys package` 显示 `versionName=0.6.5`、`versionCode=102`。
- **未覆盖**：真实视频分享完整「转存 → 播放器出画面」、4K / 长视频 / 拖动进度、其余 25 个 `pk:` 首来源候选逐部点击、`access_token` 到期刷新路径。构建记录仍标 `device_install_tested: false`、`device_playback_tested: false`；本次已做盒子安装、版本、阿里目录与搜索详情验证，未做全量播放验收。

## 安装与校验

- **正式包名**：`com.pilipala.marcomovie`（TV edition，`minSdk 23` / `targetSdk 28`）。
- **TV APK**：`MarcoMovie-0.6.5-android-tv.apk`（`57510086` B）— `956d8591e3e53c6b098567f0ed9f959ec857010f38e9edcb43ab8f0db59f5292`。
- **签名证书 SHA-256**：`128de37b2bb0ef6106cf5317bd40a737bc5809f2c728ed1343cc7dcab9d40451`（本地开发签名；覆盖安装保留配置、收藏与观看记录）。
- **精确构建提交**：`f049e3274ccddbbeb588969aef8a60f05174a4aa`。
- **跨端隔离**：本次仅独立发布 Android 电视/盒子 `0.6.5`；Android 手机/平板、Android Lite、Windows、macOS、iOS/iPadOS、Apple TV 与 HarmonyOS NEXT 版本不变。
