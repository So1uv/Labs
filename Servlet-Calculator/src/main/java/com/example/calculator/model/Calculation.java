package com.example.calculator.model;

public class Calculation {
    private double num1;
    private double num2;
    private String operation;
    private double result;

    public Calculation(double num1, double num2, String operation, double result) {
        this.num1 = num1;
        this.num2 = num2;
        this.operation = operation;
        this.result = result;
    }

    public double getResult() {
        return result;
    }

    public String getFullExpression() {
        String opSymbol;
        switch (operation) {
            case "add": opSymbol = "+"; break;
            case "subtract": opSymbol = "-"; break;
            case "multiply": opSymbol = "*"; break;
            case "divide": opSymbol = "/"; break;
            default: opSymbol = ""; break;
        }
        return num1 + " " + opSymbol + " " + num2 + " = " + result;
    }
}