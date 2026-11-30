package pages;

import com.skillio.base.Keyword;
import com.skillio.com.skillio.utils.WaitFor;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

public class LoginPage {
    @FindBy(xpath = "//input[@name=\"username\"]")
    WebElement userNameTxtBx;
    @FindBy(name = "password")
    WebElement passwordTxtBx;
    @FindBy(xpath = "//button[@type=\"submit\"]")
    WebElement loginBtn;
    @FindBy(xpath = "//p[@class=\"oxd-text oxd-text--p oxd-alert-content-text\"]")
    WebElement loginErrMsg;


    public LoginPage() {
        PageFactory.initElements(Keyword.driver, this);
        //StaleElementException
    }

    public void enterUserName(String userName){

        Keyword.enterText(userNameTxtBx, userName);
    }

    public void clearUserName(){
        userNameTxtBx.clear();
    }

    public void enterPassword(String password){
        passwordTxtBx.sendKeys(password);
    }

    public void clickOnLoginBtn(){
        loginBtn.click();
    }

    public void verifyErrorMessage(){
        String locator = loginErrMsg.toString().split("xpath: ")[1].replace("'","");
        WaitFor.elementToBePresent(By.xpath(locator));
        Assert.assertEquals(loginErrMsg.getText(), "Invalid credentials");
    }

}
