package video.best.ultravideodownloader.ui.browser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemResolutionOptionBinding
import video.best.ultravideodownloader.ui.browser.model.VideoResolution
import video.best.ultravideodownloader.ui.browser.model.VideoItem
import video.best.ultravideodownloader.ui.browser.model.VideoQuality

class MediaResolutionAdapter(
    private val onResolutionClick: (VideoResolution) -> Unit
) : ListAdapter<VideoResolution, MediaResolutionAdapter.ResolutionViewHolder>(ResolutionDiffCallback()) {

    private var selectedResolution: VideoResolution? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResolutionViewHolder {
        val binding = ItemResolutionOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ResolutionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ResolutionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ResolutionViewHolder(
        private val binding: ItemResolutionOptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(resolution: VideoResolution) {
            binding.resolutionLabel.text = resolution.label
            binding.resolutionSize.text = formatFileSize(resolution.sizeBytes)
            
            // Show selection indicator
            val isSelected = selectedResolution == resolution
            binding.selectionIndicator.visibility = if (isSelected) android.view.View.VISIBLE else android.view.View.GONE
            
            // Update card appearance
            binding.root.isSelected = isSelected
            
            binding.root.setOnClickListener {
                selectedResolution = resolution
                notifyDataSetChanged()
                onResolutionClick(resolution)
            }
        }

        private fun formatFileSize(bytes: Long?): String {
            if (bytes == null) return "Unknown size"
            
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            
            return when {
                gb >= 1 -> "%.2f GB".format(gb)
                mb >= 1 -> "%.2f MB".format(mb)
                kb >= 1 -> "%.2f kB".format(kb)
                else -> "$bytes B"
            }
        }
    }

    class ResolutionDiffCallback : DiffUtil.ItemCallback<VideoResolution>() {
        override fun areItemsTheSame(oldItem: VideoResolution, newItem: VideoResolution): Boolean {
            return oldItem.label == newItem.label
        }

        override fun areContentsTheSame(oldItem: VideoResolution, newItem: VideoResolution): Boolean {
            return oldItem == newItem
        }
    }
}

// VideoListAdapter for FastVideoDownloader-style video list
class VideoListAdapter(
    private val onVideoClick: (VideoItem) -> Unit,
    private val onDownloadClick: (VideoItem) -> Unit
) : ListAdapter<VideoItem, VideoListAdapter.VideoViewHolder>(VideoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(android.R.layout.simple_list_item_2, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VideoViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val text1 = itemView.findViewById<android.widget.TextView>(android.R.id.text1)
        private val text2 = itemView.findViewById<android.widget.TextView>(android.R.id.text2)

        fun bind(video: VideoItem) {
            text1.text = video.title
            text2.text = "${video.qualities.size} quality options • ${video.sourceUrl}"
            
            itemView.setOnClickListener {
                onVideoClick(video)
            }
            
            // Add download button functionality
            itemView.setOnLongClickListener {
                onDownloadClick(video)
                true
            }
        }
    }

    class VideoDiffCallback : DiffUtil.ItemCallback<VideoItem>() {
        override fun areItemsTheSame(oldItem: VideoItem, newItem: VideoItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: VideoItem, newItem: VideoItem): Boolean {
            return oldItem == newItem
        }
    }
}