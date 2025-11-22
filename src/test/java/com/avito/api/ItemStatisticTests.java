package com.avito.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class ItemStatisticTests extends BaseTest {

    private static String existingItemId;

    @BeforeAll
    static void createItem() {
        String jsonBody = """
                {
                  "sellerID": 123456,
                  "name": "Test Item",
                  "price": 1000,
                  "statistics": {
                    "likes": 0,
                    "viewCount": 0,
                    "contacts": 0
                  }
                }
                """;

        existingItemId = given()
                .contentType("application/json")
                .body(jsonBody)
                .when()
                .post("/api/1/item")
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    @Test
    @DisplayName("TC-4.1: Получение статистики по существующему объявлению")
    void getStatisticByExistingItemId() {
        given()
                .pathParam("id", existingItemId)
                .when()
                .get("/api/1/statistic/{id}")
                .then()
                .statusCode(200)
                .body("likes", notNullValue())
                .body("viewCount", notNullValue())
                .body("contacts", notNullValue())
                .body("likes", greaterThanOrEqualTo(0))
                .body("viewCount", greaterThanOrEqualTo(0))
                .body("contacts", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("TC-4.2: Получение статистики по несуществующему id")
    void getStatisticByNonExistingId() {
        given()
                .pathParam("id", "nonExistingId123")
                .when()
                .get("/api/1/statistic/{id}")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("TC-4.3: Получение статистики с некорректным форматом id")
    void getStatisticByInvalidIdFormat() {
        given()
                .pathParam("id", "abc123")
                .when()
                .get("/api/1/statistic/{id}")
                .then()
                .statusCode(400);
    }
}
