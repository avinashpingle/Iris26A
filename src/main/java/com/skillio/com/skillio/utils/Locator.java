package com.skillio.com.skillio.utils;

public interface Locator {

    String usernameTxtBx = "xpath>>//input[@name=\"username\"]";
    String passwordTxtBx = "name>>password";
    String loginBtn = "xpath>>//button[@type=\"submit\"]";
    String loginErrMsg = "xpath>>//p[@class=\"oxd-text oxd-text--p oxd-alert-content-text\"]";

}




//driver.findElement(By.name('password'))