# Лаб 11 — Mutation testing: PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Д. Баттөмөр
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

## Хэсэг A: Амьд мутантуудын ангилал (starter, 46 SURVIVED)

PIT-ийн тайлангаас (`target/pit-reports/.../ScholarshipCalculator.java.html`) starter-ийн **63 − 17 = 46** амьд мутантыг мөр бүрээр нь ангилав. Нэг мөрөнд ижил шалтгаантай мутантуудыг нэгтгэсэн; "Тоо" баганын нийлбэр = **46**.

| Мөр | Код | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|---|
| 20 | `score < 0 \|\| score > 100` | changed conditional boundary (`<`→`<=`, `>`→`>=`) | 2 | Тест дутуу | `letterGrade(0)` / `letterGrade(100)` exception шиддэг болж зан төлөв өөрчлөгдөнө; 0, 100-г шалгах тест алга. | B2: `letterGrade_inputLimits_0_and_100_areValid` |
| 23–26 | `score >= 90/80/70/60` | changed conditional boundary (`>=`→`>`) | 4 | Тест дутуу | 90, 80, 70, 60 яг заагийн оноо доод үсэг авна; заагийн утгаар тест байхгүй. | B2: `letterGrade_boundary_90/80/70/60` |
| 23–26 | `score >= 90/80/70/60` | removed conditional – replaced comparison check with false | 4 | Тест дутуу | Нөхцөл хэзээ ч биелэхгүй тул 95 → "B" гэх мэт буруу үсэг гарна; `assertNotNull` үүнийг барихгүй. | B1: `assertEquals("A", ...)` |
| 23–26 | `score >= 90/80/70/60` | removed conditional – replaced comparison check with true | 4 | Тест дутуу | Нөхцөл үргэлж биелж 85 → "A" гэх мэт өндөр үсэг гарна; утгыг шалгадаггүй тул амьд. | B1: `assertEquals` |
| 23–27 | `return "A"/"B"/"C"/"D"/"F"` | replaced return value with "" | 5 | Тест дутуу | Хоосон мөр null биш тул `assertNotNull` хүлээн авна — assertion сул. | B1: `assertEquals` |
| 36 | `switch (letterGrade(s))` | Changed switch default to be first case | 1 | Тест дутуу | "A" дүн 4 оноо нэмэхгүй болж голч (95,85) = 1.5 болно; 0–4 мужид багтах тул амьд. | B1: `assertEquals(3.5, g1)` |
| 38 | `total += 3` ("B") | Replaced double addition with subtraction | 1 | Тест дутуу | (95,85) → (4−3)/2 = 0.5 ≠ 3.5, гэхдээ мужид багтана. | B1: `assertEquals(3.5, g1)` |
| 40 | `total += 1` ("D") | Replaced double addition with subtraction | 1 | Тест дутуу | (75,65) → (2−1)/2 = 0.5 ≠ 1.5, мужид багтана. | B1: `assertEquals(1.5, g2)` |
| 44 | `return total / scores.length` | replaced double return with 0.0d | 1 | Тест дутуу | 0.0 нь [0,4] мужид багтдаг тул `assertTrue(муж)` барихгүй. | B1: `assertEquals` |
| 48 | `gpa < 0`, `credits < 0` | changed conditional boundary (`<`→`<=`) | 2 | Тест дутуу | gpa = 0 эсвэл credits = 0 хүчинтэй оролт exception шиддэг болно; 0-ийн тест алга. | B2: `scholarship_inputLimits_areValid`, `scholarship_boundary_30` |
| 48 | `gpa < 0` | removed conditional – replaced comparison check with true | 1 | Тест дутуу | Сөрөг gpa шалгалт ажиллахаа больж `scholarship(-0.01, …)` exception шидэхгүй; сөрөг gpa-ийн тест алга (зөвхөн 4.1, −1 credits байсан). | B2: `scholarship_justOutsideLimits_throw` |
| 51 | `if (hasViolation)` | removed conditional – replaced equality check with false / true | 2 | Тест дутуу | Зөрчилтэй (4.0,20) → 100 эсвэл бүгд → 0 болно; хоёулаа 0–100 мужид тул амьд. | B1: `assertEquals(0, s5)`, `assertEquals(100, s1)` |
| 52 | `gpa >= 3.8 && credits >= 15` | changed conditional boundary (`>=`→`>`) ×2 | 2 | Тест дутуу | (3.8, 15) 100 биш 70 авна; заагийн тест алга. | B2: `scholarship_boundary_38_15` |
| 52 | `gpa >= 3.8`, `credits >= 15` | replaced comparison check with false ×2 | 2 | Тест дутуу | (3.9,16) 100 биш 70 болно; мужид багтана. | B1: `assertEquals(100, s1)` |
| 52 | `gpa >= 3.8`, `credits >= 15` | replaced comparison check with true ×2 | 2 | Тест дутуу | (2.99,20) → 100, (3.8,14) → 100 болно; ийм оролт starter-т алга. | B2: `scholarship_boundary_30`, `scholarship_boundary_38_15` |
| 52 | `return 100` | replaced int return with 0 | 1 | Тест дутуу | 0 нь мужид багтана — assertion сул. | B1: `assertEquals(100, s1)` |
| 53 | `gpa >= 3.4 && credits >= 12` | changed conditional boundary (`>=`→`>`) ×2 | 2 | Тест дутуу | (3.4, 12) 70 биш 50 авна; заагийн тест алга. | B2: `scholarship_boundary_34_12` |
| 53 | `gpa >= 3.4`, `credits >= 12` | replaced comparison check with false ×2 | 2 | Тест дутуу | (3.5,13) 70 биш 50 болно. | B1: `assertEquals(70, s2)` |
| 53 | `gpa >= 3.4`, `credits >= 12` | replaced comparison check with true ×2 | 2 | Тест дутуу | (2.99,20) → 70, (3.4,11) → 70 болно; ийм оролт алга. | B2: `scholarship_boundary_30`, `scholarship_boundary_34_12` |
| 53 | `return 70` | replaced int return with 0 | 1 | Тест дутуу | 0 нь мужид багтана. | B1: `assertEquals(70, s2)` |
| 54 | `gpa >= 3.0` | changed conditional boundary (`>=`→`>`) | 1 | Тест дутуу | gpa = 3.0 50 биш 0 авна; заагийн тест алга. | B2: `scholarship_boundary_30` |
| 54 | `gpa >= 3.0` | replaced comparison check with false / true | 2 | Тест дутуу | (3.1,5) → 0, (2.0,1) → 50 болно; мужид багтана. | B1: `assertEquals(50, s3)`, `assertEquals(0, s4)` |
| 54 | `return 50` | replaced int return with 0 | 1 | Тест дутуу | 0 нь мужид багтана. | B1: `assertEquals(50, s3)` |
| | | | **46** | | | |

