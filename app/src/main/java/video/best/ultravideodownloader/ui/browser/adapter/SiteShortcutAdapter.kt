package video.best.ultravideodownloader.ui.browser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemSiteShortcutBinding
import video.best.ultravideodownloader.ui.browser.model.SiteShortcut

class SiteShortcutAdapter(
    private val onItemClick: (SiteShortcut) -> Unit
) : ListAdapter<SiteShortcut, SiteShortcutAdapter.SiteShortcutViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SiteShortcutViewHolder {
        val binding = ItemSiteShortcutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SiteShortcutViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SiteShortcutViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class SiteShortcutViewHolder(
        private val binding: ItemSiteShortcutBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(siteShortcut: SiteShortcut) {
            binding.root.apply {
                text = siteShortcut.name
                setChipIconResource(siteShortcut.iconRes)
                setOnClickListener {
                    onItemClick(siteShortcut)
                }
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<SiteShortcut>() {
        override fun areItemsTheSame(oldItem: SiteShortcut, newItem: SiteShortcut): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: SiteShortcut, newItem: SiteShortcut): Boolean {
            return oldItem == newItem
        }
    }
}
