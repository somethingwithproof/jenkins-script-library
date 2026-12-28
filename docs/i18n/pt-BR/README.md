<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · **Português (BR)** · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · **Português (BR)** · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

O [README](../../../README.md) em inglês é a versão oficial.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Opere o Jenkins como um produto, não como uma pilha de trechos de Script Console.** Audite seu controller, registre o que você construiu, faça backup da configuração principal e coloque a capacidade spot para trabalhar, direto de um `Jenkinsfile`.

`jenkins-script-library` oferece a administradores de Jenkins e engenheiros de plataforma 18 steps de Pipeline prontos para chamar e mais de 25 scripts de console, cobrindo AWS, Azure, Google Cloud, Kubernetes e Oracle Cloud. Não há nada para compilar: aponte um Jenkins LTS atual para este repositório e comece a chamar os steps.

## Pronto para 2027

O Jenkins [encerra o suporte ao Java 21 em setembro de 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), e o [Helm 3 não terá mais versões após 10 de fevereiro de 2027](https://helm.sh/blog/helm-v3-end-of-life). Saia na frente nos dois casos:

- **Encontre Java desatualizado antes que ele quebre uma atualização.** `auditJavaRuntimes` verifica o controller e cada agente conectado em relação à política de suporte do Jenkins.
- **Saiba exatamente o que seu controller executa.** `controllerSbom` gera um inventário CycloneDX do core do Jenkins e de todos os plugins, com os alertas de segurança publicados para essas versões.
- **Mostre de onde vieram seus artefatos.** `buildProvenance` calcula no controller os hashes dos artefatos arquivados e gera uma proveniência SLSA v1 não assinada, pronta para você assinar.
- **Migre para o Helm 4.** `helmDeploy.setup()` o instala no agente de build, e você ainda pode indicar uma versão 3.x enquanto migra.

## Início rápido

1. Em **Manage Jenkins > System > Global Trusted Pipeline Libraries**, adicione uma biblioteca chamada `jenkins-script-library` com a URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` e a versão padrão `main`.
2. Execute esta Pipeline. Ela entrega um primeiro relatório de saúde e não altera nenhuma configuração do controller.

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

O build arquiva o inventário completo como `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Por enquanto, use `main` ou o SHA de um commit. A tag `v1.0.0` tem apenas 7 dos 18 steps e nenhum dos recursos de 2027.

## O que você pode fazer

- **Proteja o controller**: auditorias de segurança, verificação de desvios de plugins em relação a um manifesto e varreduras de vulnerabilidades baseadas nos alertas do próprio Jenkins.
- **Recupere com confiança**: backups das configurações principais, credenciais, usuários, jobs, nós e plugins, restaurações seletivas com pré-visualização e cópias de cada arquivo que uma restauração substitui.
- **Corte gastos com nuvem**: estimativas de custo, orçamentos e alocações, além de `provisionSpot` para solicitar capacidade interrompível e `withSpotAgent` para executar builds somente em agentes verificados como interrompíveis.
- **Controle a proliferação de jobs**: crie jobs a partir de templates, copie-os, arquive-os, audite-os e desative-os, e encontre dependências circulares.
- **Acelere as pipelines**: tempos por stage, gargalos, tendências e anomalias, e saída para Prometheus dos tempos que você registrar.
- **Entregue com Helm**: faça lint e deploy de charts com argumentos validados e com escape para o shell.
- **Traga os agentes de volta**: verificações de saúde em uma única passagem que podem reconectar agentes offline, sem threads em segundo plano.

### Limitações conhecidas

- **Credenciais**: `rotateCredentials` só consegue fazer a rotação de senhas e texto secreto. Somente as credenciais do sistema no domínio global são abrangidas; credenciais de pastas e outros domínios ficam de fora. Os builds só podem listar as credenciais, a menos que um administrador permita mais.
- **Custos**: os valores são estimativas aproximadas a partir de preços embutidos para AWS, Azure, Google Cloud e Kubernetes. O otimizador planeja mudanças, mas não as aplica.
- **Backups**: o histórico de builds e as configurações globais da maioria dos plugins não estão incluídos. Um backup padrão permite descriptografar suas credenciais, então proteja-o como uma senha. Uma restauração grava imediatamente, a menos que você peça uma pré-visualização. Os builds não podem fazer backup nem restauração, a menos que um administrador permita.
- **Helm**: passe valores sensíveis em um arquivo de valores. Os `setValues` aparecem no log do build como parte do comando. Um dry run mostra por completo no log do build os Secrets definidos como hooks do Helm.

## Testado em um Jenkins de verdade

O Jenkins executa shared libraries com seu próprio Groovy 2.4, então um código que compila em um build ainda pode falhar em um controller. Por isso, todo pull request para `main` roda contra um controller Jenkins ativo em Java 25, com testes unitários em Java 21 e 25.

## Documentação

A documentação detalhada está em inglês.

- [Todos os steps de Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Scripts de console](../../../docs/scripts.md)
- [Guia da cadeia de suprimentos](../../../docs/supply-chain.md)
- [Build e testes](../../../docs/testing.md)
- [Guia de atualização](../../../docs/upgrading.md)
- [Registro de alterações](../../../CHANGELOG.md)

## Contribuição

Contribuições são bem-vindas! Siga nossas [Diretrizes de contribuição](../../../CONTRIBUTING.md).

## Segurança

Para questões de segurança, revise nossa [Política de segurança](../../../SECURITY.md).

## Licença

Este projeto é licenciado sob a Licença MIT — consulte o arquivo [LICENSE](../../../LICENSE) para obter detalhes.
