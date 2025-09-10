package video.best.ultravideodownloader.ui.browser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemBrowserTabBinding
import video.best.ultravideodownloader.ui.browser.model.BrowserTab

class BrowserTabAdapter(
    private val onTabClick: (BrowserTab) -> Unit,
    private val onTabClose: (BrowserTab) -> Unit
) : ListAdapter<BrowserTab, BrowserTabAdapter.TabViewHolder>(TabDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val binding = ItemBrowserTabBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TabViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TabViewHolder(
        private val binding: ItemBrowserTabBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tab: BrowserTab) {
            with(binding) {
                tabTitle.text = tab.title
                tabIcon.setImageResource(tab.iconRes)
                
                // Set click listeners
                root.setOnClickListener { onTabClick(tab) }
                closeButton.setOnClickListener { onTabClose(tab) }
                
                // Update visual state based on selection
                root.isSelected = tab.isActive
            }
        }
    }

    class TabDiffCallback : DiffUtil.ItemCallback<BrowserTab>() {
        override fun areItemsTheSame(oldItem: BrowserTab, newItem: BrowserTab): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BrowserTab, newItem: BrowserTab): Boolean {
            return oldItem == newItem
        }
    }
}
