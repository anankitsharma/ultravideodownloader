package video.best.ultravideodownloader.ui.videodetail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemResolutionOptionBinding
import video.best.ultravideodownloader.ui.videodetail.model.ResolutionOption

class ResolutionOptionAdapter(
    private val onItemClick: (ResolutionOption) -> Unit
) : ListAdapter<ResolutionOption, ResolutionOptionAdapter.ResolutionOptionViewHolder>(DiffCallback()) {
    
    private var selectedResolution: ResolutionOption? = null
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResolutionOptionViewHolder {
        val binding = ItemResolutionOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ResolutionOptionViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ResolutionOptionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    fun setSelectedResolution(resolution: ResolutionOption?) {
        selectedResolution = resolution
        notifyDataSetChanged()
    }
    
    inner class ResolutionOptionViewHolder(
        private val binding: ItemResolutionOptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(resolutionOption: ResolutionOption) {
            binding.apply {
                resolutionLabel.text = resolutionOption.resolution
                resolutionSize.text = resolutionOption.fileSize
                
                val isSelected = selectedResolution?.id == resolutionOption.id
                selectionIndicator.visibility = if (isSelected) android.view.View.VISIBLE else android.view.View.GONE
                
                // Update card appearance based on selection
                root.strokeWidth = if (isSelected) 2 else 0
                
                root.setOnClickListener {
                    if (resolutionOption.isAvailable) {
                        onItemClick(resolutionOption)
                    }
                }
                
                // Disable if not available
                root.alpha = if (resolutionOption.isAvailable) 1.0f else 0.5f
                root.isClickable = resolutionOption.isAvailable
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<ResolutionOption>() {
        override fun areItemsTheSame(oldItem: ResolutionOption, newItem: ResolutionOption): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: ResolutionOption, newItem: ResolutionOption): Boolean {
            return oldItem == newItem
        }
    }
}
