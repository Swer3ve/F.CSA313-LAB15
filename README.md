# Лаборатори №15: Git workflow, PR review ба CI

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

- **Овог нэр:** Г.Эрхэмбаяр
- **Оюутны код:** B232270055
- **Орчин:** Ubuntu Linux
- **Хувилбар:** ганцаараа (хамтрагчгүй) — Хэсэг 3-ын ганцаарчилсан хувилбараар

```
$ java -version; mvn -version   # results/versions.txt
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-48-generic", arch: "amd64", family: "unix"
```

## Ашигласан AI туслах

| AI | Загвар | Хаана |
|---|---|---|
| Claude (Anthropic) | Claude Opus 5.5 | multiply/divide/percentOf-ийн кодын ноорог, PR #1-ийн AI review (`review-ai.md`), README-ийн ноорог |

AI-ийн review-ийн гаралт `review-ai.md`-д; олдвор бүрийн хүлээн зөвшөөрөх/няцаах шийдвэрийг өөрөө
гаргаж PR #1-ийн inline сэтгэгдэлд бичсэн.

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** (`validate` үе шат) — кодын хэв маяг (`checkstyle.xml`), тестийн кодыг ч шалгана
2. **Surefire** (`test` үе шат) — нэгжийн тестүүд
3. **JaCoCo** (`verify` үе шат) — шугамын хамралт ≥ 80%

Локал эхлэл (`results/mvn-verify-start.txt`): `You have 0 Checkstyle violations`, `Tests run: 4`,
`All coverage checks have been met`, `BUILD SUCCESS`.

---

## Хэсэг 1: Репо + хамгаалагдсан main

Репо: https://github.com/Swer3ve/F.CSA313-LAB15 (public)

**Ruleset `protect-main`** (Settings → Rules → Rulesets), Target: default branch (`main`), Enforcement: **Active**:

- Require a pull request before merging — Required approvals: **0** (ганцаараа; GitHub авторыг өөрийн PR-аа approve хийлгэдэггүй)
- Require status checks to pass — **`build`**; Require branches to be up to date
- Block force pushes
- Bypass list — хоосон

