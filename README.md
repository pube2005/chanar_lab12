# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест

**Оюутан:** П.Пүрэвдаш

**Оюутны код:** B232270144

## Зорилго

Бохь зарагч машины төлөвийн загварыг тодорхойлж, шилжилтийн 100% хамралттай тест боловсруулах, инвариантуудыг bounded model checker ашиглан шалгах.

## Ажлын орчин

### Java version

```text

openjdk version "25" 2025-09-16 LTS

OpenJDK Runtime Environment Temurin-25+36 (build 25+36-LTS)

OpenJDK 64-Bit Server VM Temurin-25+36 (build 25+36-LTS, mixed mode, sharing)

```

### Maven version

```text

Apache Maven 3.9.12 (848fbb4bf2d427b72bdb2471c22fced7ebd9a7a1)

Maven home: C:\Users\pvrew\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12

Java version: 25, vendor: Oracle Corporation, runtime: C:\Program Files\jdk-25

Default locale: en_US, platform encoding: UTF-8

OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"

```

## Хэсэг A — FSM диаграм

### Төлөвүүд

- IDLE — Зоос оруулаагүй.

- READY — Зоос оруулсан.

- SOLD_OUT — Бохь дууссан.

```mermaid

stateDiagram-v2

    [*] --> IDLE : new GumballMachine(n) [n > 0]

    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)

    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)

    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)

    IDLE --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)

    READY --> IDLE : ejectCoin / зоос буцаана (true)

    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)

    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)

    READY --> READY : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)

    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)

    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)

    SOLD_OUT --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

```

### Шилжилтийн тоо

| Төлөв | Шилжилтийн тоо |
|---|---:|
| IDLE | 4 |
| READY | 5 |
| SOLD_OUT | 4 |
| Нийт | 13 |
| Эхлэлийн шилжилт | 2 |

`refill(n <= 0)` үед false буцааж, машины төлөв болон үлдэгдлийг өөрчлөхгүй.

### Инвариантууд

- I1: `gumballs >= 0`

- I2: `state == SOLD_OUT <=> gumballs == 0`

- I3: `hasCoin == true <=> state == READY`

FSM диаграмыг өгөгдсөн спецификацид үндэслэн боловсруулсан бөгөөд бүх үндсэн шилжилт, guard нөхцөл болон үл тоомсорлогдох шилжилтүүдийг тусгасан.

## Хэсэг B — Шилжилтийн 100% хамралттай тест

### Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | Эхлэл | Constructor | n > 0 | IDLE | initialIdle |
| 2 | Эхлэл | Constructor | n == 0 | SOLD_OUT | initialSoldOut |
| 3 | IDLE | insertCoin | — | READY | idleInsertCoin |
| 4 | IDLE | ejectCoin | — | IDLE | idleEjectCoin |
| 5 | IDLE | turnCrank | — | IDLE | idleTurnCrank |
| 6 | IDLE | refill(2) | n > 0 | IDLE | idleRefill |
| 7 | READY | insertCoin | — | READY | readyInsertCoin |
| 8 | READY | ejectCoin | — | IDLE | readyEjectCoin |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankToIdle |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankToSoldOut |
| 11 | READY | refill(2) | n > 0 | READY | readyRefill |
| 12 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOutInsertCoin |
| 13 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOutEjectCoin |
| 14 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOutTurnCrank |
| 15 | SOLD_OUT | refill(2) | n > 0 | IDLE | soldOutRefill |
| 16 | IDLE | refill(n) | n <= 0 | IDLE | invalidRefill |

### Тестийн үр дүн

```text

Tests run: 16, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

Total time: 4.445 s

```

- Үндсэн шилжилт: 13/13

- Эхлэлийн шилжилт: 2/2

- Нэмэлт буруу оролтын тест: 1

- Шилжилтийн хамралт: 100%

Нотолгоо: [results/mvn-test-B.txt](results/mvn-test-B.txt)

