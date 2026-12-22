package ru.homework.dz_17

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import ru.homework.dz_17.databinding.ActivityMainBinding
import ru.homework.dz_17.ui.catalog.CatalogFragment
import ru.homework.dz_17.ui.detail.DetailFragment
import ru.homework.dz_17.ui.filters.FiltersFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var filtersFragment: FiltersFragment
    private lateinit var catalogFragment: CatalogFragment
    private lateinit var detailFragment: DetailFragment

    private var movieTabSourceId = R.id.nav_filters

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            binding.bottomNav.selectedItemId = movieTabSourceId
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // сплэш обязательно до super.onCreate, иначе падает
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, backCallback)

        if (savedInstanceState != null) {
            filtersFragment =
                supportFragmentManager.findFragmentByTag(TAG_FILTERS) as FiltersFragment
            catalogFragment =
                supportFragmentManager.findFragmentByTag(TAG_CATALOG) as CatalogFragment
            detailFragment =
                supportFragmentManager.findFragmentByTag(TAG_MOVIE) as DetailFragment

            movieTabSourceId = savedInstanceState.getInt(STATE_SOURCE_TAB, R.id.nav_filters)
            backCallback.isEnabled = !detailFragment.isHidden
        } else {
            filtersFragment = FiltersFragment()
            catalogFragment = CatalogFragment()
            detailFragment = DetailFragment()

            supportFragmentManager.commit {
                add(R.id.fragmentContainer, filtersFragment, TAG_FILTERS)
                add(R.id.fragmentContainer, catalogFragment, TAG_CATALOG).hide(catalogFragment)
                add(R.id.fragmentContainer, detailFragment, TAG_MOVIE).hide(detailFragment)
            }
            binding.bottomNav.selectedItemId = R.id.nav_filters
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            backCallback.isEnabled = item.itemId == R.id.nav_movie
            when (item.itemId) {
                R.id.nav_filters -> showTab(filtersFragment)
                R.id.nav_catalog -> showTab(catalogFragment)
                R.id.nav_movie -> showTab(detailFragment)
            }
            true
        }
    }

    private fun showTab(target: Fragment) {
        supportFragmentManager.commit {
            listOf(filtersFragment, catalogFragment, detailFragment).forEach {
                if (it == target) show(it) else hide(it)
            }
        }
    }

    fun openMovieDetails(movieId: Long) {
        // запоминаем, с какой вкладки пришли
        movieTabSourceId = when {
            !filtersFragment.isHidden -> R.id.nav_filters
            !catalogFragment.isHidden -> R.id.nav_catalog
            else -> movieTabSourceId
        }
        detailFragment.selectMovie(movieId)
        binding.bottomNav.selectedItemId = R.id.nav_movie
        showTab(detailFragment)
        backCallback.isEnabled = true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_SOURCE_TAB, movieTabSourceId)
    }

    companion object {
        private const val TAG_FILTERS = "tab_filters"
        private const val TAG_CATALOG = "tab_catalog"
        private const val TAG_MOVIE = "tab_movie"
        private const val STATE_SOURCE_TAB = "state_source_tab"
    }
}