# 開発とGit管理

[MODパックの案内](../README.md) · [専用コアMODの案内](../addon/README.md)

`main`を基準に、専用MODは`addon/`、設定・日本語・レシピ・loot・生成データは`overlay/`で管理します。パックとコアの共通番号は`VERSION`です。第三者MODのJARは変更しません。

<a id="implementation-records"></a>

MOD導入、設定、KubeJS、専用MODの変更は[改変ID台帳](../pack/modification-id-register.json)で追跡します。同じ改変の続きには既存の`GN-xxx`を使い、独立した改変は`next_sequence`から採番します。

改変ごとに、配布原版や既存設定で賄う機能、KubeJS・データで加える内容、専用MODで補う処理を確認します。レシピ、翻訳、タグ、loot、生成定義は既存のKubeJSやデータの配置先に合わせます。既存MODと設定で対応できない状態保存、取引、権限判定、独自画面、互換処理は専用MODが担当します。調査段階の `implementation_plan` は実装候補への参照です。複数の実装先を使う場合は、各箇所に共通のGN番号を記録します。[分担の例とPart 4の実装候補](STATUS.md#implementation-ownership)

JavaとKubeJSの変更では、該当する処理や設定の直前に `// GN-xxx: 変更内容` を記載します。変更履歴と検証記録にも同じIDを記載し、[未確定要素の一覧](STATUS.md#video-uncertainties)から実装箇所の行へリンクします。言語ファイルなどのJSONは、変更履歴や検証記録から対象のファイルやキーにリンクします。

## 動画の根拠を再利用する

```powershell
python tools/video_evidence.py --part 4 --find 鋼鉄 製鋼 --limit 5
python tools/video_evidence.py --part 1 --at 2:34
python tools/video_evidence.py --part 1 --at 2:35.500 --find Kick
python tools/video_evidence.py --part 2 --find ウキクサ
python tools/project.py lookup GN-119
python tools/project.py lookup biotech
```

`video_evidence.py` は確認状況と元MOD照合の記録から、時刻と該当行を返します。新しい回は `--url <YouTube動画URL>` で指定し、手元のVTT/SRTを `--captions <ファイル>` で渡すと、字幕中の候補時刻も抽出します。VTTを `local/video-evidence/<動画ID>.vtt` に置けば次回も使えます。`--media <手元の動画>` を付けると、該当時刻の静止画をFFmpegで切り出し、次回の照合にも使えるよう同じ `local/` 配下に保存します。字幕は候補の絞り込みに使い、アイコンや挙動を確かめた箇所の根拠を確認状況へ追記します。

`project.py lookup` はGN番号で台帳とPart 5の対応履歴、自由語で改変内容・未確定点・対応履歴・固定配布一覧を検索します。

画面に焼き込まれた日本語字幕には `--index-screen` を使えます。作成にはWindowsの日本語文字認識機能とFFmpegが必要です。

```sh
python tools/video_evidence.py --part 3 --media "<手元の動画>" --ffmpeg "<ffmpeg.exeの絶対パス>" --index-screen --find 手持ち
python tools/video_evidence.py --part 3 --find 手持ち
```

最初の実行で動画の下部だけを1秒間隔で読み取り、時刻と文字列を `local/video-evidence/<動画ID>/screen-ja.json` に保存します。動画のサイズと更新日時が同じなら再処理しません。2回目以降の検索に動画やOCR環境は不要です。短い表示や誤読があるため、候補の時刻は画面を確認してから台帳へ登録してください。動画、画面、字幕とOCR結果はGit・配布用ZIPの対象外です。

<a id="source-checks"></a>

## 元MODの照合を再利用する

[元MOD照合52件](PART5_SOURCES.md)は台帳の `source_match` から生成します。判定は `provider_unknown`（提供元が未特定）と `base_matched`（特徴が原版と一致）の2種類です。対象は `part5_review.ids` から既知の実装漏れとパック固有の制約を除いた集合です。動画側が確定していない設定値と版は `pending` に残します。

[0.5.5で未特定だった28件](PART5_SOURCES.md#review-056)は `part5_review.source_followup` に当時のコミットと対象を記録しています。`record` は既存の動画記録・原版から判定を進めた項目、`follow_up` は続報を要する項目です。`result` にはその時点の結論を、各番号の `pending` には現在不足する証拠を記載します。判定を上げるときも過去の対象集合は維持します。全履歴のある環境では `verify_repository.py` が0.5.5台帳との一致を検査します。

1. `scenes` は `1@2:35.500` のように回と時刻を記載。時刻を裏付けられないときは空の配列にします。記録は `video_evidence.py` から再利用できます。既存の整数秒の画像も引き続き使用します。
2. `observation` に映像や既存記録から分かること、`comparison` に原版とGN側の差、`archives` に[原版の照合先](../pack/part5-originals.json)のキーを記載します。配布物を更新した場合は該当箇所を再確認してからSHA-256と記録を更新します。
3. `python tools/inventory.py --write` で一覧を再生成します。CIは52件の重複・漏れ、時刻の形式、参照先と導入原版の固定ハッシュのずれを検査します。

手元に原版がある場合は、次のコマンドでファイル本体のハッシュと内部パス、進捗の差分を照合できます。比較専用の原版を別の場所に保管している場合だけ `--candidates` を指定します。原版のダウンロードやインスタンスの変更は行いません。

```sh
python tools/verify_originals.py --cache "<ゲームディレクトリ>"
python tools/verify_originals.py --cache "<ゲームディレクトリ>" --candidates "<比較専用の原版フォルダー>"
python tools/project.py lookup GN-026
python tools/video_evidence.py --part 2 --find GN-008 --at 11:05.550
```

`--at` を指定すると、前後12秒にある同じ行の複数の時刻から最も近いものを選び、ほかの時刻も併記します。上の例は松明の製作後と、その材料を置いた時刻を1行で引けます。`--media` を渡さなければ動画ファイルの再処理は行いません。

<a id="inventory"></a>

## GN番号と一覧を更新する

1. [台帳](../pack/modification-id-register.json)の該当行で `current_change` と `coverage` を更新します。`implemented` は記載した機能を実装、`partial` は一部・暫定、`research` は調査中、`maintenance` は環境・保守です。一部・暫定と調査中では `pending` に残る疑問を記録します。調査中だけ `state` を `investigating` にします。
2. Java・KubeJSの変更箇所は直前のコメントにGN番号を入れます。JSONなどは `data_sources` に相対パスを記載し、必要なら末尾に `#` とファイル中で一意になる文字列を加えます。`source_evidence` は映像の時刻や原版の照合先、`verification` は検査範囲の記録です。
3. 下のコマンドで台帳の `implementation` と[改変一覧](INVENTORY.md)を再生成します。行番号を手で更新する必要はありません。CIは更新漏れ、未登録ID、データの参照先、主要な製作経路とモールの候補を検査します。
4. [0.5.1の一部・暫定72件](PART5_GAPS.md)も同時に生成します。台帳の `part5_review.ids` は当時の対象を固定したものです。確認できた不足は `issues` でGN番号と時刻に結び、動作を反映した項目も本家未特定の値は各行の `pending` に残します。後から調査が進んでも当時の対象番号は消しません。

```sh
python tools/project.py lookup 歯車
python tools/inventory.py --write
python tools/verify_repository.py
node tools/test_progression.js
```

Lost Citiesの条件読み込みと対象外データの保持は `addon` 内で `gradlew verifyCityContents` を実行します。

<a id="prism-local"></a>

## 手元のPrism用ZIP

GitHub Actionsの `gn-frontier-distributions` を使う場合は展開後、`python tools/test_distribution.py --release <展開先>` で配布物5点を `SHA256SUMS.txt` と照合します。ローカルで生成した場合は `release.json` のファイルサイズとハッシュも検査します。

GitHub公開前の専用MODを含む手元専用のインスタンスを作成できます。通常の配布物を作った後、`--cache` にダウンロード済み原版のあるゲームディレクトリを指定します。読み込むのは固定リストのファイルのみです。設定は配布用に作ったものを使い、セーブ、検証MOD、アカウントの情報をコピーしません。

```sh
python tools/prism_local.py --release dist/release --cache "<原版を保存したゲームディレクトリ>" --output dist/private
```

手元版でGN-002の外観を使う場合は、[作者配布のUniform Workbenches 1.0](https://www.planetminecraft.com/texture-pack/jappa-uniform-workbenches-1-15-1-16-1-17/)がゲームディレクトリの `resourcepacks/uniform-workbenches-v1-0-1-15-1-16-1-17.zip` にあるときだけ取り込みます。SHA-256が異なると停止し、ファイルがない場合は通常の外観で作成します。旧形式のZIPをそのまま使うため、同名ファイルだけを有効化・旧版承認の両リストに登録します。作業台のほか、同梱された製図台と矢細工台の外観も適用されます。

Prism Launcherの「起動構成を追加」→「インポート」で `GN-Frontier-<version>-Prism-Local.zip` を指定します。Java 17、最大メモリ8 GiBを想定しています。手元版は第三者の原版を含むため、再配布やGitHubへの添付に使わないでください。公開用の3形式は従来どおりJAR非同梱です。

## ビルドと配布

Java 17、Python 3.11以上、Node.js 22を用意し、リポジトリのルートで次を実行します。

```powershell
python tools/verify_repository.py
node tools/test_progression.js
python tools/project.py deps
python tools/project.py check
cd addon
.\gradlew.bat --no-daemon --max-workers=2 jar check
cd ..
python tools/project.py check --jar "addon/build/libs/gn-frontier-$(Get-Content VERSION).jar"
```

Linuxでは`addon`内から`bash gradlew --no-daemon --max-workers=2 jar check`を使います。取得する依存物は`pack/build-dependencies.lock.json`のURLとSHA-256で固定し、既存Minecraftインスタンスをビルドに使う必要はありません。

GitHub Actionsは同じ手順でコアをビルドし、GN番号と実装の対応、レシピ、都市の割り当て、依頼・復帰・マルチプレイなどの処理、内包ライブラリの原版一致、配布用ダウンローダー、生成した3種類のアーカイブを検査します。ゲーム起動と映像との照合は別途行います。

手元に全MODを揃えた場合は、`addon`で `gradlew check "-PgnRuntimeDir=<modsを含むゲームディレクトリの絶対パス>"` を実行すると、原版とのバイナリ互換性とMixinの適用先も検査します。過去の改変JARに依存する検査は通常の `check` から除外しています。

リリース時は `VERSION` と同じ番号の節を変更履歴に用意し、`main` の対象コミットに `v<version>` タグを付けてプッシュします。GitHub Actionsがビルド、配布3形式の生成・検証、前回タグ以降の変更履歴からの告知文作成、公開まで実行します。`0.x.y` はプレリリースとして公開します。`main` のプッシュやPRでは配布物の検証まで行います。

セーブ、アカウント、ログ、取得済み第三者JAR、生成された配布ZIP、画面検証データ、過去revisionはGitに入れません。動画の原画像・抽出テクスチャもリポジトリに入れません。公開可否が未確認の派生データは[CurseForgeの残件](CURSEFORGE.md)で管理します。

現行ソースはGitHubの`main`と、このチェックアウトの`addon/`・`overlay/`・`pack/`で管理します。機能を変更するたびにソースやゲーム環境を丸ごと複製しません。必要な開発だけをブランチまたはドラフトPRに分け、検証環境は既存の1組を使い回します。[容量方針](../pack/storage-policy.json)に現在の再利用先を記録します。

過去の検証コピーは、`tools/storage.py`で一覧と整理計画を作成してから適用します。実ワールドと既存の全セーブはその場に保持し、現行ソースと再利用先を対象外にします。古い設定・素材・未公開成果物を含む異なる内容は、SHA-256ごとにローカルへ1個ずつ保存します。内容を照合した重複ファイルだけを取り除き、確認できないファイルは削除しません。記録はGit対象外の`local/`、保管本体は`.cache/review-history/`に置きます。Windowsで実行します。

```powershell
python tools/storage.py inventory --output local/storage-review
python tools/storage.py plan --inventory local/storage-review/inventory.json --output local/storage-plan
python tools/storage.py apply --output local/storage-plan
```

JavaやPrismがこの作業先を使用している場合は適用を拒否します。実行前にパス、リンク、変更日時と容量を確認し、適用時は排他アクセスとSHA-256を再確認します。保管先の照合後に個別ファイルを削除し、最後に空のフォルダーだけを除去します。

作業中のJAR重複整理は、一覧作成に`--jars-only`を付けます。旧複製のJARだけを計画へ入れ、設定・ログ・画像などは元の場所に保持します。現行の検証環境・ビルド依存・稼働インスタンスは対象外です。異なる内容は保管先に1つずつ残し、計画の`files.jsonl`に元のパスとSHA-256の対応を保持します。再実行するときは一覧を取り直し、別の未使用の計画名を指定します。

```powershell
python tools/storage.py inventory --jars-only --output local/jar-review
python tools/storage.py plan --inventory local/jar-review/inventory.json --output local/jar-plan
python tools/storage.py apply --output local/jar-plan
```

2026-11-18は旧複製38か所のJAR 588個を176種類の内容へ集約し、重複約2.30GBを解消しました。現行・ビルド用JAR739個、稼働用JAR135個、整理前のソース3009ファイルはハッシュ一致を確認しています。[整理記録](../pack/storage-maintenance-20261118.json)

GitHub Actionsの `Verify and build core` で `Run workflow` を実行すると、タグを作らずに3形式のパックとコアのアーカイブを取得できます。ローカルでコアのビルド後に同じ配布物を作成する場合は以下のコマンドを使います。

```powershell
python tools/build_release.py
python tools/test_distribution.py --release "dist/GN-Frontier-$(Get-Content VERSION)"
```

出力先は`dist/GN-Frontier-<version>/`です。既存成果物の上書きは拒否するため、検討用には`--output <別の出力先>`を指定します。取得済み原版も検査する場合だけ`--cache <原版ファイルのフォルダー>`を追加します。`pack/source-paths.json`が各設定の正規ソースを示し、新規導入用の値は`pack/defaults/`から取得します。サーバー用の除外規則は`pack/server-profile.json`、起動処理は`pack/bootstrap/`です。

ReleaseにはCurseForge ZIP・mrpack・サーバーZIP・単独コアJAR・`downloads.lock.json`・`SHA256SUMS.txt`が付きます。専用コアのURLは `v<version>` に固定されます。Actionsは下書きに全6ファイルを揃え、GitHub上のダイジェストが一致した時点で公開します。途中で止まった場合は同じタグの実行を再試行できます。CurseForgeサイトへ投稿する条件は[配布ガイド](CURSEFORGE.md)を参照してください。
