# Purdue Dining Nutrition Tracker

A tracker for total calories and macronutrients eaten in a dining hall. 

## The Problem

Most meals are eaten at the Purdue dining hall, and as someone who works out and wants to track my calorie intake and macronutrients, the dining hall is my biggest enemy. Even with the Purdue dining hall app showing the data, it's still difficult because there is no easy way to add it up and see the final total. So I want to be able to fix that problem.

## How It Works (MVP)

- Gets today's Wiley dining menu from Purdue Dining API
- User picks a meal, station, than an item
- Get the item's nutrition from the nutrition API and ask how many servings 
- Repeats until user is done, adding up the calories and macronutrients
- Displays the total calories and macronutrients, and saves session into a `nutrition_log.csv` with timestamp

![System diagram](docs/Flowchart2.png)

[Eisenhower Matrix](docs/Matrix.pdf)

## Tech Stack

- **Language:** Java
- **Libraries:** java.net.http.HttpClient, java.time, java.util.Scanner, java.nio.file, Gson
- **External tools:** Purdue Dining API (free, public, and no key needed)
- **Data Storage:** CSV File (`nutrition_log.csv`)

## Setup

1. Install Java JDK (ver 11 or newer); check with:
   ```bash
   java -version
   ```
3. Clone Repo:
   ```bash
   git clone https://github.com/ke1vn-s/cs193-final-proj
   cd cs193-final-proj
   ```
4. Compile:
   ```bash
   javac -cp "lib/*" -d out src/*.java
   ```
5. Run:
   - Windows: `java -cp "out;lib/*" Main`
   - Mac/Linux: `java -cp "out:lib/*" Main`

*Gson is already included in `lib/`, so nothing else to download*

## Usage

```text
---- Wiley Dining Menu ----
1. Lunch
2. Dinner
---------------------------

Select a number to see menu (1-2): 1

---- Lunch Menu ----
1. La Fonda
2. Romeo & Parmesan
3. Classic Flavors
4. Mozzarella Fresca
5. Fresh Tastes
6. Gluten Friendly
7. Delectables
8. Vegetarian
9. By Request
---------------------------

Select a station number to see items (1-9): 2

---- Romeo & Parmesan Items ----
1. Meatballs with Marinara
2. Rotini
3. Marinara Sauce
4. GF Alfredo Sauce
5. Shredded 3 Cheese Blend
6. Grated Parmesan Cheese
7. Crushed Red Pepper
---------------------------

Select an item to log (1-7): 3

---------------------------

How many servings of Marinara Sauce (1/4 Cup)?: 4

---------------------------

Logged 4.0 serving(s) of Marinara Sauce.

---------------------------

Continue logging? (y/n): n

---- Nutrition Summary ----

Total Calories: 101 calories
Total Protein: 4g
Total Carbohydrates: 16g
Total Fat: 3g
```
How a session looks when stored in `nutrition_log.csv`:
```text
timestamp,calories,protein,carbs,fat
2026-11-28 19:30,101,4,16,3
```
To view your log from the project folder:
- Windows: `Get-Content nutrition_log.csv` (or `start nutrition_log.csv` to open in Excel)
- Mac/Linux: `cat nutrition_log.csv` (or `open nutrition_log.csv` on Mac)
  
## Roadmap

- [x] Get today's menu from Purdue Dining API
- [x] Choose meal, station, item
- [x] Get nutrition and calculate totals for multiple items
- [x] Handle errors and invalid inputs

## Future Plans

- [x] Save each day into a log
- [ ] Choose any dining hall
- [ ] Handling items that don’t have nutrient info by letting you take your own guess at the nutrients if you want to
- [ ] Being able to go back to previous days to log days you missed

## Demo

[Video Walkthrough](https://youtu.be/L8W3CtVU3TU)

## Author

Kevin Ho, (https://github.com/ke1vn-s)
