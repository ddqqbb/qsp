package com.qsp;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

@Component
public final class BuildIdentityInfoContributor implements InfoContributor {
    @Override
    public void contribute(Info.Builder builder) {
        Properties values = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/META-INF/qsp-build-info.properties")) {
            if (input != null) {
                values.load(input);
            }
        } catch (IOException ignored) {
            // A missing build resource is represented explicitly, never inferred.
        }
        builder.withDetail("applicationVersion", values.getProperty("applicationVersion", "UNKNOWN"));
        builder.withDetail("sourceRevision", values.getProperty("sourceRevision", "UNKNOWN"));
        builder.withDetail("buildIdentityHash", values.getProperty("buildIdentityHash", "UNKNOWN"));
    }
}
