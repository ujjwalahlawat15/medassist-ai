package com.medassist.common.api;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseTest {

    @Test
    void mapsPageMetadata() {
        var page = new PageImpl<>(List.of("a", "b"), PageRequest.of(1, 2), 5);

        PageResponse<String> response = PageResponse.from(page);

        assertThat(response.content()).containsExactly("a", "b");
        assertThat(response.page()).isEqualTo(new PageResponse.PageMetadata(1, 2, 5, 3));
    }

    @Test
    void mapsContentWithMapper() {
        var page = new PageImpl<>(List.of(1, 2), PageRequest.of(0, 20), 2);

        PageResponse<String> response = PageResponse.from(page, n -> "#" + n);

        assertThat(response.content()).containsExactly("#1", "#2");
        assertThat(response.page().totalPages()).isEqualTo(1);
    }

    @Test
    void pageBeyondLastReturnsEmptyContentWithTotals() {
        var page = new PageImpl<String>(List.of(), PageRequest.of(9, 20), 25);

        PageResponse<String> response = PageResponse.from(page);

        assertThat(response.content()).isEmpty();
        assertThat(response.page().totalElements()).isEqualTo(25);
        assertThat(response.page().number()).isEqualTo(9);
    }
}
