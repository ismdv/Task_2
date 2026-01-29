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

import static model.order.IngredientData.FAKE_HASHCODE;
import static model.user.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTest {
    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";


    }

    @Test
    @DisplayName("Проверка возможности создание заказа с авторизацией") // имя теста
    @Description("Проверить ручку создания заказа  /api/orders")
    public void createOrderAuthTest(){
        User user = new User(EMAIL,PASSWORD,NAME);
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
        Response response = orderApi.sendPostOrders(order);
        response.then().assertThat()
                .body("name",notNullValue())
                .body("order.number",notNullValue())
                .body("success",equalTo(true))
                .and()
                .statusCode(SC_OK);





    }
    @Test
    @DisplayName("Проверка возможности создания заказа без авторизации") // имя теста
    @Description("Проверить ручку создания заказа /api/orders")
    public void  createOrderNonAuthTest(){
        OrderApi orderApi = new OrderApi();
        Random random = new Random();
        List<String> listIng = orderApi.toListHashCode(orderApi.sendGetIngredients());
        Order order = new Order(new String[]{
                listIng.get(random.nextInt(listIng.size())),
                listIng.get(random.nextInt(listIng.size())),
        });
        Response response = orderApi.sendPostOrders(order);
        response.then().assertThat()
                .body("name",notNullValue())
                .body("order.number",notNullValue())
                .body("success",equalTo(true))
                .and()
                .statusCode(SC_OK);
        }


    @Test
    @DisplayName("Проверка возможности создания заказа без ингридиентов") // имя теста
    @Description("Проверить ручку создания заказа /api/orders")
    public void  createOrderNonIngredTest(){
        OrderApi orderApi = new OrderApi();
        Order order = new Order(new String[]{null});
        Response response = orderApi.sendPostOrders(order);
        response.then().assertThat()
                .body("success",equalTo(false))
                .body("message",equalTo("One or more ids provided are incorrect"))
                .and()
                .statusCode(SC_BAD_REQUEST);

    }

    @Test
    @DisplayName("Проверка возможности создания заказа с неправильным хэш-кодом") // имя теста
    @Description("Проверить ручку создания заказа /api/orders")
    public void  createOrderErrorIngredTest(){
        OrderApi orderApi = new OrderApi();
        Random random = new Random();
        List<String> listIng = orderApi.toListHashCode(orderApi.sendGetIngredients());
        Order order = new Order(new String[]{ listIng.get(random.nextInt(listIng.size())), FAKE_HASHCODE});
        Response response = orderApi.sendPostOrders(order);
        response.then().statusCode(SC_INTERNAL_SERVER_ERROR);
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
