package com.soda3x.str;

public class TestClasses {

  public static class Employee {
    private final String name;
    private final String jobTitle;

    public Employee(String name, String jobTitle) {
      this.name = name;
      this.jobTitle = jobTitle;
    }

    @Override
    public String toString() {
      return "Employee: %s, %s".formatted(name, jobTitle);
    }
  }

  public static class Car {
    private final String make;
    private final String model;
    private final Engine engine;

    public Car(String make, String model, Engine engine) {
      this.make = make;
      this.model = model;
      this.engine = engine;
    }
  }

  public static class Engine {
    private final String type;
    private final double capacityL;
    private final int cylCount;
    private final int powerKW;

    public Engine(String type, double capacityL, int cylCount, int powerKW) {
      this.type = type;
      this.capacityL = capacityL;
      this.cylCount = cylCount;
      this.powerKW = powerKW;
    }

    @Override
    public String toString() {
      return "%sL %s%s @ %skW".formatted(capacityL, type, cylCount, powerKW);
    }
  }

}
