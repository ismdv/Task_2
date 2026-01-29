import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import model.user.User;
import model.user.UserApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static model.user.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;


public class CreateUserTest {

    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";


    }

    @Test
    @DisplayName("Проверка возможности создания пользователя") // имя теста
    @Description("Проверить ручку создания пользователя  /api/auth/register")
    public void registrationUserTest(){
        User user = new User(EMAIL, PASSWORD,NAME);
        UserApi userApi = new UserApi();
        Response response = userApi.sendPostRequest(user);
        userApi.checkedResponseUser(response);
        accessToken = response.path("accessToken").toString();
    }
    @Test
    @DisplayName("Проверка возможности создания одинаковых пользователей") // имя теста
    @Description("Проверить ручку создания двух одинаковых пользователей /api/auth/register")
    public void registrationIdenticalUserTest(){
        User user1 = new User(EMAIL, PASSWORD, NAME);
        User user2 = new User(EMAIL, PASSWORD, NAME);
        UserApi userApi = new UserApi();
        Response response1 = userApi.sendPostRequest(user1);
        Response response2 = userApi.sendPostRequest(user2);
        response1.then().assertThat().body("accessToken",notNullValue()).and().statusCode(SC_OK);
        response2.then().assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"))
                .and()
                .statusCode(SC_FORBIDDEN);
        accessToken = response1.path("accessToken").toString();
    }

    @ParameterizedTest
    @MethodSource("userData")
    @DisplayName("Проверка невозможности регистрации без заполнения всех обязательных полей") // имя теста
    @Description("Проверить невозможность создания пользователя, если хотя бы одно поле не заполнено")
    public void registrationUserWithoutFieldTest(String email, String password, String name){
        User user = new User(email, password, name);
        UserApi userApi = new UserApi();
        Response response = userApi.sendPostRequest(user);
        response.then().assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"))
                .and()
                .statusCode(SC_FORBIDDEN);
    }



    @AfterEach
    public void tearDown() {
        UserApi userApi = new UserApi();
        if (accessToken != null) {
            userApi.sendDeleteRequest(accessToken).then().statusCode(SC_ACCEPTED);
            System.out.println("DELETED");
        }
    }
    private static Stream<Arguments> userData() {
        return Stream.of(
                Arguments.of(EMAIL, PASSWORD, null),
                Arguments.of(EMAIL, null, NAME),
                Arguments.of(null,PASSWORD, NAME)


        );
    }
}
