# Лаб 12: Загварт суурилсан тест ба мини model checker

- Овог нэр: А.Ууганбаяр
- Оюутны код: B242270014
- GitHub: uugana4

## Орчин

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment Homebrew (build 17.0.21.1+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.21.1+0, mixed mode, sharing)
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
Maven home: /opt/homebrew/Cellar/maven/3.10.2/libexec
Java version: 17.0.21.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.21.1/libexec/openjdk.jdk/Contents/Home
```

## A: Бохь зарагч машины FSM

Диаграмыг `GumballMachine.java`-ийн толгойн спецификациас гаргасан. Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) ба эхлэлийн 2 шилжилт. Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүдийг ч оруулсан. `refill(n <= 0)` нь төлөв, үлдэгдлийг өөрчлөхгүй (false) тул диаграмд тусад нь зураагүй, хүснэгтэд нэг мөрөөр тэмдэглэнэ.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin = true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin = false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

## B: Шилжилтийн 100% хамралттай тестүүд

Шилжилт бүрд нэг тест (`src/test/java/mn/edu/must/sqat/GumballMachineTest.java`). Тест бүр тухайн төлөвт хүргэх богино бэлтгэл, event-ийн дуудалт, дараа нь очих төлөв, буцаах утга, үлдэгдэл ба `dispensed`-ийг шалгана.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| И1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positiveGumballs_startsIdle` |
| И2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zeroGumballs_startsSoldOut` |
| 1 | IDLE | insertCoin | - | READY | `idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | - | IDLE | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | - | IDLE | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_addsGumballsStaysIdle` |
| 5 | READY | insertCoin | - | READY | `ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | - | IDLE | `ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_moreThanOneLeft_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastGumball_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_addsGumballsStaysReady` |
| 10 | SOLD_OUT | insertCoin | - | SOLD_OUT | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | - | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | - | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesToIdle` |
| + | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | `refill_nonPositive_ignored` |

`mvn clean test 2>&1 | tee results/mvn-test-B.txt` үр дүн: **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0**, BUILD SUCCESS. Бүх тест ногоон.

**Юу батлав, юу батлаж чадсангүй:** 16 тест ногоон тул 13 шилжилт ба эхлэлийн 2 шилжилт тус бүр, өөрсдийн бэлтгэсэн эхлэлийн төлөвөөс нэг алхам хийхэд очих төлөв, буцаах утга, үлдэгдэл, `dispensed` зөв гэдгийг баталж байна. Харин эдгээр тест `hasCoin`-ийг огт шалгадаггүй тул I3 инвариантын талаар юу ч батлахгүй. Мөн тест бүр нэг шилжилтийг тусад нь шалгадаг тул олон event дараалан хийх үеийн төлөв, талбаруудын нийцлийг батлаж чадахгүй.

## C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` нь JUnit тест. Гүнийг 0-ээс 5 хүртэл өсгөж (iterative deepening), эхний бохь 0, 1, 3 бүрийн хувьд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` event-үүдийн бүх дарааллыг шинэ машин дээр гүйцэтгээд I1, I2, I3 инвариантыг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй, эхний олдсон зөрчлийг (хамгийн богино) хадгална. Зөрчил байвал тест унана (`assertEquals(0, violations)`).

`mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt` гаралт:

| Гүн | Шалгасан дараалал | Зөрчилтэй |
|-----|-------------------|-----------|
| 0 | 3 | 0 |
| 1 | 12 | 0 |
| 2 | 48 | 1 |
| 3 | 192 | 7 |
| 4 | 768 | 35 |
| 5 | 3072 | 153 |
| **Нийт** | **4095** (хоосон дарааллыг тоолохгүй бол 4092) | **196** |

Тест `Tests run: 1, Failures: 1`, `BUILD FAILURE` гэж унасан (`expected: <0> but was: <196>`).

**Хамгийн богино сөрөг жишээ (counterexample):** эхний бохь = 1, дараалал = `[insertCoin, turnCrank]`, зөрчигдсөн инвариант **I3** (`hasCoin == true <=> state == READY`), гүн 2. Гүн 0 ба 1-д зөрчил олдоогүй тул 2 алхамтай энэ жишээ хамгийн богино байна. Эцсийн төлөв нь SOLD_OUT (READY биш), тэгэхээр I3-ын дагуу `hasCoin` false байх ёстой байсан ч true байна гэсэн үг.

**Яагаад Хэсэг B-ийн тестүүд үүнийг барьсангүй вэ:** Яг энэ дарааллыг B-ийн `ready_turnCrank_lastGumball_goesToSoldOut` тест гүйцэтгэдэг (`new GumballMachine(1)`, `insertCoin()`, `turnCrank()`), тэгэхээр дарааллыг тест алдаагүй "дайрсан". Гэхдээ тест зөвхөн төлөв (SOLD_OUT), буцаах утга (true), үлдэгдэл (0), `dispensed` (1)-ийг шалгадаг бөгөөд `hasCoin`-ийг огт шалгадаггүй. Тиймээс алдаатай талбар нь assert-д орсонгүй, 16 тест ногоон хэвээр байсан. Checker нь тусгай тестийн хүлээлтээс биш инвариантаас (I3) шалгадаг тул бүх дарааллын төгсгөлд `hasCoin`-ийг төлөвтэй харьцуулж алдааг олсон.

## D: Алдааг засах ба дахин баталгаажуулах

**Алдааны шалтгаан:** Сөрөг жишээ `[insertCoin, turnCrank]` (эхний бохь = 1) дээр `turnCrank()` сүүлчийн бохийг гаргаад `SOLD_OUT` болдог боловч `hasCoin` нь `true`-ээр «мартагдсан» байв: `gumballs > 0` салаанд `hasCoin = false` байсан ч `SOLD_OUT` руу орох салаанд байгаагүй. Иймээс `state == SOLD_OUT` үед `hasCoin == true` болж I3 зөрчигдсөн.

**D1 (регресс тест, засвараас өмнө):** сөрөг жишээний дарааллыг `GumballMachineTest.regression_insertCoinThenTurnCrank_lastGumball_hasCoinFalse_I3` энгийн JUnit тест болгон нэмсэн (commit `a976492`). Засвараас өмнө ажиллуулахад **улаан**: `Tests run: 17, Failures: 1`, `expected: <false> but was: <true>` (`results/mvn-test-regression-red.txt`).

**D2 (засвар):** `src/main` нь зөвхөн энэ commit-д өөрчлөгдсөн, нэг мөр нэмэгдсэн:

```diff
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -64,6 +64,7 @@ public class GumballMachine {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
         return true;
```

**Засварын дараах үр дүн:**

| Хэмжилт | Файл | Үр дүн |
|---------|------|--------|
| Регресс тест, засвараас өмнө | `results/mvn-test-regression-red.txt` | Tests run: 17, Failures: 1 (улаан) |
| Checker, засвараас өмнө | `results/checker-bug.txt` | 4095 шалгасан, 196 зөрчилтэй |
| Checker, засварын дараа | `results/checker-clean.txt` | 4095 шалгасан (хоосон дарааллыг тоолохгүй 4092), **0 зөрчилтэй**, «Гүн 5 хүртэл зөрчил олдсонгүй» |
| Бүх тест, засварын дараа | `results/mvn-test-final.txt` | **Tests run: 18, Failures: 0**, BUILD SUCCESS (GumballMachineTest 17, ExplorerTest 1) |

**«Гүн 5-д зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Checker нь зөвхөн бидний тодорхойлсон хүрээнд (эхний бохь 0, 1, 3; 4 event; `refill`-д зөвхөн 2; гүн ≤ 5) I1, I2, I3 инвариантыг бүх дарааллаар шалгасан тул энэ хүрээн дотор зөрчил байхгүй гэдгийг батална. Гүн 5-аас урт дараалал, бусад эхний утга, `refill`-ийн бусад хэмжээ, мөн I1-I3-аар илрэхгүй алдаа (жишээ нь буруу `dispensed` тоо эсвэл буруу буцаах утга) энэ хайлтаас гадуур үлддэг.

## Дүгнэлт

Загвараас (Mermaid FSM) гаргасан шилжилтийн тестүүд 13 шилжилт ба эхлэлийн 2 шилжилтийг тус бүр хамарсан 16 тест өгсөн бөгөөд диаграм нь тестийн төлөвлөгөө болсон ч бүгд ногоон гарч, суулгасан алдааг олсонгүй. Учир нь тест бүр нэг шилжилтийг тусдаа, миний сонгосон assert-ээр (төлөв, буцаах утга, үлдэгдэл, `dispensed`) шалгадаг бөгөөд `hasCoin`-ийг шалгаагүй байсан. Инвариант шалгалт (bounded checker) 4095 гүйцэтгэлийг автоматаар туулж (хоосон дарааллыг тоолохгүй 4092), 196 зөрчилтэй дараалал олж, хамгийн богино нь эхний бохь = 1 үед `[insertCoin, turnCrank]` гэсэн 2 алхамтай жишээг өгсөн. Тест нь «миний санасан зүйлийг» шалгадаг бол инвариант нь «ямар ч үед үнэн байх ёстой зүйлийг» шалгадаг тул миний бодоогүй дарааллыг ч барьж чаддаг. Харин «гүн 5-д зөрчилгүй» гэдэг нь зөвхөн тодорхойлсон хүрээнд (эхний бохь 0/1/3, `refill(2)`, гүн ≤ 5, I1-I3) баталгаа тул «алдаагүй» гэсэн баталгаа биш. TLA+ шиг багаж Хэсэг C-г «том» болгодог: миний гараар бичсэн гүн 5-ын тоолууртай хайлтын оронд загварын бүх хүрэх боломжтой төлөвийг (state space) автоматаар хайж, `refill(n)`-ийн дурын утга ба олон хэрэглэгчийн зэрэгцээ үйлдэл зэргийг ч инвариантаар шалгаж, кодыг бичихээс өмнө загвар дээр алдааг олдог (энэ лабд TLA+-ыг бодитоор ажиллуулаагүй). Иймд хоёр арга бие биеийг нөхдөг: тест нь код спецификацийн дагуу ажилладгийг, инвариант хайлт нь тестэд санагдаагүй дарааллыг шалгадаг.
