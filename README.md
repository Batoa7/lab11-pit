# Лаб 11 — Mutation testing: PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Д. Баттөмөр (D. Battumur)
- **Оюутны код:** B242270025
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
$ java -version
openjdk version "21.0.13" 2026-10-20
OpenJDK Runtime Environment (build 21.0.13+9-1-deb13u2-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13+9-1-deb13u2-Debian, mixed mode, sharing)
```

```
$ mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.107+deb13-amd64", arch: "amd64", family: "unix"
```

`src/main` лабын турш өөрчлөгдөөгүй (`git diff <Starter> HEAD -- src/main` хоосон). Зөвхөн тест өөрчилсөн.

---

## Алхам 1: Эхний хэмжилт (starter-ийн анхны 6 тест)

```bash
mkdir -p results
mvn clean verify 2>&1 | tee results/mvn-verify-start.txt
cp target/site/jacoco/jacoco.csv results/jacoco-start.csv
mvn test-compile org.pitest:pitest-maven:mutationCoverage 2>&1 | tee results/pit-start.txt
```

**JaCoCo** (`results/jacoco-start.csv`: `BRANCH_MISSED=3, BRANCH_COVERED=38, LINE_MISSED=0, LINE_COVERED=25`):

- Line: **100% (25/25)**
- Branch: **92% (38/41)** — `scholarship()` дотор 3 салаа хамрагдаагүй

![JaCoCo starter](images/jacoco-start.png)

**PIT** (`results/pit-start.txt`):

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
```

![PIT starter](images/pit-start.png)

**Ажиглалт:** Line coverage 100% байхад mutation coverage ердөө 27% (17/63) байна. Энэ нь тестүүд кодын мөр бүрийг *ажиллуулдаг* ч үр дүнг нь *шалгадаггүй* гэсэн үг: `assertNotNull`, `assertTrue(0 <= x <= 100)` гэх мэт сул assertion нь буруу утга буцаасан мутантыг ч хүлээн зөвшөөрдөг. Хамралт "код ажилласан уу" гэдгийг, mutation score "алдаа гарвал тест барих уу" гэдгийг хэмждэг.

---
