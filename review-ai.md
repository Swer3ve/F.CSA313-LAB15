# AI review — PR #1 (feat: multiply and divide with tests)

Хэрэгсэл: Claude (Anthropic), 2026-12-18. PR #1-ийн diff-ийг (`Calculator.java`, `CalculatorTest.java`)
`review-checklist.md`-ийн 6 чиглэлээр шалгуулсан. Доорх нь AI-ийн гаралт. Олдвор бүрийн шийдвэрийг
(хүлээн зөвшөөрсөн / няцаасан + үндэслэл) PR #1-ийн inline сэтгэгдэлд бичсэн.

| # | Байршил | Checklist-ийн чиглэл | AI-ийн олдвор |
|---|---------|----------------------|---------------|
| AI-1 | `Calculator.java` — `return a / b;` | 1. Зөв байдал | `divide(Integer.MIN_VALUE, -1)` нь int overflow болж `Integer.MIN_VALUE`-ийг чимээгүй буцаана. Тестгүй, Javadoc-д дурдаагүй. |
| AI-2 | `Calculator.java` — `return a * b;` | 1. Зөв байдал | `multiply(Integer.MAX_VALUE, 2)` нь `-2` буцаана (overflow). `Math.multiplyExact` ашиглах эсвэл баримтжуулахыг санал болгож байна. |
| AI-3 | `CalculatorTest.java` — divide тестүүд | 2. Тестүүд | Хуваагдагч 0 байх `divide(0, 5)` болон сөрөг хуваагч `divide(7, -2)` гэсэн хязгаарын тохиолдол тестлэгдээгүй (BVA). |
| AI-4 | `CalculatorTest.java` — multiply тестүүд | 2. Тестүүд | Хоёр сөрөг тооны үржвэр `multiply(-3, -4) == 12` (тэмдгийн дүрэм) тестлэгдээгүй. |
| AI-5 | `Calculator.java` — `throw new IllegalArgumentException(...)` | 5. Дизайн | 0-д хуваахад Java-гийн стандарт `ArithmeticException` илүү тохиромжтой байж магадгүй. |
| AI-6 | `CalculatorTest.java` — `divideByZeroThrows` | 3. Уншигдах байдал | `"0-д хуваах боломжгүй"` мессеж код болон тестэд давхардаж бичигдсэн; тогтмол (constant) болгох нь зүйтэй. |
| AI-7 | `results/*.txt` | 6. Процесс | PR-д кодын бус лог файлууд орсон нь PR-ын хэмжээг томруулж байна. |

## Хураангуй

- 4. Аюулгүй байдал: олдвор байхгүй (гадны оролт, нууц түлхүүр, мэдээлэл задруулах зүйл алга).
- CI ногоон, PR жижиг (~50 мөр код), commit мессеж `feat:` угтвартай, тайлбар юу/яагаад/хэрхэн гурвыг агуулсан.
