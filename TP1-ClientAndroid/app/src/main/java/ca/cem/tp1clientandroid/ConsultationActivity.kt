package ca.cem.tp1clientandroid

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import ca.cem.tp1clientandroid.databinding.ActivityConsultationBinding
import ca.cem.tp1clientandroid.databinding.NavHeaderBinding
import ca.cem.tp1clientandroid.http.RetrofitUtil
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import org.kickmyb.transfer.TaskDetailResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat

class ConsultationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsultationBinding
    private lateinit var actionBarDrawerToggle: ActionBarDrawerToggle
    private var progressDialog: android.app.Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        title = "Consultation"
        super.onCreate(savedInstanceState)
        binding = ActivityConsultationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavHeaderBinding.bind(binding.nvTiroir.getHeaderView(0)).username.text = UsernameSession.username
        val tacheId = intent.getLongExtra("tacheId", 0)
        val service = RetrofitUtil.get()
        binding.tache.visibility = android.view.View.GONE
        binding.progressBar.visibility = android.view.View.VISIBLE
        service.getDetail(tacheId).enqueue(object : Callback<TaskDetailResponse> {
            override fun onResponse(
                call: Call<TaskDetailResponse>,
                response: Response<TaskDetailResponse>
            ) {
                if (response.isSuccessful) {
                    Log.i("RETROFIT", Gson().toJson(response.body()))
                    val tache = response.body()!!
                    binding.tvNomTache.text = tache.name
                    binding.tvDateEcheance.text = "${resources.getString(R.string.DateEcheance)} : ${SimpleDateFormat("dd-MM-yyyy").format( tache.deadline)}"
                    binding.avancementBar.progress = tache.percentageDone
                    binding.tvProgressTache.text = "${tache.percentageDone}%"
                    binding.tempsEcouleBar.progress = tache.percentageTimeSpent.toInt()
                    binding.tvProgressTemps.text = "${tache.percentageTimeSpent}%"

                    binding.seekBarAvancement.progress = tache.percentageDone
                    binding.tvPourcentage.text = "${tache.percentageDone}%"
                    binding.seekBarAvancement.setOnSeekBarChangeListener(object :
                        SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                            binding.tvPourcentage.text = "${progress}%"
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    })
                    binding.btnModifierAvancement.setOnClickListener {
                        val newProgress = binding.seekBarAvancement.progress

                        if (newProgress in 0..100) {
                            binding.btnModifierAvancement.isEnabled = false
                            showLoadingDialog(true, getString(R.string.ChargementModification))
                            service.getProgress(tache.id, newProgress).enqueue(object : Callback<String> {
                                override fun onResponse(
                                    call: Call<String>,
                                    response: Response<String>
                                ) {
                                    if (response.isSuccessful) {
                                        Log.i("RETROFIT", response.toString())
                                        binding.avancementBar.progress = newProgress
                                        binding.tvProgressTache.text = "${newProgress}%"
                                    } else {
                                        Log.e("RETROFIT", response.errorBody().toString())
                                        binding.tvMessage.text = response.errorBody().toString()
                                    }
                                    binding.btnModifierAvancement.isEnabled = true
                                    showLoadingDialog(false, "")
                                }

                                override fun onFailure(call: Call<String>, t: Throwable) {
                                    Log.e("RETROFIT", t.message!!)
                                    binding.btnModifierAvancement.isEnabled = true
                                    showLoadingDialog(false, "")
                                }
                            })
                        }
                    }
                } else {
                    Log.e("RETROFIT", response.errorBody().toString())
                    binding.tvNomTache.text = "Tâche non trouvée"
                    binding.tvMessage.text = response.errorBody().toString()
                }
                binding.tache.visibility = android.view.View.VISIBLE
                binding.progressBar.visibility = android.view.View.GONE
            }

            override fun onFailure(call: Call<TaskDetailResponse>, t: Throwable) {
                Log.e("RETROFIT", t.message!!)
                binding.tvNomTache.text = t.message!!
                binding.tache.visibility = android.view.View.VISIBLE
                binding.progressBar.visibility = android.view.View.GONE
            }
        })
        setupDrawer()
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
                            Log.e("RETROFIT", t.message!!)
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