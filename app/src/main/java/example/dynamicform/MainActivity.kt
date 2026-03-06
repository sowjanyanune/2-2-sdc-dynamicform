package example.dynamicform

import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var formContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        formContainer = findViewById(R.id.formContainer)
        loadFormFromJson()
    }

    private fun loadFormFromJson() {

        val jsonString = loadJSONFromAssets()
        val jsonObject = JSONObject(jsonString)
        val fields = jsonObject.getJSONArray("fields")

        for (i in 0 until fields.length()) {

            val field = fields.getJSONObject(i)
            val type = field.getString("type")
            val label = field.getString("label")

            when (type) {

                "text" -> createEditText(label, false)

                "number" -> createEditText(label, true)

                "dropdown" -> createSpinner(label, field)

                "checkbox" -> createCheckBox(label)
            }
        }

        createSubmitButton()
    }

    private fun createEditText(label: String, isNumber: Boolean) {

        val textView = TextView(this)
        textView.text = label
        formContainer.addView(textView)

        val editText = EditText(this)
        editText.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        if (isNumber) {
            editText.inputType = InputType.TYPE_CLASS_NUMBER
        }

        formContainer.addView(editText)
    }

    private fun createSpinner(label: String, field: JSONObject) {

        val textView = TextView(this)
        textView.text = label
        formContainer.addView(textView)

        val spinner = Spinner(this)

        val optionsArray = field.getJSONArray("options")
        val options = mutableListOf<String>()

        for (i in 0 until optionsArray.length()) {
            options.add(optionsArray.getString(i))
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            options
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        formContainer.addView(spinner)
    }

    private fun createCheckBox(label: String) {

        val checkBox = CheckBox(this)
        checkBox.text = label
        formContainer.addView(checkBox)
    }

    private fun createSubmitButton() {

        val button = Button(this)
        button.text = "Submit"

        button.setOnClickListener {
            Toast.makeText(
                this,
                "Form Submitted Successfully!",
                Toast.LENGTH_LONG
            ).show()
        }

        formContainer.addView(button)
    }

    private fun loadJSONFromAssets(): String {

        val inputStream: InputStream = assets.open("form.json")
        val size = inputStream.available()
        val buffer = ByteArray(size)
        inputStream.read(buffer)
        inputStream.close()

        return String(buffer, Charsets.UTF_8)
    }
}