<!-- translations:start -->
**Languages:** [English](../../../README.md) · **ไทย** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · **ไทย** · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

[README](../../../README.md) ฉบับภาษาอังกฤษเป็นฉบับที่ถูกต้องอย่างเป็นทางการ

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**ดูแล Jenkins ให้เหมือนผลิตภัณฑ์ ไม่ใช่กองสคริปต์ย่อยใน Script Console** ตรวจสอบคอนโทรลเลอร์ บันทึกสิ่งที่คุณบิลด์ สำรองการกำหนดค่าหลัก และใช้ spot capacity ให้คุ้มค่า ได้ตรงจาก `Jenkinsfile`

`jenkins-script-library` มอบสเต็ป Pipeline ที่พร้อมเรียกใช้ 18 สเต็ป และสคริปต์คอนโซลมากกว่า 25 รายการให้ผู้ดูแล Jenkins และวิศวกรแพลตฟอร์ม ครอบคลุม AWS, Azure, Google Cloud, Kubernetes และ Oracle Cloud ไม่มีอะไรต้องคอมไพล์ เพียงชี้ Jenkins LTS รุ่นปัจจุบันมาที่รีโพซิทอรีนี้แล้วเริ่มเรียกใช้สเต็ปได้เลย

## พร้อมรับปี 2027

