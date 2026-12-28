<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Français (Maroc)** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · **Français (Maroc)** · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Le [README](../../../README.md) en anglais fait foi.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Pilotez Jenkins comme un produit, pas comme une pile de bouts de code pour la Script Console.** Auditez votre controller, gardez la trace de ce que vous avez construit, sauvegardez sa configuration principale et mettez la capacité spot au travail, directement depuis un `Jenkinsfile`.

`jenkins-script-library` offre aux administrateurs Jenkins et aux ingénieurs plateforme 18 étapes Pipeline prêtes à l'emploi et plus de 25 scripts de console, couvrant AWS, Azure, Google Cloud, Kubernetes et Oracle Cloud. Il n'y a rien à compiler : pointez un Jenkins LTS récent vers ce dépôt et commencez à appeler les étapes.

## Prêt pour 2027

Jenkins [met fin à la prise en charge de Java 21 en septembre 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), et [Helm 3 ne recevra plus aucune version après le 10 février 2027](https://helm.sh/blog/helm-v3-end-of-life). Prenez les devants sur les deux :

- **Repérez les Java obsolètes avant qu'ils ne cassent une mise à niveau.** `auditJavaRuntimes` vérifie le controller et chaque agent connecté au regard de la politique de support de Jenkins.
- **Sachez exactement ce qu'exécute votre controller.** `controllerSbom` produit un inventaire CycloneDX du cœur de Jenkins et de chaque plugin, avec les avis de sécurité publiés pour ces versions.
- **Montrez d'où viennent vos artefacts.** `buildProvenance` calcule sur le controller les empreintes des artefacts archivés et produit une provenance SLSA v1 non signée, prête à être signée par vos soins.
- **Passez à Helm 4.** `helmDeploy.setup()` l'installe sur l'agent de build, et vous pouvez toujours indiquer une version 3.x pendant la migration.

## Démarrage rapide

1. Dans **Manage Jenkins > System > Global Trusted Pipeline Libraries**, ajoutez une bibliothèque nommée `jenkins-script-library` avec l'URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` et la version par défaut `main`.
2. Lancez cette Pipeline. Elle vous fournit un premier bilan de santé et ne modifie aucun réglage du controller.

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

Le build archive l'inventaire complet sous le nom `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Pour l'instant, utilisez `main` ou le SHA d'un commit. Le tag `v1.0.0` ne contient que 7 des 18 étapes et aucune des fonctionnalités 2027.

## Ce que vous pouvez faire

- **Verrouillez le controller** : audits de sécurité, contrôle des écarts de plugins par rapport à un manifeste et analyses de vulnérabilités fondées sur les avis de Jenkins lui-même.
- **Restaurez en toute confiance** : sauvegardes des réglages principaux, identifiants, utilisateurs, jobs, nœuds et plugins, restaurations sélectives avec aperçu et copies de chaque fichier remplacé par une restauration.
- **Réduisez la facture cloud** : estimations de coûts, budgets et répartitions, plus `provisionSpot` pour demander de la capacité interruptible et `withSpotAgent` pour exécuter les builds uniquement sur des agents vérifiés comme interruptibles.
- **Domptez la prolifération des jobs** : créez des jobs à partir de modèles, copiez-les, archivez-les, auditez-les et désactivez-les, et détectez les dépendances circulaires.
- **Accélérez les pipelines** : durées des stages, goulets d'étranglement, tendances et anomalies, et sortie Prometheus pour les durées que vous enregistrez.
- **Livrez avec Helm** : vérifiez (lint) et déployez des charts avec des arguments validés et échappés pour le shell.
- **Ramenez les agents** : contrôles de santé en une seule passe, capables de reconnecter les agents hors ligne, sans threads en arrière-plan.

### Limites connues

- **Identifiants** : `rotateCredentials` ne peut faire la rotation que des mots de passe et des textes secrets. Seuls les identifiants système du domaine global sont pris en charge ; les identifiants de dossier et ceux des autres domaines ne le sont pas. Les builds peuvent seulement lister les identifiants, sauf si un administrateur en autorise davantage.
- **Coûts** : les chiffres sont des estimations approximatives issues de prix intégrés pour AWS, Azure, Google Cloud et Kubernetes. L'optimiseur planifie des changements, mais ne les applique pas.
- **Sauvegardes** : l'historique des builds et les réglages globaux de la plupart des plugins ne sont pas inclus. Une sauvegarde par défaut permet de déchiffrer vos identifiants : protégez-la comme un mot de passe. Une restauration écrit immédiatement, sauf si vous demandez un aperçu. Les builds ne peuvent ni sauvegarder ni restaurer, sauf si un administrateur l'autorise.
- **Helm** : transmettez les valeurs sensibles dans un fichier de valeurs. Les `setValues` apparaissent dans le journal de build en tant qu'éléments de la commande. Un essai à blanc (dry run) affiche en entier dans le journal de build les Secrets définis comme hooks Helm.

## Testé sur un vrai Jenkins

Jenkins exécute les bibliothèques partagées avec son propre Groovy 2.4 : un code qui compile lors d'un build peut donc tout de même échouer sur un controller. C'est pourquoi chaque pull request vers `main` est exécutée sur un controller Jenkins réel sous Java 25, avec des tests unitaires sur Java 21 et 25.

## Documentation

La documentation détaillée est en anglais.

- [Toutes les étapes Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Scripts de console](../../../docs/scripts.md)
- [Guide de la chaîne d'approvisionnement](../../../docs/supply-chain.md)
- [Compilation et tests](../../../docs/testing.md)
- [Guide de mise à niveau](../../../docs/upgrading.md)
- [Journal des modifications](../../../CHANGELOG.md)

## Contribution

Les contributions sont les bienvenues ! Veuillez suivre nos [consignes de contribution](../../../CONTRIBUTING.md).

## Sécurité

Pour toute question liée à la sécurité, veuillez consulter notre [politique de sécurité](../../../SECURITY.md).

## Licence

Ce projet est distribué sous licence MIT — consultez le fichier [LICENSE](../../../LICENSE) file pour plus de détails.
