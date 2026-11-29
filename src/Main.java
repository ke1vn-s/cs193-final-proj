import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.IOException;


public class Main {
    public static void main(String[] args) {

        double calories = 0;
        double protein = 0;
        double carbs = 0;
        double fat = 0;

        Menu menu;
        try {
            menu = DiningApi.getMenu();
        } catch (Exception e) {
            System.out.println("Couldn't retrieve menu. Check your internet connection and try again.");
            return;
        }
        if (menu == null || menu.getMeals() == null) {
            System.out.println("No meals are currently available.");
            return;
        }


        Scanner scanner = new Scanner(System.in);


        String continueLogging = "y";
        while (continueLogging.equalsIgnoreCase("y")) {
            

            System.out.println("\n---- Wiley Dining Menu ----"); 
            
            ArrayList<Meal> openMeals = getOpenMeals(menu);

            if (openMeals.isEmpty()) {
                System.out.println("No meals are currently open.");
                return;
            }

            for (int i = 0; i < openMeals.size(); i++) {
                System.out.println((i + 1) + ". " + openMeals.get(i).getType());
            }
            
            System.out.println("---------------------------");
            
            int choice = inRangeChecker(scanner, "\nSelect a number to see menu (1-" + openMeals.size() + "): ", 1, openMeals.size());
            Meal chosenMeal = openMeals.get(choice - 1);

            System.out.println("\n---- " + chosenMeal.getType() + " Menu ----");

            for (int i = 0; i < chosenMeal.getStations().size(); i++) {
                Station station = chosenMeal.getStations().get(i);
                System.out.println((i + 1) + ". " + station.getName());
            }

            System.out.println("---------------------------");
            
            int stationChoice = inRangeChecker(scanner, "\nSelect a station number to see items (1-" + chosenMeal.getStations().size() + "): ", 1, chosenMeal.getStations().size());
            Station chosenStation = chosenMeal.getStations().get(stationChoice - 1);

            printItems(chosenStation);
            
            int itemChoice = inRangeChecker(scanner, "\nSelect an item to log (1-" + chosenStation.getItems().size() + "): ", 1, chosenStation.getItems().size());
            Item chosenItem = chosenStation.getItems().get(itemChoice - 1);

            System.out.println("\n---------------------------");
            
            while (!chosenItem.isNutritionReady()) {
                System.out.println("\nNutrition information is not available for " + chosenItem.getName() + ".");
                
                printItems(chosenStation);
                
                itemChoice = inRangeChecker(scanner, "\nSelect an item to log (1-" + chosenStation.getItems().size() + "): ", 1, chosenStation.getItems().size());
                chosenItem = chosenStation.getItems().get(itemChoice - 1);

                System.out.println("\n---------------------------");
            } 
            
            // in case the user selects an item that is nutrition ready, 
            // but the API call fails for some reason, 
            // we want to catch the exception and let the user try again
            ItemNutrition nutrition;
            try {
                nutrition = DiningApi.getNutrition(chosenItem.getID());
            } catch (Exception e) {
                System.out.println("Couldn't retrieve nutrition information. Check your internet connection and try again.");
                continue;
            }
            
            double servings = doubleChecker(scanner, "\nHow many servings of " + chosenItem.getName() +
                                " (" + getLabel(nutrition, "Serving Size") + ")?: ");

            calories += getValue(nutrition, "Calories") * servings;
            protein += getValue(nutrition, "Protein") * servings;
            carbs += getValue(nutrition, "Total Carbohydrate") * servings;
            fat += getValue(nutrition, "Total Fat") * servings;

            System.out.println("\n---------------------------");
            
            System.out.println("\nLogged " + servings + " serving(s) of " + chosenItem.getName() + ".");

            System.out.println("\n---------------------------");

            System.out.print("\nContinue logging? (y/n): ");
            continueLogging = scanner.next();

            while (!continueLogging.equalsIgnoreCase("y") && !continueLogging.equalsIgnoreCase("n")) {
                System.out.println("\nInvalid input. Please enter 'y' or 'n'.");
                System.out.println("\n---------------------------");
                System.out.print("\nContinued logging? (y/n): ");
                continueLogging = scanner.next();
            }

        
        }

        try {
            Logger.logSession(calories, protein, carbs, fat);
        } catch (IOException e) {
            printSummary(calories, protein, carbs, fat);
            System.out.println("\nCouldn't log session.");
            return;
        }

        printSummary(calories, protein, carbs, fat);

    }



