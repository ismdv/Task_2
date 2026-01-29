import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import model.order.Order;
import model.order.OrderApi;
import model.user.User;
import model.user.UserApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static model.user.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class AllOrdersTest {
    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";
    }


    @Test
    @DisplayName("Проверка получения списка заказов пользователся с авторизацией") // имя теста
    @Description("Проверить ручку получения списка заказов  /api/orders/")
    public void getOrderAllTest() {
        User user = new User(EMAIL, PASSWORD, NAME);
        UserApi userApi = new UserApi();
        Response responseUser = userApi.sendPostRequest(user);
        accessToken = responseUser.path("accessToken").toString();
        OrderApi orderApi = new OrderApi();
        Random random = new Random();
        List<String> listIng = orderApi.toListHashCode(orderApi.sendGetIngredients());
        Order order = new Order(new String[]{
                listIng.get(random.nextInt(listIng.size())),
                listIng.get(random.nextInt(listIng.size())),
        });
        orderApi.sendPostOrders(order);
        Response responseAllOrders = orderApi.sendGetAllOrders(accessToken);
        responseAllOrders.then().assertThat()
                .body("success",equalTo(true))
                .body("orders",notNullValue())
                .body("total",notNullValue())
                .body("totalToday",notNullValue())
                .and()
                .statusCode(SC_OK);

    }

    @Test
    @DisplayName("Проверка получения списка заказов пользователся без авторизацией") // имя теста
    @Description("Проверить ручку получения списка заказов  /api/orders")
    public void getOrderAllNonAutTest() {
        OrderApi orderApi = new OrderApi();
        Response responseAllOrders = orderApi.sendGetAllOrders("");
        responseAllOrders.then().assertThat()
                .body("success",equalTo(false))
                .body("message",equalTo("You should be authorised"))
                .and()
                .statusCode(SC_UNAUTHORIZED);
    }


    @AfterEach
    public void tearDown() {
        UserApi userApi = new UserApi();
        if (accessToken != null) {
            userApi.sendDeleteRequest(accessToken).then().statusCode(SC_ACCEPTED);
            System.out.println("DELETED");
        }
    }


}

