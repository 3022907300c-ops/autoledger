# AutoLedger · 自动记账 App（Android 原生 MVP）

一个"用户同意后自动记录消费"的 Android 原型：**通知栏监听为主 + 短信读取为辅 + 手动记账兜底**。所有数据在设备本地解析与存储，不上传、不共享。

> 配套方案文档：`docs/技术方案设计.md`（含合规、政策、架构、数据流程）

---

## 一、功能

- **授权引导页**：应用内醒目披露 → 用户同意 → 再请求系统权限；拒绝不阻断使用。
- **通知监听**：捕获微信/支付宝/银行等支付通知，自动解析金额/商户/收支并入账。
- **短信读取**：解析银行交易短信（白名单发件人），作为通知被屏蔽时的兜底。
- **智能解析**：金额提取（¥/元/千分位）、收支判断、验证码与营销过滤、自动分类。
- **跨源去重**：同一笔消费同时触发通知+短信时，按 `金额+商户+时间窗` 去重。
- **流水账 / 统计 / 设置**：月度收支、分类占比图表、权限状态、一键清除数据。
- **手动记账**：始终可用，可填充示例数据无权限预览界面。

---

## 二、技术栈

- Kotlin 2.0.21 + Jetpack Compose（Material 3）
- Room 2.6.1（本地数据库）+ Kotlin Coroutines / Flow
- NotificationListenerService + BroadcastReceiver(RECEIVE_SMS)
- AGP 8.6.1，compileSdk 35，minSdk 26

---

## 三、把 App 装到手机上（从零开始）

> 当前交付的是源码，不能直接安装。需要先编译成 `app-debug.apk`，再传到手机安装。两条路任选其一：

### 路线 1：云编译（本机无需装任何环境，最省事）
适合没有 Android Studio 的电脑。
1. 在 GitHub 新建一个仓库，把整个 `AutoLedger` 文件夹上传上去。
2. 进入仓库 → **Actions** 标签 → 左侧选 **Build Android APK** → 点 **Run workflow**。
3. 等待运行完成（首次约 5–10 分钟），在本次运行的页面底部 **Artifacts** 处下载 `AutoLedger-debug-apk`（需登录 GitHub，用浏览器或 `gh run download` 均可）。
4. 解压得到 `app-debug.apk`，传到手机安装（见下方"安装到手机"）。
> 已内置工作流文件：`.github/workflows/build-apk.yml`。

