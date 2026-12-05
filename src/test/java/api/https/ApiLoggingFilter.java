package api.https;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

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
            long elapsedNanos = System.nanoTime() - startTime;
            long elapsedMs = elapsedNanos / 1_000_000;
            attachResponseTime(method, uri, elapsedNanos,
                    "HTTP status: " + response.statusCode());

            if (response.statusCode() >= 400) {
                logger.warn("API response received | method={} uri={} status={} durationMs={}",
                        method, uri, response.statusCode(), elapsedMs);
            } else {
                logger.info("API response received | method={} uri={} status={} durationMs={}",
                        method, uri, response.statusCode(), elapsedMs);
            }
            return response;
        } catch (RuntimeException e) {
            long elapsedNanos = System.nanoTime() - startTime;
            long elapsedMs = elapsedNanos / 1_000_000;
            attachResponseTime(method, uri, elapsedNanos,
                    "Request failed before receiving a response: " + e.getClass().getSimpleName());
            logger.error("API request failed before receiving a response | method={} uri={} durationMs={} cause={}",
                    method, uri, elapsedMs, e.getClass().getSimpleName());
            throw e;
        }
    }

    private static void attachResponseTime(String method, String uri, long elapsedNanos, String result) {
        String elapsed = String.format(Locale.ROOT, "%.2f ms", elapsedNanos / 1_000_000.0);
        try {
            Allure.addAttachment(
                    "API response time | " + method + " " + uri + " | " + elapsed,
                    "text/plain",
                    "Method: " + method + "\n"
                            + "URI: " + uri + "\n"
                            + result + "\n"
                            + "Response time: " + elapsed
            );
        } catch (RuntimeException e) {
            logger.warn("Could not attach API response time to Allure | method={} uri={} cause={}",
                    method, uri, e.getClass().getSimpleName(), e);
        }
    }
}
