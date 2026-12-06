# Changelog / 変更履歴

## [1.0.0-alpha.1] - 2026-12-06

### English
- Initial release of **The Lost Cities - Enraged Lost Soul** (MIT License).
- Added **Enraged Lost Soul** entity (`enragedlostsoul:enraged_lost_soul`) with Vex model/textures/noclip, base stats (HP 800, Armor 48, Toughness 12, Attack 24, Armor Pierce 8), permanent Regeneration I, unconditional player targeting, 2x AI processing speed, dimension-exclusive spawning, and player-based spawn scaling.
- Reworked `lostcities:lostcity` dimension: replaced natural spawns & spawners with Enraged Lost Soul, enabled player-centered spawning, enforced eternal night & thunderstorm, added dense fog thicker than the Nether, and added exploration loot modifiers (4% random armor/Curios item, 1% Lost Relic).
- Added optional Curios API item **Lost Relic** (`enragedlostsoul:lost_relic`) that permanently expands a random Curios slot by +1 with no usage cap.
- Added English (`en_us.json`) and Japanese (`ja_jp.json`) localizations.

### 日本語
- **The Lost Cities - Enraged Lost Soul** 初回リリース（MITライセンス）。
- 追加モブ **Enraged Lost Soul（激昂したロストソウル）** を実装（ヴェックスベースの見た目・AI・透過特性、基礎ステータス HP 800 / 防御力 48 / 防具強度 12 / 攻撃力 24 / アーマーピアス 8、常時再生レベル1、無条件プレイヤー敵対、AI処理速度2倍、ロストシティ限定存在・スポーン、プレイヤーのステータスとバフに応じた倍率スケーリング）。
- ロストシティディメンション（`lostcities:lostcity`）をリワーク（自然スポーン・スポナーの完全置換、プレイヤーのスポナー化、常時夜＆雷雨、ネザーより濃い霧、探索報酬ルートテーブル追加：4%防具/Curios装備、1%失われた遺物）。
- Curios API オプション互換アイテム **失われた遺物**（`enragedlostsoul:lost_relic`）を実装（回数・スロット制限なしでランダムなCuriosスロットを永久に+1）。
- 英語（`en_us.json`）および日本語（`ja_jp.json`）の言語ファイルを追加。
