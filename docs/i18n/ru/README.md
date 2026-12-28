<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · **Русский** · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · **Русский** · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Английская версия [README](../../../README.md) является основной.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Управляйте Jenkins как продуктом, а не кучей сниппетов для Script Console.** Проводите аудит своего controller, фиксируйте, что именно вы собрали, делайте резервные копии его основной конфигурации и пускайте spot-мощности в дело, прямо из `Jenkinsfile`.

`jenkins-script-library` даёт администраторам Jenkins и платформенным инженерам 18 готовых к вызову шагов Pipeline и более 25 консольных скриптов для AWS, Azure, Google Cloud, Kubernetes и Oracle Cloud. Компилировать нечего: направьте актуальный Jenkins LTS на этот репозиторий и вызывайте шаги.

## Готовность к 2027 году

Jenkins [прекращает поддержку Java 21 в сентябре 2027 года](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), а [для Helm 3 не будет никаких релизов после 10 февраля 2027 года](https://helm.sh/blog/helm-v3-end-of-life). Опередите оба события:

- **Найдите устаревшую Java раньше, чем она сломает обновление.** `auditJavaRuntimes` проверяет controller и каждый подключённый агент на соответствие политике поддержки Jenkins.
- **Точно знайте, что работает на вашем controller.** `controllerSbom` записывает опись CycloneDX ядра Jenkins и всех плагинов вместе с бюллетенями безопасности, опубликованными для этих версий.
- **Покажите, откуда взялись ваши артефакты.** `buildProvenance` вычисляет на controller хеши заархивированных артефактов и записывает неподписанное подтверждение происхождения SLSA v1, готовое для вашей подписи.
- **Переходите на Helm 4.** `helmDeploy.setup()` устанавливает его на сборочном агенте, а на время миграции можно по-прежнему указать версию 3.x.

## Быстрый старт

1. В **Manage Jenkins > System > Global Trusted Pipeline Libraries** добавьте библиотеку с именем `jenkins-script-library`, Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` и версией по умолчанию `main`.
2. Запустите этот Pipeline. Он даст вам первый отчёт о состоянии и не изменит никаких настроек controller.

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

Сборка архивирует полную опись в виде `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Пока используйте `main` или SHA коммита. В теге `v1.0.0` есть только 7 из 18 шагов и нет ни одной из функций 2027 года.

## Что вы можете делать

- **Защитите controller**: аудиты безопасности, проверки отклонений плагинов от манифеста и сканирование уязвимостей на основе собственных бюллетеней Jenkins.
- **Восстанавливайтесь уверенно**: резервные копии основных настроек, учётных данных, пользователей, задач, узлов и плагинов, выборочное восстановление с предпросмотром и копии каждого файла, который заменяется при восстановлении.
- **Сократите расходы на облако**: оценки стоимости, бюджеты и распределение затрат, а также `provisionSpot` для запроса прерываемых мощностей и `withSpotAgent` для запуска сборок только на агентах, проверенных как прерываемые.
- **Укротите разрастание задач**: создавайте задачи из шаблонов, копируйте, архивируйте, проверяйте и отключайте их, находите циклические зависимости.
- **Ускорьте пайплайны**: длительность этапов, узкие места, тренды и аномалии, а также вывод для Prometheus по записанным вами замерам.
- **Поставляйте с Helm**: проверяйте (lint) и развёртывайте чарты с валидированными и экранированными для shell аргументами.
- **Возвращайте агентов в строй**: однопроходные проверки состояния, способные переподключать офлайн-агентов, без фоновых потоков.

### Известные ограничения

- **Учётные данные**: `rotateCredentials` может выполнять ротацию только паролей и секретного текста. Охватываются только системные учётные данные в глобальном домене; учётные данные папок и других доменов не включаются. Сборки могут только выводить список учётных данных, если администратор не разрешит большее.
- **Затраты**: цифры представляют собой приблизительные оценки на основе встроенных цен для AWS, Azure, Google Cloud и Kubernetes. Оптимизатор планирует изменения, но не применяет их.
- **Резервные копии**: история сборок и глобальные настройки большинства плагинов не включаются. Стандартная резервная копия позволяет расшифровать ваши учётные данные, поэтому защищайте её как пароль. Восстановление сразу записывает данные, если не запросить предпросмотр. Сборки не могут выполнять резервное копирование и восстановление, если администратор этого не разрешит.
- **Helm**: передавайте чувствительные значения в файле values. `setValues` отображаются в журнале сборки как часть команды. Пробный запуск (dry run) полностью выводит в журнал сборки объекты Secret, заданные как хуки Helm.

## Проверено на настоящем Jenkins

Jenkins выполняет общие библиотеки собственным Groovy 2.4, поэтому код, который компилируется при сборке, всё равно может упасть на controller. Поэтому каждый pull request в `main` прогоняется на живом Jenkins controller с Java 25, а модульные тесты выполняются на Java 21 и 25.

## Документация

Подробная документация доступна на английском языке.

- [Все шаги Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Консольные скрипты](../../../docs/scripts.md)
- [Руководство по цепочке поставок](../../../docs/supply-chain.md)
- [Сборка и тестирование](../../../docs/testing.md)
- [Руководство по обновлению](../../../docs/upgrading.md)
- [Журнал изменений](../../../CHANGELOG.md)

## Участие в разработке

Мы приветствуем вклад в развитие проекта! Пожалуйста, следуйте [руководству для контрибьюторов](../../../CONTRIBUTING.md).

## Безопасность

По вопросам безопасности ознакомьтесь с нашей [политикой безопасности](../../../SECURITY.md).

## Лицензия

Этот проект распространяется под лицензией MIT — подробности см. в файле [LICENSE](../../../LICENSE).
