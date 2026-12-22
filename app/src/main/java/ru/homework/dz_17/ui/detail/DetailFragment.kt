package ru.homework.dz_17.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.homework.dz_17.R
import ru.homework.dz_17.api.ApiProvider
import ru.homework.dz_17.databinding.FragmentDetailBinding
import ru.homework.dz_17.model.Movie
import ru.homework.dz_17.util.loadPoster

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private var movieId = 0L

    fun selectMovie(id: Long) {
        movieId = id
        if (_binding != null) loadMovie()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        movieId = savedInstanceState?.getLong(STATE_MOVIE_ID) ?: 0L

        // фильм еще не выбран - заглушка
        if (movieId == 0L) showPlaceholder() else loadMovie()
    }

    private fun showPlaceholder() {
        binding.detailScroll.visibility = View.GONE
        binding.placeholderText.visibility = View.VISIBLE
    }

    private fun loadMovie() {
        binding.placeholderText.visibility = View.GONE
        binding.detailScroll.visibility = View.VISIBLE
        binding.progress.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val movie = ApiProvider.api.movieById(movieId)
                render(movie)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.error_load, e.message.orEmpty()),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                if (_binding != null) binding.progress.visibility = View.GONE
            }
        }
    }

    private fun render(movie: Movie) {
        binding.movieName.text = movie.displayName
        binding.moviePoster.loadPoster(movie.poster?.previewUrl, crop = false)

        val meta = mutableListOf<String>()
        movie.year?.let { meta.add(it.toString()) }
        movie.countries?.asSequence()
            ?.mapNotNull { it.name }
            ?.take(2)
            ?.forEach { meta.add(it) }
        movie.movieLength?.let { meta.add("$it мин") }
        binding.movieMeta.text = meta.joinToString(" • ")

        binding.movieRating.text = listOfNotNull(
            movie.rating?.kp?.takeIf { it > 0 }?.let { "КП ${fmt(it)}" },
            movie.rating?.imdb?.takeIf { it > 0 }?.let { "IMDb ${fmt(it)}" }
        ).joinToString("  •  ")

        binding.movieGenres.text = movie.genres
            ?.mapNotNull { it.name }
            ?.joinToString(", ")
            .orEmpty()

        binding.movieDescription.text =
            movie.description ?: movie.shortDescription.orEmpty()

        bindTrailerButton(movie)
    }

    private fun bindTrailerButton(movie: Movie) {
        val trailerUrl = movie.videos?.trailers
            ?.firstOrNull { it.site == "YouTube" || it.url != null }
            ?.url
        if (trailerUrl.isNullOrEmpty()) {
            binding.trailerButton.visibility = View.GONE
            return
        }
        binding.trailerButton.visibility = View.VISIBLE
        binding.trailerButton.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl)))
        }
    }

    private fun fmt(value: Double): String =
        String.format(java.util.Locale.US, "%.1f", value)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_MOVIE_ID, movieId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val STATE_MOVIE_ID = "state_movie_id"
    }
}