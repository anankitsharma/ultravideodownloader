package video.best.ultravideodownloader.ui.progress.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.model.DownloadStatus
import video.best.ultravideodownloader.databinding.ItemDownloadProgressBinding
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class ProgressAdapter(
    private val onPauseClick: (DownloadEntity) -> Unit,
    private val onResumeClick: (DownloadEntity) -> Unit,
    private val onCancelClick: (DownloadEntity) -> Unit,
    private val onOpenClick: (DownloadEntity) -> Unit,
    private val onShowInFolderClick: (DownloadEntity) -> Unit
) : ListAdapter<DownloadEntity, ProgressAdapter.ProgressViewHolder>(ProgressDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
        val binding = ItemDownloadProgressBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProgressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getItemAt(position: Int): DownloadEntity = getItem(position)

    inner class ProgressViewHolder(
        private val binding: ItemDownloadProgressBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(download: DownloadEntity) {
            with(binding) {
                // Set basic info
                title.text = download.title
                resolution.text = download.resolution
                
                // Load thumbnail
                Glide.with(thumbnail.context)
                    .load(download.thumbnailUrl)
                    .placeholder(R.drawable.ic_video_placeholder)
                    .error(R.drawable.ic_video_placeholder)
                    .into(thumbnail)

                // Update UI based on status
                updateStatusUI(download)
                
                // Set up click listeners
                setupClickListeners(download)
            }
        }

        private fun updateStatusUI(download: DownloadEntity) {
            with(binding) {
                when (download.status) {
                    DownloadStatus.QUEUED -> {
                        statusIcon.setImageResource(R.drawable.ic_play)
                        statusIcon.alpha = 0.6f
                        progressBar.progress = 0
                        progressText.text = "Queued"
                        speedText.text = ""
                        etaText.text = ""
                        actionButtons.visibility = View.VISIBLE
                        completedActions.visibility = View.GONE
                        pauseResumeButton.text = "Cancel"
                        pauseResumeButton.setOnClickListener { onCancelClick(download) }
                        cancelButton.visibility = View.GONE
                    }
                    DownloadStatus.DOWNLOADING -> {
                        statusIcon.setImageResource(R.drawable.ic_play)
                        statusIcon.alpha = 1.0f
                        progressBar.progress = download.progress
                        progressText.text = formatProgress(download)
                        speedText.text = formatSpeed(download)
                        etaText.text = formatETA(download)
                        actionButtons.visibility = View.VISIBLE
                        completedActions.visibility = View.GONE
                        pauseResumeButton.text = "Pause"
                        pauseResumeButton.setOnClickListener { onPauseClick(download) }
                        cancelButton.visibility = View.VISIBLE
                    }
                    DownloadStatus.PAUSED -> {
                        statusIcon.setImageResource(R.drawable.ic_pause)
                        statusIcon.alpha = 0.6f
                        progressBar.progress = download.progress
                        progressText.text = formatProgress(download)
                        speedText.text = "Paused"
                        etaText.text = ""
                        actionButtons.visibility = View.VISIBLE
                        completedActions.visibility = View.GONE
                        pauseResumeButton.text = "Resume"
                        pauseResumeButton.setOnClickListener { onResumeClick(download) }
                        cancelButton.visibility = View.VISIBLE
                    }
                    DownloadStatus.COMPLETED -> {
                        statusIcon.setImageResource(R.drawable.ic_check)
                        statusIcon.alpha = 1.0f
                        progressBar.progress = 100
                        progressText.text = "Completed"
                        speedText.text = ""
                        etaText.text = formatCompletedTime(download)
                        actionButtons.visibility = View.GONE
                        completedActions.visibility = View.VISIBLE
                    }
                    DownloadStatus.FAILED -> {
                        statusIcon.setImageResource(R.drawable.ic_cancel)
                        statusIcon.alpha = 0.6f
                        progressBar.progress = download.progress
                        progressText.text = "Failed"
                        speedText.text = ""
                        etaText.text = ""
                        actionButtons.visibility = View.VISIBLE
                        completedActions.visibility = View.GONE
                        pauseResumeButton.text = "Retry"
                        pauseResumeButton.setOnClickListener { onResumeClick(download) }
                        cancelButton.visibility = View.VISIBLE
                    }
                    DownloadStatus.CANCELLED -> {
                        statusIcon.setImageResource(R.drawable.ic_cancel)
                        statusIcon.alpha = 0.6f
                        progressBar.progress = download.progress
                        progressText.text = "Cancelled"
                        speedText.text = ""
                        etaText.text = ""
                        actionButtons.visibility = View.GONE
                        completedActions.visibility = View.GONE
                    }
                }
            }
        }

        private fun setupClickListeners(download: DownloadEntity) {
            with(binding) {
                cancelButton.setOnClickListener { onCancelClick(download) }
                openButton.setOnClickListener { onOpenClick(download) }
                showInFolderButton.setOnClickListener { onShowInFolderClick(download) }
            }
        }

        private fun formatProgress(download: DownloadEntity): String {
            val percent = download.progress
            val downloaded = formatFileSize(download.fileSize * percent / 100)
            val total = formatFileSize(download.fileSize)
            return "$percent% ($downloaded / $total)"
        }

        private fun formatSpeed(download: DownloadEntity): String {
            // This would need to be calculated based on actual download speed
            // For now, return a placeholder
            return "1.2 MB/s"
        }

        private fun formatETA(download: DownloadEntity): String {
            // This would need to be calculated based on download speed
            // For now, return a placeholder
            return "2m 15s"
        }

        private fun formatCompletedTime(download: DownloadEntity): String {
            return download.completedAt?.let { completedAt ->
                val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                formatter.format(completedAt)
            } ?: ""
        }

        private fun formatFileSize(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
            val formatter = DecimalFormat("#,##0.#")
            return "${formatter.format(bytes / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
        }
    }

    class ProgressDiffCallback : DiffUtil.ItemCallback<DownloadEntity>() {
        override fun areItemsTheSame(oldItem: DownloadEntity, newItem: DownloadEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: DownloadEntity, newItem: DownloadEntity): Boolean {
            return oldItem == newItem
        }
    }
}
