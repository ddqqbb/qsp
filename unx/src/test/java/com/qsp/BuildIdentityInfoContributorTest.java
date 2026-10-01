package com.qsp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.info.Info;

class BuildIdentityInfoContributorTest {
    @Test
    void exposesOnlyTheApprovedRuntimeFields() {
        Info.Builder builder = new Info.Builder();
        new BuildIdentityInfoContributor().contribute(builder);
        Map<String, Object> details = builder.build().getDetails();
        assertEquals(3, details.size());
        assertTrue(details.containsKey("applicationVersion"));
        assertTrue(details.containsKey("sourceRevision"));
        assertTrue(details.containsKey("buildIdentityHash"));
    }
}
