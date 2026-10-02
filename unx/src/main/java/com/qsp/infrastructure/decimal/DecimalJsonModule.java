package com.qsp.infrastructure.decimal;

import com.qsp.common.decimal.DecimalStrings;
import java.math.BigDecimal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.StdSerializer;

/** Registers the API DecimalString contract with Spring's JSON mapper. */
@Configuration(proxyBeanMethods = false)
public class DecimalJsonModule {

    @Bean
    SimpleModule decimalStringModule() {
        SimpleModule module = new SimpleModule("qsp-decimal-string");
        module.addSerializer(BigDecimal.class, new DecimalSerializer());
        module.addDeserializer(BigDecimal.class, new DecimalDeserializer());
        return module;
    }

    private static final class DecimalSerializer extends StdSerializer<BigDecimal> {
        private DecimalSerializer() {
            super(BigDecimal.class);
        }

        @Override
        public void serialize(BigDecimal value, JsonGenerator generator, SerializationContext context) {
            generator.writeString(DecimalStrings.format(value));
        }
    }

    private static final class DecimalDeserializer extends StdDeserializer<BigDecimal> {
        private DecimalDeserializer() {
            super(BigDecimal.class);
        }

        @Override
        public BigDecimal deserialize(JsonParser parser, DeserializationContext context) {
            if (parser.currentToken() != JsonToken.VALUE_STRING) {
                return context.reportInputMismatch(BigDecimal.class, "DecimalString must be a JSON string");
            }
            try {
                return DecimalStrings.parse(parser.getText());
            } catch (IllegalArgumentException exception) {
                return context.reportInputMismatch(BigDecimal.class, "Invalid plain DecimalString");
            }
        }
    }
}
