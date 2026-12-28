<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · **한국어** · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · **한국어** · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

영어 [README](../../../README.md)가 공식 버전입니다.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jenkins를 Script Console 조각 코드 더미가 아니라 하나의 제품처럼 운영하세요.** 컨트롤러를 감사하고, 빌드한 것을 기록하고, 핵심 구성을 백업하고, 스팟 용량을 제대로 활용하세요. 모두 `Jenkinsfile`에서 바로 할 수 있습니다.

`jenkins-script-library`는 Jenkins 관리자와 플랫폼 엔지니어에게 바로 호출할 수 있는 Pipeline 스텝 18개와 25개가 넘는 콘솔 스크립트를 제공하며, AWS, Azure, Google Cloud, Kubernetes, Oracle Cloud를 지원합니다. 컴파일할 것은 없습니다. 최신 Jenkins LTS에 이 저장소를 지정하고 바로 스텝을 호출하세요.

## 2027년 준비 완료

Jenkins는 [2027년 9월에 Java 21 지원을 종료](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)하며, [Helm 3은 2027년 2월 10일 이후에는 릴리스가 나오지 않습니다](https://helm.sh/blog/helm-v3-end-of-life). 두 가지 모두 미리 대비하세요.

- **업그레이드가 깨지기 전에 오래된 Java를 찾아내세요.** `auditJavaRuntimes`는 컨트롤러와 연결된 모든 에이전트를 Jenkins 지원 정책에 비추어 점검합니다.
- **컨트롤러에서 정확히 무엇이 실행되는지 파악하세요.** `controllerSbom`은 Jenkins 코어와 모든 플러그인의 CycloneDX 인벤토리를 해당 버전에 게시된 보안 권고와 함께 작성합니다.
- **아티팩트의 출처를 보여 주세요.** `buildProvenance`는 보관된 아티팩트를 컨트롤러에서 해시하고 서명되지 않은 SLSA v1 출처 증명(provenance)을 작성합니다. 서명은 직접 하시면 됩니다.
- **Helm 4로 전환하세요.** `helmDeploy.setup()`이 빌드 에이전트에 Helm 4를 설치하며, 마이그레이션하는 동안에는 3.x 버전을 지정할 수도 있습니다.

## 빠른 시작

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries**에서 `jenkins-script-library`라는 이름의 라이브러리를 추가하고, Git URL은 `https://github.com/somethingwithproof/jenkins-script-library.git`, 기본 버전은 `main`으로 지정합니다.
2. 다음 Pipeline을 실행하세요. 첫 번째 상태 보고서를 받을 수 있으며 컨트롤러 설정은 전혀 변경되지 않습니다.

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

빌드는 전체 인벤토리를 `jenkins-controller.cdx.json`으로 보관합니다.

> [!IMPORTANT]
> 지금은 `main` 또는 커밋 SHA를 사용하세요. `v1.0.0` 태그에는 18개 스텝 중 7개만 있고 2027 기능은 하나도 없습니다.

## 할 수 있는 일

- **컨트롤러 잠그기**: 보안 감사, 매니페스트 기준 플러그인 드리프트 점검, Jenkins 자체 권고에 기반한 취약점 스캔.
- **자신 있게 복구하기**: 핵심 설정, 자격 증명, 사용자, 작업, 노드, 플러그인 백업, 미리 보기를 지원하는 선택적 복원, 복원으로 교체되는 모든 파일의 사본 보관.
- **클라우드 비용 절감**: 비용 추정, 예산과 배분은 물론, 중단 가능한 용량을 요청하는 `provisionSpot`과 중단 가능 여부가 확인된 에이전트에서만 빌드를 실행하는 `withSpotAgent`.
- **넘쳐나는 작업 정리**: 템플릿으로 작업을 생성하고, 작업을 복사, 보관, 감사, 비활성화하며, 순환 종속성을 찾아냅니다.
- **파이프라인 가속**: 스테이지 소요 시간, 병목 지점, 추세와 이상 징후, 그리고 기록한 시간 데이터의 Prometheus 출력.
- **Helm으로 배포**: 검증되고 셸 이스케이프 처리된 인수로 차트를 린트하고 배포합니다.
- **에이전트 되살리기**: 백그라운드 스레드 없이, 오프라인 에이전트를 다시 연결할 수 있는 단일 패스 상태 점검.

### 알려진 제한 사항

- **자격 증명**: `rotateCredentials`는 비밀번호와 비밀 텍스트만 교체할 수 있습니다. 전역 도메인의 시스템 자격 증명만 대상이며, 폴더 자격 증명과 다른 도메인은 포함되지 않습니다. 관리자가 추가로 허용하지 않는 한 빌드는 자격 증명 목록만 조회할 수 있습니다.
- **비용**: 수치는 AWS, Azure, Google Cloud, Kubernetes의 내장 가격을 바탕으로 한 대략적인 추정치입니다. 옵티마이저는 변경을 계획할 뿐 적용하지는 않습니다.
- **백업**: 빌드 기록과 대부분 플러그인의 전역 설정은 포함되지 않습니다. 기본 백업으로 자격 증명을 복호화할 수 있으므로 비밀번호처럼 보호하세요. 미리 보기를 요청하지 않으면 복원은 즉시 변경 사항을 씁니다. 관리자가 허용하지 않는 한 빌드는 백업이나 복원을 할 수 없습니다.
- **Helm**: 민감한 값은 values 파일로 전달하세요. `setValues`는 명령의 일부로 빌드 로그에 표시됩니다. 드라이 런은 Helm 훅으로 정의된 Secret을 빌드 로그에 전부 출력합니다.

## 실제 Jenkins에서 테스트 완료

Jenkins는 공유 라이브러리를 자체 Groovy 2.4로 실행하므로, 빌드에서 컴파일되는 코드도 컨트롤러에서는 실패할 수 있습니다. 그래서 `main`에 대한 모든 풀 리퀘스트는 Java 25의 실제 Jenkins 컨트롤러에서 실행되며, 단위 테스트는 Java 21과 25에서 실행됩니다.

## 문서

상세 문서는 영어로 제공됩니다.

- [모든 Pipeline 스텝](../../../README.md#shared-library-pipeline-steps-vars)
- [콘솔 스크립트](../../../docs/scripts.md)
- [공급망 가이드](../../../docs/supply-chain.md)
- [빌드 및 테스트](../../../docs/testing.md)
- [업그레이드 가이드](../../../docs/upgrading.md)
- [변경 이력](../../../CHANGELOG.md)

## 기여하기

기여는 언제나 환영합니다! [기여 가이드라인](../../../CONTRIBUTING.md)을 따라 주세요.

## 보안

보안 관련 사항은 [보안 정책](../../../SECURITY.md)을 검토해 주세요.

## 라이선스

이 프로젝트는 MIT 라이선스로 배포됩니다. 자세한 내용은 [LICENSE](../../../LICENSE) 파일을 참고하세요.
