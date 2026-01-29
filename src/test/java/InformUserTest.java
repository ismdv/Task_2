import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import model.user.User;
import model.user.UserApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static model.user.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;

public class InformUserTest {

    private String accessToken1;
    private String accessToken2;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";


    }

    @Test
    @DisplayName("Проверка возможности получение информации о пользователе с авторизацией/без авторизации") // имя теста
    @Description("Проверить ручку получения информации  /api/auth/user")
    public void informAuthUserTest() {
        User user = new User(EMAIL, PASSWORD, NAME);
        UserApi userApi = new UserApi();
        Response response = userApi.sendPostRequest(user);
        accessToken1 = response.path("accessToken").toString();
        //запрос на получение информации
        Response informResponse = userApi.sendGetAuthUserInform(accessToken1);
        userApi.checkedUserInform(informResponse, EMAIL, NAME);
        // запрос на внесение изменений
        Response patchResponse = userApi.sendPatchUser(new User(FAKE_EMAIL, null, FAKE_NAME), accessToken1);
        userApi.checkedUserInform(patchResponse, FAKE_EMAIL, FAKE_NAME);


    }

    @Test
    @DisplayName("Проверка возможности получение информации о пользователе с авторизацией/без авторизации") // имя теста
    @Description("Проверить ручку получения информации  /api/auth/user")
    public void informErrorUserTest() {
        User user1 = new User(EMAIL, PASSWORD, NAME);
        User user2 = new User(FAKE_EMAIL, FAKE_PASSWORD, FAKE_NAME);
        UserApi userApi = new UserApi();
        Response response1 = userApi.sendPostRequest(user1);
        Response response2 = userApi.sendPostRequest(user2);
        accessToken1 = response1.path("accessToken").toString();
        accessToken2 = response2.path("accessToken").toString();
        // запрос на внесение изменений с одинаковой почтой
        Response patchResponseEmail = userApi.sendPatchUser(new User(FAKE_EMAIL, null, FAKE_NAME), accessToken1);
        patchResponseEmail.then().assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("User with such email already exists"))
                .and()
                .statusCode(SC_FORBIDDEN);
        // запрос на внесение изменений без авторизации
        Response patchResponseNonAuth = userApi.sendPatchNonAuthUser(new User(FAKE_EMAIL, null, FAKE_NAME));
        patchResponseNonAuth.then().assertThat()
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"))
                .and()
                .statusCode(SC_UNAUTHORIZED);
    }

        @AfterEach
        public void tearDown () {
            UserApi userApi = new UserApi();
            if (accessToken1 != null ) {
                userApi.sendDeleteRequest(accessToken1).then().statusCode(SC_ACCEPTED);
                System.out.println("DELETED");
            }
                if (accessToken2 != null ) {
                    userApi.sendDeleteRequest(accessToken2).then().statusCode(SC_ACCEPTED);
                    System.out.println("DELETED");
            }
        }
    }
