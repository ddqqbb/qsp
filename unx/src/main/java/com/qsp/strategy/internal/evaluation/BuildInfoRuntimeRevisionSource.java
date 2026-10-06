package com.qsp.strategy.internal.evaluation;

import com.qsp.strategy.application.RuntimeRevisionSource;
import java.io.IOException;
import java.util.Properties;

/** Uses the same embedded sourceRevision resource as /actuator/info. */
public final class BuildInfoRuntimeRevisionSource implements RuntimeRevisionSource {
    @Override public String sourceRevision() {
        var values = new Properties();
        try (var input = getClass().getResourceAsStream("/META-INF/qsp-build-info.properties")) {
            if (input != null) values.load(input);
        } catch (IOException ignored) {
            return "UNKNOWN";
        }
        String revision = values.getProperty("sourceRevision", "UNKNOWN");
        return revision.isBlank() ? "UNKNOWN" : revision;
    }
}
