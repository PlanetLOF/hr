package com.acme.hr.shared.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTest {

    @Test
    void allowsRequestsUpToTheLimitPerClient() {
        RateLimitFilter filter = new RateLimitFilter(true, 3);

        assertThat(filter.tryAcquire("10.0.0.1")).isTrue();
        assertThat(filter.tryAcquire("10.0.0.1")).isTrue();
        assertThat(filter.tryAcquire("10.0.0.1")).isTrue();
        assertThat(filter.tryAcquire("10.0.0.1")).isFalse();
    }

    @Test
    void tracksClientsIndependently() {
        RateLimitFilter filter = new RateLimitFilter(true, 1);

        assertThat(filter.tryAcquire("10.0.0.1")).isTrue();
        assertThat(filter.tryAcquire("10.0.0.1")).isFalse();
        assertThat(filter.tryAcquire("10.0.0.2")).isTrue();
    }

    @Test
    void onlyFiltersApiPaths() {
        RateLimitFilter filter = new RateLimitFilter(true, 10);

        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/api/v1/employees"))).isFalse();
    }

    @Test
    void doesNothingWhenDisabled() {
        RateLimitFilter filter = new RateLimitFilter(false, 1);

        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/api/v1/employees"))).isTrue();
    }
}
