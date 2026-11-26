package com.medassist.common.config;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CorsPropertiesTest {

    @Test
    void trimsAndDropsBlankOrigins() {
        var properties = new CorsProperties(Arrays.asList(" http://localhost:5173 ", "", "  "));

        assertThat(properties.allowedOrigins()).containsExactly("http://localhost:5173");
    }

    @Test
    void nullMeansNoOrigins() {
        assertThat(new CorsProperties(null).allowedOrigins()).isEmpty();
    }

    @Test
    void rejectsWildcards() {
        assertThatIllegalArgumentException().isThrownBy(() -> new CorsProperties(List.of("*")));
        assertThatIllegalArgumentException().isThrownBy(() -> new CorsProperties(List.of("https://*.example.com")));
    }
}
