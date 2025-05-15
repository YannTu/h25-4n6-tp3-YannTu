package ca.cem.tp1clientandroid.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ca.cem.tp1clientandroid.AccueilActivity
import ca.cem.tp1clientandroid.ConsultationActivity
import ca.cem.tp1clientandroid.R
import ca.cem.tp1clientandroid.databinding.TacheItemBinding
import org.kickmyb.transfer.HomeItemResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TacheAdapter(private val deleteCallback: (Long) -> Unit) : ListAdapter<HomeItemResponse, TacheAdapter.TacheItemViewHolder>(TacheItemDiffCallback) {
    inner class TacheItemViewHolder(private val binding: TacheItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tache: HomeItemResponse) {
            binding.tvNom.text = tache.name
            binding.tvDate.text = "${binding.root.resources.getString(R.string.DateEcheance)} :"
            binding.dateEcheance.text = convertirDate(tache.deadline)
            binding.avancementBar.progress = tache.percentageDone
            binding.tvProgressTache.text = "${tache.percentageDone}%"
            binding.tempsEcouleBar.progress = tache.percentageTimeSpent.toInt()
            binding.tvProgressTemps.text = "${tache.percentageTimeSpent}%"

            binding.tacheText.setOnClickListener {
                val intent = Intent(binding.root.context, ConsultationActivity::class.java)
                intent.putExtra("tacheId", tache.id)
                binding.root.context.startActivity(intent)
            }

            binding.redSection.setOnClickListener {
                deleteCallback(tache.id)
            }
        }
    }

    private fun convertirDate(date: Date?): String {
        if (date == null) {
            return "Date non définie"
        }

        val formatSortie = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formatSortie.format(date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TacheItemViewHolder {
        val binding: TacheItemBinding = TacheItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TacheItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TacheItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

object TacheItemDiffCallback : DiffUtil.ItemCallback<HomeItemResponse>() {
    override fun areItemsTheSame(oldItem: HomeItemResponse, newItem: HomeItemResponse): Boolean {
        return oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: HomeItemResponse, newItem: HomeItemResponse): Boolean {
        return oldItem.name == newItem.name &&
                oldItem.deadline?.time == newItem.deadline?.time &&
                oldItem.percentageDone == newItem.percentageDone &&
                oldItem.percentageTimeSpent == newItem.percentageTimeSpent
    }
}