**Шууд push-ийн шалгалт** (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Дараа нь `git reset --hard origin/main`-ээр локал commit-ыг буцаасан. Хэсэг 1-ийн `results/` файлууд PR #1-ээр орсон.

## Хэсэг 2-3: PR #1 — multiply, divide + review

- **PR #1:** https://github.com/Swer3ve/F.CSA313-LAB15/pull/1 — `feat: multiply and divide with tests`
- **Follow-up PR #2:** https://github.com/Swer3ve/F.CSA313-LAB15/pull/2 — `test: address review findings from PR #1`

`multiply(a, b)`; `divide(a, b)` нь `b == 0` үед `IllegalArgumentException("0-д хуваах боломжгүй")` шиднэ.
PR #1-д 6 тест (multiply: эерэг, 0, сөрөг; divide: энгийн, `divide(-7, 2) == -3`, `assertThrows` + мессеж),
`results/mvn-verify-pr1.txt`: `Tests run: 10`, ногоон. PR #2-ын дараа `results/mvn-verify-review-fix.txt`: `Tests run: 13`.

**Процессын алдаа (үнэнээр):** PR #1-ийг review хийхээс өмнө санамсаргүй merge хийсэн. Required
approvals = 0 тул GitHub үүнийг зогсоосонгүй. Review-ийг merge-ийн дараа PR #1-ийн мөрүүд дээр inline
сэтгэгдлээр хийж, зөвшөөрсөн олдворуудын засварыг follow-up PR #2-оор оруулсан.

### Review-ийн олдворууд

| # | Олдвор (мөр) | Хэн олсон | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|---|---|
| 1 | Хоёр сөрөг тооны үржвэр `multiply(-3, -4)` тестгүй (`return a * b;`) | Өөрөө + AI-4 | 2. Тестүүд | **Зассан** — PR #2, `multiplyTwoNegatives` |
| 2 | BVA: `divide(0, 5)`, сөрөг хуваагч `divide(7, -2)` тестгүй (`divideBasic`) | Өөрөө + AI-3 | 2. Тестүүд | **Зассан** — PR #2, `divideZeroDividend`, `divideNegativeDivisor` |
| 3 | `divide(Integer.MIN_VALUE, -1)` overflow (`return a / b;`) | AI-1 | 1. Зөв байдал | **Няцаасан** — add/subtract ч int overflow-ийг ижил байдлаар зохицуулдаг; зөвхөн нэг методыг өөрчилбөл API зөрчилтэй болно |
| 4 | `multiply(Integer.MAX_VALUE, 2)` overflow (`return a * b;`) | AI-2 | 1. Зөв байдал | **Няцаасан** — №3-тай ижил үндэслэл |
| 5 | `ArithmeticException` илүү тохиромжтой (`throw new IllegalArgumentException`) | AI-5 | 5. Дизайн | **Няцаасан** (худал дохио) — starter-ийн TODO-д `IllegalArgumentException` гэж заасан |
| 6 | Мессежийг тогтмол болгох (`divideByZeroThrows`) | AI-6 | 3. Уншигдах байдал | **Няцаасан** (худал дохио) — нэг газар ашиглагддаг; тестэд мессежийг шууд бичих нь ойлгомжтой |
| 7 | PR-д кодын бус лог файл (`results/direct-push-rejected.txt`) | AI-7 | 6. Процесс | **Няцаасан** (худал дохио) — `results/`-ийг PR-аар оруулахыг лаб шаарддаг |

## Хэсэг 4: PR #3 — улаан CI-ийг зориуд үзэх (percentOf)

- **PR #3:** https://github.com/Swer3ve/F.CSA313-LAB15/pull/3 (лабын удирдамжийн "PR #2"; follow-up PR
  #2 дугаарыг авсан тул энэ репод #3)

| Commit | CI | Унасан хаалга | Лог |
|---|---|---|---|
| `feat: percent (deliberately bad)` | ❌ улаан | 1. Checkstyle | `results/pr2-1-checkstyle.txt` |
| `style: fix checkstyle violations in percentOf` | ❌ улаан | 3. JaCoCo | `results/pr2-2-coverage.txt` |
| `test: percentOf tests incl. b == 0 branch` | ✅ ногоон | — | `results/pr2-3-green.txt` |

**1-р commit — Checkstyle (6 зөрчил):**

```
Calculator.java:[43,23] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
Calculator.java:[44,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
Calculator.java:[45,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
Calculator.java:[45,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
Calculator.java:[45,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
Calculator.java:[45,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations.
```

**2-р commit — JaCoCo:** `You have 0 Checkstyle violations`, `Tests run: 13` ногоон, гэхдээ:

```
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.70, but expected minimum is 0.80
[ERROR] Failed to execute goal org.jacoco:jacoco-maven-plugin:0.8.12:check (coverage-check) on project lab15-review-ci: Coverage checks have not been met.
```

`percentOf`-ийн 3 мөр тестгүй: 7 хамрагдсан / 10 мөр = 0.70.

**3-р commit — ногоон:** `percentOfBasic` (`percentOf(1, 4) == 25.0`), `percentOfZeroDivisor` (`b == 0` салаа)
нэмсэн → `Tests run: 15`, `All coverage checks have been met`, `BUILD SUCCESS`. Merge хийхээс өмнө
`return 0;` мөр дээр inline review сэтгэгдэл бичсэн (`b == 0` үед 0 буцаах нь "хувь тодорхойгүй"
гэдгийг нууж байгаа тухай; лабын заавраар энэ хэлбэрээр үлдээв).

**Яагаад 1-р логт JaCoCo гараагүй вэ?** `pom.xml`-д Checkstyle-ийн `check` goal `validate` үе шатанд
холбогдсон. Maven-ий lifecycle үе шатуудыг дарааллаар нь ажиллуулдаг (`validate → compile → test →
package → verify`) бөгөөд нэг үе шат унавал build тэр дороо зогсдог. Checkstyle хамгийн эхний `validate`
дээр унасан тул `test` (Surefire) болон `verify` (JaCoCo `check`) огт ажиллаагүй. 2-р commit-д хэв маяг
зассаны дараа л build `verify` хүртэл хүрч, хамралтын хаалга унасан. Хаалганы дараалал нь хамгийн
хямд, хурдан шалгалтыг эхэнд тавьж эрт унагаах зарчим юм.

---

## Нэмэлт даалгавар: AI ба хүний review-ийн харьцуулалт

| | Олдвор | Бодит | Худал дохио |
|---|---|---|---|
| Хүн (өөрөө) | 2 (№1, №2) | 2 | 0 |
| AI (Claude) | 7 (AI-1…AI-7) | 4 (AI-1…AI-4) | 3 (AI-5, AI-6, AI-7) |

Хүний 2 олдвор хоёулаа AI-ийн олдворт (AI-3, AI-4) багтсан, харин AI overflow-ийн хоёр хязгаарыг
(AI-1, AI-2) нэмж олсон — эдгээр нь бодит боловч PR-ын хүрээнээс гадуур гэж няцаасан. AI-ийн олдворын
3/7 ≈ 43% нь худал дохио байсан нь Лекц 15-ын ~25%-иас өндөр. Худал дохионууд нь бүгд контекст
дутсанаас үүссэн: AI starter-ийн TODO болон лабын шаардлагыг (`IllegalArgumentException`, `results/`-ийг
PR-аар оруулах) мэдээгүй. Тиймээс AI нь эхний шүүлтүүр болж хүний анзаараагүй хязгаарын утгыг олоход
тустай ч олдвор бүрийг шаардлагатай тулгаж шийдэх нь хүний ажил хэвээр байна.

## Дүгнэлт

Review нь CI барьж чадахгүй зүйлийг олсон: бүх тест ногоон, хамралт 80%-иас дээш байсан ч `multiply`-ийн
тэмдгийн дүрэм, `divide(0, 5)`, сөрөг хуваагч зэрэг BVA-ийн хязгаарын утгууд тестлэгдээгүй байсныг зөвхөн
хүн (болон AI) кодыг уншиж олсон — хамралт "мөр ажилласан уу"-г хэмждэг болохоос "зөв утгыг шалгасан
уу"-г биш. Эсрэгээр CI нь хүн анзаарахгүй өнгөрөх механик зүйлийг найдвартай барьсан: `*` ба `/`-ийн
эргэн тойрны 4 зайны зөрчил, `{}`-гүй `if`, мөн 3 мөр тестгүй үлдсэнийг 0.70 гэсэн тоогоор шууд
харуулсан. Хамгийн чухал сургамж бол процессын алдаа байв: Required approvals = 0 үед би PR #1-ийг
review-гүйгээр merge хийчихсэн бөгөөд ганцаараа ажиллах үед ruleset хүний review-ийг албадаж чадахгүй
гэдгийг өөрийн туршлагаар мэдсэн. "Жижиг PR, түргэн эргэлт" зарчим батлагдсан: PR бүр 50 орчим мөр
кодтой байсан тул review хэдхэн минутад дуусч, улаан CI-ийн шалтгааныг логоос шууд олсон. Хаалгуудыг
нэг нэгээр унагасан нь Maven lifecycle-ийн дарааллыг практикаар ойлгуулсан. Курсын төслүүддээ
хамгаалагдсан main, `mvn verify` CI, checklist-тэй review-ийг хэрэглэнэ — гэхдээ багаар ажиллаж,
Required approvals ≥ 1 байлгах нь энэ процессыг жинхэнэ утгаар нь ажиллуулна.
