package com.skillio.com.skillio.utils;

import com.skillio.base.Keyword;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WaitFor {
    private static WebDriverWait wait;
    static{
        PropFile prop = new PropFile();
        wait = new WebDriverWait(Keyword.getDriver(),Duration.ofMillis(Config.getTimeout()));
        wait.withMessage("Element did not exist or is not interactable");
        wait.pollingEvery(Duration.ofMillis(500));
        wait.ignoring(NoSuchElementException.class);

    }

    public static void elementToBePresent(By e) {
        wait.until(ExpectedConditions.presenceOfElementLocated(e));
    }

    public static void elementToBeInteractable(By e){
        wait.until(ExpectedConditions.elementToBeClickable(e));
    }

    public static void elementToBeVisible(By by) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static void elementToBePresent(WebElement userNameTxtBx) {
        WebElement e= Keyword.getDriver().findElement(By.cssSelector("body > div:nth-child(1) > div:nth-child(1) > section:nth-child(1) > div:nth-child(1)"));
        Pattern p = Pattern.compile("->\\s*(.*?)]");
        Matcher m = p.matcher(e.toString());
        String matchedText = "";
        while (m.find()) {
            matchedText = m.group(1);
        }

        String locatorValue = matchedText.split(": ")[1];
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(locatorValue)));

    }

    public static void autoWait(By by){
        elementToBePresent(by);
        elementToBeVisible(by);
        elementToBeInteractable(by);
    }
}
