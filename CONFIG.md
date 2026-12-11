# Configuration Guide / コンフィグ設定ガイド

Config file location / 設定ファイルの場所: `config/enragedlostsoul-common.toml`

---

## English

### `[dimension]`
- **`dimensionGenerationMode`**
  - **Type:** Enum (`PRESET`, `LEGACY_VANILLA_LOST_CITIES`)
  - **Default:** `PRESET`
  - **Behavior:**
    - `PRESET`: Overrides the `lostcities:lostcity` dimension generation profile with the preset specified in `dimensionPreset` (by default `default`, which generates standard Lost Cities streets, buildings, and connected subways instead of `biosphere`).
    - `LEGACY_VANILLA_LOST_CITIES`: Disables profile overriding and uses Lost Cities' original dimension profile configuration (legacy/unstable dimension behavior).

- **`dimensionPreset`**
  - **Type:** String
  - **Default:** `"default"`
  - **Behavior:**
    - Specifies the Lost Cities profile/preset name applied to `lostcities:lostcity` when `dimensionGenerationMode` is set to `PRESET`.
    - Supports standard built-in presets (`"default"`, `"chisel"`, `"rarecities"`, `"ancient"`, `"wasteland"`, `"biosphere"`, etc.) as well as custom presets provided by Lost Cities addons or datapacks.

### `[gameplay]`
- **`difficultyMode`**
  - **Type:** Enum (`NORMAL`, `HARD`)
  - **Default:** `NORMAL`
  - **Behavior:**
    - `NORMAL`: Uses 32-block detection (2x Vex normal and through-wall detection range), persistent hostility once aggroed, 32-block chest open/close detection, a cap of 12 concurrent hostile souls per player, and 60% spawn population limits (42 per player, 5 near block spawners, 2 per cycle / 4 nearby for player spawners).
    - `HARD`: Restores the legacy extreme mode with unconditional dimension-wide targeting (no concurrent hostility cap) and original higher spawn population limits (no 42/player cap, 8 near block spawners, 4 per cycle / 6 nearby for player spawners).

---

## 日本語

### `[dimension]`
- **`dimensionGenerationMode`**
  - **データ型:** Enum (`PRESET`, `LEGACY_VANILLA_LOST_CITIES`)
  - **デフォルト値:** `PRESET`
  - **挙動:**
    - `PRESET`: `lostcities:lostcity` ディメンションの生成プロファイルを `dimensionPreset` で指定したプリセットに上書きします（デフォルトは `default` であり、従来の `biosphere` による空白や地下鉄途切れを防ぎ、通常の街と繋がった地下鉄を生成します）。
    - `LEGACY_VANILLA_LOST_CITIES`: 本MODによるプリセット上書きを行わず、Lost Cities 側の従来のディメンションプロファイル設定をそのまま使用します。

- **`dimensionPreset`**
  - **データ型:** String（文字列）
  - **デフォルト値:** `"default"`
  - **挙動:**
    - `dimensionGenerationMode = PRESET` のときに `lostcities:lostcity` ディメンションへ適用する Lost Cities のプリセット名を指定します。
    - バニラLost Cities標準プリセット（`"default"`, `"chisel"`, `"rarecities"`, `"ancient"`, `"wasteland"`, `"biosphere"` 等）に加え、アドオンMODやデータパックが追加するカスタムプリセット名も指定可能です。

### `[gameplay]`
- **`difficultyMode`**
  - **データ型:** Enum (`NORMAL`, `HARD`)
  - **デフォルト値:** `NORMAL`
  - **挙動:**
    - `NORMAL`: 通常感知・壁越し感知ともにヴェックスの倍（32ブロック）となり、1度敵対すると永続敵対します。チェスト開閉検知は半径32ブロック、同時敵対上限は12体、最大存在数は従来の60%相当（プレイヤー1人あたり42体、スポナー周辺上限5体、プレイヤースポナー1回2体・周囲上限4体）に制限されます。
    - `HARD`: 以前の常時敵対（ディメンション内全範囲・視線無視・同時敵対上限なし）および以前と同じスポーン上限（全体上限42体制限なし、スポナー周辺上限8体、プレイヤースポナー1回4体・周囲上限6体）で遊べるハードモードに切り替えます。
