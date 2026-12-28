<!-- translations:start -->
**Languages:** [English](../../../README.md) · **繁體中文** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · **繁體中文** · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

英文 [README](../../../README.md) 為權威版本。

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**把 Jenkins 當成產品來經營，而不是一堆 Script Console 程式碼片段。** 稽核控制器、記錄您建置的成果、備份核心設定，並讓 Spot 容量派上用場，全部直接從 `Jenkinsfile` 完成。

`jenkins-script-library` 為 Jenkins 管理員與平台工程師提供 18 個隨呼即用的 Pipeline 步驟，以及超過 25 個主控台指令碼，涵蓋 AWS、Azure、Google Cloud、Kubernetes 與 Oracle Cloud。完全不需要編譯：讓目前的 Jenkins LTS 指向這個儲存庫，就能開始呼叫步驟。

## 為 2027 做好準備

Jenkins 將[於 2027 年 9 月終止支援 Java 21](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)，而 [Helm 3 在 2027 年 2 月 10 日之後不再發布任何版本](https://helm.sh/blog/helm-v3-end-of-life)。兩件事都要搶先一步：

- **在過時的 Java 弄壞升級之前把它找出來。** `auditJavaRuntimes` 會依據 Jenkins 支援政策，檢查控制器與每一個已連線的代理程式。
- **精確掌握控制器上執行的內容。** `controllerSbom` 會產出 Jenkins 核心與所有外掛程式的 CycloneDX 清冊，並附上針對這些版本發布的安全性公告。
- **交代建置成品的來源。** `buildProvenance` 會在控制器上為已封存的成品計算雜湊值，並產出未簽署的 SLSA v1 來源證明（provenance），等您簽署。
- **升級到 Helm 4。** `helmDeploy.setup()` 會在建置代理程式上安裝它，遷移期間您仍可指定 3.x 版本。

## 快速開始

1. 在 **Manage Jenkins > System > Global Trusted Pipeline Libraries** 中新增名為 `jenkins-script-library` 的程式庫，Git URL 填入 `https://github.com/somethingwithproof/jenkins-script-library.git`，預設版本填 `main`。
2. 執行下面這個 Pipeline。它會給您第一份健康狀態報告，而且不會變更任何控制器設定。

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

此建置會將完整清冊封存為 `jenkins-controller.cdx.json`。

> [!IMPORTANT]
> 目前請使用 `main` 或某個 commit SHA。`v1.0.0` 標籤只有 18 個步驟中的 7 個，而且沒有任何 2027 功能。

## 您可以做什麼

- **鎖緊控制器**：安全性稽核、比對資訊清單的外掛程式偏移檢查，以及依據 Jenkins 官方安全性公告的弱點掃描。
- **安心復原**：備份核心設定、憑證、使用者、作業、節點與外掛程式，支援可預覽的選擇性還原，並為還原時被取代的每個檔案保留副本。
- **削減雲端支出**：成本估算、預算與分攤，再加上用來申請可中斷容量的 `provisionSpot`，以及只在經驗證為可中斷的代理程式上執行建置的 `withSpotAgent`。
- **收服暴增的作業**：從範本建立作業，複製、封存、稽核與停用作業，並找出循環相依。
- **加速 pipeline**：階段耗時、瓶頸、趨勢與異常，並可將您記錄的時間資料輸出為 Prometheus 格式。
- **用 Helm 出貨**：以經過驗證並完成 shell 跳脫的引數，對 chart 進行 lint 檢查與部署。
- **讓代理程式歸隊**：單次執行的健康檢查，可重新連線離線的代理程式，不使用背景執行緒。

### 已知限制

- **憑證**：`rotateCredentials` 只能輪替密碼與機密文字。僅涵蓋全域網域中的系統憑證，不包括資料夾憑證與其他網域。除非管理員允許更多操作，否則建置只能列出憑證。
- **成本**：數字是依內建的 AWS、Azure、Google Cloud 與 Kubernetes 價格所做的粗略估算。最佳化工具只會規劃變更，不會套用變更。
- **備份**：不包含建置歷程記錄，以及大多數外掛程式的全域設定。預設備份可用來解密您的憑證，因此請像保護密碼一樣保護它。除非您要求預覽，否則還原會立即寫入。除非管理員允許，否則建置無法執行備份或還原。
- **Helm**：敏感值請透過 values 檔案傳入。`setValues` 會作為指令的一部分出現在建置記錄中。試執行（dry run）會在建置記錄中完整輸出定義為 Helm hook 的 Secret。

## 在真實的 Jenkins 上測試

Jenkins 以自身的 Groovy 2.4 執行共用程式庫，因此在建置時能編譯的程式碼，到了控制器上仍可能失敗。所以每個送往 `main` 的 pull request 都會在以 Java 25 運作的真實 Jenkins 控制器上執行驗證，單元測試則在 Java 21 與 25 上執行。

## 說明文件

詳細的說明文件以英文撰寫。

- [所有 Pipeline 步驟](../../../README.md#shared-library-pipeline-steps-vars)
- [主控台指令碼](../../../docs/scripts.md)
- [供應鏈指南](../../../docs/supply-chain.md)
- [建置與測試](../../../docs/testing.md)
- [升級指南](../../../docs/upgrading.md)
- [變更記錄](../../../CHANGELOG.md)

## 貢獻

歡迎各界貢獻！請遵循我們的[貢獻指南](../../../CONTRIBUTING.md)。

## 安全性

如有安全性相關疑慮，請參閱我們的[安全性政策](../../../SECURITY.md)。

## 授權

本專案採用 MIT 授權條款 — 詳情請參閱 [LICENSE](../../../LICENSE) 檔案。
