package ru.edu.configlang;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TranspilerTest {

    @Test
    public void testMathConfiguration() {
        String input = "const pi = 3.14;\n@{\n  math = $pi$;\n}";
        String expected = "<config>\n  <dict>\n    <item name=\"math\">3.14</item>\n  </dict>\n</config>\n";
        assertEquals(expected, Main.transpile(input));
    }

    @Test
    public void testNetworkConfiguration() {
        String input = "const port = 8080.0;\n@{\n  server = @{\n    port = $port$;\n  };\n}";
        String expected = "<config>\n  <dict>\n    <item name=\"server\">\n" +
                "      <dict>\n        <item name=\"port\">8080.0</item>\n" +
                "      </dict>\n    </item>\n  </dict>\n</config>\n";
        assertEquals(expected, Main.transpile(input));
    }

    @Test
    public void testGameConfiguration() {
        String input = "С Настройки игры\nconst speed = 1.5;\n@{\n  player = @{\n    speed = $speed$;\n  };\n}";
        String expected = "<config>\n  <dict>\n    <item name=\"player\">\n" +
                "      <dict>\n        <item name=\"speed\">1.5</item>\n" +
                "      </dict>\n    </item>\n  </dict>\n</config>\n";
        assertEquals(expected, Main.transpile(input));
    }
}