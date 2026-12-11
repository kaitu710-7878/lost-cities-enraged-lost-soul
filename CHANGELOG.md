# Changelog / 変更履歴

## [1.0.0-beta.4] - 2026-12-11

### English
- Added `[gameplay].difficultyMode` (`NORMAL` / `HARD`, default `NORMAL`) to `enragedlostsoul-common.toml`.
- Updated `NORMAL` mode behavior:
  - Doubled Vex detection range (normal and through-wall detection set to **32 blocks**).
  - Made hostility **persistent** once aggroed (saved in NBT as `PersistentTargetUUID` until player death, dimension exit, or Creative/Spectator mode).
  - Increased chest open/close detection radius from `24` to **32 blocks**.
  - Kept the 12 concurrent hostile souls cap and 60% spawn population limits.
- `HARD` mode restores the previous unconditional dimension-wide targeting (`256` follow range, no concurrent hostility cap) and original higher spawn limits (`8` nearby block spawners, `4` per cycle / `6` nearby player spawners, no 42/player cap).

### 日本語
- `enragedlostsoul-common.toml` に難易度モード設定 `[gameplay].difficultyMode`（`NORMAL` / `HARD`、デフォルト `NORMAL`）を追加しました。
- `NORMAL`（通常モード）の挙動を調整：
  - 通常感知範囲・壁越し感知範囲をヴェックスの倍（**半径32ブロック**）に設定しました。
  - **1度敵対したら永続敵対**するようにしました（プレイヤーの死亡・別ディメンション移動・クリエイティブ/スペクテイター化まで維持、NBT にも保存）。
  - チェスト開閉検知範囲を半径 `24` ブロックから **半径32ブロック** に拡大しました。
  - 同時敵対上限12体および最大存在数60%調整は通常モードで維持されます。
- `HARD`（ハードモード）では以前までの常時敵対（ディメンション内全範囲・同時敵対上限なし）および以前と同じスポーン上限（全体上限42体制限なし、スポナー周辺8体、プレイヤースポナー1回4体・周囲上限6体）で遊べます。

## [1.0.0-beta.3] - 2026-12-11

### English
- Replaced unconditional global player targeting on `EnragedLostSoulEntity` with standard Vex-style nearby player detection (`FOLLOW_RANGE` reverted from `256.0` to default `16.0` with line-of-sight checks and `HurtByTargetGoal`).
- Added `LostCityChestAlertHandler`: opening or closing chests (including barrels, shulker boxes, ender chests, and `forge:chests`) in `lostcities:lostcity` alerts nearby Enraged Lost Souls within a 24-block radius.
- Added a concurrent hostility cap of **12** Enraged Lost Souls per player.
- Scaled maximum Enraged Lost Soul population in `lostcities:lostcity` down to 60% of the previous baseline (`42` souls per player dimension cap, `5` nearby block spawners, and `2` per cycle / `4` nearby for player spawner spawns).

### 日本語
- `EnragedLostSoulEntity` の全範囲無条件敵対を廃止し、通常のヴェックスと同じ周囲プレイヤー感知（`FOLLOW_RANGE` を `256.0` から標準 `16.0` に戻し、視線判定および被弾反撃を使用）へ変更しました。
- `LostCityChestAlertHandler` を追加し、`lostcities:lostcity` 内でチェスト類（チェスト、樽、シュルカーボックス、エンダーチェスト、`forge:chests` 等）を開閉した際、半径24ブロック以内のロストソウルが検知して敵対する機能を追加しました。
- 同時に敵対できるロストソウルの上限を **12体** に制限しました。
- ロストシティディメンションに最大で存在できるロストソウルの数を従来の60%相当（ディメンション全体でプレイヤー1人あたり42体、スポナー周辺上限5体、プレイヤースポナー1回最大2体・周囲上限4体）に引き下げました。

## [1.0.0-beta.2] - 2026-12-08

