<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Српски** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · **Српски**

</details>
<!-- translations:end -->

Енглески [README](../../../README.md) је меродавна верзија.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Водите Jenkins као производ, а не као гомилу исечака из Script Console.** Урадите ревизију свог контролера, забележите шта сте изградили, направите резервну копију његове основне конфигурације и упослите spot капацитете, све директно из датотеке `Jenkinsfile`.

`jenkins-script-library` пружа Jenkins администраторима и платформским инжењерима 18 Pipeline корака спремних за позивање и више од 25 конзолних скрипти, који покривају AWS, Azure, Google Cloud, Kubernetes и Oracle Cloud. Нема шта да се компајлира: усмерите актуелни Jenkins LTS на овај репозиторијум и почните да позивате кораке.

## Спремно за 2027.

Jenkins [укида подршку за Java 21 у септембру 2027.](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), а [Helm 3 после 10. фебруара 2027. више не добија нова издања](https://helm.sh/blog/helm-v3-end-of-life). Предухитрите обоје:

- **Пронађите застарелу Java верзију пре него што вам поквари надоградњу.** `auditJavaRuntimes` проверава контролер и сваког повезаног агента према Jenkins политици подршке.
- **Знајте тачно шта ваш контролер покреће.** `controllerSbom` уписује CycloneDX попис Jenkins језгра и сваког плагина, заједно са безбедносним упозорењима објављеним за те верзије.
- **Покажите одакле потичу ваши артефакти.** `buildProvenance` на контролеру рачуна hash архивираних артефаката и уписује непотписан SLSA v1 запис о пореклу, спреман да га потпишете.
- **Пређите на Helm 4.** `helmDeploy.setup()` га инсталира на build агенту, а током миграције и даље можете да наведете неку 3.x верзију.

## Брзи почетак

1. У **Manage Jenkins > System > Global Trusted Pipeline Libraries** додајте библиотеку под називом `jenkins-script-library` са Git URL адресом `https://github.com/somethingwithproof/jenkins-script-library.git` и подразумеваном верзијом `main`.
2. Покрените овај Pipeline. Даје вам први извештај о стању и не мења ниједно подешавање контролера.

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

Build архивира комплетан попис као `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> За сада користите `main` или SHA одређеног commit-а. Ознака `v1.0.0` садржи само 7 од 18 корака и ниједну функцију за 2027.

## Шта све можете

- **Закључајте контролер**: безбедносне ревизије, провере одступања плагинова у односу на манифест и скенирање рањивости на основу безбедносних упозорења самог Jenkins-а.
- **Опоравите се без бриге**: резервне копије основних подешавања, акредитива, корисника, послова, чворова и плагинова, селективно враћање уз преглед и копије сваке датотеке коју враћање замени.
- **Срежите трошкове облака**: процене трошкова, буџети и расподеле, уз то `provisionSpot` за тражење прекидивог капацитета и `withSpotAgent` за покретање build-ова само на агентима за које је потврђено да су прекидиви.
- **Укротите бујање послова**: правите послове из шаблона, копирајте их, архивирајте, ревидирајте и онемогућавајте и пронађите кружне зависности.
- **Убрзајте пајплајне**: трајање фаза, уска грла, трендови и аномалије и Prometheus излаз за времена која бележите.
- **Испоручујте уз Helm**: проверавајте (lint) и постављајте chart-ове са валидираним аргументима, escape-ованим за shell.
- **Вратите агенте у рад**: једнопролазне провере стања које могу поново да повежу недоступне агенте, без позадинских нити.

### Позната ограничења

- **Акредитиви**: `rotateCredentials` може да ротира само лозинке и тајни текст. Обухваћени су само системски акредитиви у глобалном домену; акредитиви фасцикли и други домени су изостављени. Build-ови могу само да излистају акредитиве, осим ако администратор дозволи више од тога.
- **Трошкови**: износи су грубе процене на основу уграђених цена за AWS, Azure, Google Cloud и Kubernetes. Оптимизатор планира измене, али их не примењује.
- **Резервне копије**: историја build-ова и глобална подешавања већине плагинова нису укључени. Подразумевана резервна копија може да дешифрује ваше акредитиве, зато је чувајте као лозинку. Враћање одмах уписује податке, осим ако не затражите преглед. Build-ови не могу да праве резервне копије нити да враћају податке, осим ако то администратор не дозволи.
- **Helm**: осетљиве вредности проследите у values датотеци. `setValues` се појављују у build логу као део команде. Пробно покретање (dry run) у целости исписује у build лог Secret објекте дефинисане као Helm hook.

## Тестирано на правом Jenkins-у

Jenkins покреће дељене библиотеке сопственим Groovy-јем 2.4, па код који се компајлира у build-у и даље може да падне на контролеру. Зато се сваки pull request ка `main` извршава на живом Jenkins контролеру на Java 25, уз јединичне тестове на Java 21 и 25.

## Документација

Детаљна документација је на енглеском језику.

- [Сви Pipeline кораци](../../../README.md#shared-library-pipeline-steps-vars)
- [Конзолне скрипте](../../../docs/scripts.md)
- [Водич за ланац снабдевања](../../../docs/supply-chain.md)
- [Изградња и тестирање](../../../docs/testing.md)
- [Водич за надоградњу](../../../docs/upgrading.md)
- [Дневник измена](../../../CHANGELOG.md)

## Доприноси

Доприноси су добродошли! Пратите наше [смернице за доприносе](../../../CONTRIBUTING.md).

## Безбедност

За безбедносна питања прегледајте нашу [безбедносну политику](../../../SECURITY.md).

## Лиценца

Овај пројекат је лиценциран под MIT лиценцом - за детаље погледајте датотеку [LICENSE](../../../LICENSE).