    // comparing to if Status is "Open", since open meals don't mean the meal is currently being served, 
    // just that it is available to be served at some point during the day,
    // so let the user decide if they want to log a meal that is not currently being served
    public static ArrayList<Meal> getOpenMeals(Menu menu) {
        List<Meal> meals = menu.getMeals();
        ArrayList<Meal> openMeals = new ArrayList<>();
        if (meals != null) {
            for (int i = 0; i < meals.size(); i++) {

                if ("Open".equalsIgnoreCase(meals.get(i).getStatus())) {
                    openMeals.add(meals.get(i));
                }
            }
        }

        return openMeals;
    }

    // search by name instead of index because order isn't guaranteed to be the same as the API response,
    // and some don't have a Value field, so we need to check for null before returning the value
    public static double getValue(ItemNutrition nutrition, String name) {
        for (NutritionFact fact : nutrition.getNutrition()) {
            if (fact.getName().equalsIgnoreCase(name) && fact.getValue() != null) {
                return fact.getValue();
            }
        }
        return 0;

    }

    // search by name instead of index because the order isn't guaranteed.
    // used for display values like Serving Size, which only has a LabelValue.
    public static String getLabel(ItemNutrition nutrition, String name) {
        for (NutritionFact fact : nutrition.getNutrition()) {
            if (fact.getName().equalsIgnoreCase(name)) {
                return fact.getLabelValue();
            }
        }
        return "";
    }

    public static int inRangeChecker(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            // checks input is a number before reading it
            // calling nextInt() on letters will throw an exception
            if (scanner.hasNextInt()) {
                int input = scanner.nextInt();
                if (input >= min && input <= max) {
                    return input;
                } else {
                    System.out.println("\n---------------------------");
                    System.out.println("\nInvalid input. Please enter a number between " + min + " and " + max + ".");
                    System.out.println("\n---------------------------");
                }
            } else {
                System.out.println("\n---------------------------");
                System.out.println("\nInvalid input. Please enter a number between " + min + " and " + max + ".");
                System.out.println("\n---------------------------");
                scanner.next(); // get rid of the invalid input so we can try again
            }
        }
    }

    public static double doubleChecker(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            // same as inRangeChecker, but allows decimal
            if (scanner.hasNextDouble()) {
                double input = scanner.nextDouble();
                if (input > 0) {
                    return input;
                } else {
                    System.out.println("\n---------------------------");
                    System.out.println("\nInvalid input. Please enter a positive number.");
                    System.out.println("\n---------------------------");
                }
            } else {
                System.out.println("\n---------------------------");
                System.out.println("\nInvalid input. Please enter a positive number.");
                System.out.println("\n---------------------------");
                scanner.next(); // get rid of the invalid input so we can try again
            }
        }
    }

    // was repeating printing a station's items twice, 
    // so made a method to print the items of a station to reduce code duplication
    public static void printItems(Station station) {
        System.out.println("\n---- " + station.getName() + " Items ----");
        for (int i = 0; i < station.getItems().size(); i++) {
            Item item = station.getItems().get(i);
            System.out.println((i + 1) + ". " + item.getName());
        }
        System.out.println("---------------------------");
    }

    public static void printSummary(double calories, double protein, double carbs, double fat) {
        System.out.println("\n---- Nutrition Summary ----");
        System.out.println("\nTotal Calories: " + String.format("%.0f", calories) + " calories");
        System.out.println("Total Protein: " + String.format("%.0f", protein) + "g");
        System.out.println("Total Carbohydrates: " + String.format("%.0f", carbs) + "g");
        System.out.println("Total Fat: " + String.format("%.0f", fat) + "g");
    }

}