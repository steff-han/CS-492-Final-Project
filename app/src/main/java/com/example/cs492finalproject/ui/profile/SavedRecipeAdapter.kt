package com.example.cs492finalproject.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.example.cs492finalproject.R
import com.example.cs492finalproject.data.model.SavedRecipe
import java.text.SimpleDateFormat
import java.util.Locale

data class SavedRecipeRowColors(val title: Int, val subtitle: Int)

class SavedRecipeAdapter(
    private val onClick: (SavedRecipe) -> Unit,
) : ListAdapter<SavedRecipe, SavedRecipeAdapter.ViewHolder>(Diff) {

    var colors: SavedRecipeRowColors? = null
        set(value) {
            if (field != value) {
                field = value
                notifyItemRangeChanged(0, itemCount)
            }
        }

    var savedLabel: String = "Saved"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_saved_recipe, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.recipe_image)
        private val name: TextView = view.findViewById(R.id.recipe_name)
        private val savedDate: TextView = view.findViewById(R.id.recipe_saved_date)

        fun bind(recipe: SavedRecipe) {
            name.text = recipe.recipeName ?: "Untitled recipe"
            savedDate.text = recipe.createdAt?.let { "$savedLabel ${formatDate(it)}" }.orEmpty()
            colors?.let {
                name.setTextColor(it.title)
                savedDate.setTextColor(it.subtitle)
            }
            image.clipToOutline = true
            image.load(recipe.recipeThumbnail)
            itemView.setOnClickListener { onClick(recipe) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<SavedRecipe>() {
        override fun areItemsTheSame(oldItem: SavedRecipe, newItem: SavedRecipe) = oldItem.recipeId == newItem.recipeId
        override fun areContentsTheSame(oldItem: SavedRecipe, newItem: SavedRecipe) = oldItem == newItem
    }

    private companion object {
        val isoDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fun formatDate(timestamp: String): String =
            runCatching {
                isoDate.parse(timestamp.take(10))?.let { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(it) }
            }.getOrNull() ?: timestamp.take(10)
    }
}
