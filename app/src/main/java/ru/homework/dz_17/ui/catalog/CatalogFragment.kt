package ru.homework.dz_17.ui.catalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.homework.dz_17.MainActivity
import ru.homework.dz_17.R
import ru.homework.dz_17.api.ApiProvider
import ru.homework.dz_17.databinding.FragmentCatalogBinding
import ru.homework.dz_17.ui.common.MovieAdapter

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MovieAdapter(
            onClick = { movie -> (activity as? MainActivity)?.openMovieDetails(movie.id) },
            tiles = true
        )
        // сетка 2 в строке
        binding.recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recycler.adapter = adapter

        loadMovies()
    }

    private fun loadMovies() {
        binding.progress.visibility = View.VISIBLE
        binding.emptyText.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiProvider.api.catalogMovies()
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}