**Дүн:** 46 амьд мутантын **46 нь "Тест дутуу"**, **Equivalent = 0**. Бүгд кодын бодит зан төлөвийг (буцаах утга эсвэл exception) өөрчилдөг бөгөөд үүнийг хэсэг B-ийн тестүүд бүгдийг нь алснаар баталсан (`results/pit-B2.txt`: 63/63). Ангиллаар: 28 нь сул assertion-ээс (return value / removed conditional / math / switch → B1-ээр алагдсан), 18 нь заагийн утга дутуугаас (conditional boundary + зарим removed conditional → B2-оор алагдсан).

---

## Хэсэг B: Тестүүдээ хүчтэй болгох

### B1 — Assertion-уудыг яг утгын болгох

Starter-ийн **оролтуудыг яг хэвээр** үлдээж, зөвхөн assertion-уудыг сольсон (commit "B1"):

| Тест | Өмнө | Дараа |
|---|---|---|
| `letterGrade_returnsSomethingForAllRanges` | `assertNotNull(calc.letterGrade(95))` | `assertEquals("A", calc.letterGrade(95))` (85→"B", 75→"C", 65→"D", 30→"F") |
| `gpa_isAlwaysInRange` | `assertTrue(g1 >= 0 && g1 <= 4)` | `assertEquals(3.5, g1, 1e-9)`, `1.5`, `0.0` |
| `scholarship_isAlwaysValidPercent` | `assertTrue(s1 >= 0 && s1 <= 100)` | `assertEquals(100, s1)`, `70`, `50`, `0`, `0` |

`results/pit-B1.txt`:

```
>> Generated 63 mutations Killed 45 (71%)
>> Mutations with no coverage 0. Test strength 71%
```

Үлдсэн 18 амьд мутант бүгд заагийн утга (conditional boundary) болон starter-т байхгүй оролттой холбоотой — assertion-ыг чангалах нь хангалтгүй, шинэ оролт хэрэгтэй.

