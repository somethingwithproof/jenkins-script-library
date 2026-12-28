<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Bosanski** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** **Bosanski** · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Engleski [README](../../../README.md) je mjerodavna verzija.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Vodite Jenkins kao proizvod, a ne kao gomilu isječaka iz Script Console.** Revidirajte svoj kontroler, evidentirajte šta ste izgradili, napravite sigurnosnu kopiju njegove osnovne konfiguracije i uposlite spot kapacitete, sve direktno iz datoteke `Jenkinsfile`.

`jenkins-script-library` daje Jenkins administratorima i platformskim inženjerima 18 Pipeline koraka spremnih za pozivanje i više od 25 konzolnih skripti, koji pokrivaju AWS, Azure, Google Cloud, Kubernetes i Oracle Cloud. Nema se šta kompajlirati: usmjerite aktuelni Jenkins LTS na ovaj repozitorij i počnite pozivati korake.

## Spremno za 2027.

Jenkins [ukida podršku za Java 21 u septembru 2027.](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), a [Helm 3 nakon 10. februara 2027. više ne dobija nova izdanja](https://helm.sh/blog/helm-v3-end-of-life). Preduhitrite oboje:

- **Pronađite zastarjelu Javu prije nego što vam pokvari nadogradnju.** `auditJavaRuntimes` provjerava kontroler i svakog povezanog agenta prema Jenkins politici podrške.
- **Znajte tačno šta vaš kontroler pokreće.** `controllerSbom` zapisuje CycloneDX popis Jenkins jezgre i svakog plugina, zajedno sa sigurnosnim upozorenjima objavljenim za te verzije.
- **Pokažite odakle potiču vaši artefakti.** `buildProvenance` na kontroleru računa hash arhiviranih artefakata i zapisuje nepotpisani SLSA v1 zapis o porijeklu, spreman da ga potpišete.
- **Pređite na Helm 4.** `helmDeploy.setup()` ga instalira na build agentu, a tokom migracije i dalje možete navesti neku 3.x verziju.

## Brzi početak

1. U **Manage Jenkins > System > Global Trusted Pipeline Libraries** dodajte biblioteku pod nazivom `jenkins-script-library` s Git URL-om `https://github.com/somethingwithproof/jenkins-script-library.git` i podrazumijevanom verzijom `main`.
2. Pokrenite ovaj Pipeline. Daje vam prvi izvještaj o stanju i ne mijenja nijednu postavku kontrolera.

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

Build arhivira kompletan popis kao `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Za sada koristite `main` ili SHA određenog commita. Oznaka `v1.0.0` sadrži samo 7 od 18 koraka i nijednu mogućnost za 2027.

## Šta sve možete

- **Zaključajte kontroler**: sigurnosne revizije, provjere odstupanja plugina u odnosu na manifest i skeniranje ranjivosti na osnovu sigurnosnih upozorenja samog Jenkinsa.
- **Oporavite se bez brige**: sigurnosne kopije osnovnih postavki, kredencijala, korisnika, poslova, čvorova i plugina, selektivno vraćanje uz pregled i kopije svake datoteke koju vraćanje zamijeni.
- **Srežite troškove oblaka**: procjene troškova, budžeti i raspodjele, uz to `provisionSpot` za traženje prekidivog kapaciteta i `withSpotAgent` za pokretanje buildova samo na agentima za koje je potvrđeno da su prekidivi.
- **Ukrotite bujanje poslova**: kreirajte poslove iz šablona, kopirajte ih, arhivirajte, revidirajte i onemogućite te pronađite kružne zavisnosti.
- **Ubrzajte pipelinee**: trajanje faza, uska grla, trendovi i anomalije te Prometheus izlaz za vremena koja bilježite.
- **Isporučujte uz Helm**: provjeravajte (lint) i postavljajte chartove s validiranim argumentima, escapiranim za shell.
- **Vratite agente u pogon**: jednoprolazne provjere stanja koje mogu ponovo povezati nedostupne agente, bez pozadinskih niti.

### Poznata ograničenja

- **Kredencijali**: `rotateCredentials` može rotirati samo lozinke i tajni tekst. Obuhvaćeni su samo sistemski kredencijali u globalnoj domeni; kredencijali foldera i druge domene su izostavljeni. Buildovi mogu samo izlistati kredencijale, osim ako administrator dozvoli više od toga.
- **Troškovi**: iznosi su grube procjene na osnovu ugrađenih cijena za AWS, Azure, Google Cloud i Kubernetes. Optimizator planira izmjene, ali ih ne primjenjuje.
- **Sigurnosne kopije**: historija buildova i globalne postavke većine plugina nisu uključene. Zadana sigurnosna kopija može dešifrirati vaše kredencijale, zato je čuvajte kao lozinku. Vraćanje odmah upisuje podatke, osim ako ne zatražite pregled. Buildovi ne mogu praviti sigurnosne kopije niti vraćati podatke, osim ako to administrator ne dozvoli.
- **Helm**: osjetljive vrijednosti proslijedite u values datoteci. `setValues` se pojavljuju u build logu kao dio komande. Probno pokretanje (dry run) ispisuje Secrete definirane kao Helm hookove u cijelosti u build log.

## Testirano na pravom Jenkinsu

Jenkins pokreće dijeljene biblioteke vlastitim Groovyjem 2.4, pa kod koji se kompajlira u buildu i dalje može pasti na kontroleru. Zato se svaki pull request prema `main` izvršava na živom Jenkins kontroleru na Javi 25, uz jedinične testove na Javi 21 i 25.

## Dokumentacija

Detaljna dokumentacija je na engleskom jeziku.

- [Svi Pipeline koraci](../../../README.md#shared-library-pipeline-steps-vars)
- [Konzolne skripte](../../../docs/scripts.md)
- [Vodič za lanac snabdijevanja](../../../docs/supply-chain.md)
- [Izgradnja i testiranje](../../../docs/testing.md)
- [Vodič za nadogradnju](../../../docs/upgrading.md)
- [Historija izmjena](../../../CHANGELOG.md)

## Doprinosi

Doprinosi su dobrodošli! Molimo vas da pratite naše [smjernice za doprinose](../../../CONTRIBUTING.md).

## Sigurnost

Za sigurnosna pitanja pregledajte našu [sigurnosnu politiku](../../../SECURITY.md).

## Licenca

Ovaj projekat je licenciran pod MIT licencom - za detalje pogledajte datoteku [LICENSE](../../../LICENSE).
