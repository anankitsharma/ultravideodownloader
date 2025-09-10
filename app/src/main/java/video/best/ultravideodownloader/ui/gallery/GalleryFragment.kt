package video.best.ultravideodownloader.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import video.best.ultravideodownloader.ui.ViewModelFactory
import androidx.recyclerview.widget.GridLayoutManager
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentGalleryBinding
import video.best.ultravideodownloader.ui.gallery.adapter.GalleryAdapter
import video.best.ultravideodownloader.ui.gallery.viewmodel.GalleryViewModel
import video.best.ultravideodownloader.ui.gallery.viewmodel.GalleryIntent
import video.best.ultravideodownloader.ui.gallery.viewmodel.GalleryState

class GalleryFragment : Fragment() {
    
    private var _binding: FragmentGalleryBinding? = null
    private val binding: FragmentGalleryBinding get() = _binding!!
    
    private lateinit var viewModel: GalleryViewModel
    private lateinit var galleryAdapter: GalleryAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load completed downloads
        viewModel.handleIntent(GalleryIntent.LoadCompletedDownloads)
    }
    
    private fun setupViewModel() {
        val factory = ViewModelFactory.create(requireContext())
        viewModel = ViewModelProvider(this, factory)[GalleryViewModel::class.java]
    }
    
    private fun setupUI() {
        setupGalleryGrid()
    }
    
    private fun setupGalleryGrid() {
        galleryAdapter = GalleryAdapter(
            onPlayClick = { download ->
                viewModel.handleIntent(GalleryIntent.OnPlayClicked(download))
            },
            onShareClick = { download ->
                viewModel.handleIntent(GalleryIntent.OnShareClicked(download))
            }
        )
        
        binding.galleryGrid.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = galleryAdapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: GalleryState) {
        when (state) {
            is GalleryState.Loading -> {
                // Show loading state if needed
            }
            is GalleryState.Loaded -> {
                showEmptyState(false)
                galleryAdapter.submitList(state.downloads)
            }
            is GalleryState.Empty -> {
                showEmptyState(true)
            }
            is GalleryState.Error -> {
                showEmptyState(true)
            }
            is GalleryState.DownloadDeleted -> {
                // Download was deleted, refresh the list
                viewModel.handleIntent(GalleryIntent.LoadCompletedDownloads)
            }
        }
    }
    
    private fun showEmptyState(show: Boolean) {
        binding.emptyState.visibility = if (show) View.VISIBLE else View.GONE
        binding.galleryGrid.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
