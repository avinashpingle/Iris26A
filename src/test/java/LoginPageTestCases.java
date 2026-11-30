import com.skillio.base.Keyword;
import com.skillio.base.Setup;
import com.skillio.com.skillio.utils.Locator;
import com.skillio.com.skillio.utils.PropFile;
import org.openqa.selenium.By;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginPageTestCases {

    @Test
    public void verifyErrorMsgWhenUserEntersInvalidCredentials(){
        Keyword.getDriver().findElement(By.xpath("//input[@name=\"username\"]")).sendKeys("invalid");
        Keyword.getDriver().findElement(By.xpath("//input[@name=\"password\"]")).sendKeys("invalid");
        Keyword.getDriver().findElement(By.xpath("//button[@type=\"submit\"]")).click();
        String msg = Keyword.getDriver().findElement(By.xpath("//p[@class=\"oxd-text oxd-text--p oxd-alert-content-text\"]")).getText();
        Assert.assertEquals(msg,"Invalid credentials");
    }

    @Test
    public void verifyErrorMsgWhenUserEntersInvalidCredentialsUsingKeyword() {
        Keyword.enterText(Locator.usernameTxtBx, "invalid"); //Using interface
        PropFile prop = new PropFile();
        String baseDir = System.getProperty("user.dir");
        String passwordLocator = prop.getValue(baseDir+"/src/test/resources/OR.properties","passwordTxtBx");
        Keyword.enterText(passwordLocator, "invalid");
        Keyword.clickOn(Locator.loginBtn);
        String msg = Keyword.getText(Locator.loginErrMsg);
        Assert.assertEquals(msg,"Invalid credentials");
    }

    @Test
    public void verifyErrorMsgWhenUserEntersInvalidCredentialsUsingPOM(){
        LoginPage login = new LoginPage();
        login.enterUserName("Invalid");
        login.enterPassword("invalid");
        login.clickOnLoginBtn();
        login.verifyErrorMessage();
    }
}
