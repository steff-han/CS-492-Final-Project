package com.example.cs492finalproject.ui.search

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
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
import com.example.cs492finalproject.data.model.RatingSummary
import com.example.cs492finalproject.data.model.Recipe
import java.util.Locale
import kotlin.math.roundToInt

data class SearchResultColors(val title: Int, val subtitle: Int, val star: Int, val emptyStar: Int)

data class SearchResultItem(val recipe: Recipe, val rating: RatingSummary?)

class SearchResultAdapter(
    private val onClick: (Recipe) -> Unit,
) : ListAdapter<SearchResultItem, SearchResultAdapter.ViewHolder>(Diff) {

    var colors: SearchResultColors? = null
        set(value) {
            if (field != value) {
                field = value
                notifyItemRangeChanged(0, itemCount)
            }
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.recipe_image)
        private val name: TextView = view.findViewById(R.id.recipe_name)
        private val details: TextView = view.findViewById(R.id.recipe_details)
        private val rating: TextView = view.findViewById(R.id.recipe_rating)

        fun bind(item: SearchResultItem) {
            val recipe = item.recipe
            name.text = recipe.name ?: "Untitled recipe"
            details.text = listOfNotNull(recipe.area, recipe.category).joinToString(", ")
            colors?.let {
                name.setTextColor(it.title)
                details.setTextColor(it.subtitle)
                rating.setTextColor(it.subtitle)
            }
            bindRating(item.rating)
            image.clipToOutline = true
            image.load(recipe.thumbnailUrl)
            itemView.setOnClickListener { onClick(recipe) }
        }

        private fun bindRating(summary: RatingSummary?) {
            if (summary == null) {
                rating.visibility = View.GONE
                return
            }
            val filled = summary.average.roundToInt().coerceIn(0, 5)
            val text = SpannableStringBuilder()
            repeat(5) { index ->
                val start = text.length
                text.append("★")
                val color = colors?.let { if (index < filled) it.star else it.emptyStar }
                if (color != null) {
                    text.setSpan(ForegroundColorSpan(color), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
            val reviews = if (summary.count == 1) "1 review" else "${summary.count} reviews"
            text.append("  ").append(String.format(Locale.getDefault(), "%.1f", summary.average)).append(" ($reviews)")
            rating.text = text
            rating.contentDescription = String.format(Locale.getDefault(), "Rated %.1f out of 5 from %s", summary.average, reviews)
            rating.visibility = View.VISIBLE
        }
    }

    private object Diff : DiffUtil.ItemCallback<SearchResultItem>() {
        override fun areItemsTheSame(oldItem: SearchResultItem, newItem: SearchResultItem) = oldItem.recipe.id == newItem.recipe.id
        override fun areContentsTheSame(oldItem: SearchResultItem, newItem: SearchResultItem) = oldItem == newItem
    }
}