### 路线 2：本机 Android Studio 编译
1. 安装 [Android Studio](https://developer.android.com/studio)（自带 JDK 和 SDK，无需单独装）。
2. `File → Open` 选择 `AutoLedger` 目录，等待 Gradle 同步完成。
3. 手机开启"开发者选项 → USB 调试"，用数据线连接电脑。
4. 点顶部 ▶ 运行按钮，App 会自动安装到手机；或菜单 `Build → Build Bundle(s)/APK(s) → Build APK(s)` 生成 APK。

### 安装到手机（拿到 APK 后）
1. 把 `app-debug.apk` 传到手机（数据线 / 微信文件传输助手 / QQ / 网盘均可）。
2. 在手机上点开该文件，系统会提示"未知来源应用"——选择**允许/仍要安装**（debug 包未签名上架，属正常提示）。
3. 安装完成后打开 App，先看到隐私披露页 → 点同意 → 按需开启支付通知、短信权限。
4. 在"明细"页点右下角"+"可手动记一笔；无权限时可先点"填充示例数据预览"看效果。

### 让"自动记账"真正生效（重要）
- **通知监听**：安装后需到 系统设置 → 通知 → 通知使用权 → 找到"自动记账"并打开。
- **短信权限**：首次进入时弹窗允许；若误点拒绝，到 系统设置 → 应用 → 权限 → 短信 中手动允许。
- **白名单需按实际修改**：`LedgerNotificationListenerService.kt` 中的 `watchedPackages` 与 `LedgerSmsReceiver.kt` 中的 `trustedSenders` 目前是示例值，要改成你手机里实际的银行/支付 App 包名与短信号码，否则抓不到对应通知。
- **现实限制**：Android 15+ 会隐藏含金额/验证码的敏感通知；侧载的 debug 包可能被 Play Protect 提示风险（选择"仍要安装"即可用于本地测试）。

### 补充：命令行编译与测试（需本机已装环境）
直接运行 App 到真机/模拟器（Android Studio 图形界面，步骤同路线 2）：
1. 打开 Android Studio（Hedgehog 2023.1 或更新版本）。
2. `File → Open` 选择本目录 `AutoLedger`。
3. 首次打开会自动下载 Gradle 与依赖，等待同步完成。
4. 用真机或模拟器运行 `app` 配置。
5. 首次进入显示披露页 → 同意 → 按需开启权限 → 进入记账本。
6. 无权限时，在"明细"页点"填充示例数据预览"查看界面效果。

### 方式 B：命令行（需本机已装 Android SDK）
```bash
# 设置 ANDROID_HOME 指向你的 SDK 目录后
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

### 运行单元测试（解析引擎）
```bash
./gradlew testDebugUnitTest
```

---

## 四、权限与合规说明（重要）

| 权限 | 用途 | 申请时机 |
|---|---|---|
| 通知使用权 | 读取支付通知 | 用户点"开启"后跳转系统设置 |
| RECEIVE_SMS / READ_SMS | 读取银行交易短信 | 运行时请求，用户可选择拒绝 |
| POST_NOTIFICATIONS | 记账成功提示 | Android 13+ 运行时请求 |

**绝不申请**：`SEND_SMS`、`WRITE_SMS`、无障碍服务、通讯录/位置/相册权限。

**上架 Google Play 前必须**：
1. 在 Play Console 提交 **Permissions Declaration Form**，功能描述为"基于银行/支付短信与支付通知的自动记账与预算管理"，论证无替代方案。
2. 商店说明醒目描述核心功能；声明不用于广告、不外泄非金融短信。
3. 准备约 60 秒演示视频（披露→授权→入账→撤销权限后仍可用）。
4. 短信权限为人工逐案审核的临时例外，可能变动——建议把短信能力做成可远程关闭的开关。

**分发**：声明了敏感权限的 APK 从侧载渠道安装会被 Play Protect 增强型欺诈防护拦截，请以 Google Play / 企业 EMM 渠道分发；国内需逐家过 OEM 商店审核。

**Android 15+ 注意**：系统会隐去含验证码/金额的敏感通知内容，通知路径会漏记——此时靠短信路径与手动补录兜底。详见 `docs/技术方案设计.md`。

---

## 五、目录结构

```
AutoLedger/
├── docs/技术方案设计.md              # 完整技术方案
├── build.gradle.kts / settings.gradle.kts / gradle.properties
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/autoledger/app/
│       │   ├── MainActivity.kt
│       │   ├── AppContainer.kt          # 手动依赖注入
│       │   ├── data/                    # Room 实体/DAO/数据库/Repository
│       │   ├── model/ParsedTransaction.kt
│       │   ├── parser/                  # 纯函数解析引擎（可单测）
│       │   │   ├── TransactionParser.kt
│       │   │   └── CategoryMapper.kt
│       │   ├── service/                 # 通知监听 + 短信接收
│       │   ├── util/Permissions.kt
│       │   └── ui/                      # Compose 界面
│       └── res/                         # 主题/图标/字符串
└── README.md
```

---

## 六、已知限制

- 银行 App 白名单、短信发件人白名单为示例值，上线前需按目标市场实际维护。
- 解析规则覆盖常见模板，长尾模板需在 `TransactionParser` 中补充正则并用真实样本回归测试。
- 本 MVP 为原型验证用途，数据库未加密；正式版建议接入 SQLCipher + Android Keystore。
