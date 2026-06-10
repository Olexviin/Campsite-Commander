package com.example.campsitecommander

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen


//ST10520342//
//Olerato B Kgonothi//

class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivity"

    private val itemList     = ArrayList<String>()   // Stores item names
    private val categoryList = ArrayList<String>()   // Stores category labels
    private val quantityList = ArrayList<Int>()      // Stores quantity as integers
    private val commentsList = ArrayList<String>()   // Stores optional comments

    private val PREFS_NAME = "GearPrefs"
    private val KEY_ITEMS = "items"
    private val KEY_CATEGORIES = "categories"
    private val KEY_QUANTITIES = "quantities"
    private val KEY_COMMENTS = "comments"

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadGearData()

        Log.d(TAG, "onCreate: MainActivity started successfully.")

        val btnAddItem: Button = findViewById(R.id.btnAddItem)
        val btnViewList: Button = findViewById(R.id.btnViewList)
        val btnExit: Button = findViewById(R.id.btnExit)
        val tvItemCount: TextView = findViewById(R.id.ItemCount)

        btnAddItem.setOnClickListener {
            Log.d(TAG, "btnAdd clicked - opening input dialog.")
            showAddItemDialog(tvItemCount)
        }

        btnViewList.setOnClickListener {
            Log.d(TAG, "btnViewList clicked - navigating to SecondActivity.")

            if (itemList.isEmpty()) {
                Log.e(TAG, "btnViewList: Attempted to view an empty packing list.")
                Toast.makeText(this, "Your packing list is empty! Add items first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, SecondActivity::class.java)
            intent.putStringArrayListExtra("ITEMS", itemList)
            intent.putStringArrayListExtra("CATEGORIES", categoryList)
            intent.putIntegerArrayListExtra("QUANTITIES", quantityList)
            intent.putStringArrayListExtra("COMMENTS", commentsList)

            Log.d(TAG, "Passing ${itemList.size} items to SecondActivity.")
            startActivity(intent)
        }

        btnExit.setOnClickListener {
            Log.d(TAG, "btnExit clicked - closing application.")
            finishAffinity()
        }
    }

    private fun showAddItemDialog(tvItemCount: TextView) {
        val builder = AlertDialog.Builder(this)
        val context = builder.context

        val scrollView = android.widget.ScrollView(context)
        val dialogLayout = LinearLayout(context)
        dialogLayout.orientation = LinearLayout.VERTICAL
        val padding = (24 * resources.displayMetrics.density).toInt()
        dialogLayout.setPadding(padding, padding, padding, padding)

        val etItem = EditText(context).apply {
            hint = "Item Name (e.g. Backpack)"
        }
        dialogLayout.addView(etItem)

        val etCategory = EditText(context).apply {
            hint = "Category (e.g. Clothing)"
        }
        dialogLayout.addView(etCategory)

        val etQuantity = EditText(context).apply {
            hint = "Quantity (e.g. 5)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        dialogLayout.addView(etQuantity)

        val etComments = EditText(context).apply {
            hint = "Comments (optional)"
        }
        dialogLayout.addView(etComments)

        scrollView.addView(dialogLayout)

        builder.setTitle("Add Camping Gear")
            .setView(scrollView)
            .setPositiveButton("Save") { dialog, _ ->
                val item = etItem.text.toString().trim()
                val category = etCategory.text.toString().trim()
                val qtyStr = etQuantity.text.toString().trim()
                val comments = etComments.text.toString().trim()

                when {
                    item.isEmpty() -> {
                        Log.e(TAG, "Validation failed: Item name is empty.")
                        Toast.makeText(this, "Item name cannot be empty.", Toast.LENGTH_SHORT).show()
                    }
                    category.isEmpty() -> {
                        Log.e(TAG, "Validation failed: Category is empty.")
                        Toast.makeText(this, "Category cannot be empty.", Toast.LENGTH_SHORT).show()
                    }
                    qtyStr.isEmpty() -> {
                        Log.e(TAG, "Validation failed: Quantity is empty.")
                        Toast.makeText(this, "Quantity cannot be empty.", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        val quantity = qtyStr.toIntOrNull()
                        if (quantity == null || quantity <= 0) {
                            Log.e(TAG, "Validation failed: Invalid quantity value '$qtyStr'.")
                            Toast.makeText(this, "Please enter a valid quantity (number > 0).", Toast.LENGTH_SHORT).show()
                        } else {
                            itemList.add(item)
                            categoryList.add(category)
                            quantityList.add(quantity)
                            commentsList.add(if (comments.isEmpty()) "N/A" else comments)

                            Log.d(TAG, "Item added -> Name: $item | Category: $category | Qty: $quantity | Comments: $comments")
                            Toast.makeText(this, "'$item' added to gear list!", Toast.LENGTH_SHORT).show()

                            saveGearData()
                            updateItemCount(tvItemCount)

                            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.hideSoftInputFromWindow(etItem.windowToken, 0)
                            dialog.dismiss()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                Log.d(TAG, "User cancelled the dialog.")
                dialog.cancel()
            }
            .show()
    }

    private fun updateItemCount(tvItemCount: TextView) {
        val count = itemList.size
        tvItemCount.text = "Items in list: $count"
        Log.d(TAG, "updateItemCount: $count item(s) currently in list.")
    }

    private fun saveGearData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        editor.putString(KEY_ITEMS, itemList.joinToString(","))
        editor.putString(KEY_CATEGORIES, categoryList.joinToString(","))
        editor.putString(KEY_QUANTITIES, quantityList.joinToString(","))
        editor.putString(KEY_COMMENTS, commentsList.joinToString(","))

        editor.apply()
        Log.d(TAG, "saveGearData: Data saved to SharedPreferences.")
    }

    private fun loadGearData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val itemsStr = prefs.getString(KEY_ITEMS, "") ?: ""
        val categoriesStr = prefs.getString(KEY_CATEGORIES, "") ?: ""
        val quantitiesStr = prefs.getString(KEY_QUANTITIES, "") ?: ""
        val commentsStr = prefs.getString(KEY_COMMENTS, "") ?: ""

        if (itemsStr.isNotEmpty()) {
            itemList.clear()
            itemList.addAll(itemsStr.split(","))

            categoryList.clear()
            categoryList.addAll(categoriesStr.split(","))

            quantityList.clear()
            quantityList.addAll(quantitiesStr.split(",").map { it.toIntOrNull() ?: 1 })

            commentsList.clear()
            commentsList.addAll(commentsStr.split(","))

            Log.d(TAG, "loadGearData: Loaded ${itemList.size} items.")
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: MainActivity resumed.")
        loadGearData() // Reload data in case it was reset in SecondActivity
        val tvItemCount: TextView? = findViewById(R.id.ItemCount)
        tvItemCount?.let { updateItemCount(it) }
    }
}