### B2 — Заагийн утгын тестүүд нэмэх

13 шинэ тест нэмсэн (нийт 19 тест):

| Тест | Шалгасан заагууд |
|---|---|
| `letterGrade_boundary_90/80/70/60` | 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| `letterGrade_inputLimits_0_and_100_areValid` | 0 → "F", 100 → "A" |
| `letterGrade_justOutsideLimits_throw` | −0.01, 100.01 → exception |
| `gpa_eachLetter_singleScore` | switch-ийн бүх үсэг: A=4, B=3, C=2, D=1, F=0 |
| `gpa_allLetters_average` | (100, 89.99, 79.99, 69.99, 0) → 2.0 |
| `scholarship_boundary_38_15` | (3.8,15)→100, (3.79,15)→70, (3.8,14)→70 |
| `scholarship_boundary_34_12` | (3.4,12)→70, (3.39,12)→50, (3.4,11)→50 |
| `scholarship_boundary_30` | (3.0,0)→50, (2.99,20)→0 |
| `scholarship_inputLimits_areValid` | gpa 0, gpa 4, credits 0; зөрчилтэй → 0 |
| `scholarship_justOutsideLimits_throw` | gpa −0.01, 4.01 → exception |

`results/pit-B2.txt`:

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 63 (100%)
>> Mutations with no coverage 0. Test strength 100%
```

![PIT B2 эцсийн тайлан](images/pit-B2.png)

### Гурван хэмжилтийн явц

| Хэмжилт | Тест | Файл | Killed | Mutation coverage | Test strength |
|---|---|---|---|---|---|
| Эхлэл (starter) | 6 | `results/pit-start.txt` | 17 / 63 | **27%** | 27% |
| B1-ийн дараа | 6 | `results/pit-B1.txt` | 45 / 63 | **71%** | 71% |
| B2-ийн дараа (эцсийн) | 19 | `results/pit-B2.txt` | 63 / 63 | **100%** | 100% |

Зорилт (≥ 85%) биелсэн. Equivalent мутант үлдээгүй тул Test Strength мөн 100%.

---

## Хэсэг C: Гараар нэг мутант — PIT-гүйгээр

`scholarship()`-ийн 52-р мөрийг гараар `gpa >= 3.8` → `gpa > 3.8` болгоод:

```bash
mvn test 2>&1 | tee results/mvn-test-manual-mutant.txt
git restore src/main      # мутацитай кодыг commit хийгээгүй
```

Үр дүн (`results/mvn-test-manual-mutant.txt`):

```
[ERROR] Tests run: 19, Failures: 1, Errors: 0, Skipped: 0
[ERROR]   ScholarshipCalculatorTest.scholarship_boundary_38_15:144 expected: <100> but was: <70>
[INFO] BUILD FAILURE
```

Унасан тест: **`scholarship_boundary_38_15`** — `assertEquals(100, calc.scholarship(3.8, 15, false))`. Мутант дээр gpa = 3.8 нь `> 3.8`-г хангахгүй тул 70 буцаана. Starter-ийн тестүүд энэ мутантыг барихгүй байсан (тэнд 3.9 ашигладаг, утгыг ч шалгадаггүй).

### Өөрийн зохиосон EQUIVALENT мутант

`gpa()`-ийн 31-р мөр: `scores.length == 0` → `scores.length <= 0`.

```java
if (scores == null || scores.length <= 0) {   // мутант
```

Java-д массивын урт хэзээ ч сөрөг байж чадахгүй (`length >= 0` үргэлж), тиймээс `== 0` ба `<= 0` нь боломжит бүх оролтод яг ижил үр дүн өгнө. Зан төлөвт ямар ч ялгаа гарахгүй учраас ямар ч тест энэ мутантыг алж чадахгүй — энэ бол equivalent мутант. Шалгалт: мутацитай кодыг `mvn test` хийхэд 19/19 тест амжилттай (`results/mvn-test-equivalent-mutant.txt`, `Tests run: 19, Failures: 0`), дараа нь `git restore src/main` хийсэн.

---

## Дүгнэлт

JaCoCo-гийн хамралт тест кодын аль мөр, салааг *ажиллуулсныг* хэмждэг бол mutation score тест кодын алдааг *илрүүлж чадах эсэхийг* хэмждэг. Starter-ийн багц Line 100% (25/25) байсан ч PIT-ээр ердөө 27% (17/63) — 46 мутант амьд үлдсэн нь "100% хамралт" нь тестийн чанарын баталгаа биш гэдгийг тод харуулсан. Амьд мутантуудын бүгд (46/46) "тест дутуу" байсан бөгөөд equivalent нэг ч байгаагүй. Зөвхөн assertion-уудыг яг утгын болгосноор (B1) score 71% болж, return value, removed conditional, math мутантууд алагдсан. Үлдсэн 18 нь заагийн утгын мутантууд байсан тул 90/89.99, 3.8/15, 0, 4 гэх мэт заагийн тестүүд (B2) нэмснээр 100% (63/63) хүрсэн. AI-гаар бичүүлсэн тестүүд ихэвчлэн кодыг ажиллуулж хамралт өндөр харагдуулдаг ч `assertNotNull`, муж шалгах зэрэг сул assertion, заагийн утга дутуу байх нь элбэг. Тиймээс AI-ийн тестийг хамралтаар биш mutation score-оор шалгаж, амьд мутант бүрийг нэг бүрчлэн шинжих нь тестийн бодит хүчийг баталгаажуулах цорын ганц найдвартай арга юм.

---

## Нэмэлт даалгавар (AI өнцөг)

Starter-ийн сул багцын оронд `ScholarshipCalculator.java`-г AI туслах (Claude)-д өгч *"Write a complete JUnit 5 test class for this class"* гэж хүсэв. Хоёр хувилбараар туршсан. Хоёулаа шинэ харилцан яриа байсан тул AI миний B1/B2 тестийг хараагүй:

1. **Спецтэй** — Javadoc (спецификаци) бүхий бүтэн файлыг өгсөн → `ai-experiment/AiTest_withSpec.java`
2. **Зөвхөн код** — Javadoc-гүй, зөвхөн кодыг өгсөн → `ai-experiment/AiTest_codeOnly.java`

Хэмжилт: `src/test` доторх тестийг түр устгаж AI-ийн файлыг `AiScholarshipCalculatorTest.java` нэрээр хуулаад `mvn test-compile org.pitest:pitest-maven:mutationCoverage` ажиллуулсан. Үндсэн багцад нөлөөлөхгүйн тулд AI-ийн файлууд `src/` дотор биш `ai-experiment/` хавтсанд байгаа.

| Багц | Тест | Файл | Killed | Mutation coverage |
|---|---|---|---|---|
| Миний B2 багц | 19 | `results/pit-B2.txt` | 63 / 63 | 100% |
| AI — спецтэй | 20 | `results/pit-AI-withSpec.txt` | 63 / 63 | 100% |
| AI — зөвхөн код | 23 (+15 параметрт) | `results/pit-AI-codeOnly.txt` | 63 / 63 | 100% |

**Дүгнэлт:**
1. Хоёр AI багц хоёулаа миний сайжруулсан багцтай адил 100% (63/63) авсан. AI нь ангиллын бүх заагийг (90/89.99, 3.8/15, 3.79, 3.39 гэх мэт) өөрөө олж, `assertEquals`-ээр яг утгыг шалгасан.
2. Амьд мутант нэг ч үлдээгүй тул AI ямар нэг төрлийн (boundary, return value) мутантыг алдаагүй. Иймд "амьд мутантыг AI-д өгч алах тест бичүүлэх" 3-р алхмыг давтах шаардлагагүй болсон.
3. Гэхдээ "зөвхөн код" хувилбар `letterGrade(Double.NaN)` нь `"F"` буцаана гэж батлах тест (`letterGrade_nanIsNotRejectedAndFallsToF`) бичсэн. Спецификацид 0–100-аас гадуурх утгад exception шидэх ёстой гэсэн тул энэ нь кодын одоогийн (магадгүй алдаатай) зан төлөвийг "зөв" гэж түгжиж байна.
4. Өөрөөр хэлбэл кодоос тест үүсгэдэг AI нь спецификацийг биш, кодыг oracle болгодог. Mutation score 100% байсан ч энэ асуудлыг илрүүлэхгүй.
5. Сургамж: AI-ийн тестийг mutation score-оор заавал шалгах хэрэгтэй, гэхдээ assertion бүрийн хүлээгдэж буй утгыг спецификацитай нь хүн өөрөө тулгах ёстой.
