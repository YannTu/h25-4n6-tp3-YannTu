package ca.cem.tp1clientandroid

import android.app.DatePickerDialog
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import ca.cem.tp1clientandroid.databinding.ActivityCreationBinding
import ca.cem.tp1clientandroid.databinding.NavHeaderBinding
import ca.cem.tp1clientandroid.http.RetrofitUtil
import com.google.android.material.snackbar.Snackbar
import org.kickmyb.transfer.AddTaskRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar

class CreationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreationBinding
    private lateinit var actionBarDrawerToggle: ActionBarDrawerToggle
    private var progressDialog: android.app.Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        title = resources.getString(R.string.Creation)
        super.onCreate(savedInstanceState)
        binding = ActivityCreationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavHeaderBinding.bind(binding.nvTiroir.getHeaderView(0)).username.text = UsernameSession.username
        binding.btnChoisirDate.setOnClickListener {
            showDatePickerDialog()
        }
        binding.btnCreer.setOnClickListener {
            binding.btnCreer.isEnabled = false
            showLoadingDialog(true, getString(R.string.ChargementCreation))
            val service = RetrofitUtil.get()
            val tache: AddTaskRequest = AddTaskRequest()
            tache.name = binding.inputNomTache.text.toString()

            tache.deadline = SimpleDateFormat("dd/MM/yyyy").parse(binding.tvDateEcheance.text.toString())
            val intent = Intent(this, AccueilActivity::class.java)

            service.addTask(tache).enqueue(object : Callback<String> {
                override fun onResponse(
                    call: Call<String>,
                    response: Response<String>
                ) {
                    if (response.isSuccessful) {
                        Log.i("RETROFIT", tache.toString())
                        startActivity(intent)
                    } else {
                        Log.e("RETROFIT", response.toString())
                        binding.tvMessage.text = response.toString()
                        binding.btnCreer.isEnabled = true
                        showLoadingDialog(false, "")
                    }
                }

                override fun onFailure(call: Call<String>, t: Throwable) {
                    Log.e("RETROFIT", t.message!!)
                    binding.tvMessage.text = t.message!!
                    binding.btnCreer.isEnabled = true
                    showLoadingDialog(false, "")
                }
            })
        }

        val message = intent.getStringExtra("snackbar_message")
        if (message != null) {
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }

        setupDrawer()
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.tvDateEcheance.text = selectedDate
            }, year, month, day)

        datePickerDialog.show()
    }

    private fun setupDrawer() {
        setupDrawerApplicationBar()
        setupDrawerItemSelected()
    }

    private fun setupDrawerApplicationBar() {
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        actionBarDrawerToggle =
            ActionBarDrawerToggle(this, binding.dlTiroir, R.string.ouvert, R.string.ferme)

        binding.dlTiroir.addDrawerListener(actionBarDrawerToggle)
        actionBarDrawerToggle.syncState()
    }

    private fun setupDrawerItemSelected() {
        binding.nvTiroir.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.accueil_item -> {
                    val intent = Intent(this, AccueilActivity::class.java)
                    intent.putExtra("snackbar_message", resources.getString(R.string.SnackMessageAccueil))
                    startActivity(intent)
                }

                R.id.ajout_item -> {
                    val intent = Intent(this, CreationActivity::class.java)
                    intent.putExtra("snackbar_message", resources.getString(R.string.SnackMessageCreation))
                    startActivity(intent)
                }

                R.id.deconnexion_item -> {
                    val intent = Intent(this, ConnexionActivity::class.java)
                    intent.putExtra("snackbar_message", resources.getString(R.string.SnackMessageDeconnexion))
                    val service = RetrofitUtil.get()
                    showLoadingDialog(true, getString(R.string.ChargementDeconnexion))
                    service.signout().enqueue(object : Callback<String> {
                        override fun onResponse(
                            call: Call<String>,
                            response: Response<String>
                        ) {
                            if (response.isSuccessful) {
                                Log.i("RETROFIT", response.toString())
                                startActivity(intent)
                            } else {
                                println("Response error: ${response.errorBody()?.string()}")
                                showLoadingDialog(false, "")
                            }
                        }

                        override fun onFailure(call: Call<String>, t: Throwable) {
                            Log.i("RETROFIT", t.message!!)
                            Snackbar.make(binding.root, t.message!! , Snackbar.LENGTH_LONG).show()
                            showLoadingDialog(false, "")
                        }
                    })
                }
            }
            false
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        actionBarDrawerToggle.syncState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        actionBarDrawerToggle.onConfigurationChanged(newConfig)
        super.onConfigurationChanged(newConfig)
    }

    private fun showLoadingDialog(isLoading: Boolean, message: String) {
        if (isLoading) {
            if (progressDialog == null) {
                progressDialog = android.app.Dialog(this).apply {
                    setContentView(R.layout.dialog_progress)
                    setCancelable(false)
                }
            }
            progressDialog?.findViewById<TextView>(R.id.tvMessage)?.text = message
            progressDialog?.show()
        } else {
            progressDialog?.dismiss()
        }
    }
}