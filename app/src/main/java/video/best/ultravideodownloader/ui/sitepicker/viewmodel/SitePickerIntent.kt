package video.best.ultravideodownloader.ui.sitepicker.viewmodel

import video.best.ultravideodownloader.ui.sitepicker.model.SiteInfo

sealed class SitePickerIntent {
    object LoadSites : SitePickerIntent()
    data class OnSiteSelected(val siteInfo: SiteInfo) : SitePickerIntent()
}
