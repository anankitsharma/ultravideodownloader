package video.best.ultravideodownloader.ui.sitepicker.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemSitePickerBinding
import video.best.ultravideodownloader.ui.sitepicker.model.SiteInfo

class SitePickerAdapter(
    private val onItemClick: (SiteInfo) -> Unit
) : ListAdapter<SiteInfo, SitePickerAdapter.SitePickerViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SitePickerViewHolder {
        val binding = ItemSitePickerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SitePickerViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SitePickerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class SitePickerViewHolder(
        private val binding: ItemSitePickerBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(siteInfo: SiteInfo) {
            binding.apply {
                siteIcon.setImageResource(siteInfo.iconRes)
                siteName.text = siteInfo.name
                siteDescription.text = siteInfo.description
                
                root.setOnClickListener {
                    onItemClick(siteInfo)
                }
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<SiteInfo>() {
        override fun areItemsTheSame(oldItem: SiteInfo, newItem: SiteInfo): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: SiteInfo, newItem: SiteInfo): Boolean {
            return oldItem == newItem
        }
    }
}
