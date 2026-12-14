package com.rbl.spa.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * P-267 phase 3 (requirement 18): the RBL codec, and the token factory alongside it, are found by the library's
 * component scan only when Spring Uni Session is in the application's build.
 */
class RBLSessionPrincipalCodecConditionTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(UniSessionPlugInScan.class);

    @Test
    void withSpringUniSessionBothAreBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(RBLSessionPrincipalCodec.class);
            assertThat(context).hasSingleBean(RBLAuthenticationTokenFactory.class);
        });
    }

    @Test
    void withoutSpringUniSessionNeitherIsABean() {
        contextRunner
                .withClassLoader(new FilteredClassLoader("com.xeoscript.unisessions"))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(RBLSessionPrincipalCodec.class);
                    assertThat(context).doesNotHaveBean(RBLAuthenticationTokenFactory.class);
                });
    }

    /** Scans the library's package as its configuration does, limited to the two Spring Uni Session plug-ins. */
    @Configuration
    @ComponentScan(basePackages = "com.rbl.spa.auth", useDefaultFilters = false,
            includeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*\\.RBL(SessionPrincipalCodec|AuthenticationTokenFactory)"))
    static class UniSessionPlugInScan {
    }
}
