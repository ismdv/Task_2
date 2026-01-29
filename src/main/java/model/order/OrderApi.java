package model.order;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class OrderApi {


    @Step("Send GET request to api/ingredients")
    public Ingredients sendGetIngredients() {
        Ingredients ingredients = given()
                .header("Content-type", "application/json")
                .get("api/ingredients")
                .body().as(Ingredients.class);
        return ingredients;
    }

    @Step("Convert ingredients to List of HashCode")
    public List<String> toListHashCode(Ingredients ingredients) {
        List<String> list = new ArrayList<>();
        for (Ingredient ingHash : ingredients.getData()) {
            list.add(ingHash.get_id());
        }
        return list;
    }

    @Step("Send POST request to api/orders")
    public Response sendPostOrders(Order order) {
        return given()
                .contentType(JSON)
                .and()
                .body(order)
                .when()
                .post("/api/orders");
    }



    @Step("Send GET request to api/orders")
    public Response sendGetAllOrders(String token) {
        return given()
                .header("Authorization", token)
                .get("api/orders");
    }
    }

