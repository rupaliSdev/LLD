package com.lld.design.P_structural.Decorator;

public class DecoratorDemo {

    //Decorator = Feature wrapping
    public static void main(String[] args) {
        //order a simple coffee
        Coffee coffee = new SugerCoffee(new MilkCoffee(new SimpleCoffee()));
        System.out.println(coffee.getCost());


    }

    interface Coffee {

        double getCost();
        String getDescription();

    }

    static class SimpleCoffee implements Coffee {

        @Override
        public double getCost() {
            return 50.00;
        }

        @Override
        public String getDescription() {
            return "Simple Coffee";
        }
    }

    abstract static class CoffeeDecorator implements  Coffee{

        Coffee coffee;

        public CoffeeDecorator(Coffee coffee) {
            this.coffee = coffee;
        }

        @Override
        public double getCost() {
            return coffee.getCost();
        }

        @Override
        public String getDescription() {
            return coffee.getDescription();
        }



    }
    static class MilkCoffee extends CoffeeDecorator {



        public MilkCoffee(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost()+ 20.00;
        }

        @Override
        public String getDescription() {
            return "milk Cofffee";
        }
    }


    public static class SugerCoffee extends CoffeeDecorator {
        public SugerCoffee(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost()+5.0;
        }

        @Override
        public String getDescription() {
            return "suger added";
        }
    }
}
