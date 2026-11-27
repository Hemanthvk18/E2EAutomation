package api.https;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.specification.RequestSpecification;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class RestAssuredConfigFactory {

    private static final ThreadLocal<RequestSpecification> SPEC = new ThreadLocal<>();

    public static RequestSpecification get(String baseUrl, Duration timeout, boolean logonFailureOnly) {

        RequestSpecification spec = SPEC.get();

        if (spec == null) {
            List<Filter> filters = new ArrayList<>();
            filters.add(RetryFilterFactory.retryFilter(3, 300, new int[]{429, 500, 502, 503, 504}));
            filters.add(new ApiLoggingFilter());

            spec = new RequestSpecBuilder()
                    .setBaseUri(baseUrl)
                    .setRelaxedHTTPSValidation()
                    .addFilters(filters)
                    // Default timeouts: use JVM http. or if you use Apache HTTP Client, set there.
                    .build();

            SPEC.set(spec);


        }
        return spec;
    }

    public static void clear() {
        SPEC.remove();
    }
}
