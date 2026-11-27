package api.https;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiLoggingFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpecification,
            FilterContext context) {
        String method = request.getMethod();
        String uri = request.getURI();
        long startTime = System.nanoTime();
        logger.info("API request started | method={} uri={}", method, uri);

        try {
            Response response = context.next(request, responseSpecification);
            long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

            if (response.statusCode() >= 400) {
                logger.warn("API response received | method={} uri={} status={} durationMs={}",
                        method, uri, response.statusCode(), elapsedMs);
            } else {
                logger.info("API response received | method={} uri={} status={} durationMs={}",
                        method, uri, response.statusCode(), elapsedMs);
            }
            return response;
        } catch (RuntimeException e) {
            long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
            logger.error("API request failed before receiving a response | method={} uri={} durationMs={} cause={}",
                    method, uri, elapsedMs, e.getClass().getSimpleName());
            throw e;
        }
    }
}
