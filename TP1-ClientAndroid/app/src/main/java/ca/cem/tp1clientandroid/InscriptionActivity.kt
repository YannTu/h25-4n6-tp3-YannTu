package ca.cem.tp1clientandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ca.cem.tp1clientandroid.databinding.ActivityInscriptionBinding
import ca.cem.tp1clientandroid.http.RetrofitUtil
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject
import org.kickmyb.transfer.SigninResponse
import org.kickmyb.transfer.SignupRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InscriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInscriptionBinding
    private var progressDialog: android.app.Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        title = resources.getString(R.string.Inscription)
        super.onCreate(savedInstanceState)
        binding = ActivityInscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnInscription.setOnClickListener {
            val service = RetrofitUtil.get()
            var request = SignupRequest()
            if(binding.inputMotDePasse.text.toString() != binding.inputConfirmationMotDePasse.text.toString()) {
                binding.inputConfirmationMotDePasse.error = getString(R.string.MotsDePasseCorrespondentPas)
                return@setOnClickListener
            }
            request.username = binding.inputNom.text.toString()
            request.password = binding.inputMotDePasse.text.toString()
            if(request.username == "" || request.password == "") {
                Snackbar.make(binding.root, getString(R.string.ChampsVide), Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val intent = Intent(this, AccueilActivity::class.java)
            binding.btnInscription.isEnabled = false
            showLoadingDialog(true)
            service.signup(request).enqueue(object : Callback<SigninResponse> {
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
                        val errorMessage = response.errorBody()?.string()!!
                        if (errorMessage.contains("UsernameTooShort")) {
                            binding.inputNom.error = getString(R.string.NomCourt)
                        } else if (errorMessage.contains("PasswordTooShort")) {
                            binding.inputMotDePasse.error = getString(R.string.MotDePasseCourt)
                        } else if (errorMessage.contains("UsernameAlreadyTaken")) {
                            binding.inputNom.error = getString(R.string.NomPris)
                        }
                        Log.e("RETROFIT", errorMessage)
                        binding.btnInscription.isEnabled = true
                        showLoadingDialog(false)
                    }
                }

                override fun onFailure(call: Call<SigninResponse>, t: Throwable) {
                    Log.e("RETROFIT", t.message!!)
                    Toast.makeText(this@InscriptionActivity, getString(R.string.EchecConnection), Toast.LENGTH_LONG).show()
                    binding.btnInscription.isEnabled = true
                    showLoadingDialog(false)
                }
            })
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
            progressDialog?.findViewById<TextView>(R.id.tvMessage)?.text = getString(R.string.ChargementInscription)
            progressDialog?.show()
        } else {
            progressDialog?.dismiss()
        }
    }
}