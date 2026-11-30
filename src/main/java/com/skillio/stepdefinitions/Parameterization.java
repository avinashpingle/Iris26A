package com.skillio.stepdefinitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Parameterization {

    int x,y,result;
    List<String> fruitList;
    String pincode;
    String cityName;

    @Given("I have two number {int} and {int}") //Cucumber int
    public void iHaveTwoNumberAnd(int x, int y) {
    this.x = x;
    this.y = y;
    }

    @When("I add them")
    public void addNumbers(){
        result = x+y;
    }

    @Then("the result must be even")
    public void checkResult(){
        if(result % 2 == 0){
            System.out.println("The result is even");
        }else {
            System.out.println("The result is odd");
        }
    }

    @Given("I have following fruits:")
    public void acceptFruits(List fruits){ //Data- table
    this.fruitList = fruits;
    }

    @Then("print the list")
    public void printListOfFruits(){
        for(String fruitName : fruitList){
            System.out.println(fruitName + " : " + fruitName);
        }
    }

    //@Given("I have following fruits data:")
    public void acceptFruitTable(DataTable dt){
        int rows = dt.height();
        int cols = dt.width();

        for(int i = 0; i < rows; i++){
            for(int j = 0; j < cols; j++){
                System.out.print(dt.cell(i, j)+" | ");
            }
            System.out.println();
        }
    }

    @Given("I have following fruits data:")
    public void acceptFruitsTable(DataTable dt){
        Map<String,List> m = dt.asMap(String.class, List.class);
        Set<Map.Entry<String,List>> entries = m.entrySet();

        for(Map.Entry<String,List> entry : entries){
            List list =  entry.getValue();

            System.out.println(entry.getKey() + " : " );
        }

    }

    @Given("I have {string} and {string}") //
    public void acceptPincode(String pincode,String cityName){
        this.pincode = pincode;
        this.cityName = cityName;
    }

    @Then("print the pincode")
    public void printPincode(){
        System.out.println(pincode);
    }

}
