package video.best.ultravideodownloader.ui.browser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.ItemMediaCandidateBinding
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.VideoResolution

class MediaCandidateAdapter(
    private val onDownloadClick: (MediaCandidate, VideoResolution) -> Unit
) : RecyclerView.Adapter<MediaCandidateAdapter.MediaCandidateViewHolder>() {

    private var mediaCandidates: List<MediaCandidate> = emptyList()

    fun submitList(candidates: List<MediaCandidate>) {
        mediaCandidates = candidates
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MediaCandidateViewHolder {
        val binding = ItemMediaCandidateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MediaCandidateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MediaCandidateViewHolder, position: Int) {
        holder.bind(mediaCandidates[position])
    }

    override fun getItemCount(): Int = mediaCandidates.size

    inner class MediaCandidateViewHolder(
        private val binding: ItemMediaCandidateBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private lateinit var qualityAdapter: QualityOptionAdapter
        private var selectedQuality: VideoResolution? = null

        fun bind(candidate: MediaCandidate) {
            binding.apply {
                mediaTitle.text = candidate.title
                mediaType.text = getMediaType(candidate)
                mediaTypeChip.text = getMediaType(candidate)

                // Load thumbnail
                if (candidate.thumbnailUrl.isNotEmpty()) {
                    Glide.with(mediaThumbnail.context)
                        .load(candidate.thumbnailUrl)
                        .placeholder(R.drawable.ic_video_placeholder)
                        .into(mediaThumbnail)
                } else {
                    mediaThumbnail.setImageResource(R.drawable.ic_video_placeholder)
                }

                // Setup quality selection
                setupQualitySelection(candidate.resolutions)

                // Setup download button
                downloadButton.setOnClickListener {
                    selectedQuality?.let { quality ->
                        onDownloadClick(candidate, quality)
                    }
                }
            }
        }

        private fun setupQualitySelection(resolutions: List<VideoResolution>) {
            qualityAdapter = QualityOptionAdapter { quality ->
                selectedQuality = quality
                binding.downloadButton.isEnabled = true
                binding.downloadButton.text = "Download ${quality.label}"
            }

            binding.qualityList.apply {
                layoutManager = androidx.recyclerview.widget.LinearLayoutManager(
                    context,
                    androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL,
                    false
                )
                adapter = qualityAdapter
            }

            qualityAdapter.submitList(resolutions)

            // Select first quality by default
            if (resolutions.isNotEmpty()) {
                selectedQuality = resolutions.first()
                binding.downloadButton.isEnabled = true
                binding.downloadButton.text = "Download ${resolutions.first().label}"
            }
        }

        private fun getMediaType(candidate: MediaCandidate): String {
            val firstResolution = candidate.resolutions.firstOrNull()
            return when {
                firstResolution?.url?.contains(".m3u8") == true -> "HLS"
                firstResolution?.url?.contains(".mpd") == true -> "DASH"
                firstResolution?.url?.contains(".mp4") == true -> "MP4"
                firstResolution?.url?.contains(".webm") == true -> "WebM"
                firstResolution?.url?.contains(".mp3") == true -> "MP3"
                firstResolution?.url?.contains(".aac") == true -> "AAC"
                else -> "Unknown"
            }
        }
    }
}
