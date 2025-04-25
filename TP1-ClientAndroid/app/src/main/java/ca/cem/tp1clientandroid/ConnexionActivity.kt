package ca.cem.tp1clientandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import ca.cem.tp1clientandroid.databinding.ActivityConnexionBinding
import ca.cem.tp1clientandroid.http.RetrofitUtil
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.kickmyb.transfer.SigninRequest
import org.kickmyb.transfer.SigninResponse

class ConnexionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConnexionBinding
    private var progressDialog: android.app.Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        title = resources.getString(R.string.Connexion)
        super.onCreate(savedInstanceState)
        binding = ActivityConnexionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnConnexion.setOnClickListener {
            val service = RetrofitUtil.get()
            var request = SigninRequest()
            request.username = binding.inputNom.text.toString()
            request.password = binding.inputMotDePasse.text.toString()
            if(request.username == "" || request.password == "") {
                Snackbar.make(binding.root, "Veuillez remplir tous les champs", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val intent = Intent(this, AccueilActivity::class.java)
            binding.btnConnexion.isEnabled = false
            binding.btnInscription.isEnabled = false
            showLoadingDialog(true)
            service.signin(request).enqueue(object : Callback<SigninResponse> {
                override fun onResponse(
                    call: Call<SigninResponse>,
                    response: Response<SigninResponse>
                ) {
                    if (response.isSuccessful) {
                        val resultat = SigninResponse()
                        resultat.username = response.body()!!.username
                        UsernameSession.username = resultat.username
                        Log.i("RETROFIT", resultat.username.toString())
                        startActivity(intent)
                    } else {
                        Log.e("RETROFIT", response.toString())
                        binding.tvMessage.text = response.toString()
                        binding.btnConnexion.isEnabled = true
                        binding.btnInscription.isEnabled = true
                        showLoadingDialog(false)
                    }
                }

                override fun onFailure(call: Call<SigninResponse>, t: Throwable) {
                    Log.e("RETROFIT", t.message!!)
                    binding.tvMessage.text = t.message!!
                    binding.btnConnexion.isEnabled = true
                    binding.btnInscription.isEnabled = true
                    showLoadingDialog(false)
                }
            })
        }
        binding.btnInscription.setOnClickListener {
            val intent = Intent(this, InscriptionActivity::class.java)
            startActivity(intent)
        }

        val message = intent.getStringExtra("snackbar_message")
        if (message != null) {
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun showLoadingDialog(isLoading: Boolean) {
        if (isLoading) {
            if (progressDialog == null) {
                progressDialog = android.app.Dialog(this).apply {
                    setContentView(R.layout.dialog_progress)
                    setCancelable(false)
                }
            }
            progressDialog?.findViewById<TextView>(R.id.tvMessage)?.text = getString(R.string.ChargementConnexion)
            progressDialog?.show()
        } else {
            progressDialog?.dismiss()
        }
    }
}