### English
- Fixed a startup `NullPointerException` (`Cannot set config value without assigned Config object present`) and modloading deadlock/hang caused by calling `Config.getProfileForDimension(...)` during `ModConfigEvent.Loading` before Lost Cities' `SERVER_CONFIG` (`SELECTED_PROFILE`) was loaded. `LostCitiesPresetBridge` now only invokes `Config.getProfileForDimension(...)` when `Config.SERVER_CONFIG.isLoaded()` is true, skips redundant `DIMENSION_PROFILES.set(...)` writes when unchanged, filters `ModConfigEvent` to `EnragedLostSoulConfig.COMMON_SPEC`, and guards against unbound config exceptions.

### 日本語
- `ModConfigEvent.Loading` 中に Lost Cities の `SERVER_CONFIG`（`SELECTED_PROFILE`）が未ロードの状態で `Config.getProfileForDimension(...)` を呼び出していたために発生していた `NullPointerException`（`Cannot set config value without assigned Config object present`）および起動時のデッドロック・ハングを修正。`LostCitiesPresetBridge` は `Config.SERVER_CONFIG.isLoaded()` が true の場合のみ `Config.getProfileForDimension(...)` を呼び出し、変更がない場合の不要な `DIMENSION_PROFILES.set(...)` 書き込みをスキップするとともに、`ModConfigEvent` の対象を `EnragedLostSoulConfig.COMMON_SPEC` に限定し未バインド例外を安全に保護するよう改善。

## [1.0.0-beta.1] - 2026-12-06

### English
- Promoted to **Beta** (`1.0.0-beta.1`) after verifying all core features: Enraged Lost Soul mob (stats, 2x AI speed, scaling, Regeneration I, unconditional targeting, dimension exclusivity), Lost Cities dimension rework (`default` preset & config, spawner/mob replacement, player spawner, eternal midnight & thunderstorm, dense fog, 4% armor/Curios & 1% Lost Relic loot), and optional Curios API Lost Relic item.

### 日本語
- 全主要機能の動作確認完了に伴い **Beta**（`1.0.0-beta.1`）へ昇格：Enraged Lost Soul モブ（基礎ステータス・AI 2倍速・スケーリング・常時再生・無条件敵対・ディメンション限定）、ロストシティディメンションリワーク（`default` プリセット＆コンフィグ・スポナー/モブ置換・プレイヤースポナー化・常時夜＆雷雨・濃い霧・4%防具/Curios＆1%遺物ドロップ）、および Curios API オプション互換アイテム「失われた遺物」。

## [1.0.0-alpha.9] - 2026-12-06

### English
- Removed server-side `overworld().setWeatherParameters(...)` calls in `LostCityWorldEvents` so the Overworld's weather is no longer affected when players enter `lostcities:lostcity`. Thunderstorm state is now enforced strictly on the client side inside `lostcities:lostcity` via `LostCityClientFogHandler`.

### 日本語
- `LostCityWorldEvents` でのサーバー側 `overworld().setWeatherParameters(...)` 呼び出しを削除し、ロストシティディメンション滞在中にオーバーワールドの天候まで雷雨にならないよう修正。雷雨状態は `LostCityClientFogHandler` によりロストシティディメンション内のクライアント側のみで維持されます。

## [1.0.0-alpha.8] - 2026-12-06

### English
- Fixed the actual root cause blocking all natural spawns: `NaturalSpawner.canSpawnMobAt` checks `List.contains(spawnerData)` across two `PotentialSpawns` calls, and creating a `new SpawnerData(...)` instance each time caused `contains()` to always return `false`. Reused a single cached `SpawnerData` instance (`getSoulSpawnerData()`).
- Fixed eternal midnight and thunderstorm in `lostcities:lostcity`: because non-overworld dimensions use `DerivedLevelData` (whose `setDayTime`/`setRaining`/`setThundering` are no-ops), added `data/lostcities/dimension_type/lostcity.json` with `"fixed_time": 18000`, updated `overworld()` weather while players are in `lostcities:lostcity`, and enforced client rain/thunder levels in `LostCityClientFogHandler`.

