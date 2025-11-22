package com.avito.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class SellerItemsTests extends BaseTest {

    private static final int sellerIdWithItems = 777777;

    @BeforeAll
    static void setupItems() {
        for (int i = 0; i < 2; i++) {
            String jsonBody = """
                    {
                      "sellerID": %d,
                      "name": "Item %d",
                      "price": 1000,
                      "statistics": {
                        "likes": 0,
                        "viewCount": 0,
                        "contacts": 0
                      }
                    }
                    """.formatted(sellerIdWithItems, i);

            given()
                    .contentType("application/json")
                    .body(jsonBody)
                    .when()
                    .post("/api/1/item")
                    .then()
                    .statusCode(200);
        }
    }

    @Test
    @DisplayName("TC-3.1: Получение списка объявлений по существующему sellerID")
    void getItemsBySellerId() {
        given()
                .pathParam("sellerID", sellerIdWithItems)
                .when()
                .get("/api/1/{sellerID}/item")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("sellerId", everyItem(equalTo(sellerIdWithItems)));
    }

    @Test
    @DisplayName("TC-3.2: Продавец без объявлений (пустой список)")
    void getItemsBySellerWithoutAds() {
        int sellerIdNoAds = 888888;
        given()
                .pathParam("sellerID", sellerIdNoAds)
                .when()
                .get("/api/1/{sellerID}/item")
                .then()
                .statusCode(200)
                .body("", empty());
    }
}
