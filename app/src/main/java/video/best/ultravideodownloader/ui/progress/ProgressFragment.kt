package video.best.ultravideodownloader.ui.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentProgressBinding
import video.best.ultravideodownloader.ui.ViewModelFactory
import video.best.ultravideodownloader.ui.progress.adapter.ProgressAdapter
import video.best.ultravideodownloader.ui.progress.viewmodel.ProgressIntent
import video.best.ultravideodownloader.ui.progress.viewmodel.ProgressState
import video.best.ultravideodownloader.ui.progress.viewmodel.ProgressViewModel

class ProgressFragment : Fragment() {
    
    private var _binding: FragmentProgressBinding? = null
    private val binding: FragmentProgressBinding get() = _binding!!
    
    private lateinit var viewModel: ProgressViewModel
    private lateinit var progressAdapter: ProgressAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load active downloads
        viewModel.handleIntent(ProgressIntent.LoadActiveDownloads)
    }
    
    private fun setupViewModel() {
        val factory = ViewModelFactory.create(requireContext())
        viewModel = ViewModelProvider(this, factory)[ProgressViewModel::class.java]
    }
    
    private fun setupUI() {
        setupProgressList()
        setupSwipeToDelete()
    }
    
    private fun setupProgressList() {
        progressAdapter = ProgressAdapter(
            onPauseClick = { download ->
                viewModel.handleIntent(ProgressIntent.PauseDownload(download.id))
            },
            onResumeClick = { download ->
                viewModel.handleIntent(ProgressIntent.ResumeDownload(download.id))
            },
            onCancelClick = { download ->
                viewModel.handleIntent(ProgressIntent.CancelDownload(download.id))
            },
            onOpenClick = { download ->
                viewModel.handleIntent(ProgressIntent.OpenFile(download.id))
            },
            onShowInFolderClick = { download ->
                viewModel.handleIntent(ProgressIntent.ShowInFolder(download.id))
            }
        )
        
        binding.progressList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = progressAdapter
        }
    }
    
    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false
            
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val download = progressAdapter.getItemAt(position)
                viewModel.handleIntent(ProgressIntent.CancelDownload(download.id))
            }
        })
        
        itemTouchHelper.attachToRecyclerView(binding.progressList)
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: ProgressState) {
        when (state) {
            is ProgressState.Loading -> {
                showLoading(true)
                showEmptyState(false)
            }
            is ProgressState.Loaded -> {
                showLoading(false)
                if (state.downloads.isEmpty()) {
                    showEmptyState(true)
                } else {
                    showEmptyState(false)
                    progressAdapter.submitList(state.downloads)
                    updateDownloadsCount(state.downloads.size)
                }
            }
            is ProgressState.Error -> {
                showLoading(false)
                showEmptyState(true)
                // Could show error message here
            }
            is ProgressState.DownloadUpdated -> {
                // Refresh the list when a download is updated
                viewModel.handleIntent(ProgressIntent.LoadActiveDownloads)
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.loadingIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
    
    private fun showEmptyState(show: Boolean) {
        binding.emptyState.visibility = if (show) View.VISIBLE else View.GONE
        binding.progressList.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun updateDownloadsCount(count: Int) {
        val countText = if (count == 1) "1 download" else "$count downloads"
        binding.downloadsCount.text = countText
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
