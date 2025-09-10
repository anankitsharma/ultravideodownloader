package video.best.ultravideodownloader.ui.sitepicker.viewmodel

import video.best.ultravideodownloader.ui.sitepicker.model.SiteInfo

sealed class SitePickerState {
    object Loading : SitePickerState()
    data class Loaded(val sites: List<SiteInfo>) : SitePickerState()
    object Error : SitePickerState()
    data class SiteSelected(val siteInfo: SiteInfo) : SitePickerState()
}
