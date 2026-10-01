package com.qsp.architecture;

import com.qsp.QspApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

    @Test
    void verifiesCurrentModuleStructure() {
        ApplicationModules.of(QspApplication.class).verify();
    }
}
