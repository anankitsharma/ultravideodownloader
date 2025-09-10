package video.best.ultravideodownloader.ui.sitepicker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentSitePickerBinding
import video.best.ultravideodownloader.ui.sitepicker.adapter.SitePickerAdapter
import video.best.ultravideodownloader.ui.sitepicker.model.SiteInfo
import video.best.ultravideodownloader.ui.sitepicker.viewmodel.SitePickerViewModel
import video.best.ultravideodownloader.ui.sitepicker.viewmodel.SitePickerIntent
import video.best.ultravideodownloader.ui.sitepicker.viewmodel.SitePickerState

class SitePickerFragment : Fragment() {
    
    private var _binding: FragmentSitePickerBinding? = null
    private val binding: FragmentSitePickerBinding get() = _binding!!
    
    private lateinit var viewModel: SitePickerViewModel
    private lateinit var sitePickerAdapter: SitePickerAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSitePickerBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        observeViewModel()
        
        // Load sites
        viewModel.handleIntent(SitePickerIntent.LoadSites)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[SitePickerViewModel::class.java]
    }
    
    private fun setupUI() {
        setupSitesGrid()
    }
    
    private fun setupSitesGrid() {
        sitePickerAdapter = SitePickerAdapter { siteInfo ->
            viewModel.handleIntent(SitePickerIntent.OnSiteSelected(siteInfo))
        }
        
        binding.sitesGrid.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = sitePickerAdapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            handleState(state)
        }
    }
    
    private fun handleState(state: SitePickerState) {
        when (state) {
            is SitePickerState.Loading -> {
                showLoading(true)
                showEmptyState(false)
            }
            is SitePickerState.Loaded -> {
                showLoading(false)
                showEmptyState(false)
                sitePickerAdapter.submitList(state.sites)
            }
            is SitePickerState.Error -> {
                showLoading(false)
                showEmptyState(true)
            }
            is SitePickerState.SiteSelected -> {
                navigateToFeed(state.siteInfo)
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
    
    private fun showEmptyState(show: Boolean) {
        binding.emptyState.visibility = if (show) View.VISIBLE else View.GONE
        binding.sitesGrid.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun navigateToFeed(siteInfo: SiteInfo) {
        // For now, navigate to feed fragment without passing data
        // TODO: Implement proper navigation with Safe Args
        findNavController().navigate(R.id.feedFragment)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
