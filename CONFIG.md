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
