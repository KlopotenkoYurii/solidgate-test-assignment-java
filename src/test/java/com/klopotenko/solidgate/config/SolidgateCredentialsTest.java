package com.klopotenko.solidgate.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SolidgateCredentialsTest {

    @Test
    void loadsCredentialsFromExpectedEnvironmentVariables() {
        var environment = Map.of(
                "SOLIDGATE_PUBLIC_KEY", "test-public-key",
                "SOLIDGATE_SECRET_KEY", "test-secret-key");

        var credentials = SolidgateCredentials.from(environment);

        assertThat(credentials.merchant()).isEqualTo("test-public-key");
        assertThat(credentials.secretKey()).isEqualTo("test-secret-key");
    }

    @Test
    void doesNotExposeCredentialsInStringRepresentation() {
        var credentials = new SolidgateCredentials("test-public-key", "test-secret-key");

        assertThat(credentials.toString())
                .doesNotContain("test-public-key")
                .doesNotContain("test-secret-key");
    }

    @ParameterizedTest(name = "rejects invalid value for {0}")
    @MethodSource("invalidEnvironments")
    void rejectsMissingOrBlankCredentials(String variableName, Map<String, String> environment) {
        assertThatIllegalStateException()
                .isThrownBy(() -> SolidgateCredentials.from(environment))
                .withMessageContaining(variableName);
    }

    private static Stream<Arguments> invalidEnvironments() {
        return Stream.of(
                Arguments.of("SOLIDGATE_PUBLIC_KEY", Map.of("SOLIDGATE_SECRET_KEY", "test-secret-key")),
                Arguments.of(
                        "SOLIDGATE_SECRET_KEY",
                        Map.of("SOLIDGATE_PUBLIC_KEY", "test-public-key", "SOLIDGATE_SECRET_KEY", "  ")));
    }
}
