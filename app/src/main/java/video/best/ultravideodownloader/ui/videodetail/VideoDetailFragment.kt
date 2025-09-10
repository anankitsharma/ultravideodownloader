package video.best.ultravideodownloader.ui.videodetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentVideoDetailBinding
import video.best.ultravideodownloader.ui.videodetail.adapter.ResolutionOptionAdapter
import video.best.ultravideodownloader.ui.videodetail.model.ResolutionOption
import video.best.ultravideodownloader.ui.videodetail.viewmodel.VideoDetailViewModel
import video.best.ultravideodownloader.ui.videodetail.viewmodel.VideoDetailIntent
import video.best.ultravideodownloader.ui.videodetail.viewmodel.VideoDetailState

class VideoDetailFragment : Fragment() {
    
    private var _binding: FragmentVideoDetailBinding? = null
    private val binding: FragmentVideoDetailBinding get() = _binding!!
    
    private lateinit var viewModel: VideoDetailViewModel
    private lateinit var resolutionAdapter: ResolutionOptionAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load video details
        viewModel.handleIntent(VideoDetailIntent.LoadVideoDetails)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[VideoDetailViewModel::class.java]
    }
    
    private fun setupUI() {
        setupResolutionOptions()
        setupClickListeners()
    }
    
    private fun setupResolutionOptions() {
        resolutionAdapter = ResolutionOptionAdapter { resolutionOption ->
            viewModel.handleIntent(VideoDetailIntent.OnResolutionSelected(resolutionOption))
        }
        
        binding.resolutionList.adapter = resolutionAdapter
    }
    
    private fun setupClickListeners() {
        binding.downloadButton.setOnClickListener {
            viewModel.handleIntent(VideoDetailIntent.OnDownloadClicked)
        }
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: VideoDetailState) {
        when (state) {
            is VideoDetailState.Loading -> {
                // Show loading state if needed
            }
            is VideoDetailState.Loaded -> {
                updateVideoInfo(state)
                updateResolutionOptions(state.resolutionOptions, state.selectedResolution)
            }
            is VideoDetailState.Error -> {
                // Show error state
            }
            is VideoDetailState.DownloadStarted -> {
                // Show download started message
            }
        }
    }
    
    private fun updateVideoInfo(state: VideoDetailState.Loaded) {
        // Load thumbnail with Glide
        Glide.with(binding.videoThumbnail.context)
            .load(state.thumbnailUrl)
            .placeholder(R.drawable.ic_video_placeholder)
            .error(R.drawable.ic_video_placeholder)
            .into(binding.videoThumbnail)
        
        binding.videoTitle.text = state.title
        binding.videoDuration.text = state.duration
        binding.videoViews.text = state.views
    }
    
    private fun updateResolutionOptions(
        resolutionOptions: List<ResolutionOption>,
        selectedResolution: ResolutionOption?
    ) {
        resolutionAdapter.submitList(resolutionOptions)
        resolutionAdapter.setSelectedResolution(selectedResolution)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
