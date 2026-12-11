# The Lost Cities - Enraged Lost Soul / ロストシティ：激昂したロストソウル

## Table of Contents / 目次
- [English Documentation](#english-documentation)
  - [Overview](#overview)
  - [Features](#features)
  - [Dependencies](#dependencies)
  - [Installation](#installation)
- [日本語ドキュメント](#日本語ドキュメント)
  - [概要](#概要)
  - [特徴・機能](#特徴機能)
  - [依存関係](#依存関係)
  - [導入方法](#導入方法)

---

## English Documentation

### Overview
**The Lost Cities - Enraged Lost Soul** is an endgame expansion and rework mod for **The Lost Cities** (Minecraft 1.20.1 Forge), inspired by *Lost Souls*. It transforms The Lost Cities dimension into an extreme endgame survival zone dominated by the **Enraged Lost Soul**.

- **License:** MIT License (`assets/enragedlostsoul/textures/item/lost_relic.png` only: LGPL-3.0-or-later, derived from Curios API)

### Features
1. **New Mob: Enraged Lost Soul**
   - Uses the vanilla Vex model, texture, noclip phase-through behavior, and flight AI.
   - **Base Stats:** Max Health `800`, Armor `48`, Armor Toughness `12`, Attack Damage `24`, Apothic Attributes (`attributeslib`) Armor Pierce `8`.
   - Permanently affected by **Regeneration I**.
   - **Targeting & Chest Detection:** In `NORMAL` mode (default), detects players within **32 blocks** (2x standard Vex normal and through-wall detection range) and **becomes persistently hostile** once aggroed, plus detects chest opening/closing within a **32-block radius**, with at most **12** concurrently hostile souls per player. Can be switched to `HARD` mode in [CONFIG.md](CONFIG.md) for dimension-wide unconditional targeting, no concurrent hostility cap, and higher spawn limits.
   - **2x AI Processing Speed** (matching *Incomparably Mobs* AI tick doubling).
   - **Dimension-Exclusive:** Spawns only in `lostcities:lostcity` regardless of light level, and immediately vanishes if present in any other dimension.
   - **Dynamic Spawn Scaling:** Upon spawning, scales Max Health, Attack Damage, Armor, Armor Toughness, and Armor Pierce by a multiplier based on the nearest surviving player (with current health initialized to the scaled max health):
     $$\text{Multiplier} = \max\left(1,\ \lceil \log_{10}(\text{MaxHP}) \rceil + \lceil \log_{10}(\text{Attack}) \rceil + \lceil \log_{10}(\text{Armor}) \rceil + \text{BeneficialBuffTypes}\right)$$
     *(where $\lceil \log_{10}(x) \rceil$ yields `0` for $x \le 1$, `1` for $1 < x \le 10$, `2` for $10 < x \le 100$, etc.)*

2. **The Lost Cities Dimension Rework**
   - **Standard City Generation (`default` Preset):** Changes `lostcities:lostcity` from The Lost Cities' default mixed/`biosphere`-style generation (which caused glass spheres, unnatural voids, and broken subways) to standard **`default` preset** city generation with cohesive streets, buildings, and connected subways. *(Configurable in `config/enragedlostsoul-common.toml` — see [CONFIG.md](CONFIG.md) to select custom/addon presets or revert to legacy Lost Cities generation.)*
   - **Complete Spawn & Spawner Replacement & Population Cap:** All natural mob spawns and block spawners in `lostcities:lostcity` are replaced with Enraged Lost Souls. In `NORMAL` mode, the maximum soul population is capped at **42 per player** across the dimension and **5** near each block spawner (no dimension-wide cap and up to **8** near block spawners in `HARD` mode).
   - **Player as a Spawner:** Players inside `lostcities:lostcity` act as mobile Enraged Lost Soul spawners using vanilla spawner intervals (200–800 ticks; up to 2 per cycle and max 4 nearby in `NORMAL` mode, or up to 4 per cycle and max 6 nearby in `HARD` mode), ignoring light levels.
   - **Eternal Stormy Night & Dense Fog:** Enforces eternal midnight and thunderstorm, accompanied by fog denser than the Nether.
   - **Exploration Loot Rewards:**
     - **4% chance** in exploration/chest loot tables within `lostcities:lostcity` to roll 1 random equippable armor piece or Curios item available in the current modpack environment.
     - **1% independent chance** to drop a **Lost Relic** (only when Curios API is installed).

3. **New Item: Lost Relic** *(Curios API Optional Compatibility)*
   - Uses the Curios API icon texture.
   - Consumable item: right-click to permanently increase a random Curios slot type by `+1`.
   - No usage cap or per-slot limit. Does not exist or drop when Curios API is not installed.

### Dependencies
**Required:**
- Minecraft `1.20.1` / Forge `47.4.0+`
- **The Lost Cities** (`lostcities`)
- **AttributeFix** (`attributefix`)
- **Apothic Attributes** (`attributeslib`)

**Optional:**
- **Curios API** (`curios`) — Required for Lost Relic and Curios equipment loot pool integration.

### Installation
1. Install Minecraft Forge `1.20.1`.
2. Download and place the required dependencies (**The Lost Cities**, **AttributeFix**, **Apothic Attributes**, and **Placebo**) into your `mods` folder.
3. *(Optional)* Add **Curios API** to your `mods` folder to enable the **Lost Relic** item and Curios loot rewards.
4. Place `enragedlostsoul-<version>.jar` into your `mods` folder and launch the game.

---

## 日本語ドキュメント

### 概要
**The Lost Cities - Enraged Lost Soul** は、*Lost Souls* を参考に制作された **The Lost Cities**（Minecraft 1.20.1 Forge）向けのエンドコンテンツ化・ディメンションリワーク拡張MODです。ロストシティディメンションを、強力な **Enraged Lost Soul（激昂したロストソウル）** が支配する極限のエンドコンテンツ空間へと変貌させます。

- **ライセンス:** MIT License（`assets/enragedlostsoul/textures/item/lost_relic.png` のみ Curios API 由来の LGPL-3.0-or-later）

### 特徴・機能
1. **追加モブ：Enraged Lost Soul（激昂したロストソウル）**
   - バニラのヴェックス（Vex）をベースとしたテクスチャ・AI・壁透過特性を持ちます。
   - **基礎ステータス:** 最大HP `800`、防御力 `48`、防具強度 `12`、攻撃力 `24`、Apothic Attributes（`attributeslib`）のアーマーピアス `8`。
   - 常に **再生レベル1** のポーション効果を受け続けます。
   - **敵対条件・チェスト検知:** 通常モード（`NORMAL` / デフォルト）では通常感知・壁越し感知ともにヴェックスの倍となる **半径32ブロック** 以内のプレイヤーを感知し、**1度敵対すると永続敵対** します。さらに **半径32ブロック以内でのチェスト開閉** も検知し、同時敵対上限は **12体** です。[CONFIG.md](CONFIG.md) から `HARD` モードに切り替えると、ディメンション全域での無条件敵対（同時敵対上限なし）および高スポーン上限モードで遊べます。
   - *Incomparably Mobs* と同じロジックにより、**AI処理速度が2倍** になっています。
   - **ディメンション限定:** ロストシティディメンション（`lostcities:lostcity`）でのみ光レベルを無視してスポーンし、それ以外のディメンションに存在する場合は即座に消滅します。
   - **スポーン時スケーリング:** スポーン時に最寄りの生存プレイヤーのステータスと有益なバフの種類数に応じて、最大HP・攻撃力・防御力・防具強度・アーマーピアスへ倍率強化を行います（最大HP増加に合わせて現在HPも最大値まで回復した状態でスポーンします）。
     $$\text{倍率} = \max\left(1,\ \lceil \log_{10}(\text{最大HP}) \rceil + \lceil \log_{10}(\text{攻撃力}) \rceil + \lceil \log_{10}(\text{防御力}) \rceil + \text{バフの種類数}\right)$$
     *（$\lceil \log_{10}(x) \rceil$ は小数切り上げで、$1$ は `0`、$2 \sim 10$ は `1`、$11 \sim 100$ は `2` となります）*

2. **ロストシティディメンションのリワーク**
   - **標準街生成（`default` プリセット適用）:** `lostcities:lostcity` ディメンションの生成を、従来のプリセット混合・`biosphere` ベース（ガラス球・不自然な空白・地下鉄の途切れ等が発生する生成）から、標準の **`default` プリセット** に準拠した街・建物・繋がった地下鉄の生成へと変更します。*（`config/enragedlostsoul-common.toml` にてアドオンを含む別プリセットの指定や従来の生成方式への切り替えも可能です。詳細は [CONFIG.md](CONFIG.md) を参照してください。）*
   - **モブ・スポナーの完全置換とスポーン上限:** ディメンション内でスポーンするすべてのモブおよびスポナーの中身が Enraged Lost Soul に置き換わります。通常モードではディメンション内の最大存在数が **プレイヤー1人あたり42体**、各スポナー周辺が **最大5体** に制限されます（`HARD` モードでは全体上限なし、スポナー周辺上限8体）。
   - **プレイヤーのスポナー化:** ロストシティディメンション内にいるプレイヤー自身が Enraged Lost Soul のスポナーとして機能し、バニラのスポナーと同等の頻度（200〜800 tick、通常モードは1回最大2体・周囲上限4体、`HARD` モードは1回最大4体・周囲上限6体）で光レベルを無視して周囲にスポーンさせます。
   - **環境調整:** 常に真夜中かつ雷雨となり、ネザーより濃い霧がかかります。
   - **探索報酬（ルートテーブル）:**
     - **4%の確率**で、現在の環境で装備可能なすべての防具および Curios 装備品（Curios API 導入時）の中からランダムに1つが出現します。
     - 別枠で **1%の確率**で **失われた遺物** が出現します（Curios API 導入時のみ）。

3. **追加アイテム：失われた遺物（Lost Relic）** *（Curios API オプション互換）*
   - Curios API のアイコンと同じテクスチャを持ちます。
   - 消費型アイテムで、右クリックで使用するとすべての Curios スロットの中からランダムに1つのスロットを永久に `+1` 増加させます。
   - 使用回数制限や同一スロットへの回数縛りは一切ありません。Curios API が存在しない場合はアイテム自体が出現しません。

### 依存関係
**必須:**
- Minecraft `1.20.1` / Forge `47.4.0+`
- **The Lost Cities** (`lostcities`)
- **AttributeFix** (`attributefix`)
- **Apothic Attributes** (`attributeslib`)

**オプション互換:**
- **Curios API** (`curios`) — 失われた遺物および Curios 装備品の抽選に対応します。

### 導入方法
1. Minecraft `1.20.1` に対応した Forge をインストールします。
2. 必須MOD（**The Lost Cities**、**AttributeFix**、**Apothic Attributes**、および前提の **Placebo**）を `mods` フォルダに導入します。
3. *（任意）* **失われた遺物** および Curios 装備品ドロップを有効にする場合は **Curios API** を `mods` フォルダに追加します。
4. `enragedlostsoul-<version>.jar` を `mods` フォルダに配置して起動してください。
