package model.user;
import lombok.AllArgsConstructor;


@AllArgsConstructor
public class UserResponse {

    private boolean success;
    private User user;
    private String accessToken;
    private String refreshToken;




}
