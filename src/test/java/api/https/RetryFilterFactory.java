package api.https;

import io.restassured.filter.Filter;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RetryFilterFactory {
    private static final Logger logger = LoggerFactory.getLogger(RetryFilterFactory.class);

    public static Filter retryFilter(
            int maxRetries,
            long backoffMs,
            int[] retryOnStatus) {

        return (req, res, ctx) -> {

            int attempt = 0;

            while (true) {

                try {

                    Response response = ctx.next(req, res);

                    if (response == null) {

                        throw new RuntimeException("Response is null");

                    }

                    int sc = response.statusCode();

                    if (!shouldRetry(
                            sc,
                            retryOnStatus)
                            || attempt >= maxRetries) {

                        return response;
                    }
                    logger.warn("Retrying API request | method={} uri={} status={} attempt={} maxRetries={}",
                            req.getMethod(), req.getURI(), sc, attempt + 1, maxRetries);


                } catch (Exception e) {

                    logger.warn("API request attempt {} failed | method={} uri={} cause={}",
                            attempt, req.getMethod(), req.getURI(), e.getClass().getSimpleName());

                    if (attempt >= maxRetries) {
                        throw e;
                    }

                }
                attempt++;
                sleep(backoffMs * attempt);

            }

        };

    }

    private static boolean shouldRetry(int status, int[] retryon) {
        for (int s : retryon) if (s == status) return true;
        return false;
    }


    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}