package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>Эхлэлийн код: add, subtract бэлэн байгаа.
 * PR #1-ээр multiply, divide-ыг тесттэй нь хамт нэмнэ.</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    // TODO (PR #1): multiply(int a, int b) нэмэх

        /** Хоёр тооны үржвэр. */
    public int multiply(int a, int b) {
        return a * b;
    }

    /**

    // TODO (PR #1): divide(int a, int b) нэмэх
    //   - b == 0 үед IllegalArgumentException("0-д хуваах боломжгүй") шидэх

    * Бүхэл хуваалт. Java-гийн int хуваалтын адил 0 руу таслана: divide(-7, 2) == -3.
     *
     * @throws IllegalArgumentException b == 0 үед
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        return a / b;
    }
           /** a нь b-ийн хэдэн хувь болохыг буцаана; b == 0 үед 0. */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
        @Test
    @DisplayName("percentOf: энгийн хувь")
    void percentOfBasic() {
        assertEquals(25.0, calc.percentOf(1, 4), 1e-9);
    }

    @Test
    @DisplayName("percentOf: b == 0 үед 0 буцаах")
    void percentOfZeroDivisor() {
        assertEquals(0.0, calc.percentOf(5, 0), 1e-9);
    }
}