### 日本語
- 自然スポーンが1体も発生していなかった真の根本原因を修正：`NaturalSpawner.canSpawnMobAt` が `PotentialSpawns` を2回呼び出して `List.contains(spawnerData)` で一致判定を行っており、毎回 `new SpawnerData(...)` を返していたため常に `false` になっていた問題を、単一キャッシュインスタンス（`getSoulSpawnerData()`）の再利用で解消。
- ロストシティディメンションの常時夜・雷雨を修正：別ディメンションが `DerivedLevelData`（`setDayTime`/`setRaining`/`setThundering` が空実装）である仕様に対応するため、`data/lostcities/dimension_type/lostcity.json` にて `"fixed_time": 18000` を設定し、プレイヤー滞在中は `overworld()` の天候を雷雨へ更新するとともにクライアント側の雨・雷レベルを維持するよう修正。

## [1.0.0-alpha.7] - 2026-12-06

### English
- Fixed the root cause preventing natural spawning of `EnragedLostSoulEntity`: `PathfinderMob#checkSpawnRules` checks `Monster#getWalkTargetValue`, which returned negative values in any non-zero light level. Overrode `checkSpawnRules(LevelAccessor, MobSpawnType)` and `getWalkTargetValue(BlockPos, LevelReader)` to ignore light levels inside `lostcities:lostcity`.
- Removed artificial height restrictions and reverted `PotentialSpawns` group size to `1–2` for orthodox natural spawning while keeping the non-monster spawn cancellation and spawner crowd cap.

### 日本語
- `EnragedLostSoulEntity` が自然スポーンしない根本原因を修正：`PathfinderMob#checkSpawnRules` が内部で `Monster#getWalkTargetValue`（光レベルによる負の値判定）を呼び出して弾いていたため、`checkSpawnRules(LevelAccessor, MobSpawnType)` および `getWalkTargetValue(BlockPos, LevelReader)` をオーバーライドし、ロストシティディメンション内では光レベルを完全に無視するよう修正。
- 一時的に追加していた高さ制限とグループ出現数変更を撤廃し、オーソドックスな自然湧き設定（`1〜2` 体）へ戻した（非モンスターのキャンセルおよびスポナー密集上限は維持）。

## [1.0.0-alpha.6] - 2026-12-06

### English
- Fixed startup `NullPointerException` (`Cannot set config value without assigned Config object present`) by checking `Config.COMMON_CONFIG.isLoaded()` before updating Lost Cities' `DIMENSION_PROFILES`.
- Improved natural spawning across plains, mountains, and cities by prioritizing surface heights (`surfaceY - 12` or within 24 blocks vertically of a player) in `checkEnragedLostSoulSpawnRules` and increasing `PotentialSpawns` group size to `2–4` so deep underground caves do not exhaust the monster mob cap.

### 日本語
- Lost Cities の `DIMENSION_PROFILES` 更新前に `Config.COMMON_CONFIG.isLoaded()` を確認するよう修正し、起動時の `NullPointerException`（`Cannot set config value without assigned Config object present`）を解消。
- `checkEnragedLostSoulSpawnRules` にて地表付近（`surfaceY - 12` 以上、またはプレイヤーとの垂直距離24ブロック以内）にスポーンを集中させ、`PotentialSpawns` のグループ数を `2〜4` に引き上げることで、地下洞窟にMob上限を奪われず平原・山・都市どこでも自然スポーンするよう改善。

## [1.0.0-alpha.5] - 2026-12-06

### English
- Fixed `LostCitiesPresetBridge` to directly update Lost Cities' `DIMENSION_PROFILES` config value on config loading, config reloading, `ServerAboutToStartEvent`, and `ServerStartingEvent`, preventing `Config.resetProfileCache()` from reverting `lostcities:lostcity` back to `biosphere` (glass spheres).
- Restored `SpawnPlacements.Type.ON_GROUND` for `EnragedLostSoulEntity` so natural spawns target solid city streets, floors, and rooftops rather than empty underground air pockets.

### 日本語
- `LostCitiesPresetBridge` にて、コンフィグロード/リロード時およびサーバー起動イベント時に Lost Cities 側の `DIMENSION_PROFILES` 設定値自体を上書きするように修正し、`Config.resetProfileCache()` による `biosphere`（ガラス球体）への巻き戻りを完全に防止。
- `EnragedLostSoulEntity` のスポーン配置タイプを `ON_GROUND` に設定し、地下の空き空間ではなく都市の道路・床・屋上などの地表に自然スポーンするよう改善。

