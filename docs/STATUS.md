# 確認状況

[0.5.6の再確認と実機試験](#sources-056) · [28件の内訳](PART5_SOURCES.md#review-056) · [0.5.5の原版照合と検証](#sources-055) · [0.5.4の蹴り検証](#kick-054) · [元MODの照合52件](PART5_SOURCES.md) · [0.5.3の検証](#sources-053) · [一部・暫定72件の内訳](PART5_GAPS.md) · [0.5.2の変更と検証](#audit-052) · [GN番号別の全件棚卸し](INVENTORY.md) · [0.5.1の検証](#ep05-verification) · [Part 1〜4](#ep01-04-status) · [元MOD・改変の未確定点](#video-uncertainties)

0.5.6はMinecraft 1.20.1／Forge 47.4.20の手元用開発版です。第三者MOD 147本と専用MOD 1本に、TaCZ用パック6本、リソースパック3本、シェーダー1本を加えます。手元のPrism版には作業台用リソースパックをもう1本入れています。[取得元と固定ハッシュ](../pack/runtime.lock.json) · [手元のPrism版](DEVELOPMENT.md#prism-local)

新しく生成する住宅都市と郊外がモールの対象です。既に読み込んだ建物や保管中の品を遡って書き換える処理はありません。

<a id="sources-056"></a>

## 0.5.6　残り28件を記録と原版で再確認

[0.5.5の未特定28件](https://github.com/syarukasu/GN-Frontier/blob/303ef9b62e24f72d4cf9ce2084fbb62a54a4b1fb/docs/PART5_SOURCES.md#provider-unknown)のうち、[16件は手元の記録と原版で追加確認](PART5_SOURCES.md#record-check)し、[12件は本家の続報待ち](PART5_SOURCES.md#awaiting)にしました。続報待ちの表には、次の映像で何が見えれば判別できるかを1件ずつ記載しています。

**元MODを絞れたのはGN-073のモールでの敵対です。** 元MODの判定は全52件中、未特定27件、原版を絞れたもの25件です。素材が分かっても、その素材を使うレシピや抽選の提供元まで分かったとは数えていません。導入する第三者MODの変更はありません。

### 原版で説明できる範囲

[GN-073](INVENTORY.md#gn-073)　[Part 4 7:51.900](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=471s)からスリザーが現れ、[Part 4 7:57.100](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=477s)でバンディットとの共闘に言及し、[Part 4 8:04.900](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=484s)〜[Part 4 8:06.800](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=486s)で周囲の敵との関係が変わります。画面から個体ごとの内部目標は読めません。

- [TACZ Bandits 1.2.5](https://www.curseforge.com/minecraft/mc-mods/tacz-bandits/files/9005690)の `BanditEntity` は同種を除外して `Monster` を対象にします。逆方向の目標は `TACZBanditsMod$ForgeEvents.onEntityJoin` で付与されます。原版の既定値と試験時の設定は `banditsAttackMonsters` と `monstersAttackBandits` がともに有効でした。
- [Skarrier Mobs](https://www.curseforge.com/projects/1566041/files/9296241)の `SlitherEntity` は `Monster` を継承します。GN独自の陣営補正にスリザーは含まれません。観戦者1人・各1体の状態で4回目標を読み取り、2回目から4回目まで互いを対象にしていました。東西・PMCや複数の相手を含む優先順位、動画側の版は未確認です。

### 今回直した動作

| GN番号 | 動画で分かる範囲 | 変更と確認方法 |
| --- | --- | --- |
| [GN-016](INVENTORY.md#gn-016)・GN-030・GN-086・GN-125　現金 | [Part 2 11:29](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=689s)・[Part 2 11:38](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=698s)〜[Part 2 11:42](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=702s)で現金を回収。[Part 3 11:25](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=685s)〜[Part 3 11:31](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=691s)の5枠を[Jack’s Economyの紙幣7種](https://www.curseforge.com/minecraft/mc-mods/flapjacks-economy-forked/files/7046330)と比較し、緑1ドル×20、紫10ドル×2、青5ドル×5が65ドルの合計と一致。これは所持分の合計です。 | バンディットの抽選済みの通常の旧札1枚につき、[KubeJSの戦利品表](../overlay/kubejs/data/gnfrontier/loot_tables/entities/bandit_cash.json)で同額の3通りから選択し、専用MODで地面に出します。遺体に同じ現金を残しません。本家の個体ごとの額・率は不明のため、従来の出現判定と換金総額を保ち、額面の配分だけをGNで等確率としました。 |
| [GN-022](INVENTORY.md#gn-022)　セーフゾーン | [Part 2 4:19.400](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=259s)〜[Part 2 4:25](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=265s)で体力10→20と半径5mの説明。[Part 2 4:42](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=282s)付近で保護の例外に言及。退出後も右上に再生能力のアイコンが残ります。 | 範囲内で負傷中のみ再生能力Iの回復タイミングを更新。自然回復を切った実機で中心から5mの地点は10 tickで10→20、5.01mは範囲外。退出通知後49 tickでアイコンが消え、その間に10に減らした体力は10のまま。再生能力IIIを持った入場では強さを保ち、残り210→200 tick。復帰猶予だけでは回復しません。 |
| [GN-025](INVENTORY.md#gn-025)・GN-026　死亡前の取り落とし | [Part 3 1:46](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=106s)〜[Part 3 1:48](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=108s)で手持ちが落ち、[Part 3 2:02](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=122s)〜[Part 3 2:16](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=136s)で読み込み範囲、一度所持した物、投げ捨てと保管の違いを説明。 | Enhanced AIの `FishingHook.retrieve` は手動投棄と異なる経路で落とし物を生成します。ここにも本人の印を付けました。実機の取り落とし後に死亡イベント処理を直接呼び、変更前に残った3個の束が変更後は手動投棄品とともに消えることを確認。他人の品、自然の落とし物、収納した7個、キャンセル時は保持。未読み込み領域や複数人の所持履歴までは追いません。 |
| [GN-035](INVENTORY.md#gn-035)・GN-036　地下ガス | [Part 2 2:55](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=175s)・[Part 2 2:56.400](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=176s)で毒と衰弱の字幕とアイコンを確認。原版の効果画像83種との相関は右が毒0.939・0.943、左が衰弱0.923・0.945。[Part 2 3:01](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=181s)以降の低酸素と区別しました。 | 弱体化を衰弱に修正。水のないY39でマスクなしの効果を取得し、修正前は毒＋弱体化、修正後は毒＋衰弱。残り20 tickのフィルターは1回防ぎ、次の判定で発症。効果を消してY40に上がると再付与なし。Y40・12,000 tick・付与時間はGNの設定です。 |
| [GN-062](INVENTORY.md#gn-062)　闇商人 | [Part 1 8:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=490s)で「闇商人からの評価：なし」「現在利用できる闇商人依頼はありません。」。[Part 1 8:24](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=504s)〜[Part 1 8:27](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=507s)で評価と特別な仕事の関係に言及。 | 評価なし・依頼なしを表示し、受注済みを受注可能件数から除外。評価0、10、10で1件受注中の状態を用意し、PDAの「記録」からそれぞれを確認。残高・通信・設備は同じ画面の「端末情報」へ。8件の固定任務、前提、報酬、評価10で最初の任務を開く条件はGN独自。 |

**GN-016の金額検査**　同一の兵士用戦利品表をシード1〜500で引いた試験で、旧札あり171回・計382枚。変換前後とも3,820ドルで、各回の差額は0でした。別に3枚を持たせた個体のドロップ処理で地面30ドル、遺体の現金0ドル・リンゴ2個を確認。タグ付きの旧札と略奪者の対照は変換しません。500回は再現パックの比較試験で、本家の出現率の推定には使いません。

**GN-022の計測**　30 fpsの記録で赤い退出通知の最初のフレームからハートのアイコンが消えるまでを計測。[Part 2 9:53.067](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=593s)→[Part 2 9:55.500](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=595s)は2.433秒、[Part 3 5:01.633](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=301s)→[Part 3 5:04.067](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=304s)は2.434秒、[Part 3 5:32.800](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=332s)→[Part 3 5:35.267](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=335s)は2.467秒。再生能力と見た根拠はアイコン照合と約0.5秒の体力変化です。GNでは表示を49 tickに合わせました。外に出た後の負傷、上下5ブロックの範囲、復帰猶予200 tickは本家での確定値ではありません。

### 製作・収納で突き合わせたもの

| GN番号 | 根拠と判定 |
| --- | --- |
| [GN-001](INVENTORY.md#gn-001)・[GN-003](INVENTORY.md#gn-003) | [Part 1 4:14](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=254s)〜[Part 1 4:21](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=261s)で木・石の道具がなく、スクラップから工具を作ると説明。[Part 1 6:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=370s)〜[Part 1 6:11](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=371s)では粗悪な鉄3個・銅線・棒。GNで登録済みの通常の木製・石製・金属製道具の固定出力は各0件。金属製と防具の制限は本家では未確認です。候補のSurvival Instinctの `stellium_pickaxe` は画像差が最小でしたが、原版は棒2本、主手の速度は1.0で映像の1.2と異なります。GNの銅線には引き続きTFMGを使います。 |
| [GN-008](INVENTORY.md#gn-008) | [Part 2 11:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=660s)・[Part 2 11:01.600](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=661s)・[Part 2 11:04.550](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=664s)・[Part 2 11:05.550](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=665s)で布切れ8、棒9→「布を巻いた棒」8、棒1→松明32と着火具の残りを確認。実機の2×2製作欄でも各8回取り出して同じ個数になりました。レシピの戻り値は着火具の耐久56/64。映像で分かるのは緑の耐久バーがあることまで。表示名を「布切れ」に統一しました。 |
| [GN-009](INVENTORY.md#gn-009) | [Part 2 10:36](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=636s)の電池、[Part 4 2:01](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=121s)の牛乳と酸、[Part 5 10:45.718](https://www.youtube.com/watch?v=OPb2IdihiLI&t=645s)〜[Part 5 11:07.378](https://www.youtube.com/watch?v=OPb2IdihiLI&t=667s)のプレス・回収・混合・接着剤を突き合わせました。TFMG 1.0.2fの硫酸は別の設備を使い、GNの弱酸と別IDで共通の液体タグもありません。GNの電池1個から1,000 mB、混合に250 mB、別の粉砕経路は暫定です。 |
| [GN-011](INVENTORY.md#gn-011) | [Part 2 9:13](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=553s)・[Part 5 12:54](https://www.youtube.com/watch?v=OPb2IdihiLI&t=774s)で鋼鉄の条件を確認。Survival Instinct原版の完成品は防護素材2・樹脂シート3・缶1。防護素材の3レシピと樹脂シートに使う `steellium` はGN実機で `forge:ingots/steel` に含まれません。GNでは完成時に鋼鉄2個、必要な防護素材2枚を製作するならさらに1個です。直接材料か中間工程かを決める映像が出るまで維持します。 |
| [GN-013](INVENTORY.md#gn-013) | [Part 3 8:28](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=508s)〜[Part 3 8:33](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=513s)で「ラージチェスト」9×6を確認。以前のPart 3 4:32は移動中なので根拠から除外。[Part 2 0:26](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=26s)の「樽」は原版Lootrでも同じ表題です。通常の大箱を開くと54枠。対照として両側を[原版Lootr](https://www.curseforge.com/projects/361276/files/7263076)の `TileTicker` の変換対象にして開くと、各27枠の単体2個になりました。同じ箱を別人が開く場面はなく、個人別の設定は変えていません。 |

**GN-008の旧版照合**　Survival Instinct [1.0.0](https://www.curseforge.com/minecraft/mc-mods/survival-instinct/files/6422444)と[1.0.1](https://www.curseforge.com/minecraft/mc-mods/survival-instinct/files/6766485)には `stick_with_cloth_recipe.json` があり、棒と布1枚ずつの不定形レシピです。出力先のアイテム登録は見つからず、導入中の[1.0.2](https://www.curseforge.com/projects/1242915/files/7357198)ではそのレシピ自体がなくなっています。3版とも `stick_with_cloth.png` は同じで、松明に点火する処理は確認できません。旧版は比較にのみ使用しました。

**GN-003・GN-008・GN-009の画像照合**　手元のバニラ・導入原版・GNのアイテムとブロック画像16,618枚を16×16の位置で比較。別解像度は縮小サンプル、縦アニメーションは先頭のみ、個数の重なる右下は対象に応じて除外。対照の棒と火打石と打ち金では対応するバニラ画像が上位でした。粗悪な鉄・銅線・廃バッテリー・中間品には、画像だけで原版採用を決められる一致がありません。独自モデルや配色変更までは除外できません。

### 変更しなかった挙動と候補の差

- **[GN-035](INVENTORY.md#gn-035)**　[Blood and Deepslate](https://modrinth.com/mod/blood-and-deepslate/version/SBvJjUkh)の高度別の効果は映像の2つと異なります。[oxygen depths 1.2.0](https://www.curseforge.com/minecraft/mc-mods/oxygen-depths/files/7314562)の `FawProcedure` はY35未満でゲームルールと専用マスクを確認して直接ダメージを与えます。革と専用素材を使うレシピも、動画の鋼鉄条件を説明しません。
- **[GN-038](INVENTORY.md#gn-038)**　[Part 1 8:38](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=518s)の妨害、[Part 1 9:15](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=555s)の地図、[Part 1 9:18](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=558s)〜[Part 1 9:35](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=575s)の傍受・通常なら数分での回復・衛星と陣営の関係を切り分けました。GNでは衛星未接続で180 tickの一時障害を試験用に設定し、地図を開いたまま「通信途絶」から復旧。東西の警戒度を片方ずつ61にしても途絶しました。通常の2,400〜5,999 tickと閾値60、中継器の電力・取引への影響はGN独自です。[CampChat](https://www.curseforge.com/projects/1506037/files/7883426)のTasksには未実装表示があり、GN-062を含めて連携元は不明です。
- **[GN-041](INVENTORY.md#gn-041)・GN-116**　[Part 3 11:57](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=717s)の腰装着と[Part 4 7:40.400](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=460s)〜[Part 4 7:42.700](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=462s)の左側の遮光を区別しました。Immersive Lanternsが渡す装着状態と、Complementaryの `heldLighting.glsl` の距離減衰を照合。GNのシェーダーを有効にした同じ閉室で、床中央の同じ260×85画素の平均輝度はベルト空8.76→装着83.92→左に柱83.84→柱を撤去83.93→空8.74（0〜255）。装着による明るさの差は再現できます。柱の対照から動画と同じ片側の遮光機能までは判断できません。
- **[GN-096](INVENTORY.md#gn-096)**　[Part 1 5:06](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=306s)で夜に湧く個体の強化、[Part 1 9:52](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=592s)で日中にも夜湧きの個体が速いとの説明。実機で生成時刻を昼1,000・夜13,000に設定し、GNの初期化処理を通すと移動速度属性は0.230と0.3105。夜の個体を昼に再判定し、NBTに保存して読み戻しても0.3105。映像で同じ個体を追跡した結果や本家の強化率ではありません。
- **[GN-123](INVENTORY.md#gn-123)**　[Part 4 9:43](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=583s)〜[Part 4 9:54](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=594s)の出現上限と[Part 5 1:23.900](https://www.youtube.com/watch?v=OPb2IdihiLI&t=83s)の放置後の復活を別条件としました。[Limited Spawners 1.0.8](https://www.curseforge.com/minecraft/mc-mods/limited-spawners/files/4605254)は個別の `spawned` を保存し、既定上限100で新たな出現を止めます。時間による復活は確認できません。[Temporary Spawners 1.5.3](https://modrinth.com/mod/temporary-spawners/version/jU7bo2NO)は近くにいる間の稼働時間で休止します。GNの成功6体・休止24,000 tickは引き続き暫定です。

### 最終版での追加試験

[0.5.6のビルド](https://github.com/syarukasu/GN-Frontier/commit/cbd34f26d46cc8a622aa467601d241ec3915798e)と同じ専用MODと原版で、最初に処理単位で調べた部分を実際のイベントと画面でも確かめました。試験用に用意した所持品と状態を使っています。

- **GN-016・GN-030**　通常の旧札3枚とリンゴ2個を持たせた個体で、Forgeの一連の処理を通しました。地面には5ドル札4枚と1ドル札10枚が出て、遺体は1つ、現金0ドル、リンゴ2個。拾うと所持欄30ドル・財布0ドル。紙幣を使用すると装備中の簡易財布は5→20→30ドルになり、所持欄の紙幣は0枚。PDAの取引画面にも財布30ドルが反映されました。原版の `CurrencyItem` は `CuriosWallet` から財布を取得して入金します。ここで確認したのは拾得・入金とGNの残高表示までで、本家の売買連携やドロップ率は未特定です。
- **GN-025・GN-026**　手動投棄品と原版で取り落とした品が地面にある状態で、検証プレイヤーを実際に死亡させて復帰しました。本人の2種は消え、他人を所有者とした対照と自然の落とし物は消えませんでした。復帰後の所持欄は空で、設置した樽の鉄インゴット7個は残りました。
- **GN-035**　Survival Instinctの `GasMaskItem$Helmet$1` は装備表示時にモデルを繰り返し生成します。64回を超えるとEMFがそのモデルの処理を打ち切るログが出ます。装着直後、警告後、取り外し、再装着を前方三人称で比較し、着用時のマスクは引き続き表示されました。別クライアントからの見え方と描画負荷は未測定です。
- **GN-008**　最終版の翻訳キーで「布切れ」「棒」「布を巻いた棒」の表示を確認しました。

### 検証範囲

Minecraft 1.20.1／Forge 47.4.20の統合サーバーで検証しました。読み込み時のKubeJSはレシピ追加205・削除265・変更3・失敗0。試験用に状態を設定した場面と通常の操作を上で区別しています。第三者MODに由来する既存の任意連携向け戦利品表などのログは残っています。複数人での挙動や本家の内部設定の確定は含みません。

**GN-082**　[原版の照合先](../pack/part5-originals.json)は導入中49、手元のPrism限定1、比較のみ10の計60ファイル。SHA-256と内部パス226件を検証。比較対象を増やしても配布対象にならないよう、配布検査で区別しています。[時刻検索と再検査](DEVELOPMENT.md#source-checks)

<a id="sources-055"></a>

## 0.5.5　Part 5までに絞れた提供元と実測

0.5.4の時点で[提供元が未特定だった36件](https://github.com/syarukasu/GN-Frontier/blob/ed224bae04f3bbe06e98042c61f8b3fe22e363bb/docs/PART5_SOURCES.md#provider-unknown)から、8件を原版との一致が強いグループへ移しました。0.5.5時点の内訳は未特定28件、原版を絞れたもの24件でした。一つのGN番号に複数の機能を含むときは、一致した部分だけを下表に書きました。本家の配布一覧・採用版の確認は残ります。

| GN番号と対象 | 映像から拾った手がかり | 原版照合・実機の結果 |
| --- | --- | --- |
| [GN-002](INVENTORY.md#gn-002) 作業台 | [Part 1 5:53.000〜5:53.300](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=353s)の完成品と[Part 3 2:55](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=175s)の設置状態。天板の角、左右の工具と留め具。 | [Uniform Workbenches 1.0](https://www.planetminecraft.com/texture-pack/jappa-uniform-workbenches-1-15-1-16-1-17/)の外観が極めて有力。手元版で天板の読込元が作者配布ZIPに切り替わったことを確認。製作結果は引き続きバニラの作業台。 |
| [GN-014](INVENTORY.md#gn-014) 緑屋根 | [Part 2 0:26](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=26s)の樽と[0:53.800](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=53s)の屋根裏。 | Modern Structures 1.6の `factory_2` が極めて有力。原版NBTから屋根裏287ブロックを実機に配置。ハシゴ穴、吊りランタン、左のチェスト列、右の磨かれた安山岩、両側の樽、屋根材まで一致。 |
| [GN-018](INVENTORY.md#gn-018) 地下の装飾 | [Part 3 6:04](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=364s)の崩落地点の薄い水面。[Part 5 7:48付近](https://www.youtube.com/watch?v=OPb2IdihiLI&t=468s)・[7:58付近](https://www.youtube.com/watch?v=OPb2IdihiLI&t=478s)の薄い砂・砂利と小石。 | [Subterranean Wilderness Revival 1.0.4](https://www.curseforge.com/minecraft/mc-mods/subterranean-wilderness-revival/files/7973286)の砂と岩の洞窟で3種類、苔の洞窟で水たまりを確認。地下装飾に採用。地表の地形MODや都市境界まで同一とは判定しない。 |
| [GN-024](INVENTORY.md#gn-024) 使用できない寝床 | [Part 1 3:35](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=215s)でピンクの壁の部屋に白い寝床が2台並ぶ。左右に引き出し、上に本と瓶、足元にも本がある。 | ChaosZPackの `subhousel3ya_3_6_7_8_9_structurebundel_3_2_0` の配置と一致。寝床は `doomsday_decoration:bed`。GNの不衛生タグで使用を拒否することを確認。診療用ベッドは別ブロック。本家の衛生判定の実装元は未特定。 |
| [GN-026](INVENTORY.md#gn-026) 釣り竿ゾンビ | [Part 1 7:23〜7:25](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=443s)と[9:48](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=588s)に釣り竿。[Part 3 1:46〜1:48](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=106s)では手持ちだけが落ちる。 | [Enhanced AI](https://www.curseforge.com/minecraft/mc-mods/enhanced-ai)の2分岐と一致。原版のAIが1件、GNの予備AIは0件。既存の保護処理を維持。 |
| [GN-028](INVENTORY.md#gn-028) レア度・属性欄 | [Part 2 0:44](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=44s)で水色のレア表記、括弧付きの87、次の金色の見出しが並ぶ。 | TaCZ Attributes Addon 1.5の日本語ファイルと描画処理が一致。実機の原版関数で87は水色のレア。69・70・99・100も境界確認した。伏せとリーンの組み合わせはGN-106で別途保留。 |
| [GN-029](INVENTORY.md#gn-029) 所持欄の占有サイズ | [Part 2 0:51〜0:54](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=51s)のホットバーの例外と5枠、[10:36](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=636s)のチェストと所持欄のサイズ差。 | [Petite Inventory](https://www.curseforge.com/minecraft/mc-mods/petite-inventory)系が有力。GN環境では廃バッテリー・アルミ塊とも所持欄で2×2、チェストとホットバーで1枠。5枠は[TinyInv](https://www.curseforge.com/minecraft/mc-mods/tinyinv)とGNの組み合わせ。本家の通常版・互換版や5枠の制御元は未確定。 |
| [GN-125](INVENTORY.md#gn-125) 特殊バンディット | [Part 4 7:53](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=473s)と[Part 5 4:00〜4:05](https://www.youtube.com/watch?v=OPb2IdihiLI&t=240s)。4:03.574の字幕に約1%という説明。 | [TACZ Bandits 1.2.5](https://www.curseforge.com/minecraft/mc-mods/tacz-bandits/files/9005690)で特殊型を選ぶ条件は乱数が0.01未満。原版の生成処理で0.00999は特殊型、0.01000は別の型。略奪者襲撃とスポナーの休止は別処理。 |

### どこまで確認したか

- **作業台**　作者の配布原版から、天板・正面・側面の各16×16画素の中心を、画面のアイコン3面に対応させて明るさの相関を計算。位置・縮尺・向きの同じ探索範囲で、5:53の3面平均は候補0.917、バニラ最大0.367。5:53.300も同傾向でした。相関は画像の類似度であり、採用確率ではありません。作者のZIPは手元のPrism版だけで使います。外観の手がかりは[ンンw氏の調査](https://note.com/nnnwiki/n/n131e8385307c)を参照しました。
- **地下装飾**　Part 5の時刻は[公開比較画像](https://note.com/nnnwiki/n/n131e8385307c#e7b01f2a-430e-4c33-a25e-a483a150bd59)の画面字幕を保存済みのPart 5字幕に対応させた目安です。Part 3の崩落地点は保存済みの映像でも確認。Forge 1.20.1で原版の床生成処理に固定条件の21×21マスを渡すと、石床では砂の層124、砂利の層169、砂岩の小石25が出て、砂と砂利はどちらも1〜5層でした。小石は4×1×4のモデル。土床の別試験では1/16ブロック厚の水たまり245を確認。ゲーム内で生成処理を直接呼び出した比較で、モールや自然洞窟での頻度測定ではありません。Part 1の公開前から取得できた1.0.4を選び、鉱石生成を含む初期設定を維持。既に生成済みの地形は書き換えません。
- **2つの拠点**　工場の原版座標はハシゴが(37,10,6)、ランタンが(37,12,5)、チェストが(35,11,5〜7)、磨かれた安山岩が(39,11,7)。[Part 2 6:25](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=385s)で移る高層ビルは別の建物です。[6:53](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=413s)の看板「T. Cabel」と[7:01](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=421s)のかまど2台、醸造台がChaosZPackの `skyscraper_1_1_14` に揃います。建物と初期スポーンとの位置関係は未確定です。
- **釣り竿**　3.75ブロックでは発動せず、8ブロックで原版の目標選択が通りました。サバイバルで原版の釣り針の命中・巻き戻し処理に2分岐を指定し、本人が移動するときは持ち物が残り、手持ちを落とすときは本人は動かず、識別用の印を付けた鉄3個が1スタックだけ落ちることを確認。装備抽選0.07、手持ちの分岐0.4、距離設定5と24はGNで読み込んだ値です。
- **所持欄・出現率**　所持品の格子に含まれる数は所持欄27、チェスト0、ホットバー0。枠線には映像と差があります。特殊個体の検査は入力値を固定して境界を確認したもので、自然出現の統計ではありません。

### 映像に合わせた通知

| GN番号 | 根拠 | 0.5.5で確認した表示 |
| --- | --- | --- |
| GN-007 | [Part 2 7:00〜7:02](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=420s) | かまど使用時に白い「破損している」をホットバー上に表示。GNの溶鉱炉にも同じ制限を適用。 |
| GN-021 | [Part 2 9:46](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=586s) | 別のベッドへの変更を拒否し、赤い「リスポーン地点を変更できるまで: 3日 0時間」を表示。判定は72000 tickのまま、端数は残り1時間単位で切り上げ。 |
| GN-021・GN-022・GN-023 | [Part 2 10:04](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=604s) | 登録ベッドを破壊すると、セーフゾーンを初期スポーンへ戻した旨を黄色で表示。実機で初期地点への切り替えと残り72時間の保持を確認。襲撃敗北時の記録・通知は維持し、残高や信用は変更しない。 |
| GN-022 | [Part 3 5:01](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=301s)・[5:03](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=303s) | 緑で入場、赤で退出、再入場で再び緑の通知。境界を越えたときにだけ表示。右上のハートは18×18の効果アイコン83枚の比較で再生能力に最も近いものの、付与元・強さ・持続は未確認。0.5.5では回復効果は未実装。 |

### 0.5.5時点で残っていた確認事項

松明の着火具・出力と再生アイコンの持続など、[0.5.6で新しく確認できた点](#sources-056)があります。

| 優先する確認 | 残るGN番号 | 判別に必要な記録 |
| --- | --- | --- |
| 製作と素材の6件 | 001・003・007・008・009・011 | レシピ画面に出る完成品・中間品の名前空間、同じ配置での成功・失敗、消費前後。 |
| 環境と生存の5件 | 021・022・025・035・096 | 高度・時刻・効果名・残り時間。死亡前に投棄した品や境界を越えた時の連続した記録。 |
| 収納・出現・勢力の7件 | 013・016・073・086・087・088・123 | 同じ容器を別人が開く、同じ個体を回収前後で比べる、1基の出現数と放置時間を分けて測る。 |
| 通信・依頼と宇宙の4件 | 038・039・045・062 | 通信途絶と復旧の前後、完了した依頼がどこへ反映されるか、複製実行前後の地形・大気。 |
| 画面・外観・設定の6件 | 041・079・085・101・106・112 | 設定画面やアドオンの表示名、同じ視点・明るさでの姿勢や効果の比較。別シリーズの表示は採用根拠にしない。 |

- **製作の候補**　[Part 2 6:53〜6:57](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=413s)で松明について布と火打石に言及しますが、この場面だけでは着火具を判別できません。0.5.6で[実際の点火場面](PART5_SOURCES.md#gn-008)を確認しました。粗悪な鉄・銅線・廃バッテリーも、バニラと導入原版から抽出した16×16のアイテム・ブロック画像11,805枚では一致を確認できませんでした。別解像度や個別モデルは残ります。
- **高度とガスマスク**　[Part 2 2:57](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=177s)の高度条件に近い[Blood and Deepslate](https://modrinth.com/mod/blood-and-deepslate/version/SBvJjUkh)は、原版にY=4と−28の分岐があります。マスクとフィルターの原版レシピでは[9:13](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=553s)の鋼鉄条件を説明できず、追加していません。
- **モールの休止**　[Part 4 9:43](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=583s)の上限と[Part 5 1:23.900](https://www.youtube.com/watch?v=OPb2IdihiLI&t=83s)の自然復帰を分けて確認しました。[Limited Spawners](https://www.curseforge.com/minecraft/mc-mods/limited-spawners)は個数による制限、[Temporary Spawners](https://modrinth.com/mod/temporary-spawners/version/jU7bo2NO)は近くにいる間の稼働時間と休止時間を使います。どちらも本家での採用は保留です。

実機検証はMinecraft 1.20.1、Forge 47.4.20の統合サーバーで実施しました。[元MOD・根拠・残件の一覧](PART5_SOURCES.md) · [字幕検索と原版再検査の手順](DEVELOPMENT.md#source-checks)

<a id="kick-054"></a>

## 0.5.4　GN-027・GN-106　Kick!原版での蹴り

[Kick! 1.2.0（Pirot、Forge 1.20.1）](https://www.curseforge.com/minecraft/mc-mods/kick/files/8856893)をクライアントとサーバーに採用しました。MOD IDは `melee_attack` です。GN-027は実装済みに移し、[GN-047](INVENTORY.md#gn-047)の蹴りの提供元調査を終えました。GN-106の伏せ・リーンや視点の差は引き続き記録します。

[Part 1 2:35.500](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=155s)と[4:10.875〜4:11.250](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=250s)、[Part 4 5:43.800〜5:44.188](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=343s)の保存済み場面で、窓を狙う視線と足が出る動きを確認しました。ハシゴで頭上のトラップドアを割る場面はユーザー報告で、正確な時刻・材質は未特定です。原版の足は実機では画面右下寄りで、映像の中央まで伸びる見え方とは差があります。本家の配布版や設定ファイルを確認できたわけではありません。

### 設定と担当範囲

- **GN-027**　[扉の破壊](../overlay/config/Kick.toml#L102)だけを原版の初期値から変更しました。`DoorInteraction.kickBreaksWoodenDoors = true` にすると通常の蹴りで木製の扉とトラップドアを壊せます。ガラス破壊は既定で有効です。射程2.8ブロックと再使用までの25 tickも原版の値です。
- **GN-027・GN-036**　短くVを押して離すと通常の蹴りが出ます。設定は「キー設定」→「Kick!」→「蹴る」。深度維持は「.」に分離。[配布時の設定](../pack/defaults/options.txt)と[旧設定の移行](../addon/src/main/java/local/gnfrontier/client/FrontierKeyBindings.java)を揃えました。既存の割り当ては、蹴りと深度維持が初期値で競合し、「.」が空いている場合だけ深度維持を移します。[操作・効果・字幕の日本語19項目](../overlay/kubejs/assets/melee_attack/lang/ja_jp.json)はKubeJS側です。
- **GN-022・GN-027・GN-036・GN-106**　入力・通信・描画・打点・破壊を原版に一本化しました。GN側は[拠点、操作権限、失神、Forgeの破壊拒否の確認](../addon/src/main/java/local/gnfrontier/mixin/KickProtectionMixin.java)を維持します。[陸上の匍匐姿勢](../addon/src/main/java/local/gnfrontier/mixin/HumanoidCrawlMixin.java)とログアウト時のPDA・大気情報の初期化も残しています。通信形式が変わるので、マルチでは両側を揃えます。

### 実機検証　2026年12月17日

Forge 47.4.20のサバイバルで、クライアントのキー入力から統合サーバーのブロック状態まで追跡しました。初期値との比較時はGNの旧キーを無効にし、置き換え後は旧キーと旧クラスが存在しない状態で再検証しています。各回とも通常の蹴りを使用しました。

| 操作・条件 | 観測した結果 |
| --- | --- |
| 原版の初期値でオークのトラップドアと通常扉を蹴る | どちらも開き、ブロックは残った。 |
| 0.5.4に更新して前進を押したままハシゴを登り、真上のオークのトラップドアに向けてVを2 tick押して離す | 更新時に下付き3/3回、上付き3/3回とも破壊。ハシゴとトラップドアの上の石は全回残った。 |
| 上を向かずに同じハシゴを登る | 木製トラップドアは閉じたまま残った。 |
| 真上の鉄のトラップドアを蹴る | 開いた。破壊されなかった。 |
| オークの扉を正面から蹴る | 扉の上下が消えた。 |
| 無色の板ガラス、ガラスブロックを2段に並べて上を狙う | それぞれ上の1ブロックだけ割れた。旧GNの2段同時破壊と追加の前進は廃止。 |
| 薄灰色の色付き板ガラス、石、照準外の窓 | 壊れなかった。 |
| 保護範囲にある木製トラップドアと板ガラス、Forgeが破壊を拒否する木製トラップドア | 全て残った。保護を外した同条件の再試験では破壊できた。 |

下付きの実測例では、視線角は −89.9°。サーバー時刻51855で足元Y=240.646、51856でY=240.764となり、頭上Y=244の木製トラップドアが空気に変わりました。両時刻でハシゴ上と判定され、破壊時も上昇中でした。以前の設定から更新した環境では、Vが「蹴る」、深度維持が「.」に移りました。

旧版からの更新で17ケースを実施後、配布物の初期キー設定を読み込み、移行記録がない状態で再起動しました。新規設定で下付き・上付き各1回、通常の木製扉、無色の板ガラス、鉄のトラップドア、保護範囲内の木製トラップドアの6ケースを再確認しました。木製トラップドアの破壊は保護範囲外で上付き・下付き計8回すべて成功。KubeJSの起動3本、クライアント2本、サーバー8本はエラー・警告0件でした。

[原版の照合](PART5_SOURCES.md#gn-027) · [入力と撮影の検査](../addon/src/reviewSupport/java/local/gnreview/KickCheck.java) · [ブロック判定の回帰検査](../addon/src/combatReview/java/local/gncombatreview/PackChecks.java) · [配布物の検査](../tools/test_distribution.py)

<a id="sources-053"></a>

## 0.5.3　元MODを照合した結果

[0.5.2で仕様確認を残した52件](PART5_SOURCES.md)を、主な機能の提供元が未特定の37件と、原版を絞れて改変・設定の確認を残す15件に分けました。根拠がある部分だけを更新しました。本家の配布一覧や設定ファイルは入手していません。

各項目の時刻は従来の記録を使い、表示の細部だけを手元の該当時刻で確認しました。[候補の推測記事](https://note.com/nnnwiki/n/n131e8385307c)は照合先を探す手掛かりです。記事の判定だけで採用を決めていません。

<a id="source-early"></a>

### GN-002・GN-003　序盤の工作

[Part 1 5:53](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=353s)では2×2枠の上段に粗悪な鉄2個、下段にオークの板材2枚を置いています。0.5.3では天板と四隅の見た目が異なりました。[0.5.5の画像比較](#sources-055)で作業台の原版候補を特定しました。

[Part 1 6:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=370s)のツルハシは、上段の粗悪な鉄3個、中央の銅線、下の棒という配置です。[6:11](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=371s)の主手の表示は4と1.2。専用MODの[粗悪な鉄のツルハシ](../addon/src/main/java/local/gnfrontier/Frontier.java#L68)を修正しました。

| 項目 | 動画 | 0.5.2の実測 | 0.5.3の実測 |
| --- | --- | ---: | ---: |
| 主手の攻撃力 | 4 | 3 | 4 |
| 攻撃速度 | 1.2 | 1.2 | 1.2 |
| 石の採掘速度 | 読めない | 4 | 4 |
| 耐久 | 読めない | 131 | 131 |

同じ検証用ワールドで、プレイヤーの基礎値と実アイテムの主手補正を照合。採掘段階と耐久は変更していません。銅線の図柄と名前だけでは、素材の提供元をTFMGに限定できません。

<a id="source-swamp"></a>

### GN-019・GN-073・GN-088・GN-126　湿地とスリザー

[Part 1 0:53](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=53s)の四角い花芯と傾いた花びら、[Part 2 3:48](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=228s)と[3:54](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=234s)に映る小さな浮葉と水面下の根を原版モデルに照合。両方を同じ湿地に出す[Fintastic 3.2](https://www.curseforge.com/minecraft/mc-mods/fintastic/files/8073642)を採用しました。3.2はGN側が選んだForge 1.20.1版です。Modrinth配布版とCurseForgeの2配布先で同一のハッシュを確認しました。

- 原版のハスの花は中心の立体部分と傾いた4枚の花びらが特徴です。ウキクサには密度・向き・水中の根の表現があります。日本語は原版の662キーを利用。ナギナタナマズも原版にありますが、動画の魚の個体までは特定していません。
- 実クライアントで沼地とマングローブの沼地に `duckweed_placed` と `lotus_placed` が両方登録され、平原にはどちらも登録されませんでした。テスト用水面に置いて見た目も確認しました。自然生成の密度や既存チャンクの植生は変えていません。Fintasticの生成設定は既定のままです。実機の初期設定では、バニラのタラとサケを置き換える項目も有効です。これらの設定まで本家と同じかは未確認です。
- **GN-126**　原版の進捗「アクアリウムマスター!」と「水中園芸家」が未登録IDで読み込みに失敗したため、[魚の条件](../overlay/kubejs/data/fintastic/advancements/fintastic/insaniquarium.json)を `baby_coelacanth_bucket`、[植物の条件](../overlay/kubejs/data/fintastic/advancements/fintastic/green_aquatic_thumb.json)を `amazon_sword` に補正。条件数15・12とほかの値を維持し、統合サーバー上で2件の再登録を確認しました。[アヌビアスの天井側4方向](../overlay/kubejs/assets/fintastic/blockstates/anubias.json)は原版のモデルを回転させ、欠落警告が解消しました。
- 原版に環境音 `fintastic:sounds/lotus_frog_5.ogg` がなく、警告が1件残ります。同じ昼間用イベントのほかの13音は存在します。原版の書き換えや別の音の挿入はしていません。

[Part 5 1:56](https://www.youtube.com/watch?v=OPb2IdihiLI&t=116s)と[7:08](https://www.youtube.com/watch?v=OPb2IdihiLI&t=428s)のスリザーは[Skarrier Mobs](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs)と照合しました。GN採用の1.1.2ではForge側の追加候補は全バイオームです。実際に登録された原版の自然出現判定へバイオームとY座標を与え、次の結果を得ました。

| バイオーム | 群れの起点（Y59／60／90） | クイーン（Y59／60／90） |
| --- | --- | --- |
| 沼地 | 不可／可／可 | 不可／不可／不可 |
| マングローブの沼地 | 不可／可／可 | 不可／可／可 |
| 平原 | 不可／不可／不可 | 不可／不可／不可 |

原版の高度条件はY60以上です。通常個体は群れの起点から現れ、クイーンには別途仲間を呼ぶ処理があります。これは自然出現の条件判定です。建物の各階にいた経緯や、地下に集まった原因、スポナーからの出現はこの表だけでは説明できません。

<a id="source-shelter"></a>

### GN-021・GN-022　復帰地点と保護範囲

[Part 2 4:20](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=260s)で確認できる緑色の「セーフゾーンに入りました」を追加しました。既存の[範囲判定](../addon/src/main/java/local/gnfrontier/RespawnRules.java)に合わせ、入場時に1回だけ表示します。範囲の外で復帰直後の猶予だけが有効なときは表示しません。表示用の状態はセーブしません。テスト用の範囲を切り替え、入場・滞在・再入場の画面で表示・消去・再表示を確認しました。

ExfilZonesは退避地点と転送、Sleep Reworkは疲労度・就寝条件の管理が確認できます。どちらにも、照合した範囲では「ベッドを登録すると周囲を自動で保護し、3日間は変更できない」という一連の仕様は確認できません。GNの半径5ブロック・上下5ブロック・復帰猶予200 tickは引き続き仮設定です。緑色の粒子や右上のアイコンから効果の種類を推測して付与する処理は加えていません。

<a id="source-kick"></a>

### GN-027・GN-106　窓と木製トラップドア

[Part 1 2:35.500付近](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=155s)では、足が出てガラスが割れます。ハシゴで上を向いて木製トラップドアを壊せたという補足と、配布原版を照合しました。

- [Kick! 1.2.0](https://www.curseforge.com/minecraft/mc-mods/kick/files/8856893)はVキー、ガラス破壊は既定で有効。木製扉と木製トラップドアの完全破壊は `kickBreaksWoodenDoors` を参照し、既定は無効です。本家でこの設定を変えていれば両方の動作を説明できます。VキーはGNの割り当てとも同じですが、本家側の入力表示は未確認です。
- [Mighty Foot Engaged 1.0.0](https://www.curseforge.com/minecraft/mc-mods/mighty-foot-engaged/files/8811647)はGキー。ガラス破壊は可能ですが、トラップドアに対して確認できたのは開く処理でした。
- [Kick & Shatter](https://www.curseforge.com/minecraft/mc-mods/kick-shatter)の公開説明では走って衝突することが条件です。上向きの動作の根拠にはなりません。

0.5.3ではKick!の採用を保留しました。[0.5.4の実機検証と採用結果](#kick-054)に、通常の木製扉とハシゴを含む比較を追記しました。

<a id="source-native"></a>

### 原版の既定値とパックの有効値

下表の数値は原版のクラス・データ、GNの設定、実クライアントに読み込まれた値を突き合わせた結果です。ゲーム内の値を示します。動画側の設定は、実際に画面から読めたものに限って本家の値と判断します。

| GN番号・根拠 | 原版 | GN Frontier 0.5.3 |
| --- | --- | --- |
| GN-004・005　[Part 2 11:10](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=670s) | Createのハンドクランクは板材3＋安山岩合金。プロペラは鉄板4＋安山岩合金。ファンはシャフト・ケース・プロペラ。 | 粗悪な鉄、銅線、アルミくずを使う[別レシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js)。原版のクランクの製作IDは無効。 |
| GN-006　[Part 5 10:38](https://www.youtube.com/watch?v=OPb2IdihiLI&t=638s) | TFMGの石灰砂は石灰岩を粉砕ホイールで加工。 | 原版を残して[石臼加工](../overlay/kubejs/server_scripts/gn_frontier_part5.js)を追加。実機で両方の加工種別を確認。 |
| GN-011・035　[Part 2 2:54](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=174s) | Survival Instinctのマスク原版は鋼鉄を直接要求しない。Hazardousには危険源とマスクの仕組みがある。 | [鋼鉄を直接要求するGNレシピ](../overlay/kubejs/server_scripts/gn_frontier_video_fixes.js)と、独自のY40未満判定・フィルター消費。原版のマスクや低酸素アイコンだけで本家のガス処理は特定できない。 |
| GN-013　個人別収納 | Lootrの再補充間隔は24000 tick、全収納の再補充は既定で無効。 | [配布設定](../overlay/config/lootr-common.toml)でも全体は無効で対象リストは空。すべての箱が1日ごとに復活するわけではない。家具の一部はGNの処理。 |
| GN-026　釣り竿ゾンビ | Enhanced AIの装備候補はゾンビ・ハスク・ドラウンド・村人ゾンビ。装備抽選0.07、射程24、強制引き戻し60 tick。 | 実機でも同じ値。GNの[設定](../addon/src/main/java/local/gnfrontier/PrototypeConfig.java)にある16分の1・射程16はEnhanced AI未導入時だけの予備処理。保護対象の除外はGN側。 |
| GN-029　[Part 2 0:26](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=26s) | PetiteInventory、TinyInv、Expertに所持品関連の処理がある。 | 枠の寸法はPetiteInventory、[ホットバー5枠](../overlay/defaultconfigs/tinyinv-server.toml)はTinyInv。Expert側は `itemSizes = false` で重複を止めている。 |
| GN-033・114　[Part 3 0:55](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=55s) | Mining FarmsでGTX 480は速度0.30・生産性0.01・電力120・水1.2、Q6600は0.18・0.01・35・0.35。 | 原版の部品値は実機でも一致。表示を小数に整形。[5組の相互変換](../overlay/kubejs/server_scripts/gn_frontier_mining_farms.js)でGTX 480等の原版レシピを置換。[GNリグ](../addon/src/main/java/local/gnfrontier/Infrastructure.java)の消費・入金は別計算。 |
| GN-036　[Part 2 3:01](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=181s)・[Part 5 0:43](https://www.youtube.com/watch?v=OPb2IdihiLI&t=43s) | Deep Divingには低酸素と失神の別のアイコン、圧力の計算処理がある。 | 実機で局所水面基準、直線モード、圧力単位当たり10ブロック、無装備の定格6、急変判定の差4。低酸素の減少量7、回復量5。GNの旧低酸素処理は無効。 |
| GN-037　[Part 2 8:14](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=494s) | Anomaly Zone 2.1の `AzSettings` は90〜120分、屋根による保護あり、ダメージ間隔2秒。 | [GNの間隔は60〜90分](../overlay/config/anomalyzone-settings.json)。2秒と屋根保護は維持。画面の「エミッション警報。屋内に避難してください」に合わせ、用語を統一。通知の翻訳キーをゲーム内で確認。 |
| GN-116　[Part 3 11:54](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=714s) | Immersive LanternsはCuriosのベルトタグと動的照明の登録処理を持つ。 | 通常・魂のランタンを実機のタグで確認。鉄と松明の製作経路は[KubeJS](../overlay/kubejs/server_scripts/gn_frontier_part3.js)。 |
| GN-118　[Part 4 1:45](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=105s) | Create: Biotechは安山岩合金を使った変換。速度係数24、上限256 RPM、応力係数4、区間上限1024。 | [手元のベルト1個で変換](../overlay/kubejs/server_scripts/gn_frontier_part4.js)を追加し、原版変換も有効。実機が返す速度係数480は1 tick単位への換算で、秒単位の24と同じ設定。 |

工業設備の外観候補は、[CMG: Parade Protocol](https://www.curseforge.com/minecraft/texture-packs/create-military-grade-parade-protocol/files/8132633)と[CMG: Steel Signal](https://modrinth.com/resourcepack/create-military-grade-steel-signal/version/gfEPqm7P)のForge 2.0.0を比較。両者のハンドクランクのモデル定義はバイト単位で同じですが、グリップとファン側面の画像が違います。[11:55の映像](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=715s)の色は光源とシェーダーにも左右されるため、両方とも比較対象に留めました。

<a id="audit-052"></a>

## 0.5.2　Part 5までの実装漏れと検証

2026-12-17に確認。0.5.1の「一部・暫定」72件を[機能とGN番号で分類](PART5_GAPS.md)しました。元の手掛かりは各回の記録、保存済みの字幕、[PDAの比較表](../pack/pda-reference-0.2.8.json)です。過去バージョンの節にある「未実装」は当時の状態です。

<a id="audit-shaft"></a>

### GN-010・GN-119　製鋼前のシャフト

[Part 4 0:40〜0:48](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=40s)では、シャフトと歯車の製作には鋼鉄が必要で、序盤は完成品を回収すると説明されます。原版の水没モールの `floodedmalll3ya_2_3_2` にはシャフト・ベルト・ギアボックスがあります。粗悪な鉄だけでシャフトを作れた[レシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js)を変更しました。既設品の回収と、精密機構の組み立てなど別の加工の副産物は維持します。

実機の製作判定で粗悪な鉄2個・安山岩合金2個ではシャフトができず、安山岩合金の切断レシピも無効。鋼鉄2個で8本、手元にシャフトがある場合のプレス、石臼、ミキサー、白色のベッドまで既存の製作経路を確認しました。**2個から8本という比率はGN設定**です。建物から部品を集めて製鋼する全工程を通してプレイした試験ではありません。

<a id="audit-fixtures"></a>

### GN-012・GN-015・GN-094・GN-121　商品棚・自販機・ATM

[Part 4 3:29〜3:41](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=209s)で棚から食料、自販機から飲料、レジから現金と説明。[3:43〜3:51](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=223s)ではATMの破壊も金策になることに言及します。[4:15の125ドル](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=255s)はレジから回収した合計です。ATMの額面と枚数は映っていません。

| 原版の配置と対象 | 0.5.1 | 0.5.2 | 本家で不明な点 |
| --- | --- | --- | --- |
| 水没モールの `goodsshelves_2` 〜 `_6` | 空 | [缶詰など食料](../overlay/kubejs/data/gnfrontier/loot_tables/blocks/goods_shelf.json)から1個。原版の空棚 `goodsshelves` は除外 | 食料の種類、個数、抽選率 |
| 同じモールの `vendingmachine` と `_2` 〜 `_4` | 空 | [炭酸飲料など](../overlay/kubejs/data/gnfrontier/loot_tables/blocks/vending.json)から1個 | 自販機ごとの種類と個数 |
| 原版の複合建物 `mbd` 内の `atm` | 対象の建物が抽選されず、機械自体も空 | [通常型のATM](../overlay/kubejs/data/doomsday_decoration/loot_tables/blocks/atm.json)から10ドル紙幣3枚。別型 `atm_2` は除外 | 本家のATMの型・設置場所・金額。30ドルはレジ1台の現行上限29ドルを超える仮の金額 |

ChaosZPackの建物パーツで `mbd` の地上階に通常型ATMが計12台あり、従来は選択されない商業地区だけがこの建物を指定していました。[住宅都市](../addon/src/main/resources/data/gnfrontier/lostcities/citystyles/residential_city.json)に重み0.0125で追加し、郊外は定義を継承。実クライアント上で原版の複合建物抽選を固定乱数で各1万回試し、住宅都市48回・郊外21回・工業と軍事は0回でした。これは候補の抽選数です。建物は4×11チャンクの場所を必要とし、最終的な配置率は未計測です。

[対象タグ](../overlay/kubejs/data/gnfrontier/tags/blocks/fixture_drops.json)に一致する原版ブロックにだけ適用します。既存の同型ブロックでも破壊時に有効です。0.5.2でプレイヤーの設置として記録された場所では払い出しを抑止します。過去に未記録だった設置分と自然配置は区別できません。修正前後で同じ破壊時の戦利品処理を呼び、変更した10型を乾燥・水没の条件を交互に各80回検査。設置済みの記録がある場合は各型0件でした。通常の空棚・別型ATMの出力も0件です。

<a id="audit-pda"></a>

### GN-030・GN-032・GN-040・GN-046・GN-099　財布とPDA販売

[Part 1 7:53](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=473s)の財布未装備表示と、[Part 3 11:30〜11:36](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=690s)の16個30ドルの買い物を区別しました。0.5.1には30ドルの商品がありませんでした。現在は[商品表](../addon/src/main/java/local/gnfrontier/core/Economy.java)と[個別データ](../addon/src/main/java/local/gnfrontier/MarketGoods.java)に同じ1セットを登録し、日本語名を付けています。本家の商品内部IDは未確定のため、GNで既に入手できる同種の品を使いました。

未装備時は「財布が見つかりません」と口座、装備時は口座と財布を別々に表示します。実機で口座0ドル・簡易財布65ドルから2回購入し、財布は35ドル、5ドル、受取合計32個。3回目は残高不足となり、在庫も所持数も変化しませんでした。既存のGN口座から差額を支払う拡張は維持しています。[本家の連携元についての根拠](#pda-linkage-evidence)

<a id="audit-requests"></a>

### GN-031・GN-063・GN-069・GN-099　日替わり依頼

[Part 1 8:00〜8:04](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=480s)と[Part 2 1:18](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=78s)の4件を、比較用の見本から[実際の依頼候補](../overlay/kubejs/data/gnfrontier/daily_missions/catalog.json)に移しました。従来の納品・地上討伐の枠を維持し、残る1枠に対象の4件から1日最大1件を抽選。既存の受注内容・報酬は保持し、同一内容の再掲示を防ぎます。枠、抽選順、依頼主と本文はGN側の設定です。

| 依頼 | 確認した条件 | 受け取った報酬 |
| --- | --- | ---: |
| ジャンク屋 | 旧式の制御基板8枚 | 300ドル |
| 装甲輸送路 | 対象車両2両 | 3,000ドル |
| 海の藻屑 | 船舶1隻 | 1,500ドル |
| 空の害虫 | 指定の機体1機 | 3,000ドル |

基板の元IDは未特定です。GNではAnomaly Zone原版の `anomalyzone:control_board` を使用し、表示を[旧式の制御基板](../overlay/kubejs/assets/anomalyzone/lang/ja_jp.json)に合わせました。原版の電子機器保管庫などの戦利品に含まれます。

実クライアントの統合サーバーで、通常の抽選から得た4件を受注し、進捗保存・復元と報酬受け取りまで確認。車両の判定には検証用のイベント入力を使いました。基板7枚では失敗し、8枚で納品。重複イベントと再請求で進捗や報酬は増えません。[Part 3 3:50](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=230s)の期限切れ通知も追加しました。日付切替直前に時刻を合わせ、朝を迎えると通知が1回出て、開いたままの依頼画面が新しい一覧に切り替わりました。

<a id="audit-defense"></a>

### GN-023・GN-030・GN-034・GN-107　襲撃と登録ベッド

[Part 5 12:12〜12:30](https://www.youtube.com/watch?v=OPb2IdihiLI&t=732s)ではランク7は投入戦力についての説明です。敗北条件は襲撃による登録ベッドの破壊として扱いました。[ベッド破壊処理](../addon/src/main/java/local/gnfrontier/RegisteredBedGoal.java)が実際に登録ベッドを取り除いたとき、[対象プレイヤーの一致と襲撃の期限](../addon/src/main/java/local/gnfrontier/core/Campaign.java)を照合します。本人に防衛失敗を通知し、PDAの「記録」から東西別に累計回数、直近の日付と座標を確認できます。

原版の東側NPCを用いて、実際のベッド破壊処理、PDAへの通知、保存・復元、記録画面を検査。プレイヤーの撤去、別のプレイヤーを対象にした襲撃、期限切れの襲撃は敗北0件でした。対象者本人への有効な襲撃は1件だけ記録。残高2,048ドル・東側評価−55・警戒度76・再登録の基準時刻は不変でした。検証では襲撃対象と期限を設定し、破壊処理から試しました。自然発生の襲撃を最後まで待つ試験や、複数人での実接続は行っていません。

[11:46〜12:19](https://www.youtube.com/watch?v=OPb2IdihiLI&t=706s)の到達不能判定と初回からの航空戦力投入は、機種と判定条件の確認待ちです。[12:26〜12:42](https://www.youtube.com/watch?v=OPb2IdihiLI&t=746s)の差し押さえ期間、賠償額、信用の変化量と回復条件も不明です。**敗北による残高・評価・信用・取引条件の変更は行いません。** 登録ベッドを失ったときの保護解除と再登録の待ち時間は従来どおりです。

<a id="audit-bed"></a>

### GN-021・GN-024　寝床の使用と持ち帰り

[Part 1 3:32](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=212s)の使用拒否と、[Part 3 5:00](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=300s)の病院での登録は別の挙動です。[不衛生な寝床のタグ](../overlay/kubejs/data/gnfrontier/tags/blocks/unhygienic_beds.json)はDoomsday Decorationのベッドを対象にします。通常の自然生成ベッドは[回収できない](../addon/src/main/java/local/gnfrontier/BedLoot.java)一方、壊れていなければ復帰先に登録できます。実機で設置者の記録がない通常ベッドを登録でき、破壊時の回収は0件でした。不衛生なベッドのタグも読み込みを確認。従来の台帳の「自然生成品での登録を拒否」という記述を修正しました。

<a id="audit-ladder"></a>

### GN-027・GN-106　ハシゴ上の蹴り

[Part 1 2:34](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=154s)の窓と、別途報告のあったハシゴ上の動作を区別しています。実機でハシゴにつかまり、上を向いたプレイヤーの[サーバー側の打点判定](https://github.com/syarukasu/GN-Frontier/blob/3e9c8e0d82b6279b4790e7618c94963ca4ae3b57/addon/src/main/java/local/gnfrontier/WindowKick.java)を実行しました。頭上のオークのトラップドアだけが壊れ、ハシゴと鉄のトラップドアは残り、水平方向への移動量は0でした。Vキーの入力経路と通常の木製ドアについては、[0.5.4で再検証](#kick-054)しました。

<a id="audit-local"></a>

### GN-042・GN-049・GN-090　既存ワールドと測定範囲

廃車の衝突判定の修復と、欠けた車体を新たに置く処理は分けています。既存チャンクで意図的な撤去と欠損を判別できないため、片側だけ残った車体は自動で建て直しません。新しく配置する廃車は[前後を一組として確認](../addon/src/main/java/local/gnfrontier/VehicleAssemblies.java)します。

0.5.2の実機で現行の `gn_azzz15flat_nature` を使い、[過去の測定](../pack/validation-0.2.4.json)と同じ32,768ブロック四方を20×20の区画に分けて各1点を抽出。今回の別シードでは400地点中334地点（83.5%）が都市判定でした。住宅161、工業107、軍事66です。旧シードの321地点（80.25%）との違いにはシードの影響があり、全ワールドの面積比や変化量は推定していません。

<a id="ep05-status"></a>

## 0.5.1時点のPart 5の実装状況と未確定点

2026-12-11公開。既存のGN番号を引き継ぎ、原版と設定に差があった箇所を0.5.1へ反映しています。[Part 5](https://www.youtube.com/watch?v=OPb2IdihiLI) · [改変ID台帳](../pack/modification-id-register.json)

<a id="ep05-industry"></a>

### 工業とベッド

| 映像・GN番号 | 確認した動作とGN側の変更 | 残る確認 |
| --- | --- | --- |
| [10:20–10:28](https://www.youtube.com/watch?v=OPb2IdihiLI&t=620s) **GN-119** プレス | クラフト画面の中央列に上からシャフト、鋼鉄歯車、粗悪な鉄ブロックが各1。Create本体のプレスを使い、製作レシピをKubeJSで差し替えました。2つ目の鉢はPart 4の既存レシピで作れます。[プレスのレシピ](../overlay/kubejs/server_scripts/gn_frontier_part5.js#L2) · [Part 4の工業](#ep04-industry) | 回収ルートの続きは下記。 |
| [10:33–10:43](https://www.youtube.com/watch?v=OPb2IdihiLI&t=633s) **GN-006／010** 石灰砂 | 石灰岩を石臼で砕き、品質を上げた鉄と鋼鉄に使うと説明。TFMG原版の `tfmg:limesand` と原版の石灰岩粉砕レシピを照合。GNでは石臼の加工を追加し、既存の粗悪な鉄の精製材を石灰砂に変更。[石臼](../overlay/kubejs/server_scripts/gn_frontier_part5.js#L9) · [鉄の精製](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L41) | 製鋼時の材料構成・比率、築炉に必要な耐火レンガの入手先。 |
| [10:45–11:04](https://www.youtube.com/watch?v=OPb2IdihiLI&t=645s) **GN-009／119** バッテリーとカゼイン接着剤 | 鉢付きのプレスで廃バッテリーから金属くずと酸性液体を回収。石灰砂、牛乳、酸をミキサーで混ぜ、接着剤を作ります。GNはバッテリー1個から酸1バケツ分を得て、酸と牛乳を各250 mBと石灰砂1個で接着剤1個に加工します。[加工レシピ](../overlay/kubejs/server_scripts/gn_frontier_part5.js#L17) · [材料の登録](../overlay/kubejs/startup_scripts/gn_frontier_part5.js) | 本家の酸・接着剤のアイテムID、量、加工時間は未特定。GNの液量と接着剤アイコンは暫定。 |
| [11:06–11:14](https://www.youtube.com/watch?v=OPb2IdihiLI&t=666s) **GN-021** 丈夫な布と白色のベッド | 布切れとカゼイン接着剤を2×2で組み合わせて丈夫な布を製作。クラフト画面で丈夫な布3枚の下に木材3個を置きます。GNでは下段に原木タグを使用し、白色のベッド製作から既存の復帰地点登録へつなぎます。[レシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L49) · [登録処理](../addon/src/main/java/local/gnfrontier/RespawnRules.java) | 本家の木材タグの受け入れ範囲。 |
| [3:00–3:10](https://www.youtube.com/watch?v=OPb2IdihiLI&t=180s)・[12:54–13:04](https://www.youtube.com/watch?v=OPb2IdihiLI&t=774s) **GN-010／011** 弾薬と奥地への進行 | 旧式弾に亜鉛・銅・鉛を使い、奥地へは鋼鉄から作るガスマスクが必要と説明。GNには既存の取得・製作経路があります。 | 映像では弾薬のレシピと製鋼設備の全工程は未提示。次回予告はボルトマートの耐火レンガと病院攻略。 |

<a id="ep05-market"></a>

### 武器・潜水

| 映像・GN番号 | 確認した動作と現在の状態 | 残る確認 |
| --- | --- | --- |
| [0:19–0:37](https://www.youtube.com/watch?v=OPb2IdihiLI&t=19s) **GN-124** フレンチネイル | PDAの50ドル販売、武器名と通常19・強攻撃28の説明を確認。既導入のTrench Tacticsに `gwg:french_nail` があり、原版の攻撃倍率1／1.5とクールダウン0.5秒／1秒が一致。原版の基礎補正+8に、専用MODで同アイテムだけ+10を追加。プレイヤー基礎1を含めた状態で19、強攻撃は28.5。PDAの既存商品ID・価格を利用。[攻撃補正](../addon/src/main/java/local/gnfrontier/MarketGoods.java#L46) · [PDA商品表](../addon/src/main/java/local/gnfrontier/core/Economy.java#L36) | 0:30には窓ガラスが割れる。武器で直接破壊したのか、別の蹴り操作かは未確定。 |
| [0:43–0:57](https://www.youtube.com/watch?v=OPb2IdihiLI&t=43s)・[5:07–5:15](https://www.youtube.com/watch?v=OPb2IdihiLI&t=307s) **GN-036** 水圧・潜水ガス | 拠点の水流を降下中に圧力ダメージを受け、潜水に窒素・ヘリウムを使うと説明。既導入のCreate: Deep Divingに圧力障害、窒素・ヘリウム、ガスの混合機があり、既存の日本語化を使います。[日本語表示](../overlay/kubejs/assets/deepdiving/lang/ja_jp.json#L41) | 映像側の発症深度、降下速度の閾値、ガスの配合と本家設定。 |

<a id="ep05-mall"></a>

### モール・敵・拠点の襲撃

| 映像・GN番号 | 新たに確認できたこと | GN Frontierとの差・未確定点 |
| --- | --- | --- |
| [1:19–1:29](https://www.youtube.com/watch?v=OPb2IdihiLI&t=79s)・[3:15](https://www.youtube.com/watch?v=OPb2IdihiLI&t=195s) **GN-123** 歩兵スポナー | [Part 4の9:43](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=583s)で累計停止、Part 5で残したスポナーが復活するとの説明。地上1・2階の指定した空スポナーだけ1体ずつ出現。成功時だけカウントし、休止期限をブロック単位で保存。[対象判定](../addon/src/main/java/local/gnfrontier/CityContents.java#L37) · [休止処理](../addon/src/main/java/local/gnfrontier/mixin/MallSpawnerMixin.java) | GN既定は6体、24,000 tick休止の後に通常の待ち時間が再開。元の提供元、上限、復活条件と各区画の兵種は未確定。[設定](../addon/src/main/java/local/gnfrontier/PrototypeConfig.java#L37) |
| [3:27–3:37](https://www.youtube.com/watch?v=OPb2IdihiLI&t=207s)・[9:00–9:05](https://www.youtube.com/watch?v=OPb2IdihiLI&t=540s) **GN-119** 歯車 | 上階のキッチン引き出し2か所から大型の鋼鉄歯車を1個ずつ回収。1階の樽には通常の鋼鉄歯車が別々の枠に2個。原版の収納と隣接ブロックを照合し、[樽](../overlay/kubejs/data/gnfrontier/loot_tables/chests/gn119_mall_barrel.json)と[上階の引き出し](../overlay/kubejs/data/gnfrontier/loot_tables/chests/gn119_mall_upper.json)を分けた。 | 原版内の対象区画は推定。各収納の[抽選の重み](../overlay/kubejs/data/gnfrontier/lostcities/conditions/gn119_mall.json)はGN設定。Part 4の[厨房隣のチェスト](#ep04-mall-followup)も維持。 |
| [5:23–5:29](https://www.youtube.com/watch?v=OPb2IdihiLI&t=323s) **GN-120** 消防設備 | 水没した小型モールで、木の柱に付いた赤い側面・灰色の枠の設備をツルハシで壊す。ChaosZPack原版の `floodedmalll3ya_2_1_0` に水没した `doomsday_decoration:firehydrant_2` があり、同じ位置の上層区画にも同型がある。GNでは設備のルートテーブルからSuffuseの消防斧を1本ドロップするよう変更。[設備のルートテーブル](../overlay/kubejs/data/doomsday_decoration/loot_tables/blocks/firehydrant_2.json) | GNでは同じ設備ブロックの共通ドロップとして扱うため、同型がある学校にも適用されます。本家のモール外での入手条件と、消防斧そのもので切れるブロックは未確定。[斧の原版](#ep04-mall-followup) |
| [8:06–8:18](https://www.youtube.com/watch?v=OPb2IdihiLI&t=486s) **GN-012／059／079** 九九式短小銃 | 大型モール内の収納から紫のエピック品を回収。既導入のGunpowder Revolutionに `hamster:type99` が収録されています。 | 対象収納と抽選率、紫の品質を決める仕組みは未確定。 |
| [1:56–2:10](https://www.youtube.com/watch?v=OPb2IdihiLI&t=116s)・[7:08–7:25](https://www.youtube.com/watch?v=OPb2IdihiLI&t=428s) **GN-019／073／088** スリザーの巣 | 隣のビルの各階にクイーンがいて、モール地下にスリザーが大量にたまる。既導入のSkarrier Mobs原版に、仲間を呼ぶ `skarrier_mobs:slither_matriarch` がいます。[原版の説明](https://www.curseforge.com/minecraft/mc-mods/skarrier-mobs) | 巣の位置、建物内にクイーンが湧く条件、地下に大量にたまった原因を調査中。 |
| [3:55–4:08](https://www.youtube.com/watch?v=OPb2IdihiLI&t=235s)・[6:34–7:04](https://www.youtube.com/watch?v=OPb2IdihiLI&t=394s) **GN-034／073／086／088／125** バンディットと屋上車両 | 特殊個体の種類と「約1%」が[TACZ Bandits 1.2.5 Forgeの配布原版](https://www.curseforge.com/minecraft/mc-mods/tacz-bandits/files/9005690)の初期化処理と一致。Part 4のモンスターとの敵対も原版の既定動作と一致するため有力候補として導入。既存のChaosZProject: Bandits!は略奪者による襲撃を担当。 | 映像側の正式な採用MODと版は未確定。GNは原版の抽選を残し、陣営・遺体・自然湧き上限を接続。病院屋上の車両IDと配置条件は調査中。 |
| [11:46–12:44](https://www.youtube.com/watch?v=OPb2IdihiLI&t=706s) **GN-023／030／034** ランク7襲撃・口座差し押さえ | 高所・深部・上空のセーフゾーンなど、地上車両が到達できないと初回から航空戦力が来ると説明。ベッド破壊が敗北条件で、口座差し押さえ・賠償・信用低下が続く。 | GNではベッド狙いと増援を実装し、[0.5.2で防衛失敗の記録を追加](#audit-defense)。航空機の候補はSuperb Warfare用のAshVehicle。Forge版原版JARにF-35A／B・Su-57・B-2の登録データが揃っています。映像は口頭説明のため、本家の採用版・導入と、襲撃発動や金融処理の条件は未確定です。[AshVehicleの原版](https://modrinth.com/mod/ashvehicle/version/6aRMLtaH) |

#### モールの配置と割り当て

- **GN-094**　実際に選択される[都市スタイル](../addon/src/main/resources/data/gnfrontier/lostcities/worldstyles/ruined_city.json)からモール2種が抜けていたため、[住宅都市](../addon/src/main/resources/data/gnfrontier/lostcities/citystyles/residential_city.json)と[郊外](../addon/src/main/resources/data/gnfrontier/lostcities/citystyles/residential_edge.json)に復帰。旧住宅境界の重みを引き継ぎ、大型モールは0.0125、水没モールは0.125。生成率の百分率ではありません。
- **GN-119**　1階の緑の帯と鉄格子に合う `bigmall_4_2_2` で上向きの樽4基を対象にします。2階は `bigmall_4_3_3` の電子レンジの下と横、リサイクル箱に近い灰色のキッチン引き出し3基です。別の並びの引き出し6基は変更しません。元の収納に既存の中身や戦利品指定がある場合も上書きしません。[振り分け](../addon/src/main/java/local/gnfrontier/CityContents.java#L20)
- プレイヤーが映像で得た個数を手掛かりに、樽は1/4で2個、引き出しは2/3で1個を追加します。各収納で独立に抽選し、モール全体で必ず2個には固定しません。Lost Citiesの12%の空抽選が先にあります。対象外は既存の住宅・家具の処理を維持します。
- **GN-123／125**　ChaosZPack 1.4.1 TacZのモール内の未設定スポナー60基のうち、地上は37＋4基。地下19基、既に出現対象のあるもの、別の建物には適用しません。`serverconfig/gnfrontier-server.toml` の `[rules]` にある `mallInfantryLimit` と `mallInfantryCooldownTicks` で変更できます。`In Control!` の自然湧き上限とは別に扱います。
- **GN-120／121**　Doomsday Decorationの通常設定でブロック破壊時の戦利品が消えていました。専用MODで[2ブロックだけ](../overlay/kubejs/data/gnfrontier/tags/blocks/fixture_drops.json)を[抑止対象から除外](../addon/src/main/java/local/gnfrontier/mixin/DoomsdayDropsMixin.java)し、KubeJSの消防設備と[レジ](../overlay/kubejs/data/doomsday_decoration/loot_tables/blocks/cashregister.json)の表を有効にしています。

#### Part 5の原版候補とGN独自部分

| 区分 | 採用と根拠 | 残る差 |
| --- | --- | --- |
| 原版を継続 | Create、TFMG、Create: Biotech、Create: Deep Diving、Survival Instinct、Jack’s Economy、Trench Tactics、Suffuse、ChaosZPackとDoomsday Decoration | レシピ・抽選・決済・一部の表示や補正はGN側。PDAの元の拡張は[未特定](#pda-linkage-evidence)。 |
| **GN-125** 有力な原版 | TACZ BanditsのForge版を追加。配布元のファイル番号9005690。2つの配布URLから取得したJARのSHA-256は一致。 | 本家のMOD一覧そのものは未入手。スポナーの累計と回復はGNで補完。 |
| 導入保留 | AshVehicleは機種の候補。FPVの追加MODは[GN-122](#ep04-drone)を継続。 | 見た目・固有IDが未確認。ランク7の賠償や差し押さえも数式が不明で、残高や信用を推測で変更していません。 |

<a id="ep05-verification"></a>

### 0.5.1の検証

2026-12-13、Forge 47.4.20の実クライアントで検証用ワールドを開き、終了時はタイトルに戻して正常終了。テスト用ヘルパーは配布対象外です。

| GN番号 | 実施した検査と結果 | 検証の範囲 |
| --- | --- | --- |
| GN-001〜006／008〜011／021／030／063／116／118／119 | KubeJSは起動3本、サーバー8本がエラーなし。レシピ205追加、263削除、変更3、登録失敗0。主要21件の登録を照合。作業台、ランタン、ベルト、工業機械、布、白色・赤色のベッドなど12件で実際のクラフト結果を確認。羊毛ベッド、木のツルハシ、板材だけの作業台は成立しない。 | 全レシピの遊び始めからの通し試験は未実施。[自動検査](../tools/test_progression.js)はレシピ登録と内容を検査。 |
| GN-006／009／021／119 | 石灰岩を入力にできる石臼加工は石灰砂の1件。Create実装の鉢でバッテリーから金属くず1個と酸1,000 mBを回収。牛乳なしでは混合不成立。石灰砂3個と牛乳・酸各1,000 mBから接着剤3個を作り、液体各250 mBが残った。 | 鉢の入力・出力、レシピ照合と適用を実行。動力伝達からの連続操業は未試験。 |
| GN-094／115／119 | 原版の複合建物抽選を固定乱数で各1万回実行。住宅都市で大型40回・水没390回、郊外で大型39回・水没387回。工業・軍事はともに0回。ゲーム内の原版パーツと条件名を照合。既存チェスト・樽・上階の各専用表を100回ずつ引き、通常100個・通常200個・大型100個。 | [条件の検査](../addon/src/verification/java/local/gnfrontier/CityContentsVerification.java)は16,800分点。建物選択後には地形や空間の制約があり、この値は最終的な出現率ではありません。 |
| GN-120／121 | 修正前はいずれも空。修正後、水没状態での破壊ドロップをプレイヤーとツルハシの条件で照合。壁型設備から消防斧1本、レジから紙幣、別型の消火栓は空。 | 破壊時の戦利品処理を検証。ATM払い出しは[0.5.2で追加](#audit-fixtures)。斧による追加破壊は未確認。 |
| GN-073／086／123／125 | 原版パーツから地上37＋4基、地下0基に割り当て。実際のスポナー処理でバンディットが6体出現後、残り24,000 tickを保存。読み戻して休止中の出現0体、期限到達時に1体再開。陣営判定と27枠のインベントリを確認。 | 検証用に出現間隔・明るさを調整し、期限を進めて再開を確認。自然生成された建物内で丸一日経過させた試験は未実施。 |
| GN-040／075／124 | フレンチネイルの日本語名と主手での属性補正+8と+10を確認。副手と別の品に追加補正なし。PDAの価格は50ドル。 | 強攻撃の値は原版倍率による計算。敵への実測値ではありません。 |
| GN-030／031／062／082 | 固定した依存物で `jar check --rerun-tasks` が成功。旧依頼の読み込み、納品・復帰・マルチ用所持品の処理、サーバー互換性を検査。手元の全MODを使った追加検査で、Mixin 72か所とTaCZ連携52か所の参照先を確認。 | ロジックと参照先の検査。複数人での接続試験は未実施。 |
| GN-083 | 配布形式3種と取得処理の9テストが成功。手元用Prism ZIPの原版154ファイル、専用MOD 1本、設定・データ2,360件を照合。専用MODとKubeJSは実機確認時と同一。 | ZIPの整合性・構成・日本語設定までを確認。既存のPrismインスタンスとセーブは変更していません。 |

<a id="inventory-check"></a>

### 既存改変の棚卸し

[GN-001からの全件一覧](INVENTORY.md)を正本の[台帳](../pack/modification-id-register.json)とソースから生成します。調査番号だけの行に仮の実装先は付けていません。設定と原版の参照は配布対象ファイルを基準にしています。今回の「照合」はソース・登録値と参照先の点検で、過去の実機試験は該当バージョンの記録に限ります。

- 現行の新規ワールドは [gn_azzz15flat_nature](../overlay/defaultconfigs/lostcities-server.toml) を選択します。旧試験で参照する `wide`・`finished` と区別して検査します。
- 死亡時の消去、ベッドの登録と保護、敵の行動、PDA決済、衛星とNoahなどを既存IDのまま再分類。GN-044の修理動作、GN-122のFPV機など未確定の項目は実装済みに含めません。
- 手持ちPDAは旧セーブ用に登録だけを継続。Deep Diving導入中の旧低酸素処理、TaCZ Expertの重複する自然湧きと契約は無効です。

<a id="ep01-04-comparison"></a>

## Part 1〜4の改変と導入MODの照合

以下は0.4.2時点の記録です。0.5.1で更新したモール、消防設備、バンディット、歩兵スポナーは[Part 5の差分](#ep05-mall)と[GN番号別一覧](INVENTORY.md)を参照してください。

2026-12-06時点。再現パックの比較対象はGN Frontier 0.4.2の作業ツリーです。配布ロックはMOD JAR 143本、TaCZパック6個、リソースパック3個、シェーダー1個を指定し、専用MODはビルドで別に1本追加します。本家の完全な導入一覧と細かな配布版は未公表です。以下の「一致」は映像と原版で照合できた範囲を示します。[Part 1](https://www.youtube.com/watch?v=dqV4ANw9UhM) · [Part 2](https://www.youtube.com/watch?v=Cn_WhgMn5Bo) · [Part 3](https://www.youtube.com/watch?v=KN1-OTiO5MU) · [Part 4](https://www.youtube.com/watch?v=5zhhlr7_Bro) · [固定配布一覧](../pack/runtime.lock.json)

<a id="ep01-04-status"></a>

### Part 1〜4の実装状況と未確定点

映像と照合した主な要素について、GN Frontier 0.4.2に入っている処理と、本家側でまだ分からない点をまとめました。各行の時刻から映像を、改変ID台帳と実装リンクから根拠と変更箇所を確認できます。実機検証の範囲は各詳細欄に記載しています。[改変ID台帳](../pack/modification-id-register.json) · [Part 1〜3の詳しい根拠](#video-uncertainties) · [採用MODと再現パックの差](#ep01-04-mod-comparison)

| 映像・GN番号 | GN Frontierに入っているもの | 本家側でまだ分からないこと |
| --- | --- | --- |
| [Part 1 6:02](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=362s)・[Part 2 11:10](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=670s)　**GN-001〜011／053** 初期工具・金属加工 | KubeJSで粗悪な工具・クランク・プロペラ・ファンなどのレシピを変更。専用MODでかまどの利用条件を処理。[レシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js) | 赤黒い作業台が別ブロックか見た目の差し替えか。粗悪素材の正確なID、設備の加工条件、採用レシピの範囲。 |
| [Part 1 2:34](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=154s)・[Part 2 8:39](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=519s)　**GN-012／015／027／092／094／106／110／111** 都市・窓・廃車 | Lost Cities・ChaosZPackの都市、Doomsday Decorationの廃車を利用。GNの都市区分、収納の戦利品、Kick!によるガラス窓・木製扉・木製トラップドアの蹴破り、工具別の解体と回収を実装。[蹴りの対象](#kick-targets) · [都市と回収の分担](#implementation-ownership) | 本家の蹴りの設定と通常の木製扉の映像上の扱い。シード、構造物密度、収納の中身、廃車での素材別の個数と抽選率。 |
| [Part 1 7:32](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=452s)・[Part 2 4:20](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=260s)・[Part 3 5:00](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=300s)　**GN-021〜024／057** ベッド・復帰保護 | 専用MODで3日間の登録変更制限、自然生成の寝床の制限、復帰保護、敵のベッド狙いを再現。[復帰処理](../addon/src/main/java/local/gnfrontier/RespawnRules.java) | Sleep ReworkやExfilZonesで担う範囲。保護時間・半径、ベッド破壊時の扱い、対象外の敵やダメージ。 |
| [Part 1 7:52](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=472s)・[Part 2 6:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=360s)・[Part 3 11:28](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=688s)　**GN-030／031／032／034／038／046／097／099／107／117** PDA・財布・依頼 | CampChatのPDA、Xaeroの地図、Jack’s Economyの財布、FTB Quests／Teamsを導入。売買、財布決済、依頼、評価・市場解放、通信途絶をGNで再現。[連携の根拠](#pda-linkage-evidence) | PDAの連携を提供する実装。FTBが依頼進捗の保存先か、Jack’s EconomyのAdmin Shopまで使うか。依頼更新・在庫・評価の設定。 |
| [Part 1 7:54](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=474s)　**GN-101** 武器修理キット | HBMのケースを代用し、専用MODでTaCZ武器の耐久を回復。[修理処理](../addon/src/main/java/local/gnfrontier/WeaponRepairKit.java) | $300の暗色ケースの正確なアイテムIDと提供元。修理操作と回復量。 |
| [Part 2 0:26](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=26s)　**GN-028／029／076／077／093／108** 銃の補正・所持品 | TaCZ Attributes系、Petite Inventory、TinyInvを導入し、GNで5枠の挙動を補う。[5枠の処理](../addon/src/main/java/local/gnfrontier/HotbarRules.java) | 銃の補正値の範囲、品目ごとの占有サイズ、追加枠とTaCZ互換版。 |
| [Part 2 2:54](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=174s)・[8:06](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=486s)　**GN-035〜037** ガス・ブラックアウト・エミッション | 地下ガスは専用MODで再現。低酸素症と暗転はCreate: Deep Diving、エミッションはAnomaly Zoneの原版を使用。[環境処理](../addon/src/main/java/local/gnfrontier/EnvironmentEvents.java) | 地下ガスの提供元、低酸素との連携、暗転の発症・回復条件。エミッションの警報・屋内判定の調整。 |
| [Part 1 2:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=130s)・[Part 3 0:02](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=2s)　**GN-039／045／054** Project Noah・宇宙 | Ad Astra・Creating Space・Cosmic Horizonsを導入。衛星・地球の複製・大気改変にGN実装あり。[宇宙の処理](../addon/src/main/java/local/gnfrontier/NoahLandscape.java) | OPの装置・機体のIDと、Project Noahの進行を提供するMOD。 |
| [Part 3 0:16](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=16s)　**GN-033／114** 監視塔・PC部品 | ChaosZPackの塔にGNの廃監視端末を配置。Mining Farms原版を導入し、回収表と部品互換を追加。[第3話の実装](#ep03-implementation) | 電力供給元、回収率、部品の組み立てと設計図のつながり。 |
| [Part 3 2:02](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=122s)　**GN-025** 死亡時の投棄品消失 | 専用MODで、同じディメンションの読み込み範囲内にある本人の投棄品まで消去。[死亡処理](../addon/src/main/java/local/gnfrontier/DeathRules.java) | 元MOD。他人が拾った品、未読み込みの場所にある品の扱い。 |
| [Part 3 3:28](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=208s)　**GN-115** 病院のブレイズ | 専用MODで新規生成された研究区画の空スポナー2基を実験体ブレイズ用に設定。[配置と設定](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java) | ブレイズの正確な出現場所、捕獲方法、病院の箱別の戦利品。 |
| [Part 3 3:58](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=238s)　**GN-063** AKS-74U設計図 | 日替わり「陸の王者」の達成報酬として実装。KubeJSでSuffuse GunSmokeのAKS-74Uに設計図を要求。[報酬とレシピ](#ep03-implementation) | 報酬の銃・設計図の正確なIDと、車両撃破を含む依頼の提供元。 |
| [Part 3 11:57](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=717s)・[Part 4 7:38](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=458s)　**GN-041／058／116** 腰のランタン | Immersive Lanternsの原版に鉄と松明のレシピを追加。Curiosのベルト装着は実機確認済み。[レシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L11) · [実機監査](#gn031-runtime-audit) | 矢が左側の光を遮る演出の出所と発生条件。 |
| [Part 4 1:40](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=100s)　**GN-118** パワーベルト | Create: Biotech 1.3.0を導入。KubeJSでベルトからの2×2変換を追加し、日本語化。[変換レシピ](../overlay/kubejs/server_scripts/gn_frontier_part4.js#L2) | 本家の採用版、速度や負荷が原版設定か独自調整か。 |
| [Part 4 0:14](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=14s)・[1:57](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=117s)・[8:37](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=517s)　**GN-119** 鋼鉄歯車・工業設備 | 大型モールの厨房隣のチェストにルートテーブルを追加。KubeJSで粗悪な鉄ブロック、泡立て器、ミキサー、鉢、石臼を実装。[歯車のルートテーブル](#ep04-mall-followup) · [レシピ](../overlay/kubejs/server_scripts/gn_frontier_part4.js#L8) | 本家のチェスト位置と歯車の確率、小型モールの鋼鉄部品ID、道路材と酸のID、牛乳との混合結果と製鋼の残り工程。 |
| [Part 4 3:06](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=186s)・[6:05](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=365s)　**GN-120** 消防斧 | Suffuse GunSmokeとLesRaisins Tacticalの原版で斧と強攻撃を採用し、日本語化。[消防斧の照合](#ep04-mall-followup) | 0.5.1で[壁型設備からの回収](#ep05-mall)を追加。斧自体で切れるブロックは未確定。 |
| [Part 4 3:39](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=219s)・[4:15](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=255s)　**GN-121** レジ・ATM | Doomsday Decorationのレジを壊すとJack’s Economyの1・5・10ドル札が落ちる。枚数は暫定。ATMの破壊時の払い出しは[0.5.2で追加](#audit-fixtures)。[レジのルートテーブル](../overlay/kubejs/data/doomsday_decoration/loot_tables/blocks/cashregister.json) | レジ1台の枚数と確率。ATMの提供元、額面、枚数、払い出しの条件。 |
| [Part 4 5:08](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=308s)・[7:53](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=473s)　**GN-019／073／088／096** 変異体・敵対 | Skarrier Mobsを導入。GNの陣営別ターゲット判定、自然出現の上限、夜に出たゾンビの強化あり。[敵の挙動](#ep04-mall) | 大型変異体・バンディットの正確な種類、沼地の出現条件、共通の敵を倒した後の優先順位。 |
| [Part 4 10:18](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=618s)　**GN-122** 敵FPV機 | Superb Warfare標準ドローンは導入済み。敵機の出現・鹵獲、ゴーグル必須、Rank連動の再現は未実装。[機体と操作の照合](#ep04-drone) | 白灰色の機体の正確なID。操作要件はDrone Warfareが候補。敵機の所有権の移行、持ち帰った後の扱い。 |
| [Part 4 9:43](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=583s)　**GN-123** 歩兵スポナー | GN既存の自然出現上限とスポナーへの兵種設定あり。0.5.1で[個別の休止と再開](#ep05-mall)を追加。[スポナーの調査](#ep04-mall) | ChaosZProject: Bandits!、TACZ Bandits、本家の生成設定のどれが停止を処理するか。停止までの人数と再開条件。 |
| [Part 4 4:00](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=240s)　**GN-032／034** 車両の鹵獲 | Superb WarfareとCombined Arms、GNの車両取引は導入済み。映像で言及した鹵獲の再現は未実装。[鹵獲の調査](#ep04-drone) | 乗員が降りる条件、取得・所有権の移行、燃料と修理、再読み込み後の状態。 |

#### 映像から正体や原因を絞りきれていないもの

| 映像で見えたもの・関連GN番号 | 現在の手掛かりと不明な点 |
| --- | --- |
| [Part 1 1:06](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=66s)の砂地で一瞬出る炎　**GN-037** | Anomaly Zoneは候補。炎を起こした現象やブロックが映らず、発火源・仕組みは未特定。 |
| [Part 2 3:34](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=214s)・[Part 3 7:26](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=446s)の死亡画面の英文　**未採番** | 提供元は未特定で再現は未実装。DeathQuotes 3.3／3.4と表示位置は似るが、文面の一致は得られていない。 |
| [Part 2 10:36](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=636s)のスクラップ類　**GN-040／047／055／109** | TFMG・Survival Instinct・独自素材が候補。映像で名前やIDが出ておらず、素材ごとの提供元と外観差し替えの有無は未特定。 |
| [Part 4 0:00](https://www.youtube.com/watch?v=5zhhlr7_Bro)の月の近くの明るい天体　**GN-039／045／054** | 天体名・種類・表示元が分からない。Ad Astra・Creating Space・Cosmic Horizonsは宇宙要素全般の候補で、この天体を特定できる表示はない。 |

### Part 4で増えた改変候補

12月2日公開のPart 4は、映像のフレームと字幕を照合しました。Part 1〜3は下段の既存記録を引き継いでいます。**GN-118**のパワーベルト、**GN-119**の工業レシピと大型モールの戦利品、**GN-120**の消防斧原版、**GN-121**のレジの紙幣を実装しました。序盤の鋼鉄部品の全回収経路、消防設備、ATM、GN-122〜GN-123は調査中です。[実装先の分担](#implementation-ownership) · [改変ID台帳](../pack/modification-id-register.json)

<a id="ep04-industry"></a>

#### 工業と序盤動力

| GN番号 | 動画で確認できたこと | 元MODの判定とGN Frontierとの差 |
| --- | --- | --- |
| **GN-119** 関連 GN-006／009／010／012／015／094 | 小型モールから取り付け済みのシャフト・歯車・ベルトを回収。大型モールではチェストの鋼鉄歯車を狙い、後半にキッチン側から1個を得る。鋼鉄製造前に完成部品を入手する進行。 [0:14–0:50](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=14s) · [1:19–1:33](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=79s) · [8:37](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=517s) | 原版の水没モール `floodedmalll3ya` に `create:shaft` と `create:belt` がある。大型モールの厨房は `bigmall_4_3_3` と照合。近接する1基を戦利品の追加先に選んだ。映像で回収した収納の位置と本家の抽選率、小型モールの鋼鉄部品IDは未特定。0.5.1までは粗悪な鉄2個で作れたが、[0.5.2で鋼鉄を要求](#audit-shaft)。[モールの照合と実装](#ep04-mall-followup) · [シャフトレシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L38) |
| **GN-118** 関連 GN-004／005／006 | ベルトを2×2で別の形に変え、ランニングマシンを作る。走るとファンが回り、追加機器で過負荷になったあと回転速度を調整する。動物も動力に使えると説明。 [1:40–1:55](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=100s) · [2:22–2:54](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=142s) | Create: BiotechのForge 1.20.1版1.3.0を採用。2×2の入力と出力を配布原版のアイコンと照合し、`create:belt_connector` 1個から `create_biotech:power_belt_connector` への変換をKubeJSで追加。原版の安山岩合金による変換も利用可能。走行動力には原版を使用し、関連の名前と説明を日本語化。[変換レシピ](../overlay/kubejs/server_scripts/gn_frontier_part4.js#L2) · [公式のForgeファイル](https://www.curseforge.com/minecraft/mc-mods/create-biotech/files/8675155) |
| **GN-119** 関連 GN-006／009／010／011／021 | 泡立て器は粗悪なアルミ5・粗悪な鉄2。粗悪な鉄ブロックは粗悪な鉄9。ミキサーは上から鋼鉄歯車・粗悪な鉄ブロック・泡立て器を各1。鉢は粗悪な鉄5をU字に配置。石臼は上から道路材・粗悪な鉄・石を各3。焼き付け字幕では牛乳と酸を混ぜると説明。設備は鋼鉄製造とベッド・ガスマスクへの進行に関わる。 [1:57 泡立て器](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=117s) · [2:01 鉄ブロック・混合の説明](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=121s) · [2:08 ミキサー](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=128s) · [2:13 鉢](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=133s) · [2:19 石臼](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=139s) | 5件をKubeJSで実装。粗悪なアルミは既存のアルミくず、鋼鉄歯車は `tfmg:steel_cogwheel` を使用。粗悪な鉄ブロックはKubeJSで登録し、Createの既存モデルを使用。石臼の道路材は既存の道路材候補から深層岩の丸石を暫定採用。道路材・酸のID、混合結果、鋼鉄までの全工程は引き続き調査中。[工業レシピ](../overlay/kubejs/server_scripts/gn_frontier_part4.js#L8) · [粗悪な鉄ブロックの登録](../overlay/kubejs/startup_scripts/gn_frontier_part4.js#L1) |

<a id="ep04-recipe-verification"></a>

**GN-118／119の検証**　KubeJSのイベントを模した検査で全6件の出力、材料、配置、Create原版4件の差し替えと粗悪な鉄ブロックの登録を確認。配布ロックのBiotech原版とPrism用ZIP内のJARをSHA-256で照合しました。Minecraft内でのクラフト・動力の実機確認は未実施です。

<a id="ep04-mall"></a>

#### モール・現金・敵

| GN番号 | 動画で確認できたこと | 元MODの判定とGN Frontierとの差 |
| --- | --- | --- |
| **GN-120** 関連 GN-012／027／059／063／079 | 小型モールの消防設備から消防斧を回収。ためのある強攻撃を使い、動画では威力38と説明。大型モールの突入時には破壊にも使える。 [3:06–3:24](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=186s) · [4:23–4:38](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=263s) · [6:05](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=365s) | **Suffuse GunSmoke 1.0.8 beta hotfixの公式ZIPを採用。** 赤い頭部と木の柄、LesRaisins Tacticalの強攻撃が映像に合う。現行の装備なしの基礎攻撃力に原版の加算値15を加え、倍率2.4を掛けると38.4。消防設備の配置、入手、ブロック破壊は調査中。Suffuseの既存IDとAKS-74U原版レシピを確認済み。[照合の詳細](#ep04-mall-followup) · [公式hotfix](https://www.curseforge.com/minecraft/customization/suffuse-gunsmoke/files/8178418) · [設計図レシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L16) |
| **GN-121** 関連 GN-012／030／056 | 小型モールで黒いレジを壊すと紙幣が落ちる。緑・青・紫の紙幣が映り、紫は「10ドル紙幣・価値 $10.00」と表示。帰還後にレジ回収分を$125と数える。 [3:39–3:45](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=219s) · [4:15](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=255s) | 水没モール原版の `doomsday_decoration:cashregister` と映像の黒いレジ、Jack’s Economy原版と1・5・10ドル紙幣の図柄が一致。Doomsday原版はレジ本体を落とすため、GNでは破壊ドロップをJack’s Economyの紙幣に変更。ATMで落ちる額面と枚数は未確認。[追加照合](#ep04-mall-followup) · [レジのドロップ](../overlay/kubejs/data/doomsday_decoration/loot_tables/blocks/cashregister.json) |
| **GN-123** 関連 GN-073／088／094 | 歩兵スポナーは湧かせ続けると止まると説明。モールには10個以上あるとされ、映像には中身入りのスポナーが複数映る。 [9:43–10:03](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=583s) | ChaosZProject: Bandits!、TACZ Bandits、本家独自の生成設定が候補。どのスポナーが累計上限を実施するかと上限値は未確認。GNのIn Controlによる自然出現の陣営別上限と、生成時にスポナーへ個体を設定する処理からは、同じ累計制限は確認できない。[現在の出現設定](../overlay/config/incontrol/spawn.json) |
| **GN-019／073／088／096** | 沼地のモール周辺に多数の変異体が出現。スリザーと大型個体、夜の速いゾンビ、バンディット・正規兵を確認。共通の敵が倒れた後にバンディットから再度撃たれる。 [5:08–5:39](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=308s) · [7:53–8:21](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=473s) · [8:52–9:10](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=532s) | Skarrier Mobs原版のSlither系が候補で、GNには1.1.2を導入済み。Skarrierの正確なスポーン条件、バンディットのモデルと戦闘中の優先順位は未確定。GNでは陣営に応じたターゲットと夜に出現したゾンビの補正を実装済み。[敵対判定](../addon/src/main/java/local/gnfrontier/FactionHostility.java) · [夜生まれの補正](../addon/src/main/java/local/gnfrontier/NightZombies.java) |
| **GN-041／058／116** | 水没区画から上がった後、刺さった矢で腰のランタンの左側が照らされにくいと説明。 [7:38–7:46](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=458s) | Immersive Lanternsと動的照明は既導入。矢が光を遮る演出の提供元、シェーダー設定、遮蔽条件は未確定。GNではランタンのベルト装着まで実機確認済み。[実機監査](#gn031-runtime-audit) |

<a id="ep04-mall-followup"></a>

**GN-119のルートテーブル**　大型モールでの鋼鉄歯車は、KubeJS配下のルートテーブル `gnfrontier:chests/gn119_mall_kitchen` が出します。この表が選ばれると、住宅用の戦利品表を1回引き、`tfmg:steel_cogwheel` を必ず1個加えます。Lost Citiesの区画条件 `bigbuildingsloot.json` は、厨房の北隣 `bigmall_4_2_3` にあるチェスト1基について、従来の重み30と5に、この表を重み35で加えます。チェストに戦利品表を割り当てる場合、その選択率は50%です。戦利品なしの設定は12%です。[ルートテーブル](../overlay/kubejs/data/gnfrontier/loot_tables/chests/gn119_mall_kitchen.json) · [Lost Citiesの区画条件](../overlay/kubejs/data/lostcities/lostcities/conditions/bigbuildingsloot.json#L14)

**GN-119の映像根拠**　8:37〜8:40の緑の壁、灰色の引き出し、コンロ2台と電子レンジが、ChaosZPack 1.4.1 TacZの `bigmall_4_3_3` に揃っています。この原版パーツに戦利品チェストがないため、GNは北隣の既存チェストを採用しました。本家の開封場面、収納位置、ルートテーブル、抽選率は未確認です。[映像](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=517s) · [ChaosZPack原版](https://www.curseforge.com/minecraft/mc-mods/chaoszpack-lostcities/files/7801045)

**GN-120の追加照合**　公式betaとhotfixで消防斧の定義が同一で、hotfixはZIP直読みを修正した版です。2つの公式CDNのSHA-256、旧版の原版登録ID 95件の存続、AKS-74Uの登録・レシピファイルの一致を確認。LesRaisins Tactical 0.4.3はプレイヤーの総攻撃力に攻撃倍率を掛けるため、原版の強攻撃は他の補正がなければ `(1 + 15) × 2.4 = 38.4` です。実際の出現・ドロップ・攻撃はゲーム内未検証です。[Part 4の威力説明](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=199s) · [公式版の説明](https://www.curseforge.com/minecraft/customization/suffuse-gunsmoke/files/8178418)

**消防斧で切れる範囲**　`suffuse:fire_axe` は `lrtactical:melee` の武器です。原版の強攻撃はエンティティ対象で、木材への斧としての採掘速度や特殊破壊は定義されていません。併用している `survival_instinct:fire_axe` は通常の `AxeItem` で、木材を斧として採掘できます。後者の動作を前者に追加するGN処理はまだありません。

**GN-121の追加照合**　3:39のレジ背面と浅い陳列かご、段差の橙色の柵を水没モールのモデル・配置と照合しました。紫札はJack’s Economy Forked原版の `ten_dollar_bill`、青札は `five_dollar_bill`、緑札は `dollar_bill` と図柄が一致。4:15の所持数は1ドル札65枚、5ドル札8枚、10ドル札2枚と読め、合計$125です。レジ1台ごとの枚数は特定できないため、GNではそれぞれ3〜9枚、0〜2枚、0〜1枚を暫定設定。Doomsday原版の爆発条件を維持し、Survival Instinctのレジ収納は従来の処理を使用します。Doomsday Decorationの通常型ATMには[0.5.2の変更があります](#audit-fixtures)。[映像の破壊場面](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=219s) · [紙幣の公式原版](https://www.curseforge.com/minecraft/mc-mods/flapjacks-economy-forked/files/7046330)

**0.4.2の検証**　Lost Cities原版のCodecで条件を読み込み、各区画に1,400通りの抽選値を与えて、対象のチェスト用条件だけで鋼鉄歯車の表が選ばれることを確認。対象外区画では原版の重みを維持しました。専用MODのビルドと配布形式3種の検証は通過。実際のワールド生成、消防斧の使用とレジの破壊はゲーム内未検証です。

<a id="ep04-drone"></a>

#### ドローンと軍需進行

| GN番号 | 動画で確認できたこと | 元MODの判定とGN Frontierとの差 |
| --- | --- | --- |
| **GN-122** 関連 GN-010／032／034／073／107 | 敵の小型ドローンが茂みで止まり、機体を回収して拠点へ持ち帰る。白灰色の4ローター機。FPVゴーグルと操作端末が必要で、敵兵器Rank III相当の段階を目安に説明。 [10:18–10:46](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=618s) · [10:50–11:05](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=650s) | 機体の外観はGN導入済みのSuperb Warfare標準 `superbwarfare:drone` が有力。標準にも操作端末はあるが、標準原版の説明にFPVゴーグル必須条件はない。ゴーグルと端末を要求する **[SBW] Drone Warfare** は操作要件の有力候補。ただし照合した追加機体は青いバッテリー付きで動画と異なる。照合JARの必須依存もSBW `[0.8.9]` で、GNの0.8.9.2とは一致しない。敵スポーン、鹵獲、Rank連動と適合版は未確定。現行PDAにある `superbwarfare:swarm_drone` の品目は回収された小型機と別項目。[SBW公式ソース](https://github.com/Mercurows/SuperbWarfare) · [Drone Warfareの公式ファイル](https://www.curseforge.com/minecraft/mc-mods/sbw-drone-warfare/files/9776097) · [PDAの商品表](../addon/src/main/java/local/gnfrontier/core/Economy.java) |
| **GN-032／034** | 損傷した車両から乗員が降りる場合を挙げて鹵獲について話す。Part 4中の操作・修理シーンは見当たらない。 [4:00–4:13](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=240s) | Superb WarfareとCombined Armsは既導入。乗員の離脱条件、所有権、燃料・補修の制約は映像で実行されるまで未確定。[車両取引](../addon/src/main/java/local/gnfrontier/VehicleMarket.java) |

<a id="implementation-ownership"></a>

### KubeJS・データと専用MODの分担

配布原版と既存設定でできる機能を先に確認します。GN側で加えるレシピ・タグ・翻訳・loot・生成データはKubeJS／データで管理し、既存MODや設定で解決できない実行時の処理は専用MODの `addon/` が担当します。両方にまたがる改変は共通のGN番号で実装箇所を追跡します。[開発時の記録方法](DEVELOPMENT.md#implementation-records)

#### Part 4の調査項目と実装候補

| GN番号 | 配布原版・設定で確認すること | KubeJS・データで扱うこと | 専用MODで扱う条件と処理 |
| --- | --- | --- | --- |
| <a id="gn-118-plan"></a>**GN-118** パワーベルト | 採用済みのCreate: Biotechが走行動力、動物対応、回転速度と負荷を処理。 | 2×2のモード変換レシピと関連する名前・説明を追加済み。 | — |
| <a id="gn-119-plan"></a>**GN-119** 工業・モールの部品 | Create／TFMGの機器、ChaosZPackとLost Citiesの建物。 | 工業レシピ、石灰砂と混合、厨房隣・樽・引き出しの抽選表。 | 収納の位置と未設定状態を判定して対応する表を指定。[Part 5の実装](#ep05-mall) |
| <a id="gn-120-plan"></a>**GN-120** 消防斧 | Suffuse公式hotfixとLesRaisins Tactical。 | 日本語名と壁型消防設備の戦利品表。 | 対象設備のドロップ抑止を解除。斧で切れる対象は保留。 |
| <a id="gn-121-plan"></a>**GN-121** レジ・ATM | Doomsday DecorationのレジとJack’s Economyの紙幣は原版。 | レジの破壊ドロップを1・5・10ドル札に差し替え済み。[0.5.2で通常型のATMを追加](#audit-fixtures)。 | レジのドロップ抑止を解除。支払いは既存のPDA・財布処理を利用。 |
| <a id="gn-122-plan"></a>**GN-122** FPV機 | Superb Warfare標準機と、候補アドオンの操作端末・ゴーグル・対応版。 | 原版の装備ID確定後のレシピ、表示名、生成時の配置データ。 | 原版や設定が担当しない場合の、敵機から鹵獲機への所有権移行、操作要件、PDAのRank解放判定。 |
| <a id="gn-123-plan"></a>**GN-123** 歩兵スポナー | TACZ Bandits原版、GNの上限と休止時間の設定。 | 住宅都市・郊外にモールを追加。 | 地上階の空スポナーに出現対象を割り当て、成功回数と休止期限を個別保存。[実装範囲](#ep05-mall) |

台帳の `source_evidence` から根拠、`implementation` から実装箇所、`implementation_plan` から調査中の実装候補を参照できます。[改変ID台帳](../pack/modification-id-register.json)

#### Part 1〜3の既存実装での分担

| GN番号 | KubeJS・データ | 専用MOD・配布原版・設定 |
| --- | --- | --- |
| **GN-001〜011** 序盤クラフトと工業 | 初期工具、動力部品、粗悪素材、加工条件のレシピ。 [レシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js) · [工業進行](../overlay/kubejs/server_scripts/gn_frontier_progression.js) | かまどの利用停止や修理時の挙動は専用MOD。 [かまど処理](../addon/src/main/java/local/gnfrontier/mixin/FurnaceMixin.java) |
| **GN-012／094／115** 収納・都市・病院 | 置き換えるloot表、都市区分と構造物候補。 [事務室のloot](../addon/src/main/resources/data/gnfrontier/loot_modifiers/chests_office.json) · [都市候補](../addon/src/main/resources/data/gnfrontier/lostcities/citystyles/residential_border.json) | 対象ワールドのloot適用、都市区分の選択、病院に生成される空スポナーへの実験体設定は専用MOD。 [収納](../addon/src/main/java/local/gnfrontier/ChestLoot.java) · [都市区分](../addon/src/main/java/local/gnfrontier/CityDistricts.java) · [病院](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java) |
| **GN-021〜025／027** 復活・投棄・窓蹴り | ベッドなどのクラフト条件。 [工業進行](../overlay/kubejs/server_scripts/gn_frontier_progression.js) | ベッド登録と復活判定、死亡時に消す投棄品の所有者記録、拠点の保護は専用MOD。蹴りの操作・判定・描画はKick!。 [復活](../addon/src/main/java/local/gnfrontier/RespawnRules.java) · [死亡](../addon/src/main/java/local/gnfrontier/DeathRules.java) · [窓蹴りの設定](../overlay/config/Kick.toml) |
| **GN-030／031／046／063／099／117** PDA・財布・設計図 | 財布・旧紙幣の交換、設計図を使う銃レシピ、FTBと財布の日本語化。 [Part 3のレシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js) · [FTBの日本語化](../overlay/kubejs/assets/ftbquests/lang/ja_jp.json) | PDA筐体と財布は配布原版。PDA決済・依頼進捗・報酬・設計図のアイテム登録は専用MOD。財布HUDの位置は設定。 [取引・報酬](../addon/src/main/java/local/gnfrontier/TradeService.java) · [設計図登録](../addon/src/main/java/local/gnfrontier/Frontier.java) · [財布HUD](../overlay/config/jackseconomy-client.toml) |
| **GN-033／114** PC部品 | 部品の取得表、製作・相互変換、翻訳データ。 [取得表](../addon/src/main/resources/data/gnfrontier/loot_tables/blocks/abandoned_terminal.json) · [相互変換](../overlay/kubejs/server_scripts/gn_frontier_mining_farms.js) | Mining Farmsは原版。廃監視端末の登録と生成、既存リグでの部品互換と性能表示の変更は専用MOD。 [設備と互換](../addon/src/main/java/local/gnfrontier/Infrastructure.java) · [性能表示](../addon/src/main/java/local/gnfrontier/client/MiningHardwareTooltip.java) |
| **GN-036／041／116** ブラックアウト・ランタン | ランタンの製作レシピとCuriosのベルト枠データ。 [レシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L11) · [装備枠](../addon/src/main/resources/data/gnfrontier/curios/entities/lantern_belt.json) | ブラックアウトはDeep Diving、腰のランタンと動的照明は導入済みの原版が処理。専用MODの低酸素処理はDeep Divingがない構成向け。 [低酸素処理](../addon/src/main/java/local/gnfrontier/Hypoxia.java) |
| **GN-073／088／096** 敵の陣営・出現 | — | 自然出現の条件と上限はIn Controlの設定。陣営ごとのターゲット判定と、夜に出現したゾンビの能力補正は専用MOD。 [出現設定](../overlay/config/incontrol/spawn.json) · [陣営](../addon/src/main/java/local/gnfrontier/FactionHostility.java) · [夜ゾンビ](../addon/src/main/java/local/gnfrontier/NightZombies.java) |

<a id="ep01-04-mod-comparison"></a>

### 推定導入MODとパックの差

| 範囲 | 本家側の候補・根拠 | GN Frontier 0.4.2の状況とGN番号 |
| --- | --- | --- |
| 都市・装飾 | The Lost Cities、ChaosZPack、Watchtowers、Keerdm’s Zombie Apocalypse Essentials、Modern Structures、Doomsday Decoration／translation、Create Deco、Refurbished Furniture、Immersive Weathering、Horror Elements、MineTraps。構造物と素材の候補を既存資料・原版から整理。 | 同系統を導入。街の密度、区分、初期拠点、loot、車の回収率はGN設定。GN-012〜020／042／049／051〜052／090〜095／104／110〜111／115／119 |
| 工業・動力 | Create、TFMG、Copycats+、Create: Biotech。Copycats+は過去回OPの部材候補。BiotechはPart 4のアイコンと一致。 | Create 6.0.8、TFMG 1.0.2f、Copycats+ 3.0.10、Create: Biotech 1.3.0を導入。パワーベルトの変換と工業レシピ5件を実装済み。モール部品の採取順や後続工程は調査中。GN-001〜011／033／064〜065／068／114／118〜119 |
| 装備と武器 | TaCZ、Gunpowder Revolution、LesRaisins Tactical Equipements、Trench Tactics、Suffuse GunSmoke。Part 4のColt M1892の表示名がGunpowder Revolution原版の `hamster:coltm1892` と一致。Part 3の弾薬とPart 4の斧がSuffuse系を指す。 [Part 4 0:01](https://www.youtube.com/watch?v=5zhhlr7_Bro&t=1s) | すべて同系統を導入。Colt M1892は固定版のGunpowder Revolution v1.5.4hf1、消防斧はSuffuse 1.0.8 beta hotfixに収録。FZBE、TacZ Mesh Loader、Ra1k、Cold War、Apocalypse、Gucci & Vuittonはパック側で使用を確認できる。本家での役割は個別確認が必要。GN-028／059／063／077／079／085／101／112／120。[Gunpowder Revolutionの固定ファイル](https://www.curseforge.com/minecraft/customization/tacz-gunpowder-revolution-great-war-gunpack/files/9078257) |
| 銃の挙動・演出 | TaCZ Presence、TaCZ Additions、TaCZ AttributesとAddon、TaCZ: Immersive Ballistic。着弾演出については外部候補。 | Presence・Additions・Attributes系は導入済み。Immersive Ballisticの独立ファイルは配布ロックにない。防弾補正とスコープ挙動はGNも調整。GN-028／074／077／085／112 |
| 敵・軍需 | Simple Enemy、Combined Arms、Superb Warfare、ChaosZProject: Bandits!、別MODのTACZ Bandits、Skarrier Mobs、Zombie Awareness。 | 0.4.2で未導入だったTACZ Banditsは[0.5.1で追加](#ep05-mall)。FPV追加MOD、歩兵スポナー上限は上記調査。GN-016／032／034／071〜074／086〜088／096／098／107／122〜123 |
| 所持品とPDA | InvMove、Curios、Petite Inventory、TinyInv、[Zcraft] STALKER PDA、Xaero’s World Map。 | 導入済み。Petite InventoryはTaCZ用VIVI2互換版。動画側も同じ互換版かは未確認。PDAの筐体と地図は原版で、依頼・売買・勢力表示と5枠の挙動はGNで補う。GN-029〜032／046／055／075〜076／093／099／107〜108 |
| 経済・クエスト | Survival Instinct、Jack’s Economy系、FTB Quests／Teams／Library、KubeJSやFTB XMod Compatは連携の候補。 | Jack’s EconomyはForked 1.2.2-1.6.1。FTB 3本とKubeJSを導入。FTB XMod Compatは未導入。PDAの進捗と決済はGN、Walletの残高不足を口座で補う処理もGNの仕様。GN-030〜031／046／056／062〜063／069／097／099／117／121。[連携の証拠](#pda-linkage-evidence) |
| PC・電源 | Mining Farms。Part 3のPC筐体と電源部品が配布原版と一致。 | 1.0.2を導入済み。粗悪素材へのレシピ変更、互換処理と日本語化はGNで追加。動画側の入手・組立手順の全容は未確定。GN-033／114。[第3話の実装](#ep03-implementation) |
| サバイバル・環境 | Create: Deep Diving、Immersive Lanterns、Sodium/Embeddium Dynamic Lights、TxniLib、Anomaly Zone、Lootr、Sleep Rework、Hazardous、In Control!。 | 同系統を導入。低酸素・ブラックアウトとランタンの照明は原版、地下ガスの高度、死亡時消失、寝床や個人lootの細則はGNも処理。Hazardous・In Control!などの本家での使用は未確認の部分がある。GN-011〜013／021〜027／035〜037／053／056〜057／071／088〜089／116 |
| 外観・補助 | Ragdollified、Extra Gore、EnhancedVisuals、Explosion Overhaul、Fancy World Animations、Fresh Animations：Player Extension、Entity Model Features、Bookling Gear、Tissou’s Zombie Pack、Ocuwheel。GeckoLib、Cloth Config、Kotlin for Forgeは依存候補。 | 同系統を導入。CMG: Parade ProtocolはPart 2のCreate外観と似る候補で、パック未導入。現在はGN素材・HUDとComplementary Unboundを調整。各リソースパックの版と重なり順は未確定。GN-040〜041／047〜048／058／076／100／108〜109／113。[CMG公式配布元](https://www.curseforge.com/minecraft/texture-packs/create-military-grade-parade-protocol) |
| 別版・追加候補 | HBM’s Nuclear Tech Mod: Continuum、Fintastic、Manure、Farmer’s Delight、YUNG’s API。ほかにTaCZの破片演出やSBWの車両アドオン候補がある。 | Continuumは未導入で、GNでは別のHBM’s Nuclear Tech Modernizedを使用。Fintastic、Manure、Farmer’s Delight、YUNG’s APIはロックにない。大型車両の追加元は既存のGN車両一覧だけでは特定できない。GN-019／032／047／054／056／070／101。[Continuum公式配布元](https://www.curseforge.com/minecraft/mc-mods/ntm-continuum) |
| 宇宙・衛星 | Ad Astra、Creating Space、Cosmic Horizons、宇宙機の構造物と外観の候補。Part 4冒頭で月の近くの明るい天体に言及したが、MOD固有の表示は映らない。 [Part 4 0:00](https://www.youtube.com/watch?v=5zhhlr7_Bro) | 3系統を既導入。GNの衛星・地球の複製・大気改変には専用MOD実装がある。本家のロケット、Project Noah、天体表示の採用MODは引き続き未確定。GN-038〜039／043／045／054 |
| パック側の追加・運用 | 性能調整や配布管理は、映像に根拠が出にくい。 | Noisium、C2ME Forge、LC²Hなどの生成改善、互換Mixin、ハード固定、起動画面、配布・サーバー設定はGN側の実装・運用として記録。GN-050／060〜061／064〜068／070／078／080〜084／091／095／102〜105 |

外部の推測一覧は候補探索に使用し、採用の判定は上記の映像や配布原版で裏づけた範囲にとどめています。上の表には機能を照合した主要MOD・ガンパック・リソースを載せ、GNの全配布物と依存関係は固定配布一覧で確認できます。[外部の推測一覧](https://note.com/nnnwiki/n/n131e8385307c) · [未確定の追加候補](https://note.com/nnnwiki/n/n6cc18ebe96fe) · [GNの固定配布一覧](../pack/runtime.lock.json)

### 既存の改変IDを探す

| GN番号 | 記録されている内容 |
| --- | --- |
| **GN-001〜011** | 初期クラフト、木・石などの装備制限、作業台、粗悪工具、回転動力、製鉄、かまど、松明、現代銃と防毒装備の進行。[KubeJSのレシピ](../overlay/kubejs/server_scripts/gn_frontier_recipes.js) |
| **GN-012〜020** | 自然収納と個人loot、初期拠点、廃車と家電、敵の持ち物、都市率と自然地形、湿地、初期スポーン。[自然収納](../addon/src/main/java/local/gnfrontier/ChestLoot.java) · [都市設定](../overlay/config/lostcities/profiles/gn_azzz15flat_nature.json) |
| **GN-021〜029** | ベッド登録、復活保護、敵のベッド襲撃、自然生成ベッドの制限、死亡消失、ゾンビ、蹴りに対する拠点保護、伏せ、占有枠。[復活](../addon/src/main/java/local/gnfrontier/RespawnRules.java) · [死亡](../addon/src/main/java/local/gnfrontier/DeathRules.java) |
| **GN-030〜041** | PDA売買・依頼・軍需、PC、増援、地下ガス、低酸素、エミッション、衛星、Noah、日本語、光源の調整。[取引](../addon/src/main/java/local/gnfrontier/TradeService.java) · [衛星・設備](../addon/src/main/java/local/gnfrontier/Infrastructure.java) |
| **GN-042〜059** | 破損車モデル、Aero移植版の除外、かまど修理、Noah、PDA原版、原資産と言語、旧チャンク修復と実機検証。原構成・原仕様の調査項目も含む。[旧チャンク修復](../addon/src/main/java/local/gnfrontier/VehicleCollisionRepair.java) · [既存の未確定事項](#video-uncertainties) |
| **GN-060〜079** | タイトルとロード、商人依頼、互換修正、日替わり生成、敵AIと陣営、PDAの筐体、HUD、TaCZ Expert、ガンパック管理。[タイトル画面](../addon/src/main/java/local/gnfrontier/client/ui/FrontierTitleScreen.java) · [商人依頼](../addon/src/main/java/local/gnfrontier/MerchantQuestData.java) |
| **GN-080〜098** | ワールド作成、バージョンと配布、専用サーバー、銃弾と防弾、遺体捜索、自然スポーン、生成性能、都市区分、廃車、5枠、夜ゾンビ、朝の依頼更新、NPC弾薬。[遺体](../addon/src/main/java/local/gnfrontier/FallenSoldier.java) · [日周期](../addon/src/main/java/local/gnfrontier/core/DailyCycle.java) |
| **GN-099〜113** | PDAの配置、日本語の実績、銃器修理、起動通知、並列生成と塔、蹴りのキー移行、地図キーと評価、HUD、素材絵、廃車、光学スコープ、既定シェーダー。[PDA画面](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java) · [武器修理](../addon/src/main/java/local/gnfrontier/WeaponRepairKit.java) |
| **GN-114〜117** | Mining Farms、病院のスポナー、装備式ランタン、FTBのクエストとチーム。Part 3の財布・設計図・投棄品消失は既存のGN-030／063／025を使用。[第3話の実装](#ep03-implementation) |
| **GN-118〜125** | パワーベルト、工業設備とモールの戦利品、消防設備とレジ、FPV機の調査、歩兵スポナー、フレンチネイルとバンディット。[Part 4の根拠](#ep04-industry) · [Part 5の実装範囲](#ep05-status) |

<a id="video-uncertainties"></a>

## Part 1〜3の未確定要素

2026-11-29時点。時刻は各動画の再生位置です。候補欄の「パック側」はGN Frontierが現在使っている実装を指します。候補の導入判断には、動画のアイコン・表示名・挙動と配布原版を照合します。[Part 1](https://www.youtube.com/watch?v=dqV4ANw9UhM) · [Part 2](https://www.youtube.com/watch?v=Cn_WhgMn5Bo) · [Part 3](https://www.youtube.com/watch?v=KN1-OTiO5MU)

**改変IDの扱い**　この表には関連する既存の `GN-xxx` を記載します。表の「—」は既存の対応IDが見つかっていないことを示します。 番号のリンクは、コード内の同じ番号を記載した主な実装箇所を開きます。同じ改変の調査・修正は既存IDを引き継ぎ、独立した改変を登録するときは台帳の `next_sequence` から採番し、変更履歴と検証記録に同じ番号を載せます。元MODの特定状況とパック側の実装状況は各行で確認できます。[改変ID台帳](../pack/modification-id-register.json) · [開発の手順](DEVELOPMENT.md)

### 元MOD・提供元が未特定

<a id="kick-targets"></a>

**GN-027／GN-106の蹴り**　[Kick!原版の実測](#kick-054)では、ハシゴを登りながら頭上の木製トラップドアを狙ってVを短く押すと破壊できます。本家のハシゴ場面はユーザー報告で、再生時刻とブロックIDは未特定です。[木製扉とガラスの設定](../overlay/config/Kick.toml) · [ハシゴと蹴りの回帰検査](../addon/src/combatReview/java/local/gncombatreview/PackChecks.java)

専用MODのビルド、`verifyCore` 4,070件、ハシゴ上の回帰検査コードのコンパイルが通過。[0.5.2でハシゴ上の打点判定を実機確認](#audit-ladder)。

| 動画の時刻 | 要素と映像の根拠 | 候補・残る確認 | 既存GN番号 |
| --- | --- | --- | --- |
| [Part 1 01:06](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=66s) | 砂地で短時間、画面に炎が出る。直後に周辺の異常現象が説明される。 | 周辺の異常現象が発火源という仮説。Anomaly Zoneは候補だが、この炎自体の発生元は未特定。 | 関連 [GN-037](../addon/src/main/java/local/gnfrontier/EnvironmentEvents.java#L71) |
| [Part 1 02:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=130s)、[Part 3 00:02–00:10](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=2s) | 本編でProject Noahに言及。OPには設備、上昇する機体、惑星が映る。 | Create: Creating Space・Ad Astra。設備のモデル、実際に使う宇宙MOD、Noahの処理の出所は未特定。 | [GN-039](../addon/src/main/java/local/gnfrontier/Infrastructure.java#L147)、[GN-045](../addon/src/main/java/local/gnfrontier/NoahLandscape.java#L13)、GN-054 |
| [Part 1 02:34–02:42](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=154s) | 窓を蹴る場面。窓を壊して外へ出る動きが見える。 | Kick!原版を採用。本家の版と設定、一人称の足の見え方に未確認点が残る。 | [GN-027](../overlay/config/Kick.toml#L102)、GN-047、[GN-106](../addon/src/main/java/local/gnfrontier/client/FrontierKeyBindings.java#L65) |
| [Part 1 03:32–03:36](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=212s) | 自然生成の寝床に使用できない旨が表示される。 | [ChaosZPackの室内配置とDoomsday Decorationの寝床が一致](#sources-055)。衛生判定の提供元は未特定で、GNでは専用MODが担当。 | [GN-024](../addon/src/main/java/local/gnfrontier/Gameplay.java#L110) |
| [Part 1 06:02–06:06](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=362s) | 作業台の赤黒い外観と、使用直後のクラフト画面が映る。 | [Uniform Workbenchesの外観が一致](#sources-055)。本家のブロックID・配布形態は未特定。 | [GN-002](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L23)、GN-047 |
| [Part 1 07:54](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=474s) | 武器修理キットが暗色のケースで表示され、価格は$300。 | HBMはパック側の代替。TaCZ Durability、Iron Repair Kits、Just Enough Guns、Scorched Guns 2、Auto Repair Kitsを比較済みで、ケースの一致は得られていない。修理操作・回復量も不明。[原版の比較記録](../pack/repair-kit-source-0.2.10.json) | [GN-101](../addon/src/main/java/local/gnfrontier/WeaponRepairKit.java#L21) |
| [Part 2 02:54–03:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=174s) | 一定の高さより下に有毒ガスがあり、ガスマスクなしではデバフを受けるという説明。 | Hazardous・Anomaly Zoneは調査候補。高度判定とマスク条件の出所は未特定。パック側は専用MOD。 | GN-011、[GN-035](../addon/src/main/java/local/gnfrontier/EnvironmentEvents.java#L46) |
| [Part 2 03:34](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=214s)、[Part 3 07:26](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=446s) | 死亡理由の下に、死亡ごとに変わる短い英文が出る。 | DeathQuotesは表示位置が近い比較候補。照合済みの配布版3.3／3.4から、確認した英文との一致は得られていない。 | — |
| [Part 2 10:36](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=636s) | 回収品をしまう場面のインベントリに、複数のスクラップ系素材が映る。 | Create: The Factory Must Grow・Survival Instinct・独自素材や見た目の差し替え。素材ごとの提供元は未特定。 | GN-040、GN-047、GN-055、GN-109 |
| [Part 3 00:34–00:42](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=34s)、[Part 3 00:48–01:06](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=48s) | CPUとGPUの演算能力を表示し、用途を説明。装置を動かす電源は映らない。 | 部品はMining Farmsと照合済み。電力供給元は未特定。Create Crafts & Additions・Mekanismは候補。 | [GN-033](../addon/src/main/java/local/gnfrontier/Infrastructure.java#L27)、[GN-114](../overlay/kubejs/server_scripts/gn_frontier_mining_farms.js#L1) |
| [Part 3 02:02–02:14](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=122s) | 一度インベントリに入った品は地面に置いても消失対象で、チェストに入れる必要があると説明される。 | 元MODは未特定。パックでは同じディメンションの読み込み範囲に残る本人の投棄品を消去する形で実装。動画側の他人による回収時の扱いは未確定。 | [GN-025](../addon/src/main/java/local/gnfrontier/DeathRules.java#L20) |
| [Part 3 03:50–04:24](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=230s)、[11:15](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=675s) | 日替わり依頼「陸の王者」の報酬にAKS-74Uの設計図と$3,000。11:15のチェストに、3発と口径帯が描かれた弾薬。 | 弾薬アイコンがSuffuse GunSmokeの `suffuse:545x39` と一致。同じパックに `suffuse:aks74u` があり、設計図の接続先として採用。報酬画面には銃パックのIDが出ないため、設計図の対象IDと依頼処理の提供元は未確定。 | [GN-063](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L16)、関連 [GN-031](../addon/src/main/java/local/gnfrontier/DailyMissionData.java#L16)、[GN-062](../addon/src/main/java/local/gnfrontier/MerchantQuestData.java#L14)、GN-117 |
| [Part 3 11:28–11:36](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=688s) | 布切れ5枚で上限$1,000の簡易財布を作って入金。PDAで$30の購入を2回行い、表示が$65 → $35 → $5と減る。次の購入では残高不足と出る。 | Jack’s Economyの財布との連動は強く裏づけられる。動画のPDAがJack’s EconomyのAdmin Shopも使うか、財布残高を使って別の取引処理を行うかは未特定。[詳細](#pda-linkage-evidence) | [GN-030](../addon/src/main/java/local/gnfrontier/PdaWallet.java#L13)、[GN-099](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java#L71) |
| [Part 3 11:54–12:04](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=714s) | 鉄インゴットに見える素材を松明の上に置くとランタンができ、ツールチップにベルト枠が表示される。 | [Toni’s Immersive Lanterns](https://www.curseforge.com/minecraft/mc-mods/immersive-lanterns/files/6052952)原版のCuriosベルト対応と動的照明が一致。鉄インゴットと松明を使うレシピを実装。動画側のシェーダー設定は未確定。 | [GN-116](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L11)、関連 GN-041、GN-058 |

### 既存MODの改変・設定か未判定

| 動画の時刻 | 要素と映像の根拠 | 関連MOD・残る確認 | 既存GN番号 |
| --- | --- | --- | --- |
| [Part 1 06:02–06:10](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=362s) | 拾った素材を使って作業台で粗悪な鉄のツルハシを作る。 | バニラの作業台・KubeJS／データパックは実装候補。動画で使う素材ID、レシピ制御の提供元、ほかの道具への制限は未確定。 | [GN-001](../overlay/kubejs/server_scripts/gn_frontier_vanilla_tools.js#L1)、[GN-002](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L23)、[GN-003](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L35) |
| [Part 1 07:32–07:38](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=452s)、[Part 3 05:00–05:30](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=300s) | ベッドに時間スキップがなく、復帰地点に登録できる。病院で登録して3日間変更できないと説明し、その後に復帰する。 | バニラのベッド・Sleep Rework・専用ルールを比較。[3日待ちと破壊時の保護範囲の復帰を確認](#sources-055)。破壊後の待ち時間と復帰直後の保護条件が未確定。 | [GN-021](../addon/src/main/java/local/gnfrontier/RespawnRules.java#L94)、[GN-022](../addon/src/main/java/local/gnfrontier/RespawnRules.java#L157)、[GN-023](../addon/src/main/java/local/gnfrontier/RegisteredBedGoal.java#L21)、[GN-024](../addon/src/main/java/local/gnfrontier/Gameplay.java#L110) |
| [Part 1 07:52–08:12](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=472s)、[Part 2 01:18](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=78s) | PDAの売買・活動期限付き依頼・陣営欄が映る。 | [Zcraft] STALKER PDA・Xaero’s World Mapが画面側の候補。FTB Quests・Jack’s Economy・独自連携が機能側の候補。原版の機能範囲、在庫更新、評価しきい値、依頼の更新時刻が未確定。 | [GN-030](../addon/src/main/java/local/gnfrontier/TradeService.java#L15)、[GN-031](../addon/src/main/java/local/gnfrontier/DailyMissionData.java#L16)、[GN-046](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java#L71)、[GN-097](../addon/src/main/java/local/gnfrontier/core/DailyCycle.java#L12)、[GN-099](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java#L71)、[GN-107](../addon/src/main/java/local/gnfrontier/client/FrontierKeyBindings.java#L96) |
| [Part 1 08:22–08:40](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=502s)、[Part 1 09:14–09:28](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=554s) | 評価で市場の品揃えや敵軍の対応が変わる説明があり、PDAの地図で通信途絶が出る。 | Combined Arms・STALKER PDA・Xaero’s World Map。市場解放や増援、通信途絶を発生させる原版設定・追加実装の境界が未確定。 | [GN-032](../addon/src/main/java/local/gnfrontier/VehicleMarket.java#L10)、[GN-034](../addon/src/main/java/local/gnfrontier/RaidBridge.java#L11)、[GN-038](../addon/src/main/java/local/gnfrontier/Infrastructure.java#L34)、[GN-046](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java#L71)、[GN-107](../addon/src/main/java/local/gnfrontier/client/FrontierKeyBindings.java#L96) |
| [Part 1 09:50–09:58](https://www.youtube.com/watch?v=dqV4ANw9UhM&t=590s) | 追いかけてくるゾンビの移動速度と攻撃が目立つ。 | Enhanced AI・In Control!・独自補正を比較。夜に出た個体だけが対象か、原版の体力・攻撃力・速度の値は未確認。 | GN-071、GN-088、[GN-096](../addon/src/main/java/local/gnfrontier/NightZombies.java#L12) |
| [Part 2 00:26–00:46](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=26s)、[Part 2 00:54–01:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=54s) | 銃の性能表示と色付きの補正、複数マスを使う所持品、5枠のホットバーが映る。 | [属性表示とPetite Inventory系の占有範囲が一致](#sources-055)。補正の抽選範囲、アイテム別占有サイズ、追加装備枠をどこで調整したかは未確定。 | GN-028、GN-029、GN-055、GN-077、[GN-093](../addon/src/main/java/local/gnfrontier/HotbarRules.java#L14) |
| [Part 2 03:01–03:08](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=181s) | 低酸素症のアイコン、上下からの暗転、ブラックアウトへの言及。 | [Create: Deep Diving](https://www.curseforge.com/minecraft/mc-mods/create-deep-diving/files/9299001)の低酸素症アイコンと一致し、開発版に導入済み。暗転の強さ、発症・回復条件、地下ガスとの連携の有無は未確定。 | [GN-036](../addon/src/main/java/local/gnfrontier/Hypoxia.java#L19) |
| [Part 2 04:20–04:54](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=260s) | 復帰地点の近くで保護を示す表示が出て、敵、ブロック、ベッドへの挙動が説明される。 | ExfilZones・専用の復帰保護が比較候補。保護半径・時間、対象外の敵やダメージ源が原設定か追加ルールかは未判定。 | [GN-020](../addon/src/main/java/local/gnfrontier/RespawnRules.java#L157)、[GN-022](../addon/src/main/java/local/gnfrontier/RespawnRules.java#L157)、[GN-023](../addon/src/main/java/local/gnfrontier/RegisteredBedGoal.java#L21)、GN-057 |
| [Part 2 08:06–08:30](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=486s) | エミッションの警報、屋内への退避、継続ダメージの説明。 | [Anomaly Zone](https://modrinth.com/mod/ZazGNjSE)には原版のエミッション機能があり、パック側でも利用。警報・屋内判定・空の演出が動画側で変更されているかは未判定。 | [GN-037](../addon/src/main/java/local/gnfrontier/EnvironmentEvents.java#L71) |
| [Part 2 08:39–08:57](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=519s) | 廃車の採掘と素材の回収が複数回映る。 | Doomsday Decorationの廃車モデル・Createの工具。映像で解体時間は照合済み。素材別の個数、抽選率、ツール差が既存MODの挙動か追加ルールかは未判定。 | [GN-015](../addon/src/main/java/local/gnfrontier/SalvageLoot.java#L18)、[GN-092](../addon/src/main/java/local/gnfrontier/SalvageLoot.java#L18)、[GN-110](../addon/src/main/java/local/gnfrontier/SalvageLoot.java#L27)、[GN-111](../addon/src/main/java/local/gnfrontier/SalvageLoot.java#L18) |
| [Part 2 11:10–11:24](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=670s)、[Part 2 11:48–12:06](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=708s) | クランク、プロペラ、ケース入りファンを作り、拠点設備で金属を加工する。 | Createの送風・金属加工が基盤の候補。映像のレシピ、温度条件、通常かまどの制限がどこまで上書きされているかは未確定。 | [GN-004](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L33)、[GN-005](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L30)、[GN-006](../overlay/kubejs/server_scripts/gn_frontier_recipes.js#L26)、[GN-007](../addon/src/main/java/local/gnfrontier/mixin/FurnaceMixin.java#L16)、GN-053 |
| [Part 3 00:16–00:42](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=16s)、[Part 3 00:48–01:06](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=48s) | 塔で物を壊してPC部品を集め、部品の活用方法が説明される。 | ChaosZPack／Lost Citiesの廃監視塔と[Mining Farms](https://www.curseforge.com/minecraft/mc-mods/mining-farms/files/9337029)を利用し、新規生成の塔で解体・回収を実装。動画の正確な入手率と設計図との関係は未確定。 | [GN-033](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java#L23)、[GN-114](../overlay/kubejs/server_scripts/gn_frontier_mining_farms.js#L1) |
| [Part 3 03:28–03:36](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=208s)、[Part 3 04:32–04:54](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=272s)、[Part 3 08:28–08:38](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=508s) | 病院でブレイズを探すと説明し、病院の箱に複数の医薬品が映る。モールでは別の目標にも言及する。 | ChaosZPack／Lost Cities。パックでは研究区画の空スポナー2基を使用する形で実装。動画の正確な出現位置、捕獲方法、箱ごとの戦利品とモールでの目標は未確定。 | [GN-115](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java#L37)、関連 [GN-012](../addon/src/main/java/local/gnfrontier/ChestLoot.java#L14)、GN-056、[GN-094](../addon/src/main/java/local/gnfrontier/CityDistricts.java#L17) |

外部の推測記事は候補を探す手掛かりとして使用しています。記事にある推測のうち、動画の時刻と根拠を追えた項目を上の表に記載しました。[参考にした候補一覧](https://note.com/nnnwiki/n/n131e8385307c)

<a id="ep03-implementation"></a>

## 0.3.1 — 第3話の実装とMining Farms

| 改変ID | 現在の実装と決めた範囲 | 根拠・実装箇所 |
| --- | --- | --- |
| **GN-025** | 死亡時に、現在のディメンションで読み込まれている本人の投棄品も消失。インベントリ画面とホットバーからの投棄を記録し、別の人が捨てた品や自然ドロップとの合流を防ぎます。チェストへ移した品は保持されます。更新前の投棄品には所有者記録がありません。 | [第3話 2:02](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=122s) · [死亡処理](../addon/src/main/java/local/gnfrontier/DeathRules.java#L20) · [投棄の記録](../addon/src/main/java/local/gnfrontier/mixin/PlayerLooseDropMixin.java#L14) · [合流の防止](../addon/src/main/java/local/gnfrontier/mixin/LooseDeathDropMixin.java#L13) |
| **GN-033** | 新規生成のChaosZPack監視塔の白い設備を「廃監視端末」に置換。Q6600、i5-2500K、GTX 480、金属スクラップの抽選比は暫定で `4:2:2:4`。GNのリグは既存部品に加えてQ6600を受け付けます。 | [第3話 0:16](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=16s) · [塔への配置](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java#L23) · [戦利品と抽選](../addon/src/main/resources/data/gnfrontier/loot_tables/blocks/abandoned_terminal.json) · [端末の日本語名](../addon/src/main/resources/assets/gnfrontier/lang/ja_jp.json) |
| **GN-115** | 新規生成の大型病院で、Lab Room 4Aのある部屋区画 `gianthospital_2_1_3` の空スポナー2基を実験体ブレイズ用に設定。既存スポナーの位置を使い、1回の出現数を1体に設定しました。 | [第3話 3:28](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=208s) · [スポナーの設定](../addon/src/main/java/local/gnfrontier/mixin/PartThreeCityLootMixin.java#L37) |
| **GN-030** | Jack’s Economyの財布に紙幣を入れ、Curiosの財布枠へ装備するとPDA購入に使えます。財布を先に使い、差額は従来のPDA口座から支払います。回収した旧紙幣1枚を同額の$10札へ交換できます。 | [第3話 11:30](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=690s) · [財布レシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L2) · [PDA支払い](../addon/src/main/java/local/gnfrontier/TradeService.java#L56) · [日本語の財布画面](../overlay/kubejs/assets/jackseconomy/lang/ja_jp.json) |
| **GN-063** | 既存の日替わり一覧に「陸の王者」を追加。受注後、敵のM1A2を3両破壊すると設計図と$3,000を受領でき、翌日の更新で依頼が再発行されます。Suffuse GunSmoke版の原版材料に設計図1枚を加えています。 | [第3話 3:58](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=238s) · [戦車の進捗](../addon/src/main/java/local/gnfrontier/CampaignEvents.java#L50) · [報酬の受け取り](../addon/src/main/java/local/gnfrontier/TradeService.java#L117) · [製作条件](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L16) |
| **GN-116** | ランタンは2×2のクラフト枠で鉄インゴットと松明を縦に並べて作れます。Curiosのベルト枠に装着すると、Immersive Lanternsが腰の表示と周囲の照明を処理します。 | [第3話 11:57](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=717s) · [KubeJSのレシピ](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L11) · [Curiosの装備枠](../addon/src/main/resources/data/gnfrontier/curios/entities/lantern_belt.json) |

**第3話の検証**　GN-025はForge 47.4.20でホットバーとインベントリの投棄が合流するメソッド、および地面アイテムの合流メソッドを照合。GN-033・GN-115は固定した原版JARのSHA-256を照合し、塔の対象28ブロック、病院の空スポナー2基、戦利品の3部品IDを確認しました。専用MODのビルド、`verifyCore`（4,067件）、`verifyRespawn`（29件）、サーバー互換検査、配布アーカイブ検査が通過。旧 `verifyGameplayData` は注釈のない既存プラグインクラスを走査して例外停止しました。実際のワールドでの生成・投棄消失は未検証です。

**財布・設計図・ランタンの検証**　GN-030は全額財布・差額口座・売却の精算をテスト。GN-063は受注、同一車両の二重加算防止、保存と復元、期限切れの拒否をテストし、Combined Armsの米側候補にM1A2が含まれることを原版で照合しました。GN-116はCuriosのベルトタグとOculusの照明接続先を照合。ビルド、コア4,070件、キャンペーン379件、商人依頼126件、復帰29件、サーバー互換検査が通過しました。実際のPDA操作、依頼の達成、シェーダー有効時の照明はゲーム内で未検証です。

### 本家MODとの照合

2026-11-29時点。配布ファイルの固定版は下記のとおりで、本家で使われた細かな版は未確認です。

| 改変ID | 見比べた根拠と採用した配布版 | GN側の処理・残る確認 |
| --- | --- | --- |
| **GN-030** | 第3話11:30の「簡易財布」、財布枠、上限$1,000が [Jack’s Economy (Forked) 1.2.2-1.6.1](https://www.curseforge.com/minecraft/mc-mods/flapjacks-economy-forked/files/7046330)に一致。 | 布切れのレシピとPDA決済はGN側。動画側の決済連携の提供元は未確定。 |
| **GN-046／GN-099** | 第3話3:58の端末のケースと4タブ、Part 1・2の地図表示を既存導入の [[Zcraft] STALKER PDA（CampChat 1.0.0）](https://www.curseforge.com/projects/1506037/files/7883426)と照合。 | 配布原版の画面・地図を使用。公式JARのTasksタブは `tasks_not_implemented` を表示。動画の日替わり依頼・決済を提供する追加MODや本家の改変方法は未特定で、パック側ではGNが処理します。[本体との接続](../addon/src/main/java/local/gnfrontier/mixin/NativePdaPagesMixin.java#L11) |
| **GN-063** | [第3話11:15](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=675s)の5.45×39mm弾のアイコンを [Suffuse GunSmoke 1.0.7 hotfix](https://www.curseforge.com/minecraft/customization/suffuse-gunsmoke/files/6563620)の配布ZIPと照合。同パックのAKS-74Uはこの弾薬を参照。 | 配布ZIPをそのまま取得する構成へ追加。前回のFZBE向け設計図レシピをSuffuse向けに移し、元レシピに設計図1枚を加えました。依頼画面での銃IDは未確認。[KubeJSの実装](../overlay/kubejs/server_scripts/gn_frontier_part3.js#L16) · [日本語名](../overlay/kubejs/assets/suffuse/lang/ja_jp.json) |
| **GN-116** | 第3話11:57の「ベルト」枠と腰の照明を [Toni’s Immersive Lanterns 1.0.6](https://www.curseforge.com/minecraft/mc-mods/immersive-lanterns/files/6052952)のCurios用ベルトタグと照合。 | 鉄インゴットと松明を使うレシピとプレイヤーのベルト枠はGN側。 |
| **GN-117** | [第2話6:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=360s)の左上に出る青帯の本と青・緑・赤の人物アイコンが [FTB Quests 2001.4.22](https://www.curseforge.com/minecraft/mc-mods/ftb-quests-forge/files/8078538) と [FTB Teams 2001.3.2](https://www.curseforge.com/minecraft/mc-mods/ftb-teams-forge/files/7499810)の原版に一致。 | 原版2本を追加。既存のFTB Library・Architecturyを使用。動画側のクエスト定義とPDA連携は未特定。[クエスト本の日本語](../overlay/kubejs/assets/ftbquests/lang/ja_jp.json) · [チーム画面の日本語](../overlay/kubejs/assets/ftbteams/lang/ja_jp.json) |

GN-063・GN-117の公式ファイル3本について、配布元2経路のSHA-256と配布ロックが一致。KubeJSの評価で、Suffuse版レシピに設計図1枚が加わることを確認しました。FTBのJARに記載された必須依存も確認しました。ゲーム内の製作画面とFTBの起動確認は未実施です。

<a id="pda-linkage-evidence"></a>

### 本家PDAの依頼と財布決済

| 対象 | 範囲を絞った根拠 | 現時点の判定 |
| --- | --- | --- |
| **GN-046／GN-099　PDA画面** | 第3話の第2タブは `Shop`。公式のCampChat 1.0.0では `Contacts` がチャットを開き、`Tasks` と `Stats` は未実装の案内を表示する。公開クライアントAPIの操作は連絡先・メッセージ関連。 | 本家ではPDAの売買・依頼に追加の実装が必要。CampChatへのアドオン、改変版、同等の拡張を行うスクリプトなど、配布形態は未特定。[動画 3:50](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=230s) · [CampChat公式ファイル](https://www.curseforge.com/minecraft/mc-mods/zcraft-stalker-pda/files/7883426) |
| **GN-030　財布決済** | 11:30の上限$1,000の簡易財布から、入金後11:33–11:35の `WALLET` が$65 → $35 → $5と推移。旧式中型弾16発を1セット$30で購入し、11:36に残高不足。Jack’s Economy原版は財布の残高取得・更新とAdmin Shopの決済機能を持つ。Admin Shop標準画面はカートで精算し、動画はPDAの購入ボタンで直接購入する。 | 本家PDAはJack’s Economyの財布残高を参照している可能性が高い。商品・決済もAdmin Shopから借りる方式と、財布残高を使う独自の取引処理はどちらも候補。口座からの差額支払いはGN側の仕様で、動画には根拠がない。[動画 11:30](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=690s) · [Admin Shop公式ガイド](https://scsupercraft.github.io/jacks-economy/docs/1.20.1/player-guide/admin-shop/) |
| **GN-031／GN-063／GN-117　日替わり依頼** | 第2話の本・チームアイコンはFTB QuestsとFTB Teamsに一致。第3話3:50には期限切れによる更新通知があり、納品とM1A2破壊のカードに共通の残り時間が表示される。FTB Quests 2001.4.22の標準 `KillTask` は `LivingEntity` を集計し、Superb WarfareのM1A2は `Entity` 系の車両。FTBの標準反復設定は報酬受領を起点としたクールダウン。 | FTB Questsを使う場合も、車両破壊の進捗と依頼一覧の期限更新をつなぐ処理が要る。FTBが依頼の保存先なのか、併用される別のクエストブックなのかは未特定。[第2話6:00](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=360s) · [第3話3:50–3:58](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=230s) · [FTB Quests公式ファイル](https://www.curseforge.com/minecraft/mc-mods/ftb-quests-forge/files/8078538) |

**連携候補の照合**　FTB XMod CompatはFTBの進捗イベントをKubeJSへ渡す機能を提供し、Game StagesはJack’s Economyで商品の解放条件に使えます。いずれも本家での導入を示す映像や設定は未確認です。Jack’s Economy (Forked) 1.6.1の購入イベントは購入完了後の通知なので、イベントの存在だけではPDAの決済経路を特定できません。[FTB XMod Compat公式ソース](https://github.com/FTBTeam/FTB-XMod-Compat) · [Jack’s Economy公式ガイド](https://scsupercraft.github.io/jacks-economy/docs/1.20.1/about/) · [Forked 1.6.1の変更履歴](https://www.curseforge.com/minecraft/mc-mods/flapjacks-economy-forked/files/7046330)

**判定に必要な証拠**　同じ依頼の受注・進捗がFTBのクエストブックにも反映されれば、FTBを進捗の保存先として使う説を検証できます。決済に使う処理まで判定するには、本家の追加MODや設定、またはPDA取引がJack’s Economyの購入履歴に記録される例が必要です。

**GN-114**。[第3話の0:55付近](https://www.youtube.com/watch?v=KN1-OTiO5MU&t=55s)に表示された「NVIDIA GTX 480」と演算能力「0.30」を、[Mining Farms 1.0.2のForge配布版](https://www.curseforge.com/minecraft/mc-mods/mining-farms/files/9337029)の英語名と既定値に照合。配布版は演算能力を「+30%」で表示するため、専用MODで設定値を使って小数に整形します。既存のマイニングリグと部品IDを保持し、KubeJSで同型部品5種の相互変換を追加しました。動画で使用した動力源と各部品の入手率は引き続き調査対象です。

**GN-114の実装箇所**　[KubeJSの部品変換](../overlay/kubejs/server_scripts/gn_frontier_mining_farms.js#L1) · [リグの部品互換](../addon/src/main/java/local/gnfrontier/Infrastructure.java#L115) · [性能表示](../addon/src/main/java/local/gnfrontier/client/MiningHardwareTooltip.java#L13) · [装置画面の翻訳](../addon/src/main/java/local/gnfrontier/mixin/MiningFarmJapaneseMixin.java#L12) · [日本語データ](../overlay/kubejs/assets/miningfarms/lang/ja_jp.json#L2)

専用MODをビルドし、既存のコア検査4,067項目、復帰地点の検査29項目、サーバー互換性検査に合格しました。Mining Farms配布元の2 URLで原版ハッシュが一致し、3形式の配布構成にも反映されています。KubeJSの変換レシピはスクリプト上で検証済みです。Minecraft内の動作と表示は未確認です。

### GN-036 — 水中低酸素・失神

Part 1〜3を映像のフレームで照合。Part 2の3:02付近で、低酸素症への言及と画面右上の斜線入りアイコンを確認しました。Create: Deep DivingのForge版1.0.0-beta2の `deepdiving:hypoxia` と同じ形です。3:04付近では画面上下から暗転し、3:08付近でブラックアウトに言及しています。暗転・発症・回復の細かな設定値は未特定です。[Part 2の該当場面](https://www.youtube.com/watch?v=Cn_WhgMn5Bo&t=181s) · [公式配布ファイル](https://www.curseforge.com/minecraft/mc-mods/create-deep-diving/files/9299001)

配布構成に原版JARを登録しました。Deep Diving導入時は原版の低酸素・ブラックアウトを使い、従来のGN低酸素ダメージと失神処理が重複しないようにしました。PDAと窓蹴りの制限も原版のブラックアウトを認識します。専用MOD単体では従来の低酸素処理を使います。原版の言語ファイルにある全キーに日本語を追加しました。

**GN-036の実装箇所**　[失神判定](../addon/src/main/java/local/gnfrontier/Hypoxia.java#L19) · [水中デバフの重複防止](../addon/src/main/java/local/gnfrontier/EnvironmentEvents.java#L56) · [フォールバック設定](../addon/src/main/java/local/gnfrontier/PrototypeConfig.java#L32) · [低酸素症の日本語データ](../overlay/kubejs/assets/deepdiving/lang/ja_jp.json#L50)

<a id="gn031-runtime-audit"></a>

### 0.3.1の画面と主要操作の監査

2026-12-02にForge 47.4.20・Java 17で隔離ワールドを作成し、日本語・1440×900・GUI倍率3で、タイトル、案内4ページ、ワールド作成、PDA、インベントリと各操作を確認しました。撮影と操作記録はローカルの `.cache/gn-review/AUDIT.md` にあります。

- **GN-030／GN-099**　17セットを選択できてもサーバーが購入を拒否することを再現。画面で在庫と共通上限を適用し、再試行で16セットの購入を確認しました。Jack’s Economyの静的メソッドに財布アイテムを渡すよう修正し、財布$200から$6と$96を順に引き落としました。財布$98・口座$316からの$100の購入では、残高が財布$0・口座$314になりました。[取引画面](../addon/src/main/java/local/gnfrontier/client/PdaScreen.java) · [財布決済](../addon/src/main/java/local/gnfrontier/PdaWallet.java)
- **GN-031／GN-097／GN-099**　日替わり・専用の選択を強調し、取引のエラーが依頼画面に表示される不整合を修正。日替わり依頼を受注・納品し、$316の入金を確認しました。サーバーの応答をまたいだ12回の期限観測で表示時間は減り続けました。納品必要品の二重集計と旧依頼の更新をPDAの応答経路から除去しました。[通信処理](../addon/src/main/java/local/gnfrontier/FrontierNetwork.java)
- **GN-060／GN-107**　案内にPDAを開くキーを表示。日本語の案内に表示されたMキーで、地図を開いて拡大できました。[案内画面](../addon/src/main/java/local/gnfrontier/client/ui/FrontierGuideScreen.java)
- **GN-030／GN-117**　財布の残高をインベントリ左上のFTBアイコンから離し、双方の表示を確認しました。[HUD設定](../overlay/config/jackseconomy-client.toml)
- **GN-063／GN-101／GN-116**　隔離ワールドで『陸の王者』を受注し、敵フラグ付きのM1A2を3両破壊して設計図と$3,000を受領しました。武器修理キットはマカロフの損耗値を25から0に戻し、ランタンは鉄インゴットと松明で製作してベルトに装着できました。遺体の捜索画面ではポケットを捜索済みまで進めました。

専用MODのビルド、既存のコア・依頼・復活・仕様・武器整備・サーバー互換のテストと配布検査9件は成功。`verifyGameplayData` のMixin走査で起こるNullPointerExceptionを修正しました。同タスクの全工程には `revisions/enhanced-ai-r22` などの過去資料が必要です。Deep DivingのOculus向けランプ連携警告、水中照明の実動作、実アカウントでのマルチプレイ、第三者MODの全設定画面は追加確認が必要です。

## 0.2.16 — GN Frontier Shadersを既定に設定

**GN-113**。CurseForge版とPrism向け`.mrpack`では公式Complementary Unbound r5.9.3を取得し、初回起動時にOculusが `GN Frontier Shaders.zip` を読み込みます。隔離環境でZIPの自動生成と読み込み、公開プリセットの14項目の一致を確認しました。[GN Frontier Shaders](https://github.com/syarukasu/GN-Frontier-Shaders)

既存の検証ワールドでM95とACOG 2.5倍を使い、構え始めの遮光、開口途中、構え完了、歩行、停止をOpenGLに送られた値で確認しました。歩行3.60ブロックで影は左右にレンズ半径の約33％ずつ動き、ぼかしのサンプル距離は最大3.05ピクセルでした。前回の最大3.06ピクセルと同程度です。開口途中のフレームを記録するため、再計測時は隔離環境の描画距離を6チャンクに設定しました。

## 0.2.15 — TaCZの光学スコープ

**GN-112**。倍率付きの光学スコープで、構え始めはレンズ内を遮光し、構えが合うにつれて視界が開きます。歩行中はレンズの縁から入る黒い影が左右に揺れ、レンズの映像が軽くぼけます。動きの強さは試作値です。[参考動画](https://x.com/katdoes3d/status/2123286750110077049)

Prismの指定開発インスタンスへ導入済みです。TaCZとTaCZ: Expertの配布版クラスに対するMixin適用、非表示のGPUテストでの遮光・開口・歩行時のぼけ、コア検査とサーバー互換性検査を確認しました。

既存の検証ワールドでComplementary Unbound r5.9.3を有効にし、M95とACOG 2.5倍でゲーム内の描画値を計測しました。構え入力から約0.34秒で開口途中、約0.51秒で静止時の開口を記録しました。3.60ブロックの歩行中は影がレンズ半径の約33％ずつ左右に動き、ぼかしのサンプル距離は最大3.06ピクセルでした。停止後は歩行による効果が収まりました。計測はOpenGLに渡った値を記録する方式で行いました。

## 0.2.14 — 廃車の回収量を共通化

**GN-111**。廃車のツルハシとCreateのレンチに同じ回収処理を適用しています。暫定の確定枠は粗悪な鉄2、金属くず4、アルミくず4、銅線2、プラスチック片1、ゴム1です。アルミ塊と廃バッテリーはそれぞれ25％で抽選します。動画の追加情報を確認後に配分を見直します。

指定のPrism開発インスタンスへ導入済みです。コア検査4,067項目、既存のサーバー互換性検査、専用JARのドロップ分岐と日本語・英語の案内文を確認しました。保存ワールドの分類が必要なため共通ガードが隔離起動を止め、今回の検証範囲はオフラインです。

## 0.2.13 — 解体時間、姿勢、PDA、HUD、素材画像

確認日：2026-11-19。**GN-106〜GN-110**。指定のPrismインスタンスへ0.2.13を導入しました。専用MODは1本、第三者JAR134本を導入前後のハッシュで照合しています。[検証記録](../pack/validation-0.2.13.json)

- **廃車**　Part 2の8分39秒台、8分49秒台、8分55秒台の解体を照合。通常時の解体時間を56ティックに設定しました。161種の登録ブロックで素手・斧の採掘進捗がゼロ、ツルハシ・レンチの進捗が毎ティック1/56であることを確認。実車両のサーバー破壊処理で、どちらの適正ツールでも前後が一度で消え、素材が一度だけ出ました。
- **動作**　Vキーで蹴り足が前に伸びる動きと、2ブロック分の窓の破壊・小さな前進を実機で確認。銃を持たずに伏せた際のサーバー視点高は0.4ブロックです。左右リーンはTaCZ: Expertの既定値を使用。動画のリーン角度と横移動量は未特定です。
- **PDAと陣営**　MキーでPDAが開き、内部地図を表示した状態で単独の全画面地図の起動を拒否。記録画面に東側軍、西側軍、闇商人の評価と対応する内容を表示します。東側兵が敵対時に対象を取り、友好時に対象を外すことを実機で確認。闇商人の専用任務1件の完了につき東西の警戒を5上げる数値はパック側で設定しています。
- **HUDと画像**　5枠の上に体力と満腹度を表示。検証時は練乳を使用し、満腹度10→20、体力8→13（時間経過後）を観測しました。素材と工具6点の新しいスプライトは、実際の所持品画面とホットバーで確認しています。

登録済みの隔離ワールドを再利用し、テスト用の所持品・状態・ブロックを復元して通常終了しました。実プレイのセーブやワールド個別設定への書き込みはありません。本体ゲームの再起動と専用サーバーでの長時間マルチプレイは未確認です。

## 0.2.12 — C2ME Forgeの並列生成

確認日：2026-11-18。**GN-105**。指定Prism構成へCurseForge原版C2ME Forge 0.2.0-forge.9.9.6と専用コア0.2.12を導入。専用MODは1本、従来の第三者JAR133本はハッシュ一致、追加後は134本です。[検証記録](../pack/validation-0.2.12.json)

- **構成**：8GB割当を前提に生成ワーカーを4本へ固定。LC²H 4.3.0-LTSがC2ME実行器へ連携し、Noisiumと重複する処理をC2MEが自動除外することを実機確認。Architecturyとの互換性判定で高速チャンクシリアライザーは原版の判断により無効です。第三者JARの改変や互換性判定の強制解除は行っていません。
- **生成時間**：同じ登録済み検証ワールドの同座標16チャンクを、同じコア・JVMのCPU認識数4・最大8GBで比較。全16チャンクのFULL完了まで13,961→6,003ms、C2MEの4ワーカー同時稼働を観測しました。単一領域の比較であり、全シードやFPSの改善率ではありません。ワールド全体や外部の永続キャッシュを複製・初期化した比較でもありません。
- **保存・再起動**：16チャンクと384セクションのブロック格納を検査し、チェスト内の紙7個と識別タグを保存後・再起動後とも確認。原版ローダーで16チャンクすべてをFULLとして読み戻しました。Anomaly Zoneが生成スレッドから行うエンティティ追加は、C2ME原版の保護処理でWorldGenRegion経由にされることを確認しています。
- **生成と描画**：固定プリセット、都市率、Terralith・Arboria、住宅・工業・軍事の区分を維持。70ブロック塔の浮遊構造ブロック0は、手動配置したパーツによる廃墟化計算の検証です。固定高度のため地面を削った旧画像は、自然生成の外観の合格証拠から除外しました。近距離の都市画像は別途確認しています。
- **塔の足元の追加確認**：ユーザーの指摘を受け、通常の生成判定で選ばれる電波塔を軍事都市で確認。地形のない構造候補段階から標準の生成処理で周辺16チャンクをFULLまで進め、地形の削除・補充・塔の強制配置を行わず、塔全体と足元の2枚を撮影して目視確認しました。塔の基部は地面・道路へ接続しています。この確認による配布コアの動作変更・バージョン変更はありません。[追加検証記録](../pack/tower-ground-validation-0.2.12.json)
- **描画の残件**：上空Y150では地形の外側に不自然な平面が見えます。再起動、シェーダーOFF、標準雲OFFでも残り、C2MEを外した構成でも同地点と追加前の旧スポーン周辺で再現。原因は未特定です。この上空画像は正常な生成外観の合格証拠に含めず、近距離の都市画像と分けています。
- **配布設定**：CurseForge project 1610389 / file 9387498と原版ハッシュを依存ロックへ登録。クライアント・サーバー双方で取得し、同じc2me.tomlを使う構成です。公開済みReleaseは引き続き0.2.2です。

既存の隔離環境と検証ワールドを再利用。画面切替・OS入力・環境複製・元ワールドへの書き込みはありません。通常終了後に一時JAR・設定・アカウントと診断用のシェーダー設定を復元し、本体の停止を確認して6ファイルを更新。コア4,067項目、配布取得の9項目、原版ExfilZones/Anomaly Zoneのサーバー互換性検査は成功しています。本体ゲームの起動・専用サーバーの新規起動・長期マルチプレイは今回未確認です。

## 0.2.11 — 塔の中抜け・浮遊修正と生成向け最適化

確認日：2026-11-18。**GN-102〜GN-104**。指定Prism構成へ専用コア0.2.11と原版Noisium 2.3.0を導入済み。専用MODは1本、従来の第三者JAR132本は一致、Noisium追加後は133本です。[検証記録](../pack/validation-0.2.11.json)

- **塔の浮遊**：6ブロックを超える建物パーツを通常の階数だけで廃墟化すると、下部のみ削られ上部が残る経路を修正。ChaosZの高さ70ブロックの無線塔を原版の生成・廃墟化処理に通し、同じ0.85の廃墟化率で、基部から分離した構造ブロックが600→0になりました。修正前後を実ゲームから撮影し目視確認。ただし固定高度へ手動配置する計算検証用の塔で、地面を削る処理を伴うため、この画像は自然生成の外観確認には使いません。通常生成の足元は0.2.12の追加確認で別途検証。通常の6ブロック階層には従来の計算を使います。
- **生成の最適化**：原版NoisiumをCurseForge project 930207/file 5650506から取得できる依存へ追加し、公式Modrinth配布との同一ハッシュも確認。固定プリセット`gn_azzz15flat_nature`・`gnfrontier:ruined_city`で未生成チャンクをFULLまで生成し、軍事都市のスタイルを確認。都市率を設定する値、Terralith・Arboria、住宅・工業・軍事の区分は変更していません。
- **速度確認の限界**：統合サーバーでの1チャンク確認は6,298msでした。同一シード・同一条件の変更前後比較ではなく、改善率や探索中の滑らかさを証明する数値ではありません。別途取得した45秒のプロファイルには、LC2Hの都市区画・地形高さ計算も大きく現れています。この処理負荷の削減は残件です。
- **起動時の案内**：Anomaly Zoneの推奨MOD画面を専用コアのクライアント処理で抑止。実際の最初のタイトル画面と、変換済み原版イベントハンドラが画面を差し替えないことを確認しました。第三者JARは改変していません。
- **適用範囲**：塔の修正は新規ワールド・未生成範囲の生成へ適用します。既存チャンクの浮遊物は自動修復していません。元セーブには読み取り調査のみを行い、チャンク削除・再生成・lootの再抽選はしていません。

既存の隔離環境と検証ワールドを再利用し、画面切替・OS入力・環境複製は行っていません。検証クライアントを通常終了し、一時設定・一時JAR・一時アカウントを復元・除去後、元ゲームの停止を確認して本体へ導入しました。本体ゲームの再起動は行っていません。コア4,067項目と原版ExfilZones/Anomaly Zoneのサーバー互換性検査は成功。専用サーバーの新規起動・全シードの生成・同条件の性能比較は未確認です。公開済みReleaseは引き続き0.2.2です。修理キットの追加調査はユーザー指定により保留しています。


## 0.2.10 — 武器修理キットでTaCZの銃を補修

確認日：2026-11-17。**GN-101**。パックと専用コアは0.2.10。指定Prismインスタンスへ6ファイルを導入済み、専用MODは1本、第三者JAR132本は導入前後で一致。[使い方と設定](WEAPON_REPAIR.md) / [検証記録](../pack/validation-0.2.10.json) / [提供元調査](../pack/repair-kit-source-0.2.10.json)

- **実際の修理**：既存商品の武器修理キットを主手に持ち、空中を右クリックすると銃器整備を開きます。所持する銃を選び、キット1個を消費して本体の耐久を補修。処理は専用コアへ統合し、第三者MODのItemやJARを書き換えていません。サバイバルでは消費し、クリエイティブでは消費しません。
- **回復量**：暫定で最大耐久の25％、端数切り上げ、最大値で止めます。`[weaponRepairKit]`の`restorePercent`で1〜100％を設定できます。動画で修理操作・消費数・回復量を確認できたという意味ではありません。
- **データ保持**：GunDBが実際に使う銃の`Damage`を変更。弾倉・薬室の弾、ACOG、品質と補正、その他のNBTを保持します。満タン、キット不足、対象外、古い選択、無効な枠や操作は修理・消費を拒否。銃を画面から取り出す操作も無効です。
- **実機確認**：実際の販売処理で8個を$2,400で購入。ネイティブの使用操作とボタン通信で、M4A1の残耐久250→500→750→1000、マカロフの200→400→600→800を確認しました。キットは8→2へ6個消費。各段階で耐久以外の銃NBTが一致し、満タンと不足時の再操作でも増減しません。代表6画面を実際のフレームバッファから撮影し、全枚を目視確認。計算・境界条件を含むオフライン検証202,414項目も成功。
- **復元と導入**：検証用の口座・所持品・依頼・実績・ゲームモードを復元して一致を確認し、通常終了。一時設定と一時アカウントも復元・除去済み。既存の隔離環境とワールドを再利用し、デスクトップ切替やOS入力は行っていません。本体導入は停止確認後に実施し、既存ワールドとその個別serverconfigへは書き込んでいません。

未確定：元MODは引き続き未特定です。今回追加確認したScorched Guns 2の修理用品とAuto Repair Kitsの素材別6画像は、動画の閉じた黒いケースとの一致を確認できませんでした。外観変更や独自アイテムの可能性は残ります。修理画面と25％の設定は専用MOD側の実装であり、原動画の完全一致として扱いません。既存のジャム解除・冷却・アタッチメント自身の摩耗修理は今回の対象外。専用サーバーと長時間マルチプレイは今回未検証で、実クライアントに接続した統合サーバーで確認しています。公開済み配布Releaseは引き続き0.2.2です。

## 0.2.9 — 実績通知の日本語と修理ケースの照合

確認日：2026-11-16。**GN-100**。パックと専用コアは0.2.9。指定Prismインスタンスへ17ファイルを導入済み、専用MODは1本、第三者JAR132本は導入前後で一致。[検証記録](../pack/validation-0.2.9.json) / [修理キットの提供元調査](../pack/repair-kit-source-0.2.9.json)

- **実績の文章**：11名前空間の204項目を修正。「Gun Archive: %s」は「銃器記録：%s」、銃名のRifle・Shotgunなどの種別も日本語へ統一。型番を保持し、風化・補修、機械、車両、宇宙開発の文章を世界観に合わせた表現へ補完しました。
- **直書きの英語**：Creating Spaceの周回軌道・月到達の2件をKubeJSのデータで翻訳。表示のタイトルと説明だけを差し替え、条件・前提・報酬・アイコン・通知設定が原版と一致することを検査しました。第三者JARは変更していません。
- **実機監査**：登録済みの表示付き実績499件について、クライアントが解決したタイトル・説明998文を取得。未訳の英語文と翻訳キーの露出は0件。全499件の通知を個別に撮影したという意味ではなく、全件の文章監査と代表例の描画確認を分けています。
- **撮影**：マカロフ、樹皮の採取、周回軌道、車両組立、ベルグマン取得の通知5枚と、模写した修理ケースを選んだPDA販売画面1枚を撮影し、6枚とも目視確認。マカロフは既取得のため、取得日時・報酬を変えず原版通知で再表示。他3例は制御した実績付与、ベルグマンは実物の銃の取得による標準インベントリ条件の達成です。リロード直後で通知が写らなかった最初の1枚は証拠から除外しました。
- **検証の復元**：増えた4件の実績条件、銃、経験値を戻し、取得済み条件の集合と所持品NBTの一致を確認。元の実績は取り消していません。通常保存・終了後に検証環境の一時設定・JAR・リソースと一時アカウントを復元。環境・ワールドの複製、デスクトップ切替、OS入力は行っていません。オフライン検証152,406項目も成功しています。
- **修理ケースの外観**：Part1 07:54を再確認し、32×32の手作業模写を低く横長に調整。銀灰色の縁、上面の持ち手、左右の留め金を加えました。動画の画素切り出し・画像生成は使用していません。販売画面では修理キット1個・$300を確認。

未確定：修理キットの元MODは未特定です。公式旧版TaCZ Durability 1.7.0、Iron Repair Kits 2.7.7、Just Enough Gunsの原画像を追加調査しましたが、動画のケースとの一致を確認できませんでした。現在のHBM代替品は汎用Itemとして登録され、TaCZを修理する機能の一致を確認したものではありません。原版ID・修理画面・回復量が不明なため、外観模写の完了と修理機能の完成を分けて管理しています。公開済み配布Releaseは引き続き0.2.2です。

## 0.2.8 — PDAの取引・依頼を動画と照合

確認日：2026-11-16。**GN-099**。パックと専用コアを0.2.8へ揃え、指定Prismインスタンスへ導入済み。専用MODは1本、第三者JAR132本は導入前後で一致。[動画の対応表](../pack/pda-reference-0.2.8.json) / [検証記録](../pack/validation-0.2.8.json)

- **取引**：Part1 07:53〜07:55の飲食品・武器・演算装置を照合。左に6行の商品一覧、右に分類、下部に説明・数量・合計・単価、右下に購入ボタンを配置。アイコンの実寸、名前と価格の位置、行間を端末共通座標で揃え、動画編集による画面拡大をGUI倍率へ混ぜないようにしました。
- **商品**：映像で読める飲食品5品・武器4品を、確認できたセット数と価格で追加。フルーツ缶5個で$26、マカロフ$100などを対応表に記録。練乳は`ConsumableId`、近接武器は`MeleeWeaponId`、銃は`GunId`を実際の売買へ通します。演算装置6品は動画の順序。車両はSuperb Warfareの販売用画像を参照し、空白のアイコンを補正。
- **依頼**：Part1 08:00〜08:04とPart2 01:18を照合。本文・報酬・状態・期限・下部案内の位置と、右側の枠付き一覧、右下の受注・納品ボタンを調整。英語見出しは日本語化。長い本文は専用領域でスクロールし、報酬と期限を固定表示します。
- **保持した拡張**：ユーザー指定の納品物1〜3品のアイコンと進捗、専用任務への切替、売却操作を保持。これらの追加表示まで原動画に映っていたとは扱いません。

実機確認：

- 最終JARを既存のr39検証環境で起動し、取引3分類・数量変更・1品と3品の依頼・受注・完了・通常生成依頼・本文スクロール・専用任務・GUI倍率2/3/4を確認。**最終候補の実画面15枚を撮影し、全枚目視確認**。旧候補の3枚は合格証拠から除外しました。
- 実際の画面APIと通信処理で購入5件を実行。フルーツ缶2セット＝10個、練乳・フレンチネイル・マカロフの個別ID保持を確認。検証口座$10,000から購入合計$372で$9,628へ、納品2件の報酬$1,500で$11,128へ一致。納品物の実数が減り、完了ボタンの再操作で追加報酬が出ないことも確認。
- 比較用には明示的な固定依頼を用い、別途、本番カタログで生成した通常のランダム依頼も描画しました。プレイヤーの通常日替わり掲示を固定化する実装ではありません。
- 42商品で空アイテム・未登録モデルがないことを検査。オフラインの経済・依頼・保存等は**152,406項目成功**。今回は実クライアントに接続した統合サーバーでの確認で、専用サーバー333項目を再実行したという意味ではありません。
- 比較用データを戻し、検証前の口座と所持品がNBTまで完全一致することを確認。正常保存・終了後に検証環境のJAR・設定・追加リソースを復元し、一時アカウント情報を除去。環境・ワールドの複製、デスクトップ切替、OS入力は行っていません。稼働先は停止確認後に10ファイルだけを更新し、元ワールドへの書き込み・ゲーム起動は行っていません。

未確定・確認の限界：

- 修理キットの原提供元は未特定です。青いHBMキットをそのまま一致扱いにはせず、見えている黒いケースを32×32で手作業模写した代替外観へ変更。機能は既存HBMキットのままで、TaCZを含む全銃種の修理互換性は未確認です。マカロフも、GRの近い実モデルを選んだ段階で、原動画のGunIdを断定したものではありません。
- 追加商品の在庫・評価条件、マイニングマシンの原モデル、各取引の未観測説明は未確定。GN口座が常設のため、動画の「財布が見つからない」表示を架空のエラーとして出さず、実残高を表示します。
- 購入時の原版実績トーストに「Gun Archive」の英語が残ることを確認。PDA本文・操作ラベルとは別の未訳として残っています。
- 初回の比較用固定依頼で履歴登録と合計個数の漏れがあり、検証補助を修正しました。最終候補では依頼の検証、保存、通常終了、復元を通過。元インスタンスのセーブは使用していません。
- 長期マルチ、実FPS、全原動画との完全一致、0.2.8の配布Release・実インポートは今回の確認範囲に含めません。

<a id="audit-027"></a>

## 0.2.7 — 細部監査の修正とPDA表示の照合

確認日：2026-11-16。**GN-097 / GN-098**。[0.2.6の仕様監査](SPEC_AUDIT_0.2.6.md)のA01〜A07とC01〜C03を対応し、指定Prismインスタンスへ導入済み。パックと専用コアは0.2.7、専用MODは1本。第三者JAR132本は導入前後で一致。[検証記録](../pack/validation-0.2.7.json)

| 指摘 | 修正と確認結果 |
| --- | --- |
| A01 地図の通信妨害 | PDA地図・独立したXaero地図の両方へ通信状態を同期。妨害中の独立地図の起動拒否、通信復帰後の地図表示を実クライアントで確認。 |
| A02 友軍とベッド | 持ち主との関係を使って候補と攻撃継続を判定。攻撃中の友好化による停止、共有ベッドの友好登録者、雇用済みPMCの除外を専用サーバーで確認。 |
| A03 支援兵の外交 | 東西一般兵・衛生兵・工兵・戦闘工兵の8種で実際の死亡処理を通し、GNの評判・警戒度への反映を確認。 |
| A04 討伐計上 | 上記8種が非プレイヤーを標的にしていても、依頼主と敵対していれば撃破を計上。友軍や、別プレイヤーだけを狙う中立兵を誤計上しないことも確認。新規の兵士討伐依頼にはPMC指揮官まで含む10種を登録。 |
| A05 同内容の依頼 | 品・銃ID・個数を順不同で正規化し、依頼主も含めて履歴化。文面・目的・報酬の差で同じ内容を再発行しない。365日・納品1,061件の生成で内容の再掲示なし。 |
| A06 Vキー | V＝蹴り、Ctrl+V＝銃の近接、Alt+V＝TaCZズームへ分離。既定Vの競合だけを一度移行し、独自設定は保持。実クライアントの割り当て値も照合。窓2マスの破壊と前進を撮影。 |
| A07 日光と炎上 | 日光に対する着火判定だけを抑止。実ゾンビのtickで日光着火なし・外部原因の炎上保持を確認。 |
| C01 全4モデルの回収外観 | 東西兵・PMC・指揮官を実際に死亡させ、回収画面からヘルメットとベストを取得。同じ視点の前後画像で外観からも外れることを確認。残る銃のNBT、全所持品の合計数量も一致。 |
| C02 昼湧きの上限 | 昼の通常追加を自然出現のPositionCheckへ接続。原版In Control!が共通上限64で追加を拒否することを確認。増援・コマンド出現の扱いは維持。 |
| C03 日替わり時計 | 自然なオーバーワールドの夜明けで更新。時刻コマンド、時刻固定、保存・再読み込みで不正な再抽選が起きないことをロジック検証。増援・復活・妨害の経過tick時計は維持。 |

- **PDAの見た目**：Part1 09:15〜09:16（E034）の原動画フレームと照合。画面からはみ出す拡大を除き、元の端末全体の比率へ修正。通信途絶中は地図全体を連続した暗い面にし、右側一覧・下部入力欄を隠して中央に日本語の警告を表示。赤い映像要素を根拠なく警告装飾として追加しない。
- **追加で判明した無限弾薬**：実クライアントのPMC指揮官にNPC用仮想弾薬が残っていたためGN-098で是正。原版のリロードが実弾を消費すること、既存遺体の移行で銃NBTを保持すること、二度目の移行で予備弾が増えないことを専用サーバーで確認。
- **検証範囲**：オフライン158,672項目、専用サーバー333項目成功。最終PDA修正で変化したのはクライアント描画3クラスのみで、サーバー側は333項目を通したJARと全バイト一致。最終JARを実クライアントで起動し、PDA、遺体4モデルの前後・回収・捜索、窓の前後の合計11枚を撮影・目視確認。初回の不適切なPDA画像と水中の診断画像は合格証拠に含めない。
- **環境と導入**：既存の登録済みr39環境・ワールドを再利用し、複製なし。非アクティブなデスクトップで検証し、デスクトップ切替・OS入力なし。終了後に検証設定・旧JARを復元し、一時アカウント情報を除去。稼働先の停止を確認し、7ファイルだけをバックアップ付きで更新。元ワールドへの書き込み、稼働先ゲームの起動は行っていません。

確認の限界：

- 0.2.7以前に期限切れになった依頼は完全な内容を保存していないため、その内容を遡って重複禁止にはできません。現在の掲示を移行し、以後の内容を永続記録します。受注済みの依頼は途中で書き換えず、拡張した討伐対象は次回更新から反映します。
- 自然な夜明けでの更新は今回採用した再現方針です。原動画の厳密な更新時刻まで特定したという意味ではありません。
- PMC外観の比較では、空の防具枠へ実在する装備を着けた検証個体も使用しています。自然出現した全PMCが同じ装備になることの証明ではありません。
- 複数の実接続プレイヤーによる長期マルチ、実FPS、全原動画との完全一致、かまどの実修理・Noahの居住可能世界・既存の可視半車体の復元は、この検証の完了範囲に含めません。0.2.7の配布ReleaseとCurseForge掲載・実インポートは未実施です。

## 0.2.6 — 夜生まれゾンビの攻撃力・速度

確認日：2026-11-16。**GN-096**。指定Prismインスタンスへ導入済み。専用コアは0.2.6の1本、第三者JAR132本はハッシュ一致のまま保持。[検証記録](../pack/validation-0.2.6.json)

- 夜に出現したオーバーワールドのゾンビ系に、基礎攻撃力の最低値8、基礎最大体力の最低値30、移動速度属性×1.35を適用。攻撃力はゾンビ本体の属性で、プレイヤー・人間NPC・ほかの攻撃対象へ共通して反映します。敵対対象の選び方や武器・防具の計算は既存の仕組みを使用します。
- ハード難易度でnativeの攻撃・被ダメージ処理を実行し、次の値を確認しました。プレイヤーはオフラインのPlayer検証個体で同じPlayer.hurtを通しています。接続したクライアントでの戦闘確認は未実施です。

| 被攻撃側 | 昼生まれからの攻撃 | 夜生まれからの攻撃 |
| --- | --- | --- |
| 無防具プレイヤー・ハード | 4.50 | 12.00（ハート6個） |
| 無防具の非プレイヤー生物 | 3.00 | 8.00 |
| 防弾装備の西軍兵 | 1.41 | 4.16 |

- 普通の防具を着けた非プレイヤー生物への夜の攻撃は2.112ダメージ。通常防御による近接軽減も維持しています。銃弾の通常防御無効化は既存の別処理です。
- 同じ移動入力で通常のエンティティ更新を50回進め、昼個体5.494m、夜個体10.007mの前進を確認。属性の設定倍率は1.35で、歩行距離比1.821はこの区画・入力条件での結果です。世界全体の移動時間の固定倍率として扱いません。
- 出生判定は時刻13000〜22999。天候による暗さだけでは付与しません。昼生まれは夜になっても元の強さ、夜生まれは朝と保存・再読み込み後も強化を保持。二重付与、子供の補正、元から高い属性、負傷割合の保持、configでの無効化、他次元の除外も検査しました。
- 数値はユーザーの「ハート6個ほど減った・移動が速い」という観察を基にした暫定調整です。[新規ワールド用設定](../overlay/defaultconfigs/gnfrontier-server.toml)と、各ワールドの`serverconfig/gnfrontier-server.toml`の`nightZombies`で調整できます。出生情報がない既存個体は変更しません。
- 専用サーバー**279項目成功**、正常保存・終了コード0・検証構成の復元を確認。同じ登録済み環境とワールドを再利用し、コピーは作成していません。導入はコア・メタデータ・新規ワールド用設定の4ファイルで、設定の他項目は保持。元ワールドへの書き込み、稼働先ゲームの起動、画面キャプチャ、OS入力は行っていません。

未確認：接続クライアントでの追跡・戦闘の見た目、長期マルチ。0.2.6の配布Releaseは未公開です。

## 0.2.5 — 生成候補・登録ベッド経路・装備済みNPCの軽量化

確認日：2026-11-16。**GN-095**。指定Prismインスタンスへバックアップ付きで導入済み。専用コア0.2.5を1本だけ使用。第三者JAR132本はすべてハッシュ一致のまま保持。[検証記録](../pack/validation-0.2.5.json)

- 登録ベッドへ向かう敵の探索で、同じ足場と体の通行判定を1回の探索内に限って再利用。安い経路が既にある座標の再計算と、移動方向ごとの配列生成を省略。探索上限・破壊の優先順位・最短経路・移動速度は維持し、次の探索ではブロック編集を反映します。
- 4条件で変更前と経路・到達可否・同距離時の選択が一致。水・ベッド・破壊不能ブロック・窓・柵・上りを含む1,728通りの通行判定も一致。2 CPU・最大6GBの同じ隔離サーバーで、順序を交互にした9回の中央値を比較しました。

| 経路 | 変更前 → 変更後 | 時間削減 | 割り当て量削減 |
| --- | --- | --- | --- |
| 開けた道 | 1.513 → 1.048 ms | 30.7% | 38.8% |
| 壁を迂回 | 1.995 → 1.641 ms | 17.7% | 36.3% |
| 壁を壊して前進 | 1.082 → 0.805 ms | 25.6% | 39.8% |
| 通行不能 | 0.962 → 0.814 ms | 15.4% | 34.2% |

- 都市候補の乱数は1,000,025組でビット一致。15万座標の計算は1.251 → 0.436 ms。割り当ては3,600,840 → 840 bytes（計測自体の固定費を含む）。これは候補の乱数計算部分の計測です。都市率・半径・バイオーム・3種類の特色は同じ設定を使用します。
- 装備と銃品質が確定したNPCでは毎tickの勢力・ワールド状態取得を省略。所持品・銃NBTの保持、蘇生後の記録清掃、未完了の品質初期化を確認。出現上限・loot数量・描画距離の追加変更はありません。
- 専用サーバーの**239項目成功**、正常保存・終了コード0・検証構成の復元を確認。都市と自然の境界、工業と軍事の施設、車両320通り、遺体の回収、5枠ホットバー、PDAと窓蹴りも含みます。既存の登録済み環境とワールドを再利用し、コピーは作成していません。
- 導入ではコアとバージョンのメタデータ3ファイルだけを更新。旧版はバックアップに保持。元ワールドは変更せず、稼働先のゲームは起動していません。**画面キャプチャ0枚・OS入力0回**です。

未確認：実プレイ中のFPS・長期TPS・クライアントの今回の起動。0.2.5の配布Releaseは未公開。ソースと配布物の公開状況は[案内](../README.md)を参照してください。

## 0.2.4 — 都市の特色・都市率・車両回収・ホットバー

確認日：2026-11-16。指定Prismインスタンスへバックアップ付きで導入済み。専用コアは0.2.4の1本です。0.2.4の配布・GitHub公開は未実施。[検証記録](../pack/validation-0.2.4.json)

| 都市 | 主な構成 | 都市中心の抽選比率 |
| --- | --- | --- |
| 住宅 | 住宅群、商店、学校、少数の高層建築・病院 | 5 |
| 工業 | 工場2種（緑屋根を含む）、給油所、物流施設、通信塔 | 3 |
| 軍事 | 掩体壕、前哨基地、監視塔、通信塔、ヘリポート付き施設 | 2 |

- **GN-094**：複数の都市が重なる場合は最も強い都市中心へ所属。各中心に固定の種類を割り当て、郊外にも同じ系統を適用。都市中心の候補を有界のタイル索引で再利用し、各チャンクで範囲内の全座標を再探索しない。
- Modern Structures原版の工場・緑屋根工場・掩体壕・研究前哨基地を16×16×6のLost Citiesパーツに変換。元の74,221ブロックの形状とブロック状態を照合。収納のlootだけは既存GNの工業・軍事テーブルに揃えました。[取得元と変換記録](../addon/city-template-sources.json) / [再変換ツール](../addon/tools/generate_city_assets.py) / [帰属・ライセンス](../THIRD_PARTY.md)
- **GN-090**：都市半径1500〜2000を維持し、中心率0.000125・標高35〜200へ調整。Terralith / Arboria込みの32km四方400地点で、旧216地点（54%）から321地点（80.25%）へ増加。都市タイプを追加した後も全地点の都市／自然判定が同じことを照合。
- 調査地点の内訳は住宅152、工業101、軍事68、自然79。5:3:2は中心ごとの抽選比率で、街区面積の固定比率ではありません。全世界の地表面積率も実測していません。
- 最終設定で都市・自然境界の5チャンク、工業都市の工場パーツ、軍事都市の掩体壕パーツを実生成し、`minecraft:full`と登録建物IDを確認。バイオーム定義や植生の配布データは変更していません。生成済みの元ワールドのチャンクは再生成せず、新しい密度と特色は新規生成チャンクで反映。
- **GN-092**：Doomsdayの正常車・残骸・セダン・ハマー・バイク等の160登録種を両ツールで検査し、計320通りで粗悪な鉄・アルミの回収を確認。Createのレンチの追加報酬も維持。読み込まれたチャンクでは、元MODの車体衝突補助をパレットで絞って分散再構築します。ジープは4方向で車体側面の衝突と修復を確認。
- **GN-093**：HUDと所持欄のホットバーを5枠へ統一。残り4枠の品は固有NBT・数量を保って移動し、収納満杯時はプレイヤーの保存データに保持。空きを作ると一度だけ自動返却することを確認。
- **GN-075 / GN-027**：PDAは初期から端末不要のホットキー機能。Vキーは前方2m以内の窓を足元・頭の高さの2マス分割り、通常衝突を保った小さな前進を加えます。固い壁の保持と前進量をサーバーで確認。
- **GN-089 / GN-091**：大きな汚染・熱の状態パネルをconfigで非表示。Entity Culling 1.11.3をクライアント用に追加し、安全モードを有効、tick cullingを無効、遺体とCreate移動構造物を除外。描画距離を変えず、導入先のシミュレーション距離を最大8に調整。
- Lost Citiesの登録型探索は、該当なしを含めて再利用。7,274ブロックで元の登録型探索と結果一致を確認。重複警告と勢力チームの重複初期化も抑制。これは処理削減と個別探索の検証であり、実ゲームのFPS向上率は未測定です。
- 専用サーバーの**199項目成功**、正常保存・終了コード0・元構成への復元を確認。非表示クライアントでも0.2.4とEntity Cullingを読み込み、状態パネルの無効設定と起動完了を文字情報で確認して通常終了。ワールドには入らず、**画面キャプチャ0枚・OS入力0回**です。
- 指定インスタンスでは既存の第三者JAR131本をハッシュ一致で保持し、CurseForge原版のEntity Cullingだけを追加。旧コアはバックアップへ残し、稼働先は新コア1本。元ワールド・アカウント・操作割当は変更していません。

未確認：最終ゲーム画面の外観、既存チャンクとの見た目の継ぎ目、実接続マルチ、長期TPS・FPS比較。CPUを2個に制限した隔離サーバーでの同期チャンク生成中には長いティックが発生しました。生成成功を常時20 TPSの証明として扱いません。第三者由来のリソース・構造物プール・パレット警告は残ります。

## 0.2.3 — 銃弾の防御・遺体捜索・出現調整

確認日：2026-11-15。指定Prismインスタンスへ専用コア0.2.3と設定をバックアップ付きで導入済み。配布物は未公開です。[検証記録](../pack/validation-0.2.3.json) / [装備・数量データ](../overlay/kubejs/data/gnfrontier/npc_loadouts/catalog.json)

- **GN-085**：Expertの通常防具・防護エンチャント倍率を0に設定。ダメージタグとコア内の互換処理で、TaCZ銃弾の通常防御・防具強度・防護エンチャントによる軽減を無効化。防弾装備による軽減、弾種の貫通差、近接攻撃に対する通常防御を維持。
- **GN-086**：新規一般兵の支給装備を次の構成へ変更。既存の兵士は現在の銃を保持し、装備・携行品を一度だけ補います。

| 陣営 | 新規一般兵のTaCZ銃 | 防弾装備 | 予備弾 |
| --- | --- | --- | --- |
| 東 | AK-47 / RPK、T2照準器 | 6B47 / 6B43 | 90 / 120発 |
| 西 | M4A1 / SCAR-L / M249、ACOG | PASGT / IOTV | 90 / 90 / 150発 |

- 一般兵には包帯2個・レーション1個を基本支給。衛生兵は包帯6個・抗生物質1個・レーション1個。支援兵の既存の医療具・工具・拳銃は保持し、拳銃用の予備弾も支給。既存のスクラップ・医療品・通貨の抽選は生前の携行品へ移したため、基本支給より増える場合があります。
- 弾薬は実インベントリから消費。PMCの240発の一括スタックは数量を保って分割し、保存・再読み込み時の欠落を防止。
- 兵士・PMC・盗賊の死亡時には、装備と携行品を一つの共有遺体へ移します。右クリックで開き、残弾・照準器・耐久・固有NBTを保持して回収できます。致命弾での防弾装備の損耗も保存。死亡時の銃・追加弾薬の再抽選は停止しました。
- 未回収品がある遺体は保存。空になった遺体だけ1200ティック後に消去します。個人別lootの再生成は行いません。
- TaCZ Attributes Addonの品質は生前の携行時に元MODの処理で一度だけ確定。回収した瞬間に新しい性能が付くことを防ぎ、既存の品質や設定は保持します。
- **GN-087**：ラージチェスト画面を専用の遺体回収画面へ変更。装備6枠はすぐに確認でき、ポケット4枠と携行品44枠はそれぞれ「捜索」で順に判明します。既定値は品物1枠30ティック（20 TPS時1.5秒）、空き枠2ティック。各ワールドの`serverconfig/gnfrontier-server.toml`の`corpseSearch`で調整できます。
- 発見済みの内容と中断した品の進捗はプレイヤー別に保存。画面を閉じる・離れると捜索は停止し、再度開いた際は一時停止状態から再開できます。実際の携行品は共有で、未発見品のクリック・一括回収・交換などはサーバー側で拒否。発見前の携行品はメニュー同期にも載せません。
- 防具回収時に、東西兵のスキンへ描かれたヘルメット・ベストの面も頭部・制服の表示へ切り替える処理を専用コアに追加。元の死亡姿勢・腕脚・迷彩・残った銃の描画を使います。裸頭はMinecraft既定スキン、胴体は元の袖の布地を参照する代替表現です。
- **GN-088**：[In Control!のCurseForge原版1.20-9.5.1](https://www.curseforge.com/minecraft/mc-mods/in-control/files/9321498)を導入。[自然出現の設定](../overlay/config/incontrol/spawn.json)は東西各8体、PMC16体、盗賊16体、ゾンビ・スケルトン系合計64体／人。読み込まれているオーバーワールド内の個体数を数え、上限到達後の自然出現・チャンク生成時の出現を抑えます。局所半径の上限ではありません。
- 巡回MODの最大3巡回・東西兵合計18体の広域上限は維持。In Control!の人数倍率よりもこちらが先に制限する場合があります。イベント増援の仕組み・出現バイオーム・lootは追加ルールで変更していません。
- 陣営の表示名を東軍・西軍へ統一。一般兵だけでなく衛生兵・整備兵・戦闘工兵、防弾装備、スポーンエッグ、通知と関連設定の日本語を補正。
- 登録済み隔離ワールドを専用サーバーとして再利用し、**156項目成功**。銃弾・実装備・死亡時の同一性に加え、捜索の時間、未発見品の回収拒否、個人別進捗の保存、二人のサーバーメニューでの重複回収防止、In Control!の5ルール読み込み・上限・人数倍率を確認。正常保存・終了コード0・検証環境の復元も確認。
- 途中版では非表示クライアント上で専用捜索画面を確認し、防具回収後の姿勢の不具合を発見。コアに補正を加えましたが、ユーザーの撮影停止指示後は画面取得を停止。**最終版の外観とクライアント起動は未再確認**です。途中版の画像を最終版の検証証拠として扱いません。
- 指定インスタンスの専用コアは1本。既存の第三者JAR130本はハッシュ一致のまま、In Control!原版1本を追加。テストMODは未導入。指定インスタンスの起動、元ワールド・操作設定の変更、画面・マウス操作は行っていません。

確認の限界：装備の比率・数量、捜索時間、出現上限はパックの調整値であり、動画の確定値ではありません。防具回収後の最終描画と動画テクスチャとの一致は未確認です。実接続によるマルチプレイと長期間の負荷も未検証です。

## 0.2.2 — 配布物と専用サーバー

確認日：2026-11-15。MODパックと専用コアの共通バージョンは0.2.2です。[配布ファイル](https://github.com/syarukasu/GN-Frontier/releases/tag/v0.2.2) / [機械可読の検証記録](../pack/validation-0.2.2.json)

- CurseForge ZIP・mrpack・サーバーZIPを生成し、全アーカイブのCRC、JAR同梱ゼロ、パスの重複、プライベートファイルの混入を検査。
- クライアント140項目、CurseForge manifest 132項目＋外部補完8項目、サーバー112項目の依存物が漏れなく対応。専用コアは1本。
- 第三者139ファイルは原版のサイズ・ハッシュと一致。選択したバージョン・URL・SHA-256を維持し、配布元139 URLの応答とサイズも確認。
- Pythonダウンローダーの9テストが成功。Windows PowerShell版は公式Modrinthからの実取得、取得済みファイルの照合、置き換え前のバックアップ、ハッシュ不一致時の既存ファイル保全を確認。
- ExfilZonesのクライアント用イベント登録と、Anomaly Zoneの依頼画面パケットの読み込み不具合をコアで補正。原版を使う検査で、サーバーイベント・コマンド・通信データ・受信完了処理の保持を確認。
- Windows / Java 17 / Forge 47.4.20の**専用サーバー**で、107本のJAR＋5個のガンパックを読み込み、`Done`、ハード難易度、保存、終了コード0を確認。
- 既存の登録済み検証ワールドを再利用。Lost Citiesプロファイルは`gn_azzz15flat_nature`。地図制限効果を保つためXaeroを共通側へ残し、最終構成では保存データの登録項目の欠落なし。
- KubeJSは起動スクリプト1本／サーバースクリプト4本ともエラー・警告0。レシピ181件追加・251件削除、失敗0。
- 検証後に専用環境のクライアント用MOD・設定を復元し、管理対象のハッシュを照合。元Prismインスタンスの起動・置き換え、画面・マウス操作は行っていません。

確認の限界・残件：

- CurseForge形式の外部URL補完は、インポート後のスクリプト実行が必要です。CurseForgeサイトの掲載・公開ID・アプリからの実インポートと更新は未完了。[配布方式と残件](CURSEFORGE.md)
- `.mrpack`はPrism向けのメタデータとアーカイブ検査まで。ランチャー画面からの実インポートは未検証です。
- Linuxのスクリプトを用意していますが、実サーバー起動の確認はWindowsです。参加クライアントとの接続、長期マルチ負荷、0.2.2での新規ワールド生成・画面表示は今回の検証範囲に含めていません。
- 元MODの任意連携・タグ・リソース警告、クライアント対象Mixinの探索時のログ、Rhinoのクラス探索ログは残ります。起動成功を「ログのエラー表示がすべて解消した」とは扱いません。
- 元Prismインスタンスは0.2.1のままです。配布用0.2.2の作成・検証と、元インスタンスへの導入を分けています。

## 0.2.1 — 以前の確認

確認日：2026-11-15。MODパックと専用コアMODは同じ0.2.1です。

実施済み：

- [GitHub](https://github.com/syarukasu/GN-Frontier)で`main`と`v0.2.1`を公開。公開用の全履歴から個人環境の固定パスを取り除き、元の準備履歴・タグ・ビルド記録は別の非公開リポジトリに保管。公開側と保管側の可視性をそれぞれ確認済み。
- 元Prismインスタンスへ0.2.1をバックアップ付きで導入。専用MODは1本、トップレベルJARは131本。元クライアントは起動していません。
- セーブ・操作設定など、変更対象外の7,543ファイルは導入前後でハッシュ一致。
- 非表示の専用デスクトップで起動し、新規ワールドを実際に生成。プリセットは`gn_azzz15flat_nature`。
- サバイバル／クリエイティブ×チートの4通り、ハード固定、GUI倍率4の配置を確認。
- 実際に生成したサバイバル・チートオフの世界で、ハード固定・難易度変更拒否を確認。
- Anomaly Zone推奨一覧の6項目すべてが「導入済み」。追加4パック124銃とGucci & Vuittonの60装備品を登録済み。
- 日本語表示、FreeZBeの素材参照と未使用モデルの補正を確認。
- Create内包のFlywheel・Ponder・Registrateを読み込み、トップレベルでの重複配置を整理。
- Git管理したファイルだけの新規チェックアウトで、10個の原版依存物を公式から取得しビルド。検証・導入したJARと全バイト一致。
- [公開用履歴のGitHub Actionsビルド](https://github.com/syarukasu/GN-Frontier/actions/runs/43665171255)が成功。全履歴の個人用パス・認証情報パターン検査、原版依存物の取得、コアMODのビルド、バージョンと内包ライブラリの検証を通過。
残件・確認の限界：

- CurseForgeコアMOD・パックの公開ID、およびExfilZonesとVeilの掲載対応が残っています。
- 既存のTFMG/HBMリソース警告、生成建物の額縁・POI警告は残ります。CPUを2個に制限した初回生成時に40秒のwatchdog警告が出ましたが、生成・保存は完了。性能の改善や全警告の解消を示す検証ではありません。
- ワールド撮影の1枚には手前のモデルによる遮蔽があります。今回の写真を都市と自然地形のつながりの視覚的証明としては扱いません。
- 全プレイ経路・長期マルチ・原動画との全要素一致までは検証していません。

[機械可読の検証記録](../pack/validation-0.2.1.json) / [CurseForgeの残件](CURSEFORGE.md) / [改変ID台帳](../pack/modification-id-register.json)
