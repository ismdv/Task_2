package model.order;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@AllArgsConstructor
@Getter
@Setter
public class Ingredients {
    private boolean success;
    private Ingredient[] data;
}