## [1.0.0-alpha.4] - 2026-12-06

### English
- Replaced periodic player-tick spawner polling with pure event-driven synchronization using `ChunkEvent.Load` (server and client) and `ChunkWatchEvent.Watch`, eliminating tick overhead while keeping spawner visuals and Jade tooltips synchronized.

### 日本語
- 毎秒のプレイヤーTickによるスポナー確認処理を廃止し、`ChunkEvent.Load`（サーバー/クライアント両側）および `ChunkWatchEvent.Watch` を用いた完全イベント駆動の同期ロジックへ置き換え（Tick負荷ゼロで描画およびJade表示を同期）。

## [1.0.0-alpha.3] - 2026-12-06

### English
- Added `enragedlostsoul-common.toml` configuration (`dimensionGenerationMode` and `dimensionPreset`) and `LostCitiesPresetBridge` so `lostcities:lostcity` defaults to the standard `default` Lost Cities preset (fixing mixed/broken subways and empty voids from `biosphere`), while allowing addon presets or legacy behavior.
- Fixed infinite Enraged Lost Soul multiplication (thousands of entities) by cancelling non-monster spawns directly instead of converting them into `MONSTER` souls, and added a nearby entity cap (8 within 16 blocks) for spawner-originated spawns.
- Fixed spawner visual/Jade desync by syncing block updates (`sendBlockUpdated`) upon spawner replacement on chunk load and periodic nearby chunk checks.
- Added bilingual `CONFIG.md`.

### 日本語
- `enragedlostsoul-common.toml` コンフィグ（`dimensionGenerationMode`, `dimensionPreset`）と `LostCitiesPresetBridge` を追加し、`lostcities:lostcity` の生成をデフォルトプリセット（`default`）準拠に修正（`biosphere` 由来の地下鉄途切れや空白を解消）。アドオンプリセット指定および従来の不安定な仕様への切り替えにも対応。
- 非モンスター（動物・魚・コウモリ等）を `MONSTER` のソウルへ変換していたことによる無限増殖バグ（数千体への爆発的増加および地上自然スポーン阻害）を修正し、スポナー由来の密集スポーンを周囲16ブロック上限8体に制限。
- スポナー置換時に `sendBlockUpdated` でクライアントへ同期するよう修正し、内部で回転するモブ見た目および Jade 表示が `Enraged Lost Soul` に反映されるよう改善。
- 日英バイリンガルの `CONFIG.md` を追加。

## [1.0.0-alpha.2] - 2026-12-06

### English
- Replaced chunk-generation and non-monster mob spawns (including passive animals) inside `lostcities:lostcity` via `EntityJoinLevelEvent`, and restricted `PotentialSpawns` additions strictly to `MobCategory.MONSTER`.
- Allowed `EnragedLostSoulEntity` to despawn naturally when far away (`removeWhenFarAway = true`) and registered its spawn placement as `NO_RESTRICTIONS` so natural spawning continues without saturating the monster mob cap.
- Cleared `SpawnPotentials` when replacing `SpawnerBlockEntity` entities in `lostcities:lostcity`.
- Updated license notice: the `lost_relic.png` texture derived from Curios API is licensed under LGPL-3.0-or-later, while the rest of the mod remains under the MIT License.

### 日本語
- `EntityJoinLevelEvent` による置換と `PotentialSpawns` のカテゴリ制限（`MobCategory.MONSTER` のみ追加・他カテゴリはクリア）により、チャンク生成時の動物系エンティティを含む他モブのスポーンを完全に `Enraged Lost Soul` へ置換するよう修正。
- `EnragedLostSoulEntity` の遠距離デスポーン（`removeWhenFarAway = true`）を有効化し、スポーン配置タイプを `NO_RESTRICTIONS` に変更して、Mob上限枯渇による自然スポーン停止を解消。
- `SpawnerBlockEntity` の置換時に `SpawnPotentials` をクリアして元のモブへ戻らないよう修正。
- ライセンス表記を更新：Curios API 由来の `lost_relic.png` テクスチャのみ LGPL-3.0-or-later とし、その他すべてのコード・リソースは MIT License と明記。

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
