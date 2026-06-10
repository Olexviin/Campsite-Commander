Campsite Commander — IMAD5112 Practicum
Student Name: Olerato B Kgonothi  
Student Number: ST10520342

Project Overview:
Campsite Commander is a native Android application developed in Kotlin. It serves as a digital packing assistant for campers, allowing users to catalog gear, assign categories, track quantities, and maintain notes. The application demonstrates core Android concepts including Activity lifecycle management, Intent-based data passing, persistent storage, and UI validation.


Implementation

1. Parallel Arrays
The application utilizes four Parallel Arrays structure to manage data across two screens/activities. This ensures that related data is (Name, Category, Quantity, and Comments) shared with the same index across the four ArrayLists:
	-itemList: ArrayList<String>`
	-categoryList: ArrayList<String>`
	-quantityList: ArrayList<Int>`
	-commentsList: ArrayList<String>`

2. To retain the data of the user, I've used sharedpreference
To ensure data is not lost when the app is closed, I made us of SharedPreferences. 
	-Saving:Data is placed into comma separated strings and stored in "GearPrefs".
	-Loading: On app startup "onCreate" and resumption "onResume", the strings are placed back into the parallel arrays to retain the items given.

3. Activity Logic
MainActivity.kt
    - Handles the Screen One's user interface and the "Add Item" and AlertDialog.
    - I've added Input validation making sure for empty fields and ensuring quantities are positive integers.
    - "installSplashScreen()" which i used for the startup display
    
SecondActivity.kt
    - Receives data via Intent.
    - Filtering Logic
    - Reset button Functionality: Allows for users to wipe the current list of items.

4. Reset Data
The "Reset List" feature is designed to clear the user's active list while maintaining a "Data Record"
- It then clears the sharedPreference and arrays.
- This ensures the user interface is reset


User Interface Design
	-ScrollView : Both activities use ScrollView to ensure compatibility with various screen sizes and orientations.
	-Feedback: Uses `Toast` messages to confirm successful actions (e.g., "Item added") or warn about invalid inputs.
	-Theming: uses a custom color palette (`nature1` through `nature4`) to provide a outdoor/camping theme.


