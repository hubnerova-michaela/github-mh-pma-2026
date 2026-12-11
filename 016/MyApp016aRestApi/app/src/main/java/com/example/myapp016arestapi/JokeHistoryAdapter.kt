package com.example.myapp016arestapi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp016arestapi.databinding.ItemJokeBinding

/**
 * Adaptér propojuje seznam načtených vtipů s RecyclerView (historie).
 */
class JokeHistoryAdapter(
    private val jokes: List<Joke>
) : RecyclerView.Adapter<JokeHistoryAdapter.JokeViewHolder>() {

    // ViewHolder drží binding jedné položky (jednoho vtipu)
    class JokeViewHolder(val binding: ItemJokeBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Vytvoří grafiku jedné položky v seznamu
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JokeViewHolder {
        val binding = ItemJokeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return JokeViewHolder(binding)
    }

    // Naplní jednu položku daty konkrétního vtipu
    override fun onBindViewHolder(holder: JokeViewHolder, position: Int) {
        val joke = jokes[position]
        holder.binding.tvItemSetup.text = joke.setup
        holder.binding.tvItemDelivery.text = joke.delivery
    }

    // Počet vtipů → RecyclerView ví, kolik řádků má vykreslit
    override fun getItemCount(): Int = jokes.size
}
