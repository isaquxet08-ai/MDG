# 素材授权声明 / Asset Licenses

本文件说明本模组中**非代码素材**的授权来源。源代码使用 MIT 许可证（见 `LICENSE`），两者分区共存。

## 授权分层

| 类别 | 协议 | 说明 |
|---|---|---|
| Java 源码 / 构建脚本 | MIT | 见 `LICENSE` |
| 本模组原创贴图 / 模型 | CC0 1.0（或作者另行声明） | 程序化生成的 16×16 像素图、Blockbench 模型 |
| 来自 SCP Foundation Wiki 的音频 / 图片 | **CC BY-SA 3.0** | 必须署名 + 相同方式共享 |

## SCP Foundation Wiki 素材（CC BY-SA 3.0）

> SCP Wiki 官方授权：CC BY-SA 3.0
> https://scpwiki.com/licensing-guide

**使用条款**：
- **BY（署名）**：必须标注作者、作品名、来源链接、协议
- **SA（相同方式共享）**：基于该素材的演绎作品必须以 CC BY-SA 3.0 或兼容协议发布
- 禁止 NC（非商业）、ND（禁止演绎）版本的素材——SCP Wiki 本身不接受

**重要：独立文件不传染代码**。当前用法是把 SCP 音效/贴图作为**独立资源文件**放进资源包，代码不对其进行修改或嵌入。这种情况下 SA 条款只约束素材本身，**不会**把整个模组代码变成 CC BY-SA。前提是：
1. 素材保持独立文件，未被混剪/合成进新文件（那样会产生演绎作品）
2. 每个素材在下方清单完成署名
3. 不对素材使用 NC / ND 限制的来源

### 素材署名清单

> 将 SCP 素材放入模组时，在此表逐条登记。当前模组尚未包含 SCP 素材，以下是填写模板。

| 文件 | 素材名 | 作者 | 来源链接 | 协议 | 是否修改 |
|---|---|---|---|---|---|
| `assets/fission/sounds/*.ogg` | （待填） | （待填） | （SCP Wiki 页面 URL） | CC BY-SA 3.0 | 否 |
| `assets/fission/textures/*.png` | （待填） | （待填） | （SCP Wiki 页面 URL） | CC BY-SA 3.0 | 否 |

### 署名格式示例

在游戏内 `credits.json`、模组描述页或随附的 `CREDITS.md` 中，对每个 SCP 素材写明：

```
音效名 — 作者名
来源：https://scpwiki.com/scp-XXXX（作品页 / 文件页）
协议：Creative Commons Attribution-ShareAlike 3.0 (CC BY-SA 3.0)
修改：无（如有剪辑，说明具体改动）
```

## 为什么代码不用 CC 协议

Creative Commons 官方明确不建议将 CC 许可证用于软件（缺少源码披露、专利授权等条款，且 GitHub 不将其识别为软件许可证）。因此：代码 = MIT，素材 = CC BY-SA 3.0，二者作为**独立部分**共存于同一仓库，这是合规且常见的做法。

## 合规检查清单

- [ ] 每个 SCP 素材已在上表登记作者 / 来源 / 协议
- [ ] 未使用带 NC 或 ND 限制的素材
- [ ] 音效/贴图保持独立文件，未与代码混合成演绎作品
- [ ] 若做了剪辑/改图，成品按 CC BY-SA 3.0 发布并注明改动
- [ ] 署名在模组分发物中可见（README / CREDITS / 游戏内）
