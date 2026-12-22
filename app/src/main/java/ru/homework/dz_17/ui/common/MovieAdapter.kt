package ru.homework.dz_17.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.homework.dz_17.databinding.ItemMovieBinding
import ru.homework.dz_17.databinding.ItemMovieTileBinding
import ru.homework.dz_17.model.Movie
import ru.homework.dz_17.util.loadPoster
import java.util.Locale

class MovieAdapter(
    private val onClick: (Movie) -> Unit,
    private val tiles: Boolean = false
) : ListAdapter<Movie, RecyclerView.ViewHolder>(DIFF) {

    // два типа: строка и квадратная плитка
    override fun getItemViewType(position: Int): Int =
        if (tiles) TYPE_TILE else TYPE_ROW

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_TILE) {
            TileViewHolder(ItemMovieTileBinding.inflate(inflater, parent, false))
        } else {
            RowViewHolder(ItemMovieBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val movie = getItem(position)
        when (holder) {
            is RowViewHolder -> holder.bind(movie)
            is TileViewHolder -> holder.bind(movie)
        }
    }

    inner class RowViewHolder(private val binding: ItemMovieBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            binding.movieName.text = movie.displayName
            binding.movieMeta.text = metaLine(movie)
            bindRating(binding.movieRating, movie)
            binding.moviePoster.loadPoster(movie.poster?.previewUrl)
            binding.root.setOnClickListener { onClick(movie) }
        }
    }

    inner class TileViewHolder(private val binding: ItemMovieTileBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: Movie) {
            binding.movieName.text = movie.displayName
            binding.movieMeta.text = movie.year?.toString().orEmpty()
            bindRating(binding.movieRating, movie)
            binding.moviePoster.loadPoster(movie.poster?.previewUrl)
            binding.root.setOnClickListener { onClick(movie) }
        }
    }

    private fun bindRating(view: TextView, movie: Movie) {
        val rating = movie.rating?.kp
        if (rating != null && rating > 0) {
            view.visibility = View.VISIBLE
            view.text = String.format(Locale.US, "%.1f", rating)
        } else {
            view.visibility = View.GONE
        }
    }

    private fun metaLine(movie: Movie): String {
        val parts = mutableListOf<String>()
        movie.year?.let { parts.add(it.toString()) }
        movie.genres?.asSequence()
            ?.mapNotNull { it.name }
            ?.take(2)
            ?.forEach { parts.add(it) }
        return parts.joinToString(" • ")
    }

    companion object {
        private const val TYPE_ROW = 0
        private const val TYPE_TILE = 1

        val DIFF = object : DiffUtil.ItemCallback<Movie>() {
            override fun areItemsTheSame(oldItem: Movie, newItem: Movie) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Movie, newItem: Movie) =
                oldItem == newItem
        }
    }
}