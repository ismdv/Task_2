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
import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.Matchers.equalTo;

public class LoginUserTest {
    private String accessToken;


    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";


    }


    @Test
    @DisplayName("Проверка возможности логина под существующим пользователем") // имя теста
    @Description("Проверить ручку логина  /api/auth/login")
    public void registrationUserTest() {
        User user = new User(EMAIL, PASSWORD, NAME);
        UserApi userApi = new UserApi();
        Response response = userApi.sendPostRequest(user);
        accessToken = response.path("accessToken").toString();
        Response loginResponse = userApi.sendPostLogin(new User(EMAIL,PASSWORD,null));
        userApi.checkedResponseUser(loginResponse);

    }


    @ParameterizedTest
    @MethodSource("loginData")
    @DisplayName("Проверка невозможности логина без заполнения всех обязательных полей") // имя теста
    @Description("Проверить невозможность логина, если хотя бы одно поле не заполнено или заполнено неверно")
    public void LoginUserFakeFieldTest(String email, String password){
        User user = new User(EMAIL, PASSWORD, NAME);
        UserApi userApi = new UserApi();
        Response response = userApi.sendPostRequest(user);
        accessToken = response.path("accessToken").toString();
        Response loginResponse = userApi.sendPostLogin(new User(email,password,null));
        loginResponse.then().assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"))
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


    private static Stream<Arguments> loginData() {
        return Stream.of(
                Arguments.of(EMAIL, FAKE_PASSWORD),
                Arguments.of(FAKE_EMAIL, PASSWORD),
                Arguments.of(null,PASSWORD),
                Arguments.of(EMAIL,null)



        );
    }
}
