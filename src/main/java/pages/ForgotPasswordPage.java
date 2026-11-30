package pages;

import com.skillio.base.Keyword;
import com.skillio.com.skillio.utils.PageClass;
import org.openqa.selenium.By;

@PageClass //Annotation
public class ForgotPasswordPage {

    By usernameTxtBx = By.xpath("//input[@name=\"username\"]");
    By resetBtn = By.xpath("//button[contains(@class,'reset')]");
    By cancelBtn = By.xpath("//button[contains(@class,'cancel')]");

    public void enterUsername(String username){
        Keyword.enterText(usernameTxtBx,username);
    }

    public void clickOnResetBtn(){
        Keyword.clickOn(resetBtn);
    }

    public void clickOnCancelBtn(){
        Keyword.clickOn(cancelBtn);
    }
}