### Юу баталсан, юу баталж чадаагүй вэ?

Бүх үндсэн шилжилтийг тестэлж, шалгасан төлөв, буцаах утга болон үлдэгдэл хүлээгдэж буй үр дүнтэй тохирч байгааг баталсан. Гэвч шилжилтийн 100% хамралт нь бүх боломжит үйлдлийн дараалал болон инвариантууд зөв байгааг бүрэн батлахгүй. Иймээс дараагийн хэсэгт bounded model checker ашиглан инвариантуудыг шалгана.

## Хэсэг C — Мини bounded model checker

ExplorerTest.java файлд JUnit ашиглан bounded model checker хэрэгжүүлсэн.

### Хайлтын тохиргоо

- Event: insertCoin, ejectCoin, turnCrank, refill(2)

- Эхний бохины тоо: 0, 1, 3

- Хайлтын гүн: 0–5

- Хайлтын арга: Iterative deepening

- Шалгасан инвариант: I1, I2, I3

### Checker-ийн үр дүн

```text

Total sequences: 4095

Violating sequences: 196

Shortest counterexample: Initial gumballs: 1, Sequence: [insertCoin, turnCrank], Violated: I3

Tests run: 1, Failures: 1, Errors: 0, Skipped: 0

BUILD FAILURE

```

Нийт 4095 дарааллаас 196 дараалалд инвариантын зөрчил илэрсэн.

Нотолгоо: [results/checker-bug.txt](results/checker-bug.txt)

### Хамгийн богино сөрөг жишээ

1. Нэг бохьтой машин үүсгэнэ.

2. insertCoin() — READY төлөвт шилжинэ.

3. turnCrank() — SOLD_OUT төлөвт шилжинэ.

Сүүлийн бохийг гаргасны дараа hasCoin утга true хэвээр үлдсэн тул I3 инвариант зөрчигдсөн.

### Хэсэг B яагаад алдааг илрүүлээгүй вэ?

Хэсэг B-ийн readyTurnCrankToSoldOut тест нь очих төлөв, бохины үлдэгдэл болон гаргасан бохины тоог шалгасан боловч hasCoin утгыг шалгаагүй. Иймээс шилжилтийн 100% хамралттай байсан ч инвариантын зөрчлийг илрүүлээгүй. Харин model checker бүх богино дарааллын эцсийн төлөвт инвариантуудыг шалгаснаар уг алдааг илрүүлсэн.

## Хэсэг D — Алдаа засах ба дахин баталгаажуулах

### D1 — Регресс тест (RED)

Checker-ийн илрүүлсэн хамгийн богино сөрөг жишээнд үндэслэн `regressionLastGumballClearsCoin` тестийг нэмсэн.

Уг тест нь нэг бохьтой машинд зоос оруулж, сүүлийн бохийг авсны дараа hasCoin утга false болсон эсэхийг шалгана.

```text

Tests run: 17, Failures: 1, Errors: 0, Skipped: 0

Expected: false

Actual: true

BUILD FAILURE

Total time: 6.153 s

```

Регресс тест нь I3 инвариантын зөрчлийг дахин илрүүлсэн. Үндсэн кодыг энэ шатанд өөрчлөөгүй.

