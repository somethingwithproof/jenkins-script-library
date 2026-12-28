<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · **简体中文** · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · **简体中文** · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

英文 [README](../../../README.md) 为权威版本。

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**像经营产品一样运行 Jenkins，而不是靠一堆 Script Console 代码片段。** 审计控制器、记录构建产物、备份核心配置，并让 Spot 容量为您所用，一切直接在 `Jenkinsfile` 中完成。

`jenkins-script-library` 为 Jenkins 管理员和平台工程师提供 18 个开箱即用的 Pipeline 步骤和超过 25 个控制台脚本，覆盖 AWS、Azure、Google Cloud、Kubernetes 和 Oracle Cloud。无需编译任何内容：让当前的 Jenkins LTS 指向本仓库，即可开始调用步骤。

## 为 2027 做好准备

Jenkins 将[于 2027 年 9 月终止对 Java 21 的支持](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)，而 [Helm 3 在 2027 年 2 月 10 日之后不再发布任何版本](https://helm.sh/blog/helm-v3-end-of-life)。两件事都要抢先一步：

- **在过时的 Java 搞垮升级之前找出它。** `auditJavaRuntimes` 会对照 Jenkins 支持策略检查控制器和每一个已连接的代理。
- **准确掌握控制器上运行着什么。** `controllerSbom` 会生成 Jenkins 核心及所有插件的 CycloneDX 清单，并附上针对这些版本发布的安全公告。
- **说明构建产物的来源。** `buildProvenance` 在控制器上对归档的构建产物计算哈希，并生成未签名的 SLSA v1 来源证明（provenance），供您签名。
- **迁移到 Helm 4。** `helmDeploy.setup()` 会在构建代理上安装它，迁移期间您仍可指定 3.x 版本。

## 快速开始

1. 在 **Manage Jenkins > System > Global Trusted Pipeline Libraries** 中添加一个名为 `jenkins-script-library` 的库，Git URL 为 `https://github.com/somethingwithproof/jenkins-script-library.git`，默认版本为 `main`。
2. 运行下面这条 Pipeline。它会给出第一份健康报告，且不会更改任何控制器设置。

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

该构建会将完整清单归档为 `jenkins-controller.cdx.json`。

> [!IMPORTANT]
> 目前请使用 `main` 或某个提交 SHA。`v1.0.0` 标签只包含 18 个步骤中的 7 个，且不含任何 2027 功能。

## 您可以做什么

- **锁定控制器**：安全审计、对照清单文件的插件漂移检查，以及基于 Jenkins 官方安全公告的漏洞扫描。
- **从容恢复**：备份核心设置、凭据、用户、任务、节点和插件，支持带预览的选择性恢复，并为恢复时被替换的每个文件保留副本。
- **削减云开支**：成本估算、预算和分摊，外加用于申请可中断容量的 `provisionSpot`，以及只在经核实为可中断的代理上运行构建的 `withSpotAgent`。
- **治理任务泛滥**：从模板创建任务，对任务进行复制、归档、审计和禁用，并查找循环依赖。
- **为流水线提速**：阶段耗时、瓶颈、趋势与异常，以及将您记录的耗时数据输出为 Prometheus 格式。
- **用 Helm 交付**：使用经过校验和 shell 转义的参数对 chart 执行 lint 和部署。
- **让代理重新上线**：单次执行的健康检查，可重新连接离线代理，不使用后台线程。

### 已知限制

- **凭据**：`rotateCredentials` 只能轮换密码和机密文本。仅涵盖全局域中的系统凭据，不包括文件夹凭据和其他域。除非管理员允许更多操作，否则构建只能列出凭据。
- **成本**：数字是根据内置的 AWS、Azure、Google Cloud 和 Kubernetes 价格得出的粗略估算。优化器只规划变更，并不应用变更。
- **备份**：不包含构建历史和大多数插件的全局设置。默认备份可用于解密您的凭据，因此请像保护密码一样保护它。除非您要求预览，否则恢复会立即写入。除非管理员允许，否则构建无法执行备份或恢复。
- **Helm**：敏感值请通过 values 文件传递。`setValues` 会作为命令的一部分出现在构建日志中。试运行（dry run）会在构建日志中完整输出定义为 Helm 钩子的 Secret。

## 在真实的 Jenkins 上测试

Jenkins 使用自带的 Groovy 2.4 运行共享库，因此在构建中能编译通过的代码，在控制器上仍可能失败。所以，每个提交到 `main` 的拉取请求都会在运行于 Java 25 的真实 Jenkins 控制器上进行验证，单元测试则在 Java 21 和 25 上运行。

## 文档

详细文档为英文版。

- [全部 Pipeline 步骤](../../../README.md#shared-library-pipeline-steps-vars)
- [控制台脚本](../../../docs/scripts.md)
- [供应链指南](../../../docs/supply-chain.md)
- [构建与测试](../../../docs/testing.md)
- [升级指南](../../../docs/upgrading.md)
- [更新日志](../../../CHANGELOG.md)

## 贡献

欢迎贡献！请遵循我们的[贡献指南](../../../CONTRIBUTING.md)。

## 安全

如有安全相关问题，请参阅我们的[安全策略](../../../SECURITY.md)。

## 许可证

本项目采用 MIT 许可证授权——详情请参阅 [LICENSE](../../../LICENSE) 文件。
