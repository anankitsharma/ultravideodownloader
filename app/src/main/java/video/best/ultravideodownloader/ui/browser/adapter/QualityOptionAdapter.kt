package video.best.ultravideodownloader.ui.browser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import video.best.ultravideodownloader.databinding.ItemQualityOptionBinding
import video.best.ultravideodownloader.ui.browser.model.VideoResolution

class QualityOptionAdapter(
    private val onQualitySelected: (VideoResolution) -> Unit
) : RecyclerView.Adapter<QualityOptionAdapter.QualityViewHolder>() {

    private var qualities: List<VideoResolution> = emptyList()
    private var selectedPosition = 0

    fun submitList(qualities: List<VideoResolution>) {
        this.qualities = qualities
        selectedPosition = 0
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QualityViewHolder {
        val binding = ItemQualityOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QualityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QualityViewHolder, position: Int) {
        holder.bind(qualities[position], position == selectedPosition)
    }

    override fun getItemCount(): Int = qualities.size

    inner class QualityViewHolder(
        private val binding: ItemQualityOptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(quality: VideoResolution, isSelected: Boolean) {
            binding.qualityChip.apply {
                text = quality.label
                isChecked = isSelected
                setOnClickListener {
                    val previousPosition = selectedPosition
                    selectedPosition = adapterPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onQualitySelected(quality)
                }
            }
        }
    }
}