Jenkins [จะสิ้นสุดการรองรับ Java 21 ในเดือนกันยายน 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/) และ [Helm 3 จะไม่มีรีลีสใหม่หลังวันที่ 10 กุมภาพันธ์ 2027](https://helm.sh/blog/helm-v3-end-of-life) เตรียมรับมือทั้งสองเรื่องล่วงหน้า:

- **ค้นหา Java ที่ล้าสมัยก่อนที่มันจะทำให้การอัปเกรดพัง** `auditJavaRuntimes` ตรวจสอบคอนโทรลเลอร์และ agent ที่เชื่อมต่ออยู่ทุกตัวเทียบกับนโยบายการรองรับของ Jenkins
- **รู้แน่ชัดว่าคอนโทรลเลอร์ของคุณรันอะไรอยู่** `controllerSbom` เขียนรายการ CycloneDX ของ Jenkins core และปลั๊กอินทุกตัว พร้อมประกาศแจ้งเตือนด้านความปลอดภัยที่เผยแพร่สำหรับเวอร์ชันเหล่านั้น
- **แสดงให้เห็นว่าอาร์ติแฟกต์ของคุณมาจากไหน** `buildProvenance` คำนวณแฮชของอาร์ติแฟกต์ที่จัดเก็บไว้บนคอนโทรลเลอร์ และเขียน provenance แบบ SLSA v1 ที่ยังไม่ได้ลงนาม พร้อมให้คุณลงนาม
- **ย้ายไปใช้ Helm 4** `helmDeploy.setup()` จะติดตั้งให้บน build agent และคุณยังระบุเวอร์ชัน 3.x ได้ระหว่างการย้ายระบบ

## เริ่มต้นอย่างรวดเร็ว

1. ใน **Manage Jenkins > System > Global Trusted Pipeline Libraries** ให้เพิ่มไลบรารีชื่อ `jenkins-script-library` โดยใช้ Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` และเวอร์ชันเริ่มต้น `main`
2. รัน Pipeline นี้ คุณจะได้รายงานสุขภาพระบบฉบับแรกโดยไม่มีการเปลี่ยนแปลงการตั้งค่าใด ๆ ของคอนโทรลเลอร์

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

บิลด์จะจัดเก็บรายการทั้งหมดเป็น `jenkins-controller.cdx.json`

> [!IMPORTANT]
> ตอนนี้ให้ใช้ `main` หรือ commit SHA ไปก่อน แท็ก `v1.0.0` มีเพียง 7 จาก 18 สเต็ป และไม่มีฟีเจอร์ 2027 เลย

## สิ่งที่คุณทำได้

- **ล็อกคอนโทรลเลอร์ให้แน่นหนา**: ตรวจสอบความปลอดภัย ตรวจการเบี่ยงเบนของปลั๊กอินเทียบกับ manifest และสแกนช่องโหว่โดยอ้างอิงประกาศแจ้งเตือนของ Jenkins เอง
- **กู้คืนได้อย่างมั่นใจ**: สำรองการตั้งค่าหลัก ข้อมูลประจำตัว ผู้ใช้ จ็อบ โหนด และปลั๊กอิน กู้คืนเฉพาะส่วนพร้อมดูตัวอย่างก่อน และเก็บสำเนาของทุกไฟล์ที่ถูกแทนที่ระหว่างการกู้คืน
- **ลดค่าใช้จ่ายคลาวด์**: ประมาณการต้นทุน งบประมาณ และการจัดสรร พร้อม `provisionSpot` สำหรับขอ capacity แบบที่ถูกขัดจังหวะได้ และ `withSpotAgent` สำหรับรันบิลด์เฉพาะบน agent ที่ยืนยันแล้วว่าถูกขัดจังหวะได้
- **ควบคุมจ็อบที่งอกเกินควร**: สร้างจ็อบจากเทมเพลต คัดลอก จัดเก็บ ตรวจสอบ และปิดใช้งานจ็อบเหล่านั้น รวมถึงค้นหาการพึ่งพาแบบวนรอบ
- **เร่งความเร็วไปป์ไลน์**: เวลาของแต่ละ stage คอขวด แนวโน้มและความผิดปกติ และเอาต์พุต Prometheus สำหรับข้อมูลเวลาที่คุณบันทึก
- **ส่งมอบด้วย Helm**: lint และ deploy chart ด้วยอาร์กิวเมนต์ที่ผ่านการตรวจสอบและ escape สำหรับ shell แล้ว
- **พา agent กลับมา**: ตรวจสุขภาพแบบรอบเดียวที่เชื่อมต่อ agent ที่ออฟไลน์ใหม่ได้ โดยไม่ใช้เธรดเบื้องหลัง

### ข้อจำกัดที่ทราบ

- **ข้อมูลประจำตัว**: `rotateCredentials` หมุนเวียนได้เฉพาะรหัสผ่านและข้อความลับเท่านั้น ครอบคลุมเฉพาะข้อมูลประจำตัวของระบบในโดเมนส่วนกลาง (global domain) เท่านั้น ไม่รวมข้อมูลประจำตัวของโฟลเดอร์และโดเมนอื่น บิลด์ทำได้เพียงแสดงรายการข้อมูลประจำตัว เว้นแต่ผู้ดูแลจะอนุญาตมากกว่านั้น
- **ต้นทุน**: ตัวเลขเป็นการประมาณอย่างคร่าว ๆ จากราคาที่ฝังมาในตัวสำหรับ AWS, Azure, Google Cloud และ Kubernetes ตัวเพิ่มประสิทธิภาพจะวางแผนการเปลี่ยนแปลงแต่ไม่นำไปใช้จริง
- **การสำรองข้อมูล**: ไม่รวมประวัติการบิลด์และการตั้งค่าส่วนกลางของปลั๊กอินส่วนใหญ่ ข้อมูลสำรองเริ่มต้นใช้ถอดรหัสข้อมูลประจำตัวของคุณได้ จึงควรปกป้องเหมือนรหัสผ่าน การกู้คืนจะเขียนทันที เว้นแต่คุณจะขอดูตัวอย่างก่อน บิลด์ไม่สามารถสำรองหรือกู้คืนข้อมูลได้ เว้นแต่ผู้ดูแลจะอนุญาต
- **Helm**: ส่งค่าที่ละเอียดอ่อนผ่านไฟล์ values เพราะ `setValues` จะปรากฏในบิลด์ล็อกเป็นส่วนหนึ่งของคำสั่ง dry run จะพิมพ์ Secret ที่กำหนดเป็น Helm hook แบบเต็มลงในบิลด์ล็อก

## ทดสอบบน Jenkins จริง

Jenkins รันไลบรารีที่ใช้ร่วมกันด้วย Groovy 2.4 ของตัวเอง โค้ดที่คอมไพล์ผ่านในบิลด์จึงยังอาจล้มเหลวบนคอนโทรลเลอร์ได้ ดังนั้น pull request ทุกรายการที่เข้า `main` จะถูกรันกับคอนโทรลเลอร์ Jenkins ที่ทำงานจริงบน Java 25 พร้อมยูนิตเทสต์บน Java 21 และ 25

## เอกสารประกอบ

เอกสารฉบับละเอียดเป็นภาษาอังกฤษ

- [สเต็ป Pipeline ทั้งหมด](../../../README.md#shared-library-pipeline-steps-vars)
- [สคริปต์คอนโซล](../../../docs/scripts.md)
- [คู่มือซัพพลายเชน](../../../docs/supply-chain.md)
- [บิลด์และทดสอบ](../../../docs/testing.md)
- [คู่มือการอัปเกรด](../../../docs/upgrading.md)
- [บันทึกการเปลี่ยนแปลง](../../../CHANGELOG.md)

## การมีส่วนร่วม

ยินดีต้อนรับทุกการมีส่วนร่วม! โปรดปฏิบัติตาม[แนวทางการมีส่วนร่วม](../../../CONTRIBUTING.md)ของเรา

## ความปลอดภัย

หากมีข้อกังวลด้านความปลอดภัย โปรดตรวจสอบ[นโยบายความปลอดภัย](../../../SECURITY.md)ของเรา

## สัญญาอนุญาต

โปรเจกต์นี้เผยแพร่ภายใต้สัญญาอนุญาต MIT ดูรายละเอียดได้ในไฟล์ [LICENSE](../../../LICENSE)
