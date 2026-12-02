package com.skillio.com.skillio.utils;

import org.openqa.selenium.WebElement;

import java.util.Properties;

/**
 * This class will read all properties from Config.properties file
 */
public class Config {
   private static String filePath = "/src/main/resources/Config.properties";
   private static String baseDir = System.getProperty("user.dir");
   static PropFile prop = new PropFile();
    public static String getBrowserName(){
        return prop.getValue(baseDir+filePath,"browser_name");
    }

    public static int getTimeout(){
        return Integer.parseInt(prop.getValue(baseDir+filePath,"timeout"));
    }

    public static String getUrl(String env){
        System.out.println("Launching tests on "+env+" environment");
        return prop.getValue(baseDir+filePath,env+".url");
    }

    public static String getUrl(){
        System.out.println("Url is not provided. Opening default QA env url ");
        return prop.getValue(baseDir+filePath,"qa.url");
    }

    public static boolean isOnGrid(){
        boolean b =  Boolean.parseBoolean(prop.getValue(baseDir+filePath,"isOnGrid"));
        System.out.println("Value ========> "+b);

        return Boolean.parseBoolean(prop.getValue(baseDir+filePath,"isOnGrid"));
    }
}

