package com.avito.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class ItemGetTests extends BaseTest {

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
    @DisplayName("TC-2.1: Получение существующего объявления по валидному id")
    void getExistingItemById() {
        given()
                .pathParam("id", existingItemId)
                .when()
                .get("/api/1/item/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(existingItemId));
    }

    @Test
    @DisplayName("TC-2.2: Получение объявления по несуществующему id")
    void getItemByNonExistingId() {
        given()
                .pathParam("id", "nonExistingId123")
                .when()
                .get("/api/1/item/{id}")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("TC-2.3: Получение объявления с некорректным форматом id")
    void getItemByInvalidIdFormat() {
        given()
                .pathParam("id", "abc123")
                .when()
                .get("/api/1/item/{id}")
                .then()
                .statusCode(400);
    }
}
