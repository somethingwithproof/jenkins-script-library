<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · **Español** · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · **Español** · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

El [README](../../../README.md) en inglés es la versión oficial.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Gestiona Jenkins como un producto, no como un montón de fragmentos de Script Console.** Audita tu controller, deja constancia de lo que has construido, haz copias de su configuración principal y pon a trabajar la capacidad spot, directamente desde un `Jenkinsfile`.

`jenkins-script-library` ofrece a administradores de Jenkins e ingenieros de plataforma 18 pasos de Pipeline listos para usar y más de 25 scripts de consola, para AWS, Azure, Google Cloud, Kubernetes y Oracle Cloud. No hay nada que compilar: apunta un Jenkins LTS actual a este repositorio y empieza a llamar a los pasos.

## Listo para 2027

Jenkins [pone fin al soporte de Java 21 en septiembre de 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), y [Helm 3 no tendrá más versiones después del 10 de febrero de 2027](https://helm.sh/blog/helm-v3-end-of-life). Adelántate a ambos:

- **Detecta el Java obsoleto antes de que rompa una actualización.** `auditJavaRuntimes` comprueba el controller y cada agente conectado según la política de soporte de Jenkins.
- **Conoce exactamente qué ejecuta tu controller.** `controllerSbom` genera un inventario CycloneDX del núcleo de Jenkins y de todos los plugins, con los avisos de seguridad publicados para esas versiones.
- **Demuestra de dónde vienen tus artefactos.** `buildProvenance` calcula en el controller los hashes de los artefactos archivados y genera una procedencia SLSA v1 sin firmar, lista para que la firmes.
- **Pásate a Helm 4.** `helmDeploy.setup()` lo instala en el agente de compilación, y aún puedes indicar una versión 3.x mientras migras.

## Inicio rápido

1. En **Manage Jenkins > System > Global Trusted Pipeline Libraries**, añade una biblioteca llamada `jenkins-script-library` con la URL de Git `https://github.com/somethingwithproof/jenkins-script-library.git` y la versión predeterminada `main`.
2. Ejecuta esta Pipeline. Te da un primer informe de estado y no cambia ningún ajuste del controller.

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

La compilación archiva el inventario completo como `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Por ahora, usa `main` o el SHA de un commit. La etiqueta `v1.0.0` solo tiene 7 de los 18 pasos y ninguna de las funciones de 2027.

## Qué puedes hacer

- **Blinda el controller**: auditorías de seguridad, detección de desviaciones de plugins respecto a un manifiesto y análisis de vulnerabilidades basados en los propios avisos de Jenkins.
- **Recupérate con confianza**: copias de seguridad de ajustes principales, credenciales, usuarios, trabajos, nodos y plugins, restauraciones selectivas con vista previa y copias de cada archivo que una restauración reemplaza.
- **Recorta el gasto en la nube**: estimaciones de costes, presupuestos y asignaciones, además de `provisionSpot` para solicitar capacidad interrumpible y `withSpotAgent` para ejecutar compilaciones solo en agentes verificados como interrumpibles.
- **Doma la proliferación de trabajos**: crea trabajos a partir de plantillas, cópialos, archívalos, audítalos y deshabilítalos, y encuentra dependencias circulares.
- **Acelera las pipelines**: tiempos por etapa, cuellos de botella, tendencias y anomalías, y salida para Prometheus de los tiempos que registres.
- **Entrega con Helm**: valida con lint y despliega charts con argumentos validados y escapados para la shell.
- **Recupera agentes**: comprobaciones de estado de una sola pasada que pueden reconectar agentes sin conexión, sin hilos en segundo plano.

### Limitaciones conocidas

- **Credenciales**: `rotateCredentials` solo puede rotar contraseñas y texto secreto. Solo se incluyen las credenciales del sistema en el dominio global; las credenciales de carpetas y las de otros dominios quedan fuera. Las compilaciones solo pueden listar las credenciales, salvo que un administrador permita más.
- **Costes**: las cifras son estimaciones aproximadas a partir de precios integrados para AWS, Azure, Google Cloud y Kubernetes. El optimizador planifica cambios, pero no los aplica.
- **Copias de seguridad**: no se incluyen el historial de compilaciones ni la configuración global de la mayoría de los plugins. Una copia de seguridad predeterminada permite descifrar tus credenciales, así que protégela como una contraseña. Una restauración escribe de inmediato, salvo que pidas una vista previa. Las compilaciones no pueden hacer copias de seguridad ni restaurarlas, salvo que un administrador lo permita.
- **Helm**: pasa los valores sensibles en un archivo de valores. Los `setValues` aparecen en el registro de compilación como parte del comando. Una ejecución de prueba (dry run) muestra completos en el registro de compilación los Secrets definidos como hooks de Helm.

## Probado en un Jenkins real

Jenkins ejecuta las bibliotecas compartidas con su propio Groovy 2.4, así que un código que compila en una build puede fallar igualmente en un controller. Por eso, cada pull request a `main` se ejecuta contra un controller de Jenkins real sobre Java 25, con pruebas unitarias en Java 21 y 25.

## Documentación

La documentación detallada está en inglés.

- [Todos los pasos de Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Scripts de consola](../../../docs/scripts.md)
- [Guía de la cadena de suministro](../../../docs/supply-chain.md)
- [Compilar y probar](../../../docs/testing.md)
- [Guía de actualización](../../../docs/upgrading.md)
- [Registro de cambios](../../../CHANGELOG.md)

## Contribuciones

¡Las contribuciones son bienvenidas! Por favor, siga nuestras [guías de contribución](../../../CONTRIBUTING.md).

## Seguridad

Para cuestiones de seguridad, revise nuestra [política de seguridad](../../../SECURITY.md).

## Licencia

Este proyecto se distribuye bajo la licencia MIT; consulte el archivo [LICENSE](../../../LICENSE) para más detalles.
