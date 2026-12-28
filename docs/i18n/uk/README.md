<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Українська** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · **Українська** · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Англійська версія [README](../../../README.md) є основною.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Керуйте Jenkins як продуктом, а не купою фрагментів для Script Console.** Проводьте аудит свого controller, фіксуйте, що саме ви зібрали, робіть резервні копії його основної конфігурації та залучайте spot-потужності до роботи, прямо з `Jenkinsfile`.

`jenkins-script-library` дає адміністраторам Jenkins та платформним інженерам 18 готових до виклику кроків Pipeline і понад 25 консольних скриптів для AWS, Azure, Google Cloud, Kubernetes та Oracle Cloud. Компілювати нічого не потрібно: спрямуйте актуальний Jenkins LTS на цей репозиторій і викликайте кроки.

## Готовність до 2027 року

Jenkins [припиняє підтримку Java 21 у вересні 2027 року](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), а [Helm 3 не отримає жодних релізів після 10 лютого 2027 року](https://helm.sh/blog/helm-v3-end-of-life). Випередьте обидві події:

- **Знайдіть застарілу Java, перш ніж вона зламає оновлення.** `auditJavaRuntimes` перевіряє controller і кожен підключений агент на відповідність політиці підтримки Jenkins.
- **Точно знайте, що працює на вашому controller.** `controllerSbom` записує інвентар CycloneDX ядра Jenkins і кожного плагіна разом із бюлетенями безпеки, опублікованими для цих версій.
- **Покажіть, звідки взялися ваші артефакти.** `buildProvenance` обчислює на controller хеші заархівованих артефактів і записує непідписане підтвердження походження SLSA v1, готове для вашого підпису.
- **Переходьте на Helm 4.** `helmDeploy.setup()` встановлює його на агенті збірки, а під час міграції ви все ще можете вказати версію 3.x.

## Швидкий старт

1. У **Manage Jenkins > System > Global Trusted Pipeline Libraries** додайте бібліотеку з назвою `jenkins-script-library`, Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` і версією за замовчуванням `main`.
2. Запустіть цей Pipeline. Він дасть вам перший звіт про стан і не змінить жодних налаштувань controller.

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

Збірка архівує повний інвентар як `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Поки що використовуйте `main` або SHA коміту. Тег `v1.0.0` містить лише 7 із 18 кроків і жодної з функцій 2027 року.

## Що ви можете робити

- **Захистіть controller**: аудити безпеки, перевірки відхилень плагінів від маніфесту та сканування вразливостей на основі власних бюлетенів Jenkins.
- **Відновлюйтеся впевнено**: резервні копії основних налаштувань, облікових даних, користувачів, завдань, вузлів і плагінів, вибіркове відновлення з попереднім переглядом та копії кожного файлу, який замінює відновлення.
- **Скоротіть витрати на хмару**: оцінки вартості, бюджети й розподіл витрат, а також `provisionSpot` для запиту переривчастих потужностей і `withSpotAgent` для запуску збірок лише на агентах, перевірених як переривчасті.
- **Приборкайте розростання завдань**: створюйте завдання із шаблонів, копіюйте, архівуйте, перевіряйте та вимикайте їх і знаходьте циклічні залежності.
- **Пришвидшіть конвеєри**: тривалість етапів, вузькі місця, тенденції та аномалії, а також вивід для Prometheus за записаними вами замірами.
- **Доставляйте з Helm**: перевіряйте (lint) і розгортайте чарти з валідованими та екранованими для shell аргументами.
- **Повертайте агентів до роботи**: однопрохідні перевірки стану, здатні перепідключати офлайн-агентів, без фонових потоків.

### Відомі обмеження

- **Облікові дані**: `rotateCredentials` може виконувати ротацію лише паролів і секретного тексту. Охоплюються лише системні облікові дані в глобальному домені; облікові дані тек та інших доменів не включаються. Збірки можуть лише виводити список облікових даних, якщо адміністратор не дозволить більше.
- **Витрати**: цифри є приблизними оцінками на основі вбудованих цін для AWS, Azure, Google Cloud та Kubernetes. Оптимізатор планує зміни, але не застосовує їх.
- **Резервні копії**: історія збірок і глобальні налаштування більшості плагінів не включаються. Стандартна резервна копія дає змогу розшифрувати ваші облікові дані, тому захищайте її як пароль. Відновлення одразу записує дані, якщо не запросити попередній перегляд. Збірки не можуть створювати резервні копії чи відновлювати дані, якщо адміністратор цього не дозволить.
- **Helm**: передавайте чутливі значення у файлі values. `setValues` з’являються в журналі збірки як частина команди. Пробний запуск (dry run) повністю виводить у журнал збірки об'єкти Secret, визначені як хуки Helm.

## Перевірено на справжньому Jenkins

Jenkins виконує спільні бібліотеки власним Groovy 2.4, тож код, який компілюється під час збірки, все одно може впасти на controller. Тому кожен pull request до `main` проганяється на живому Jenkins controller з Java 25, а модульні тести виконуються на Java 21 і 25.

## Документація

Детальна документація доступна англійською мовою.

- [Усі кроки Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Консольні скрипти](../../../docs/scripts.md)
- [Посібник із ланцюга постачання](../../../docs/supply-chain.md)
- [Збірка та тестування](../../../docs/testing.md)
- [Посібник з оновлення](../../../docs/upgrading.md)
- [Журнал змін](../../../CHANGELOG.md)

## Участь у розробці

Внески вітаються! Дотримуйтеся наших [настанов для учасників](../../../CONTRIBUTING.md).

## Безпека

З питань безпеки ознайомтеся з нашою [політикою безпеки](../../../SECURITY.md).

## Ліцензія

Цей проєкт ліцензовано за ліцензією MIT — подробиці дивіться у файлі [LICENSE](../../../LICENSE).
