package video.best.ultravideodownloader.ui.feed.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.ItemVideoThumbnailBinding
import video.best.ultravideodownloader.ui.feed.model.VideoInfo

class VideoThumbnailAdapter(
    private val onItemClick: (VideoInfo) -> Unit
) : ListAdapter<VideoInfo, VideoThumbnailAdapter.VideoThumbnailViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoThumbnailViewHolder {
        val binding = ItemVideoThumbnailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VideoThumbnailViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: VideoThumbnailViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class VideoThumbnailViewHolder(
        private val binding: ItemVideoThumbnailBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(videoInfo: VideoInfo) {
            binding.apply {
                // Load thumbnail with Glide
                Glide.with(videoThumbnail.context)
                    .load(videoInfo.thumbnailUrl)
                    .placeholder(R.drawable.ic_video_placeholder)
                    .error(R.drawable.ic_video_placeholder)
                    .into(videoThumbnail)
                
                videoTitle.text = videoInfo.title
                videoDuration.text = videoInfo.duration
                videoViews.text = videoInfo.views
                
                root.setOnClickListener {
                    onItemClick(videoInfo)
                }
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<VideoInfo>() {
        override fun areItemsTheSame(oldItem: VideoInfo, newItem: VideoInfo): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: VideoInfo, newItem: VideoInfo): Boolean {
            return oldItem == newItem
        }
    }
}
