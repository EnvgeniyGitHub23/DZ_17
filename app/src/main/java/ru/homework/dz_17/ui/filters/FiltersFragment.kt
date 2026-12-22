package ru.homework.dz_17.ui.filters

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.homework.dz_17.MainActivity
import ru.homework.dz_17.R
import ru.homework.dz_17.api.ApiProvider
import ru.homework.dz_17.databinding.FragmentFiltersBinding
import ru.homework.dz_17.ui.common.MovieAdapter

class FiltersFragment : Fragment() {

    private var _binding: FragmentFiltersBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MovieAdapter

    private var genrePos = 0
    private var ratingPos = 0
    private var sortPos = 0
    private var yearFrom = ""
    private var yearTo = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFiltersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MovieAdapter(onClick = { movie ->
            (activity as? MainActivity)?.openMovieDetails(movie.id)
        })
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        setupSpinners(savedInstanceState)

        binding.applyButton.setOnClickListener { loadMovies() }

        loadMovies()
    }

    private fun setupSpinners(savedInstanceState: Bundle?) {
        if (savedInstanceState != null) {
            genrePos = savedInstanceState.getInt(STATE_GENRE)
            ratingPos = savedInstanceState.getInt(STATE_RATING)
            sortPos = savedInstanceState.getInt(STATE_SORT)
            yearFrom = savedInstanceState.getString(STATE_YEAR_FROM).orEmpty()
            yearTo = savedInstanceState.getString(STATE_YEAR_TO).orEmpty()
        }

        bindSpinner(binding.genreSpinner, R.array.genre_labels)
        bindSpinner(binding.ratingSpinner, R.array.rating_labels)
        bindSpinner(binding.sortSpinner, R.array.sort_labels)

        binding.genreSpinner.setSelection(genrePos.coerceIn(0, 8))
        binding.ratingSpinner.setSelection(ratingPos.coerceIn(0, 3))
        binding.sortSpinner.setSelection(sortPos.coerceIn(0, 2))
        binding.yearFrom.setText(yearFrom)
        binding.yearTo.setText(yearTo)
    }

    private fun bindSpinner(spinner: Spinner, labelsRes: Int) {
        val labels = resources.getStringArray(labelsRes)
        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            labels
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun loadMovies() {
        genrePos = binding.genreSpinner.selectedItemPosition
        ratingPos = binding.ratingSpinner.selectedItemPosition
        sortPos = binding.sortSpinner.selectedItemPosition
        yearFrom = binding.yearFrom.text.toString().trim()
        yearTo = binding.yearTo.text.toString().trim()

        binding.progress.visibility = View.VISIBLE
        binding.emptyText.visibility = View.GONE

        val genre = resources.getStringArray(R.array.genre_values)[genrePos]
            .ifBlank { null }
        val rating = resources.getStringArray(R.array.rating_values)[ratingPos]
            .ifBlank { null }
        val (sortField, sortType) =
            resources.getStringArray(R.array.sort_values)[sortPos].split(":")

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiProvider.api.filteredMovies(
                    genres = genre,
                    rating = rating,
                    year = buildYearParam(),
                    sortField = sortField,
                    sortType = sortType
                )
                val movies = response.docs.orEmpty()
                adapter.submitList(movies)
                binding.emptyText.visibility =
                    if (movies.isEmpty()) View.VISIBLE else View.GONE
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

    // api понимает только закрытый диапазон годов
    private fun buildYearParam(): String? {
        val from = yearFrom.toIntOrNull()
        val to = yearTo.toIntOrNull()
        return when {
            from != null && to != null -> "$from-$to"
            from != null -> "$from-2040"
            to != null -> "1900-$to"
            else -> null
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_GENRE, genrePos)
        outState.putInt(STATE_RATING, ratingPos)
        outState.putInt(STATE_SORT, sortPos)
        outState.putString(STATE_YEAR_FROM, yearFrom)
        outState.putString(STATE_YEAR_TO, yearTo)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val STATE_GENRE = "state_genre"
        private const val STATE_RATING = "state_rating"
        private const val STATE_SORT = "state_sort"
        private const val STATE_YEAR_FROM = "state_year_from"
        private const val STATE_YEAR_TO = "state_year_to"
    }
}