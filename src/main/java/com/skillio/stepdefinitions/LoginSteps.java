package com.skillio.stepdefinitions;

import com.skillio.base.Keyword;
import com.skillio.com.skillio.utils.Config;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.LoginPage;

public class LoginSteps {

    private static final Logger log = LoggerFactory.getLogger(LoginSteps.class);

    @Given("{word} is opened and login page is launched")
    public void openBrowserAndLaunchApp(String browserName){
        Keyword.openBrowser(browserName);
        Keyword.openUrl(Config.getUrl("dev"));
    }

    @When("User enters invalid credentials")
    public void enterInvalidCredentials(){
        LoginPage loginPage = new LoginPage();
        loginPage.enterUserName("invalid");
        loginPage.enterPassword("invalid");
        loginPage.clickOnLoginBtn();
    }

    @Then("User should get error message")
    public void verifyErrorMsg(){
        LoginPage loginPage = new LoginPage();
        loginPage.verifyErrorMessage();
    }


}
