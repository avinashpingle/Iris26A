package com.skillio.base;

import com.skillio.com.skillio.utils.Config;
import com.skillio.com.skillio.utils.PropFile;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class Setup {

    @Before
    public void setup(){
        PropFile prop = new PropFile();
        Keyword.openBrowser(Config.getBrowserName());
        Keyword.openUrl(Config.getUrl("dev"));
    }

    @After
    public void tearDown(){
        Keyword.unload();
        System.out.println("Driver closed successfully");
    }
}
