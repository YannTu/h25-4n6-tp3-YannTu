package ca.cem.tp1clientandroid

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import ca.cem.tp1clientandroid.adapters.TacheAdapter
import ca.cem.tp1clientandroid.databinding.ActivityAccueilBinding
import ca.cem.tp1clientandroid.databinding.NavHeaderBinding
import ca.cem.tp1clientandroid.http.RetrofitUtil
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import org.kickmyb.transfer.HomeItemResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AccueilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccueilBinding
    private lateinit var adapter: TacheAdapter
    private lateinit var actionBarDrawerToggle: ActionBarDrawerToggle
    private lateinit var snackbar: Snackbar
    private var progressDialog: android.app.Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        title = resources.getString(R.string.Accueil)
        super.onCreate(savedInstanceState)
        binding = ActivityAccueilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavHeaderBinding.bind(binding.nvTiroir.getHeaderView(0)).username.text = UsernameSession.username
        binding.btnCreation.setOnClickListener {
            val intent = Intent(this, CreationActivity::class.java)
            startActivity(intent)
        }

        val message = intent.getStringExtra("snackbar_message")
        if (message != null) {
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }

        setupDrawer()
        setupRecycler()
        setupSwipeToDelete()
        fillRecycler()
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
                            }
                            showLoadingDialog(false, "")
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
            return true
        }
        return when (item.itemId) {
            R.id.action_reload -> {
                fillRecycler()
                if (::snackbar.isInitialized)
                    snackbar.dismiss()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        actionBarDrawerToggle.syncState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        actionBarDrawerToggle.onConfigurationChanged(newConfig)
        super.onConfigurationChanged(newConfig)
    }

    private fun setupRecycler() {
        adapter = TacheAdapter { taskId ->
            deleteTaskFromServer(taskId)
        }
        binding.rvTacheAdapter.adapter = adapter
        binding.rvTacheAdapter.setHasFixedSize(true)
        binding.rvTacheAdapter.addItemDecoration(
            DividerItemDecoration(
                binding.rvTacheAdapter.context, DividerItemDecoration.VERTICAL
            )
        )
    }

    private fun fillRecycler() {
        if (!isNetworkAvailable()) {
            snackbar = Snackbar.make(binding.root, "Veuillez vous reconnectez au réseau", Snackbar.LENGTH_INDEFINITE).apply { show() }
            return
        }
        snackbar.dismiss()
        binding.rvTacheAdapter.visibility = android.view.View.GONE
        binding.progressBar.visibility = android.view.View.VISIBLE
        RetrofitUtil.get().getList().enqueue(object : Callback<List<HomeItemResponse>> {
            override fun onResponse(call: Call<List<HomeItemResponse>>, response: Response<List<HomeItemResponse>>) {
                if (response.isSuccessful) {
                    Log.i("RETROFIT", response.body().toString())
                    adapter.submitList(response.body())
                    Log.i("RETROFIT", Gson().toJson(adapter.currentList))
                } else {
                    println("RETROFIT error: ${response.errorBody()?.string()}")
                }
                binding.rvTacheAdapter.visibility = android.view.View.VISIBLE
                binding.progressBar.visibility = android.view.View.GONE
            }

            override fun onFailure(call: Call<List<HomeItemResponse>>, t: Throwable) {
                Log.e("RETROFIT", getString(R.string.EchecConnection), t)
                binding.rvTacheAdapter.visibility = android.view.View.VISIBLE
                binding.progressBar.visibility = android.view.View.GONE
            }
        })
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_accueil, menu)
        return true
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

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Prevent automatic deletion
                adapter.notifyItemChanged(viewHolder.adapterPosition)
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    val itemView = viewHolder.itemView
                    val redSection = itemView.findViewById<View>(R.id.red_section)

                    val maxSwipeDistance = dX.coerceAtLeast(-100 * resources.displayMetrics.density).coerceAtMost(0f)

                    val layoutParams = redSection.layoutParams
                    layoutParams.width = (-maxSwipeDistance).toInt()
                    redSection.layoutParams = layoutParams

                    super.onChildDraw(c, recyclerView, viewHolder, 0F, dY, actionState, isCurrentlyActive)
                } else {
                    super.onChildDraw(c, recyclerView, viewHolder, 0F, dY, actionState, isCurrentlyActive)
                }
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.rvTacheAdapter)
    }

    private fun deleteTaskFromServer(taskId: Long) {
        val service = RetrofitUtil.get()
        showLoadingDialog(true, getString(R.string.ChargementSuppression))
        service.deleteTask(taskId).enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                showLoadingDialog(false, "")
                if (response.isSuccessful) {
                    finish()
                    intent.putExtra("snackbar_message", resources.getString(R.string.TacheSupprimee))
                    startActivity(intent)
                } else {
                    val errorMessage = response.errorBody()?.string()!!
                    if(errorMessage.contains("IllegalArgumentException")) {
                        Snackbar.make(binding.root, getString(R.string.EchecSuppression), Snackbar.LENGTH_LONG).show()
                    } else {
                        Snackbar.make(binding.root, errorMessage, Snackbar.LENGTH_LONG).show()
                    }
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                showLoadingDialog(false, "")
                Snackbar.make(binding.root, getString(R.string.EchecConnection), Snackbar.LENGTH_LONG).show()
            }
        })
    }
}