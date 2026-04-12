package flik;

import org.junit.Test;
import static org.junit.Assert.*;

public class testFilk {

    @Test
    public void testFilk1() {
        for (int i = 0, j = 0; i < 500; i++, j++) {
            String message = String.format("i:%d not same as j:%d ??", i, j);
            assertTrue(message, Flik.isSameNumber(i, j));
        }
    }
}