Нотолгоо: [results/mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

### D2 — Алдаа засах (GREEN)

GumballMachine.java файлын turnCrank() функцэд hasCoin = false мөрийг if нөхцөлийн гадна байрлуулж алдааг зассан.

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..89a8d67 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,10 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
-        if (gumballs > 0) {
-            hasCoin = false;
+        
+	hasCoin = false;
+	if (gumballs > 0) {
+            
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Ингэснээр бохь амжилттай гаргах бүрд зоосны төлөв цэвэрлэгдэж, I3 инвариант хангагдсан.

### Model checker-ийн эцсийн үр дүн

```text

Total sequences: 4095

Violating sequences: 0

Shortest counterexample: null

Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

Total time: 5.049 s

```

Нотолгоо: [results/checker-clean.txt](results/checker-clean.txt)

### Бүх тестийн эцсийн үр дүн

```text

Tests run: 18, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

Total time: 5.996 s

```

Нотолгоо: [results/mvn-test-final.txt](results/mvn-test-final.txt)

### RED → GREEN харьцуулалт

| Үзүүлэлт | RED | GREEN |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Зөрчилгүй дараалал | 3899 | 4095 |
| Регресс тест | FAIL | PASS |
| Model checker | FAIL | PASS |

### Bounded model checker-ийн хязгаарлалт

Checker нь зөвхөн 0–5 урттай дараалал, 0, 1, 3 гэсэн эхний бохины тоо болон дөрвөн event-ийг шалгасан. Refill үйлдэлд зөвхөн 2 гэсэн утгыг ашигласан. Иймээс бүх боломжит урттай дараалал болон бүх оролтын утгад систем алдаагүй гэдгийг бүрэн батлахгүй.

## Дүгнэлт

Энэхүү лабораторийн ажлаар Gumball Machine системийн FSM загварыг байгуулж, төлөвийн шилжилтүүдийг тодорхойлсон. JUnit ашиглан 16 тест бичиж, үндсэн шилжилтийн 100 хувийн хамралтыг хангасан. Гэвч шилжилтийн бүрэн хамралт нь бүх инвариант хангагдаж байгааг батлахгүй болохыг туршилтаар харуулсан. Bounded model checker ашиглан 4095 дарааллыг шалгаж, 196 дараалалд инвариантын зөрчил илрүүлсэн. Хамгийн богино сөрөг жишээнд үндэслэн регресс тест бичиж, алдааг дахин баталгаажуулсан. Үндсэн кодыг зассаны дараа 4095 дараалалд зөрчил илрээгүй бөгөөд нийт 18 тест амжилттай ажилласан. Гэхдээ bounded checking нь хязгаарлагдмал хайлт тул системийн бүх боломжит үйлдлийг бүрэн баталгаажуулахгүй. TLA+ зэрэг формаль загварчлалын хэрэгсэл нь системийн төлөв, шилжилт, инвариантуудыг формаль байдлаар тодорхойлж, загварын шинж чанаруудыг илүү системтэй шалгах боломж олгодог.

## AI ашиглалт

ChatGPT-ийг FSM загвар боловсруулах, JUnit тестийн бүтэц гаргах болон bounded model checker хэрэгжүүлэхэд ашигласан. Мөн илэрсэн алдааны шалтгааныг тайлбарлах, регресс тест боловсруулахад ашигласан. Кодыг өөрийн компьютер дээр ажиллуулж, бодит үр дүнг шалгасан. Maven-ийн гаралтыг нотолгооны файлд хадгалсан. README-д бодит тестийн үр дүнг тусгасан бөгөөд үр дүнг зохиогоогүй.




## Нэмэлт даалгавар — AI загварын шинжилгээ

AI-аар боловсруулсан FSM загварыг спецификацитай тулган шалгасан. Загвар нь 3 төлөв, 13 үндсэн шилжилт, 2 эхлэлийн шилжилтийг бүрэн тусгасан. Guard нөхцөл болон үл тоомсорлогдох шилжилтүүдийг зөв дүрсэлсэн. Нэмэлт I4 инвариант нь overflow үүсэхгүй нөхцөлд dispensed >= 0 байна. Нэмэлт I5 инвариант нь initialGumballs + totalRefilled == gumballs + dispensed гэсэн бохины тооны тэнцэл юм. Эдгээрийг одоогийн checker-д хэрэгжүүлээгүй бөгөөд цаашид шалгалтыг өргөтгөх боломжтой. AI-ийн үр дүнг спецификаци болон бодит тестийн гаралттай тулган баталгаажуулах шаардлагатай гэж дүгнэсэн.
