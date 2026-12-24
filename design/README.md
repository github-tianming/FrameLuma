# 构影 GOUYING · 设计资产

品牌：**构影 / GOUYING**；口号：「构图有章，光影有法」。视觉概念「框（取景框 + 三分网格）× 光（落在三分交点的琥珀光点 + 一束斜光）」——把"主体放三分点、光落在主体上"画进 Logo；图形语言与 AI 相机取景层的"三分点目标框 + 主光虚线"同源。

## 色彩与字体令牌

| 令牌 | 值 | 用途 |
| --- | --- | --- |
| ink | `#0E1014` | 背景 / 应用图标底 |
| surface | `#171A21` | 卡片 / 面板 |
| line | `#262B36` | 描边 / 分隔 |
| paper | `#F5F0E6` | 主文字 / 图形线条 |
| muted / dim | `#9AA1AF` / `#6B7280` | 次要文字 |
| light | `#FFB454 → #F28C28` | 学习 / 重点 / 主光示意 |
| guide | `#58C4C0` | 指导 / 构图箭头 / 可交互 |
| warn | `#FF6B5E` | 逆光告警 / 风险 |
| ok | `#6FCF97` | 达标 / 可以拍 |

字体栈：`Microsoft YaHei / PingFang SC / Noto Sans SC`（中文），英文 "GOUYING" 宽字距小号。不采用一加红或哈苏红标元素。

## 资产清单

| 文件 | 规格 | 说明 |
| --- | --- | --- |
| `brand/gouying-app-icon.svg` | 矢量 | 应用图标源文件（圆角方形底 + 取景框 + 三分网格 + 琥珀光点 + 青色对焦角标） |
| `brand/gouying-app-icon-1024.png` | 1024×1024 | 应用图标母版（上架 / 自适应图标前景参考） |
| `brand/gouying-app-icon-512.png` | 512×512 | 应用图标 512 版 |
| `brand/gouying-logo.svg` / `.png` | 1200×440 | 主标志：图形 + 「构影」+ GOUYING + 口号 + 「手机摄影 · AI 相机指导」 |
| `brand/gouying-logo-monochrome.svg` / `.png` | 1200×440 | 单色白版（透明底），用于深色图 / 水印 |
| `poster/gouying-poster.svg` / `.png` | 1080×1920 | 主海报：主标题「别再一键出图了」/「从 AUTO 到老法师，只差一个『构影』」，四功能、三分屏白平衡示例、手机取景示意、三步闭环、底部事实条 |
| `mockups/gouying-screens.html` / `.png` | 1800×1096 | 四个关键界面高保真稿：01 首页学习路径 / 02 三分屏实验台·白平衡 / 03 AI 相机实时指导层 / 04 练习点评·AI 老法师（390×844 基准，深色优先） |

## 重新生成 PNG

PNG 由 Chrome 无头渲染 SVG/HTML 得到（`--force-device-scale-factor=1`，透明底用 `--default-background-color=00000000`）：

```powershell
$chrome='C:\Program Files\Google\Chrome\Application\chrome.exe'
function Shot($src,$out,$w,$h,$bg){
  $url='file:///'+($src -replace '\\','/')
  $a=@('--headless=new','--disable-gpu','--hide-scrollbars','--force-device-scale-factor=1',"--window-size=$w,$h","--screenshot=$out")
  if($bg){$a+="--default-background-color=$bg"}
  $a+=$url
  Start-Process -FilePath $chrome -ArgumentList $a -WindowStyle Hidden -Wait
}
# 图标为圆角方形，直接用 SVG 源渲染（透明角落）
Shot 'E:\workspace\photograher-teacher\design\brand\gouying-app-icon.svg' 'E:\workspace\photograher-teacher\design\brand\gouying-app-icon-1024.png' 1024 1024 '00000000'
Shot 'E:\workspace\photograher-teacher\design\brand\gouying-logo.svg' 'E:\workspace\photograher-teacher\design\brand\gouying-logo.png' 1200 440 $null
Shot 'E:\workspace\photograher-teacher\design\poster\gouying-poster.svg' 'E:\workspace\photograher-teacher\design\poster\gouying-poster.png' 1080 1920 $null
Shot 'E:\workspace\photograher-teacher\design\mockups\gouying-screens.html' 'E:\workspace\photograher-teacher\design\mockups\gouying-screens.png' 1800 1096 $null
```

> 注：`gouying-screens.html` 的窗口高度 1096 是按内容实测定的；改动内容后请同步调整高度，避免底部说明折行或被裁切。

## 与实现的关系

- 设计令牌与组件规范见 `openspec/changes/add-gouying-app/design.md` 决策 10，落地任务见 `tasks.md` 第 2 组。
- 四个界面稿对应的 Compose 实现任务：首页 `tasks 6.2`、三分屏实验台 `tasks 7.6`、AI 相机指导层 `tasks 13.6`、练习点评 `tasks 16.6`；界面稿中出现的具体示范内容（如白平衡三格 3200K/5500K/8000K、准备度 86、总分 82）仅用于视觉示意。
- 逐屏实现对照与偏差记录见 [`mockups/README.md`](mockups/README.md)（tasks 2.6）。
