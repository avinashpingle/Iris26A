import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

//feature: features files path
//glue: stepdefinition files path
@CucumberOptions(features = "src/test/resources/Features",
glue = "com.skillio",dryRun = false, plugin = {
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
})
//dryRun = false
public class Runner extends AbstractTestNGCucumberTests {

}
