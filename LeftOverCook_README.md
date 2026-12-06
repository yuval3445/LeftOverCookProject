# LeftOverCook

An Android app that looks at the ingredients you already have at home and shows which recipes you can cook with them. It also shows recipes where you are missing one or two ingredients, and tells you which ones. I wrote it in Java in Android Studio, with Firebase Realtime Database for the recipes.

## What the app does

1. **Splash screen.** The title fades in and the app moves on by itself after 3 seconds.
2. **Home screen.** A looping background video plays. The first time, you type your name and it gets saved on the phone. After that the app greets you with "Welcome back" and skips the name field. From here you can start, or open your meal history.
3. **Ingredients.** You tick what you have from a list of 24 items such as pasta, chicken, basil and chickpeas. If you press "Find Recipes" without ticking anything, it asks you to select at least one.
4. **Recipe list.** The app loads recipes from Firebase and splits them into two lists: recipes you can make right now, and recipes where you are missing one or two ingredients (with the missing ones listed under the name).
5. **Recipe page.** It shows the ingredients and the instructions. You can rate the recipe, share its name by SMS, open a YouTube search for a video tutorial, or press "Finish meal" to log it.
6. **History.** A calendar shows the meal you logged on each day.

## How recipes are matched

The matching runs in `RecipeListActivity` and goes through each recipe's ingredient list:

- An ingredient matches if the recipe's ingredient text contains the name of something you ticked, ignoring case.
- A recipe that asks for "herb" or "herbs" matches if you have basil, rosemary, mint or cilantro.
- Onion, tomato and potato match when both the recipe and your ingredient contain that word.
- If the recipe is missing any of chicken, beef, eggs, cheese, milk or tuna, it is dropped completely. For everything else, a recipe stays in the list when it is missing at most two ingredients.

## Data in Firebase

The recipes live under a `recipes` node in Firebase Realtime Database. Every recipe needs these fields:

| Field | Content |
|---|---|
| `name` | Recipe name |
| `ingredients` | Ingredients as one comma separated string |
| `instructions` | Steps as text, with `\n` where a new line should start |

The list screen uses a live listener, so changes in the database show up in the app without restarting it.

## Built with

- Java, Android Studio, Gradle with Kotlin DSL
- Firebase Realtime Database
- Material Components, AppCompat, ConstraintLayout
- `minSdk` 24, `targetSdk` 36
- The only permission is `INTERNET`
- Local storage with `SharedPreferences` for the user name and the meal log

## Running it

1. Clone the repo and open it in Android Studio.
2. The project uses the Google Services plugin, so you need your own Firebase project with a Realtime Database. Add its `google-services.json` to the `app/` folder.
3. Add recipes under the `recipes` node in the format above.
4. Run on an emulator or a phone.

## Known limitations

- The amount fields that appear for chicken, beef, cheese, milk and tuna are not used yet. The search only looks at the ingredient names.
- The star rating shows a message but does not save anything.
- The meal history cannot be cleared from the app.
- The YouTube search text is not URL encoded, so a recipe name with characters like `&` or `#` could break the search.
- The detail screen finds a recipe by its name, so two recipes with the same name would clash.

## Author

Yuval Palombo, Computer Engineering student at Ruppin Academic Center.
