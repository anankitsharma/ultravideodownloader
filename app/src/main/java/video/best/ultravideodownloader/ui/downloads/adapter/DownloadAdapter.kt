package video.best.ultravideodownloader.ui.downloads.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.model.DownloadStatus
import video.best.ultravideodownloader.databinding.ItemDownloadBinding

class DownloadAdapter(
    private val onPlayClick: (DownloadEntity) -> Unit,
    private val onPauseClick: (DownloadEntity) -> Unit,
    private val onResumeClick: (DownloadEntity) -> Unit,
    private val onCancelClick: (DownloadEntity) -> Unit,
    private val onDeleteClick: (DownloadEntity) -> Unit
) : ListAdapter<DownloadEntity, DownloadAdapter.DownloadViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadViewHolder {
        val binding = ItemDownloadBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DownloadViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: DownloadViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class DownloadViewHolder(
        private val binding: ItemDownloadBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(download: DownloadEntity) {
            binding.apply {
                // Load thumbnail with Glide
                Glide.with(downloadThumbnail.context)
                    .load(download.thumbnailUrl)
                    .placeholder(R.drawable.ic_video_placeholder)
                    .error(R.drawable.ic_video_placeholder)
                    .into(downloadThumbnail)
                
                downloadTitle.text = download.title
                downloadResolution.text = download.resolution
                downloadSize.text = formatFileSize(download.fileSize)
                
                // Update progress bar
                downloadProgress.progress = download.progress
                downloadProgress.visibility = if (download.status == DownloadStatus.DOWNLOADING) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }
                
                // Update status text
                downloadStatus.text = getStatusText(download.status)
                
                // Update action button based on status
                updateActionButton(download)
                
                // Set click listeners
                actionButton.setOnClickListener {
                    when (download.status) {
                        DownloadStatus.COMPLETED -> onPlayClick(download)
                        DownloadStatus.DOWNLOADING -> onPauseClick(download)
                        DownloadStatus.PAUSED -> onResumeClick(download)
                        DownloadStatus.QUEUED -> onCancelClick(download)
                        else -> { /* No action */ }
                    }
                }
                
                deleteButton.setOnClickListener {
                    onDeleteClick(download)
                }
            }
        }
        
        private fun updateActionButton(download: DownloadEntity) {
            binding.actionButton.apply {
                when (download.status) {
                    DownloadStatus.COMPLETED -> {
                        text = binding.root.context.getString(R.string.play)
                        isEnabled = true
                    }
                    DownloadStatus.DOWNLOADING -> {
                        text = binding.root.context.getString(R.string.pause)
                        isEnabled = true
                    }
                    DownloadStatus.PAUSED -> {
                        text = binding.root.context.getString(R.string.resume)
                        isEnabled = true
                    }
                    DownloadStatus.QUEUED -> {
                        text = binding.root.context.getString(R.string.cancel)
                        isEnabled = true
                    }
                    else -> {
                        text = binding.root.context.getString(R.string.play)
                        isEnabled = false
                    }
                }
            }
        }
        
        private fun getStatusText(status: DownloadStatus): String {
            return when (status) {
                DownloadStatus.QUEUED -> "Queued"
                DownloadStatus.DOWNLOADING -> "Downloading..."
                DownloadStatus.PAUSED -> "Paused"
                DownloadStatus.COMPLETED -> "Completed"
                DownloadStatus.FAILED -> "Failed"
                DownloadStatus.CANCELLED -> "Cancelled"
            }
        }
        
        private fun formatFileSize(bytes: Long): String {
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            
            return when {
                gb >= 1 -> String.format("%.1f GB", gb)
                mb >= 1 -> String.format("%.1f MB", mb)
                kb >= 1 -> String.format("%.1f KB", kb)
                else -> "$bytes B"
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<DownloadEntity>() {
        override fun areItemsTheSame(oldItem: DownloadEntity, newItem: DownloadEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: DownloadEntity, newItem: DownloadEntity): Boolean {
            return oldItem == newItem
        }
    }
}
