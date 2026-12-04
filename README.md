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
