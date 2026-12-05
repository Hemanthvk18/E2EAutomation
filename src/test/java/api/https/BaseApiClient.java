package api.https;

import api.model.request.LoginRequest;
import auth.AuthContext;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import utilities.ConfigReader;
import io.restassured.response.Response;

import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

//Common helpers for all API clients.

public abstract class BaseApiClient {
    private static final Logger logger = LoggerFactory.getLogger(BaseApiClient.class);

    protected final ConfigReader cfg;
    private final String baseUrl = ConfigReader.getConfigReader().getBaseUrl();

    protected BaseApiClient() {
        this.cfg = ConfigReader.getConfigReader();
    }


    public Response postLogin(String path, LoginRequest request) {
        //Rest assured sees LoginRequest object, it will automatically convert it to JSON format and send it in the request body

        return
                given()
                        .spec(RestAssuredConfigFactory.get(cfg.getUrl(), cfg.httpTimeout(), cfg.logonFailureOnly()))
                        .baseUri(baseUrl)
                        .contentType(ContentType.JSON)
                        .body(request)                      //SERIALIZATION (Java Object → JSON)
                        .log().ifValidationFails(LogDetail.URI)

                        .when()
                        .post(path)

                        .then()
                        .extract().response();
  }

    protected Response postJson(String path, Object payload) {

        String token = AuthContext.getBearerToken();

        if (token == null) {

            throw new IllegalStateException(
                    "Bearer token is null for thread: "
                            + Thread.currentThread().getName());
        }

        return given()
                .spec(RestAssuredConfigFactory.get(cfg.getUrl(), cfg.httpTimeout(), cfg.logonFailureOnly()))
                .baseUri(baseUrl)
                .header("Authorization", token)
                .contentType("application/json")
                .body(payload)
                .log().ifValidationFails(LogDetail.URI)
                .post(path)
                .then()
                .extract().response();

    }

    /**
     * For endpoints expecting multipart, optionally with JSON field named "data" and files.
     */

    protected Response postMultipart(
            String path,
            Map<String, String> textParts,
            Map<String, File> fileParts

    ) {
        Response response = null;

        RequestSpecification spec = given()
                .spec(RestAssuredConfigFactory.get(
                        cfg.getUrl(),
                        cfg.httpTimeout(),
                        cfg.logonFailureOnly()
                ))
                .log().ifValidationFails(LogDetail.URI)
                .header("Authorization", AuthContext.getBearerToken());

        if (textParts != null) {
            textParts.forEach(spec::multiPart);
        }

        if (fileParts != null) {
            fileParts.forEach(spec::multiPart);
        }

        try {
            response =
                    given(spec)
                            .when()
                            .post(path);

        } catch (Exception e) {
            System.out.println(
                    "POST FAILED THREAD:"
                            + Thread.currentThread().getName());

            e.printStackTrace();
            throw e;
        }

        System.out.println(
                "RESPONSE OBJECT: "
                        + response);

        if (response != null) {
            System.out.println("STATUS CODE: "

                    + response.statusCode());
        }

        return response;
    }

    protected void validateSuccessfulResponse(
            Response response,
            String operation) {

        if (response == null) {
            throw new RuntimeException(operation + " returned null response");
        }

        try {
            response.then()
                    .log().ifValidationFails(LogDetail.STATUS)
                    .assertThat()
                    .statusCode(allOf(greaterThanOrEqualTo(200), lessThan(300)));
            logger.info("{} HTTP status validation passed | status={}", operation, response.statusCode());
        } catch (AssertionError e) {
            logger.error("{} HTTP status validation failed | status={}", operation, response.statusCode());
            throw new RuntimeException(
                    operation + " failed with status " + response.statusCode()
                            + ", response=" + response.asString(),
                    e);
        }
    }

    protected void validateResponseSchema(
            Response response,
            String schemaPath,
            String operation) {
        try {
            response.then()
                    .log().ifValidationFails(LogDetail.STATUS)
                    .assertThat()
                    .body(matchesJsonSchemaInClasspath(schemaPath));
            logger.info("{} response schema validation passed | schema={}", operation, schemaPath);
        } catch (AssertionError e) {
            logger.error("{} response schema validation failed | schema={}", operation, schemaPath);
            throw new AssertionError(
                    operation + " response did not match schema '" + schemaPath + "': " + e.getMessage(),
                    e);
        }
    }

}