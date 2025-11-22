package com.avito.api;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class ItemPostTests extends BaseTest {

    @Test
    @DisplayName("TC-1.1: Создание объявления с валидными данными")
    void createItemValidData() {
        int sellerId = 123456;

        String jsonBody = """
                {
                  "sellerID": %d,
                  "name": "Test Item",
                  "price": 1000,
                  "statistics": {
                    "likes": 0,
                    "viewCount": 0,
                    "contacts": 0
                  }
                }
                """.formatted(sellerId);

        String itemId = given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/api/1/item")
                .then()
                .statusCode(200)
                .body("sellerID", equalTo(sellerId))
                .body("name", equalTo("Test Item"))
                .body("price", equalTo(1000))
                .extract()
                .path("id");

        // Проверка GET
        given()
                .pathParam("id", itemId)
                .when()
                .get("/api/1/item/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(itemId));
    }

    @Test
    @DisplayName("TC-1.2: Создание объявления с sellerID = null")
    void createItemWithNullSellerId() {
        String jsonBody = """
                {
                  "sellerID": null,
                  "name": "Test Item",
                  "price": 1000,
                  "statistics": {
                    "likes": 0,
                    "viewCount": 0,
                    "contacts": 0
                  }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/api/1/item")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("TC-1.3: Создание объявления с отрицательной ценой")
    void createItemWithNegativePrice() {
        String jsonBody = """
                {
                  "sellerID": 123456,
                  "name": "Test Item",
                  "price": -100,
                  "statistics": {
                    "likes": 0,
                    "viewCount": 0,
                    "contacts": 0
                  }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/api/1/item")
                .then()
                .statusCode(400);
    }
}
