package video.best.ultravideodownloader.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentFeedBinding
import video.best.ultravideodownloader.ui.feed.adapter.VideoThumbnailAdapter
import video.best.ultravideodownloader.ui.feed.model.VideoInfo
import video.best.ultravideodownloader.ui.feed.viewmodel.FeedViewModel
import video.best.ultravideodownloader.ui.feed.viewmodel.FeedIntent
import video.best.ultravideodownloader.ui.feed.viewmodel.FeedState

class FeedFragment : Fragment() {
    
    private var _binding: FragmentFeedBinding? = null
    private val binding: FragmentFeedBinding get() = _binding!!
    
    private lateinit var viewModel: FeedViewModel
    private lateinit var videoThumbnailAdapter: VideoThumbnailAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load videos
        viewModel.handleIntent(FeedIntent.LoadVideos)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[FeedViewModel::class.java]
    }
    
    private fun setupUI() {
        setupVideosGrid()
    }
    
    private fun setupVideosGrid() {
        videoThumbnailAdapter = VideoThumbnailAdapter { videoInfo ->
            viewModel.handleIntent(FeedIntent.OnVideoSelected(videoInfo))
        }
        
        binding.videosGrid.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = videoThumbnailAdapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: FeedState) {
        when (state) {
            is FeedState.Loading -> {
                showLoading(true)
                showEmptyState(false)
            }
            is FeedState.Loaded -> {
                showLoading(false)
                showEmptyState(false)
                videoThumbnailAdapter.submitList(state.videos)
                updateHeader(state.siteName, state.siteDescription)
            }
            is FeedState.Error -> {
                showLoading(false)
                showEmptyState(true)
            }
            is FeedState.VideoSelected -> {
                navigateToVideoDetail(state.videoInfo)
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
    
    private fun showEmptyState(show: Boolean) {
        binding.emptyState.visibility = if (show) View.VISIBLE else View.GONE
        binding.videosGrid.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun updateHeader(siteName: String, siteDescription: String) {
        binding.siteName.text = siteName
        binding.siteDescription.text = siteDescription
    }
    
    private fun navigateToVideoDetail(videoInfo: VideoInfo) {
        // For now, navigate to video detail fragment without passing data
        // TODO: Implement proper navigation with Safe Args
        findNavController().navigate(R.id.videoDetailFragment)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
