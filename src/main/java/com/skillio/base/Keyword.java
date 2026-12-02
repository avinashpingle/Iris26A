package com.skillio.base;

import com.skillio.com.skillio.utils.Config;
import com.skillio.com.skillio.utils.WaitFor;
import com.skillio.exceptions.NoSuchBrowserError;
import com.skillio.exceptions.NoSuchLocatorException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.Remote;
import java.util.Arrays;

public class Keyword {
    public static RemoteWebDriver driver;
    private static ThreadLocal<RemoteWebDriver> driverLocal = new ThreadLocal<RemoteWebDriver>();

    public static void setDriver(RemoteWebDriver driver) {
        driverLocal.set(driver);
    }

    public static RemoteWebDriver getDriver() {
        return driverLocal.get();
    }

    public static void unload(){
        driverLocal.get().quit();
        driverLocal.remove();
    }


    public static RemoteWebDriver openBrowser(String browserName) {
        if (Config.isOnGrid()){
            AbstractDriverOptions option=null;
            if(browserName.equalsIgnoreCase("chrome")){
                option = new ChromeOptions();
            }else if(browserName.equalsIgnoreCase("firefox")){
                option = new FirefoxOptions();
            }else if(browserName.equalsIgnoreCase("safari")){
                option = new SafariOptions();
            }

            try {
                driver = new RemoteWebDriver(new URL("http://192.168.1.4:4444"),option); //url of hub
                System.out.println("Launching tests on grid");
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }else {

            if (browserName.equalsIgnoreCase("chrome")) {
                driver = new ChromeDriver();
            } else if (browserName.equalsIgnoreCase("Firefox")) {
                driver = new FirefoxDriver();
            } else if (browserName.equalsIgnoreCase("Safari")) {
                driver = new SafariDriver();
            } else {
                throw new NoSuchBrowserError(browserName);
            }
        }
        System.out.println(browserName+" is launched successfully");
        driverLocal.set(driver);
        return getDriver();
    }

    public static void openUrl(String url) {
        getDriver().get(url);
        System.out.println("Url launched successfully: "+url);
    }

    public static void enterText(String locator,String text){
        By e = getBy(locator);
        WaitFor.elementToBePresent(e);
        WaitFor.elementToBeInteractable(e);
        getWebElement(locator).sendKeys(text);
    }

    public static void autoWait(By locator){
        WaitFor.elementToBePresent(locator);
        WaitFor.elementToBeInteractable(locator);
    }

    public static void enterText(WebElement element,String text){
        String str = element.toString().split("DefaultElementLocator")[1];
        System.out.println("str: "+str);
        String locator =  str.split(": ")[1];
        System.out.println(locator);
        By e = getBy("xpath>>"+locator.replace("'",""));
        autoWait(e);
        element.sendKeys(text);
    }

    public static void clickOn(String locator){
        getWebElement(locator).click();
    }

    public static String getText(String locator) {
       WaitFor.elementToBePresent(getBy(locator));
       WaitFor.elementToBeVisible(getBy(locator));
        return getWebElement(locator).getText();
    }

    public static By getBy(String locator) {
        String locatorType = locator.split(">>")[0];
        String locatorValue = locator.split(">>")[1];
        if (locatorType.equalsIgnoreCase("id")) {
            return By.id(locatorValue);
        }else if (locatorType.equalsIgnoreCase("name")) {
            return By.name(locatorValue);
        }else if (locatorType.equalsIgnoreCase("xpath")) {
            return By.xpath(locatorValue);
        }else if (locatorType.equalsIgnoreCase("class")) {
            return By.className(locatorValue);
        }else if (locatorType.equalsIgnoreCase("css")) {
            return By.cssSelector(locatorValue);
        }else if (locatorType.equalsIgnoreCase("tagName")) {
            return By.tagName(locatorValue);
        }else if (locatorType.equalsIgnoreCase("linkText")) {
            return By.linkText(locatorValue);
        }else if (locatorType.equalsIgnoreCase("partialLinkText")) {
            return By.partialLinkText(locatorValue);
        }else{
            throw new NoSuchLocatorException(locatorType);
        }
    }
    public static WebElement getWebElement(String locator){
        return getDriver().findElement(getBy(locator));
    }

    public static void enterText(By locator, String textToEnter) {
        getDriver().findElement(locator).sendKeys(textToEnter);
    }

    public static void clickOn(By resetBtn) {
        getDriver().findElement(resetBtn).click();
    }
}
