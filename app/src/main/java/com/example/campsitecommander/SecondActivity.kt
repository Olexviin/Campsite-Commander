package com.example.campsitecommander

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity


//ST10520342//
//Olerato B Kgonothi//

class SecondActivity : AppCompatActivity() {

    private val tag = "SecondActivity"
    private lateinit var itemArray     : ArrayList<String>
    private lateinit var categoryArray : ArrayList<String>
    private lateinit var quantityArray : ArrayList<Int>
    private lateinit var commentsArray : ArrayList<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        Log.d(tag, "onCreate: SecondActivity started.")

        itemArray     = intent.getStringArrayListExtra("ITEMS")      ?: ArrayList()
        categoryArray = intent.getStringArrayListExtra("CATEGORIES") ?: ArrayList()
        quantityArray = intent.getIntegerArrayListExtra("QUANTITIES") ?: ArrayList()
        commentsArray = intent.getStringArrayListExtra("COMMENTS")   ?: ArrayList()

        Log.d(tag, "Received ${itemArray.size} item(s) from MainActivity.")

        val btnShowItems: Button = findViewById(R.id.btnShowItems)
        val btnFilteredItems: Button = findViewById(R.id.btnFilteredItems)
        val btnRest: Button = findViewById(R.id.btnRest)
        val btnExit: Button = findViewById(R.id.btnExit)

        btnShowItems.setOnClickListener {
            Log.d(tag, "btnShowItems clicked - displaying full packing list.")
            displayAllItems()
        }

        btnFilteredItems.setOnClickListener {
            Log.d(tag, "btnFilteredItems clicked - displaying items with quantity >= 2.")
            displayFilteredItems()
        }

        btnRest.setOnClickListener {
            Log.d(tag, "btnRest clicked - initiating reset.")
            handleReset()
        }

        btnExit.setOnClickListener {
            Log.d(tag, "btnExit clicked - finishing SecondActivity, returning to MainActivity.")
            finish()
        }
    }

    private fun handleReset() {
        if (itemArray.isEmpty()) {
            Toast.makeText(this, "List is already empty.", Toast.LENGTH_SHORT).show()
            return
        }

        // Record the data being cleared in logs (Data Records)
        Log.i(tag, "--- DATA RESET INITIATED ---")
        Log.i(tag, "The following records were cleared:")
        for (i in itemArray.indices) {
            Log.i(tag, "Record #$i: ${itemArray[i]} | Category: ${categoryArray[i]} | Qty: ${quantityArray[i]}")
        }
        Log.i(tag, "Total records archived to log: ${itemArray.size}")

        // Clear local arrays
        itemArray.clear()
        categoryArray.clear()
        quantityArray.clear()
        commentsArray.clear()

        // Clear SharedPreferences
        val prefs = getSharedPreferences("GearPrefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        Log.d(tag, "SharedPreferences cleared and local arrays reset.")
        Toast.makeText(this, "All gear records have been reset.", Toast.LENGTH_LONG).show()
        
        // Return to main activity to refresh UI
        finish()
    }

    private fun displayAllItems() {
        if (itemArray.isEmpty()) {
            Log.e(tag, "displayAllItems: Array is empty — nothing to display.")
            Toast.makeText(this, "No items in packing list.", Toast.LENGTH_SHORT).show()
            return
        }

        val sb = StringBuilder()
        sb.append("📦 YOUR FULL PACKING LIST\n")
        sb.append("══════════════════════════\n\n")

        for (i in itemArray.indices) {
            sb.append("${i + 1}. ${itemArray[i]}\n")
            sb.append("   Category : ${categoryArray[i]}\n")
            sb.append("   Quantity : ${quantityArray[i]}\n")
            sb.append("   Comments : ${commentsArray[i]}\n")
            sb.append("──────────────────────────\n")

            Log.d(tag, "Displaying item[$i]: ${itemArray[i]} | Qty: ${quantityArray[i]}")
        }

        sb.append("\nTotal items: ${itemArray.size}")
        showResultDialog("Full Gear List", sb.toString())
    }

    private fun displayFilteredItems() {
        if (itemArray.isEmpty()) {
            Toast.makeText(this, "No items in gear list.", Toast.LENGTH_SHORT).show()
            return
        }

        val sb = StringBuilder()
        sb.append("🔢 GEAR WITH QUANTITY ≥ 2\n")
        sb.append("══════════════════════════\n\n")

        var matchCount = 0

        for (i in itemArray.indices) {
            if (quantityArray[i] >= 2) {
                matchCount++
                sb.append("$matchCount. ${itemArray[i]}\n")
                sb.append("   Category : ${categoryArray[i]}\n")
                sb.append("   Quantity : ${quantityArray[i]}\n")
                sb.append("   Comments : ${commentsArray[i]}\n")
                sb.append("──────────────────────────\n")

                Log.d(tag, "Filtered item[$i]: ${itemArray[i]} | Qty: ${quantityArray[i]} ✓")
            } else {
                Log.d(tag, "Skipped item[$i]: ${itemArray[i]} | Qty: ${quantityArray[i]} (< 2)")
            }
        }

        if (matchCount == 0) {
            Log.e(tag, "displayFilteredItems: No items with quantity >= 2 found.")
            Toast.makeText(this, "No gear has a quantity of 2 or more.", Toast.LENGTH_SHORT).show()
            return
        }

        sb.append("\nMatching items: $matchCount of ${itemArray.size}")
        showResultDialog("Gear with 2+ Quantities", sb.toString())
    }

    private fun showResultDialog(title: String, message: String) {
        Log.d(tag, "showResultDialog: Showing dialog titled '$title'.")

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Close") { dialog, _ ->
                dialog.dismiss()
                Log.d(tag, "Result dialog dismissed.")
            }
            .show()
    }
}
