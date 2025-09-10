package video.best.ultravideodownloader.ui.downloads

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import video.best.ultravideodownloader.ui.ViewModelFactory
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.model.DownloadStatus
import video.best.ultravideodownloader.databinding.FragmentDownloadsBinding
import video.best.ultravideodownloader.ui.downloads.adapter.DownloadAdapter
import video.best.ultravideodownloader.ui.downloads.viewmodel.DownloadsViewModel
import video.best.ultravideodownloader.ui.downloads.viewmodel.DownloadsIntent
import video.best.ultravideodownloader.ui.downloads.viewmodel.DownloadsState

class DownloadsFragment : Fragment() {
    
    private var _binding: FragmentDownloadsBinding? = null
    private val binding: FragmentDownloadsBinding get() = _binding!!
    
    private lateinit var viewModel: DownloadsViewModel
    private lateinit var downloadAdapter: DownloadAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDownloadsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load downloads
        viewModel.handleIntent(DownloadsIntent.LoadDownloads)
    }
    
    private fun setupViewModel() {
        val factory = ViewModelFactory.create(requireContext())
        viewModel = ViewModelProvider(this, factory)[DownloadsViewModel::class.java]
    }
    
    private fun setupUI() {
        setupDownloadsList()
        setupFilterChips()
        setupClickListeners()
    }
    
    private fun setupDownloadsList() {
        downloadAdapter = DownloadAdapter(
            onPlayClick = { download ->
                viewModel.handleIntent(DownloadsIntent.OnPlayClicked(download))
            },
            onPauseClick = { download ->
                viewModel.handleIntent(DownloadsIntent.OnPauseClicked(download))
            },
            onResumeClick = { download ->
                viewModel.handleIntent(DownloadsIntent.OnResumeClicked(download))
            },
            onCancelClick = { download ->
                viewModel.handleIntent(DownloadsIntent.OnCancelClicked(download))
            },
            onDeleteClick = { download ->
                viewModel.handleIntent(DownloadsIntent.OnDeleteClicked(download))
            }
        )
        
        binding.downloadsList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = downloadAdapter
        }
    }
    
    private fun setupFilterChips() {
        binding.chipAll.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.handleIntent(DownloadsIntent.FilterByStatus(null))
            }
        }
        
        binding.chipDownloading.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.handleIntent(DownloadsIntent.FilterByStatus(DownloadStatus.DOWNLOADING))
            }
        }
        
        binding.chipCompleted.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                viewModel.handleIntent(DownloadsIntent.FilterByStatus(DownloadStatus.COMPLETED))
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.helpButton.setOnClickListener {
            viewModel.handleIntent(DownloadsIntent.OnHelpClicked)
        }
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: DownloadsState) {
        when (state) {
            is DownloadsState.Loading -> {
                // Show loading state if needed
            }
            is DownloadsState.Loaded -> {
                showEmptyState(false)
                downloadAdapter.submitList(state.downloads)
            }
            is DownloadsState.Empty -> {
                showEmptyState(true)
                binding.emptyMessage.text = state.message
            }
            is DownloadsState.Error -> {
                showEmptyState(true)
                binding.emptyMessage.text = getString(R.string.error)
            }
            is DownloadsState.DownloadUpdated -> {
                // Download was updated, refresh the list
                viewModel.handleIntent(DownloadsIntent.LoadDownloads)
            }
        }
    }
    
    private fun showEmptyState(show: Boolean) {
        binding.emptyState.visibility = if (show) View.VISIBLE else View.GONE
        binding.downloadsList.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
