package com.klopotenko.solidgate.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.klopotenko.solidgate.config.SolidgateCredentials;
import org.junit.jupiter.api.Test;

class SolidgateSignatureGeneratorTest {

    @Test
    void signsTheExactRequestBodyUsingSolidgateAlgorithm() {
        var credentials = new SolidgateCredentials("public-key", "secret-key");
        var generator = new SolidgateSignatureGenerator(credentials);
        var exactJsonBody = "{\"order_id\":\"order-123\",\"amount\":1020}";

        var signature = generator.generate(exactJsonBody);

        assertThat(signature).isEqualTo(
                "NjBiMmJmZDUwN2Q2ZTQwNDI1YzA0MDNiZTk0NDliNGI4MmY5MmY4ZmJmZjNlMDlhMjE5MWM5Y2UxNjQ5NDQ3OTNiMWVkZTBjYzgzZWQ4ZDA3ODIwY2JhYmQ5ZjJjYmJlZDc5YjY5ODlmYjUxOWJjZjYzNWIzNjUxOWM0MzM2ZjA=");
    }
}
