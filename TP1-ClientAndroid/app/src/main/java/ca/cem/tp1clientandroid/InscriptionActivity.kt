package ca.cem.tp1clientandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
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

    override fun onCreate(savedInstanceState: Bundle?) {
        title = resources.getString(R.string.Inscription)
        super.onCreate(savedInstanceState)
        binding = ActivityInscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnInscription.setOnClickListener {
            val service = RetrofitUtil.get()
            var request = SignupRequest()
            if(binding.inputMotDePasse.text.toString() != binding.inputConfirmationMotDePasse.text.toString()) {
                Snackbar.make(binding.root, "Les mots de passe ne correspondent pas", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            request.username = binding.inputNom.text.toString()
            request.password = binding.inputMotDePasse.text.toString()
            if(request.username == "" || request.password == "") {
                Snackbar.make(binding.root, "Veuillez remplir tous les champs", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val intent = Intent(this, AccueilActivity::class.java)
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
                        Log.e("RETROFIT", response.toString())
                        binding.tvMessage.text = response.toString()
                    }
                }

                override fun onFailure(call: Call<SigninResponse>, t: Throwable) {
                    Log.e("RETROFIT", t.message!!)
                    binding.tvMessage.text = t.message!!
                }
            })
        }
    }
}