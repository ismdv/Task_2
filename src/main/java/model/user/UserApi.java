package model.user;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static model.user.UserData.EMAIL;
import static model.user.UserData.NAME;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserApi {

    @Step("Send POST request to /api/auth/register")
    public Response sendPostRequest(User user) {
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .post("/api/auth/register");
    }




    @Step("Send DELETE request to api/auth/user")
    public Response sendDeleteRequest(String token) {
        return given()
                .header("Authorization", token)
                .delete("api/auth/user");
    }


    @Step("Send POST request to api/auth/login")
    public Response sendPostLogin(User user) {
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .post("/api/auth/login");
    }


    @Step("Send GET request to api/auth/user")
    public Response sendGetAuthUserInform(String token) {
        return given()
                .header("Authorization", token)
                .get("api/auth/user");
    }

    @Step("Send GET request to api/auth/user")
    public Response sendGetNonAuthUserInform() {
        return given()
                .get("api/auth/user");
    }

    @Step("Send PATCH request to api/auth/user")
    public Response sendPatchUser(User user, String token) {
        return given()
                .header("Authorization", token)
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .patch("/api/auth/user");
    }
    @Step("Send PATCH request to api/auth/user")
    public Response sendPatchNonAuthUser(User user) {
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    @Step("Checked user information")
    public void checkedUserInform(Response response,String email, String name) {
        response.then().assertThat()
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name))
                .and()
                .statusCode(SC_OK);
    }


    @Step("Checked user response")
    public void checkedResponseUser(Response response) {
        response.then().assertThat()
                .body("accessToken",notNullValue())
                .body("refreshToken",notNullValue())
                .body("success", equalTo(true))
                .body("user.email", equalTo(EMAIL))
                .body("user.name", equalTo(NAME))
                .and()
                .statusCode(SC_OK);
    }
}
