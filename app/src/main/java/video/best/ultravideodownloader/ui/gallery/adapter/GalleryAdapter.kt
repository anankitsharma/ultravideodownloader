package video.best.ultravideodownloader.ui.gallery.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.databinding.ItemGalleryVideoBinding

class GalleryAdapter(
    private val onPlayClick: (DownloadEntity) -> Unit,
    private val onShareClick: (DownloadEntity) -> Unit
) : ListAdapter<DownloadEntity, GalleryAdapter.GalleryViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val binding = ItemGalleryVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GalleryViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class GalleryViewHolder(
        private val binding: ItemGalleryVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(download: DownloadEntity) {
            binding.apply {
                // Load thumbnail with Glide
                Glide.with(galleryThumbnail.context)
                    .load(download.thumbnailUrl)
                    .placeholder(R.drawable.ic_video_placeholder)
                    .error(R.drawable.ic_video_placeholder)
                    .into(galleryThumbnail)
                
                galleryTitle.text = download.title
                galleryResolution.text = download.resolution
                gallerySize.text = formatFileSize(download.fileSize)
                
                // Set click listeners
                playButton.setOnClickListener {
                    onPlayClick(download)
                }
                
                shareButton.setOnClickListener {
                    onShareClick(download)
                }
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
