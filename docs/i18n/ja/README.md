<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · **日本語** · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · **日本語** · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

英語版の [README](../../../README.md) が正式な版です。

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jenkins は、Script Console の断片の寄せ集めではなく、プロダクトとして運用しよう。** コントローラーを監査し、ビルドしたものを記録し、コア設定をバックアップして、スポットキャパシティを活用する。すべて `Jenkinsfile` から直接実行できます。

`jenkins-script-library` は、Jenkins 管理者とプラットフォームエンジニアに、すぐに呼び出せる 18 個の Pipeline ステップと 25 本を超えるコンソールスクリプトを提供します。対象は AWS、Azure、Google Cloud、Kubernetes、Oracle Cloud です。コンパイルは一切不要。現行の Jenkins LTS にこのリポジトリを指定するだけで、ステップを呼び出せます。

## 2027 年への備え

Jenkins は [2027 年 9 月に Java 21 のサポートを終了](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)し、[Helm 3 は 2027 年 2 月 10 日より後はリリースされません](https://helm.sh/blog/helm-v3-end-of-life)。どちらも先手を打ちましょう。

- **アップグレードが壊れる前に、古い Java を見つけ出す。** `auditJavaRuntimes` は、コントローラーと接続中のすべてのエージェントを Jenkins のサポートポリシーに照らしてチェックします。
- **コントローラーで何が動いているかを正確に把握する。** `controllerSbom` は、Jenkins コアとすべてのプラグインの CycloneDX インベントリを、該当バージョンに公開されているセキュリティアドバイザリと併せて出力します。
- **成果物の出どころを示す。** `buildProvenance` は、アーカイブされた成果物のハッシュをコントローラー上で計算し、署名なしの SLSA v1 来歴情報（provenance）を出力します。あとはあなたが署名するだけです。
- **Helm 4 へ移行する。** `helmDeploy.setup()` がビルドエージェントに Helm 4 をインストールします。移行中は 3.x のバージョンを指定することもできます。

## クイックスタート

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** で、`jenkins-script-library` という名前のライブラリを追加します。Git URL は `https://github.com/somethingwithproof/jenkins-script-library.git`、デフォルトバージョンは `main` です。
2. 次の Pipeline を実行します。最初のヘルスレポートが得られ、コントローラーの設定は一切変更されません。

```groovy
@Library('jenkins-script-library') _

pipeline {
    agent any
    stages {
        stage('Controller health') {
            steps {
                script {
                    def java = auditJavaRuntimes(warnDays: 180)
                    java.runtimes.each { echo "${it.node}: Java ${it.version} is ${it.status}" }

                    def sbom = controllerSbom()
                    echo "${sbom.components} plugins, published advisories: ${sbom.vulnerabilities}"
                    if (!sbom.warningsAvailable) {
                        echo 'No update site data yet, so advisories may be missing'
                    }
                }
            }
        }
    }
}
```

ビルドは、完全なインベントリを `jenkins-controller.cdx.json` としてアーカイブします。

> [!IMPORTANT]
> 当面は `main` かコミット SHA を使用してください。`v1.0.0` タグには 18 個のステップのうち 7 個しか含まれておらず、2027 年向けの機能は 1 つもありません。

## できること

- **コントローラーを堅牢化**：セキュリティ監査、マニフェストと照合するプラグインのドリフトチェック、Jenkins 公式のアドバイザリに基づく脆弱性スキャン。
- **自信を持って復旧**：コア設定、認証情報、ユーザー、ジョブ、ノード、プラグインのバックアップ、プレビュー付きの選択的リストア、そしてリストアで置き換えられる全ファイルのコピー保存。
- **クラウド費用を削減**：コスト見積もり、予算と配賦に加え、中断可能なキャパシティをリクエストする `provisionSpot` と、中断可能と確認されたエージェントでのみビルドを実行する `withSpotAgent`。
- **ジョブの乱立を抑制**：テンプレートからジョブを作成し、ジョブのコピー、アーカイブ、監査、無効化を行い、循環依存も検出。
- **パイプラインを高速化**：ステージの所要時間、ボトルネック、傾向と異常、そして記録した計測値の Prometheus 形式出力。
- **Helm でリリース**：検証とシェルエスケープを施した引数で、チャートを lint してデプロイ。
- **エージェントを復帰させる**：オフラインのエージェントを再接続できる、1 回実行型のヘルスチェック。バックグラウンドスレッドは使いません。

### 既知の制限

- **認証情報**：`rotateCredentials` でローテーションできるのは、パスワードとシークレットテキストだけです。対象はグローバルドメインのシステム認証情報だけで、フォルダーの認証情報やほかのドメインは含まれません。管理者がそれ以上を許可しない限り、ビルドは認証情報の一覧表示しかできません。
- **コスト**：数値は、AWS、Azure、Google Cloud、Kubernetes の組み込み価格に基づく大まかな見積もりです。オプティマイザーは変更を計画しますが、適用はしません。
- **バックアップ**：ビルド履歴と、ほとんどのプラグインのグローバル設定は含まれません。既定のバックアップがあれば認証情報を復号できるため、パスワードと同じように保護してください。プレビューを指定しない限り、復元はすぐに書き込みます。管理者が許可しない限り、ビルドはバックアップも復元もできません。
- **Helm**：機密性の高い値は values ファイルで渡してください。`setValues` はコマンドの一部としてビルドログに表示されます。ドライランでは、Helm フックとして定義された Secret の内容がすべてビルドログに出力されます。

## 実際の Jenkins でテスト済み

Jenkins は共有ライブラリを自身の Groovy 2.4 で実行するため、ビルドではコンパイルできるコードでも、コントローラー上では失敗することがあります。そのため、`main` へのすべてのプルリクエストは Java 25 上の稼働中の Jenkins コントローラーに対して実行され、ユニットテストは Java 21 と 25 で実行されます。

## ドキュメント

詳細なドキュメントは英語で提供されています。

- [全 Pipeline ステップ](../../../README.md#shared-library-pipeline-steps-vars)
- [コンソールスクリプト](../../../docs/scripts.md)
- [サプライチェーンガイド](../../../docs/supply-chain.md)
- [ビルドとテスト](../../../docs/testing.md)
- [アップグレードガイド](../../../docs/upgrading.md)
- [変更履歴](../../../CHANGELOG.md)

## コントリビューション

コントリビューションを歓迎します。[コントリビューションガイドライン](../../../CONTRIBUTING.md) に従ってください。

## セキュリティ

セキュリティ上の懸念がある場合は、[セキュリティポリシー](../../../SECURITY.md) を確認してください。

## ライセンス

このプロジェクトは MIT ライセンスの下で公開されています。詳細は [LICENSE](../../../LICENSE) ファイルを参照してください。
