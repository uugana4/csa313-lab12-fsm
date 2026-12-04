package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Мини bounded model checker: гүн 0..5, эхний бохь 0/1/3, 4 event-ийн БҮХ дарааллыг
// гүйцэтгээд I1, I2, I3 инвариантуудыг шалгана. Гүнийг 0, 1, 2, ... гэж өсгөдөг тул
// олдсон ЭХНИЙ зөрчил нь хамгийн богино сөрөг жишээ байна.
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    // Зөрчигдсөн инвариантуудын жагсаалт (хоосон бол бүгд биелсэн)
    static String violated(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1");
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2");
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) v.add("I3");
        return String.join(",", v);
    }

    static String describe(int initial, int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return "эхний бохь=" + initial + ", дараалал=" + names;
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0;
        int violations = 0;
        String first = null;

        System.out.println("=== Bounded model checker (гүн 0.." + MAX_DEPTH + ") ===");
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = 1;
            for (int i = 0; i < depth; i++) count *= EVENTS.length;
            int depthChecked = 0;
            int depthViolations = 0;
            for (int initial : INITIALS) {
                for (int code = 0; code < count; code++) {
                    int[] seq = new int[depth];
                    int c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = c % EVENTS.length;
                        c /= EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(initial);
                    for (int e : seq) apply(m, e);
                    depthChecked++;
                    String v = violated(m);
                    if (!v.isEmpty()) {
                        depthViolations++;
                        if (first == null) {
                            first = describe(initial, seq) + ", зөрчигдсөн инвариант=" + v
                                    + ", гүн=" + depth;
                        }
                    }
                }
            }
            checked += depthChecked;
            violations += depthViolations;
            System.out.println("гүн " + depth + ": шалгасан " + depthChecked
                    + ", зөрчилтэй " + depthViolations);
        }
        System.out.println("НИЙТ шалгасан дараалал (хоосон дарааллыг оруулаад): " + checked);
        System.out.println("НИЙТ шалгасан дараалал (хоосон дарааллыг тоолохгүй): " + (checked - INITIALS.length));
        System.out.println("НИЙТ зөрчилтэй дараалал: " + violations);
        if (first != null) {
            System.out.println("ХАМГИЙН БОГИНО СӨРӨГ ЖИШЭЭ: " + first);
        } else {
            System.out.println("Гүн " + MAX_DEPTH + " хүртэл зөрчил олдсонгүй");
        }

        assertEquals(0, violations, "Инвариант зөрчигдлөө. Сөрөг жишээ: " + first);
    }
}
