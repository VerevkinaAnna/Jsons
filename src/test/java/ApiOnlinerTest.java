import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;


import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertTrue;

public class ApiOnlinerTest {
    @DataProvider(name = "currencies")
    public Object[][] currencyProvider(){
        return new Object[][]{
                {"RUB"},
                {"EUR"},
                {"USD"}
        };
    }

    @Test(dataProvider = "currencies")
    public void checkRates(String currency){
        String url = "https://kurs.onliner.by/sdapi/kurs/api/bestrate?currency="+currency+"&type=nbrb";
        String responseBody = given()
            .log().all()
        .when()
                .get(url)
        .then()
            .log().all()
            .statusCode(200)
            .header("Content-Type", containsString("application/json"))
            .body("$", hasKey("amount"))
            .body("scale", equalTo(1))
            .extract()
            .asString();
    System.out.println("###########" + responseBody);
    System.out.println("%%%%%%%%%%" + responseBody.toUpperCase());
    String regex = "amount\"\\s*:\\s*\"\\d+,\\d{4}";
    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(responseBody);
    assertTrue(matcher.find(),"Сообщение, что тест упал");
    }
}
