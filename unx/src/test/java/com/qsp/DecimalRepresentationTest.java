package com.qsp;

import com.qsp.common.decimal.DecimalStrings;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class DecimalRepresentationTest {

    private record DecimalFixture(BigDecimal value) {
    }

    @Autowired
    private JsonMapper mapper;

    @Test
    void exactPlainStringsRoundTripThroughSpringMapper() {
        for (String value : List.of(
                "12345678901234567890.123456789012345678",
                "999999999999999999999999999999999999.999999999999999999",
                "0.000000000000000000000000000000000001",
                "-987654321.123456789012345678",
                "9007199254740993",
                "9007199254740993.000000000000000001")) {
            BigDecimal decimal = DecimalStrings.parse(value);
            String json = mapper.writeValueAsString(new DecimalFixture(decimal));
            assertEquals("{\"value\":\"" + value + "\"}", json);
            assertFalse(json.contains("E"));
            assertEquals(decimal, mapper.readValue(json, DecimalFixture.class).value());
            assertEquals(decimal, mapper.readValue("{\"value\":\"" + value + "\"}", DecimalFixture.class).value());
        }
    }

    @Test
    void zeroAndNegativeZeroUseCanonicalOutputWithoutRoundingOtherValues() {
        for (String zero : List.of("0", "0.0", "0.000", "-0.00")) {
            assertEquals("0", DecimalStrings.format(DecimalStrings.parse(zero)));
            assertEquals("{\"value\":\"0\"}", mapper.writeValueAsString(new DecimalFixture(new BigDecimal(zero))));
        }
        assertEquals("{\"value\":\"0.00000001\"}",
                mapper.writeValueAsString(new DecimalFixture(new BigDecimal("1E-8"))));
        assertEquals("{\"value\":\"1.2300\"}",
                mapper.writeValueAsString(new DecimalFixture(new BigDecimal("1.2300"))));
    }

    @Test
    void malformedAndNonPlainDecimalStringsAreRejected() {
        for (String invalid : List.of("NaN", "Infinity", "-Infinity", "1,234.5", "abc", "", " ",
                "1E-8", "1e8", "1.2x", "+1", "01", "1.", ".1", "--1", " 1", "1 ")) {
            assertThrows(IllegalArgumentException.class, () -> DecimalStrings.parse(invalid), invalid);
            String json = mapper.writeValueAsString(java.util.Map.of("value", invalid));
            assertThrows(RuntimeException.class, () -> mapper.readValue(json, DecimalFixture.class), invalid);
        }
    }

    @Test
    void jsonNumbersAndOtherTokenTypesAreNotDecimalStrings() {
        for (String json : List.of("{\"value\":123.456789}", "{\"value\":9007199254740993}",
                "{\"value\":true}", "{\"value\":[]}")) {
            assertThrows(RuntimeException.class, () -> mapper.readValue(json, DecimalFixture.class), json);
        }
    }

    @Test
    void existingInstantJsonBehaviorRemainsUnchanged() {
        Instant instant = Instant.parse("2026-09-30T12:34:56.789Z");
        assertEquals("\"2026-09-30T12:34:56.789Z\"", mapper.writeValueAsString(instant));
        assertEquals(instant, mapper.readValue("\"2026-09-30T12:34:56.789Z\"", Instant.class));
    }
}
