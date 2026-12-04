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
