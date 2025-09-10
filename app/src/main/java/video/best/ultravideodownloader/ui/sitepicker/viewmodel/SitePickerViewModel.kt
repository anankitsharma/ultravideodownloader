package video.best.ultravideodownloader.ui.sitepicker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.ui.sitepicker.model.SiteInfo

class SitePickerViewModel : ViewModel() {
    
    private val _state = MutableLiveData<SitePickerState>()
    val state: LiveData<SitePickerState> = _state
    
    private val supportedSites = listOf(
        SiteInfo(
            id = "facebook",
            name = "Facebook",
            description = "Browse Facebook videos",
            iconRes = R.drawable.ic_facebook,
            baseUrl = "https://www.facebook.com"
        ),
        SiteInfo(
            id = "instagram",
            name = "Instagram",
            description = "Browse Instagram videos",
            iconRes = R.drawable.ic_instagram,
            baseUrl = "https://www.instagram.com"
        ),
        SiteInfo(
            id = "youtube",
            name = "YouTube",
            description = "Browse YouTube videos",
            iconRes = R.drawable.ic_youtube,
            baseUrl = "https://www.youtube.com"
        ),
        SiteInfo(
            id = "dailymotion",
            name = "Dailymotion",
            description = "Browse Dailymotion videos",
            iconRes = R.drawable.ic_dailymotion,
            baseUrl = "https://www.dailymotion.com"
        ),
        SiteInfo(
            id = "tiktok",
            name = "TikTok",
            description = "Browse TikTok videos",
            iconRes = R.drawable.ic_tiktok,
            baseUrl = "https://www.tiktok.com"
        ),
        SiteInfo(
            id = "twitter",
            name = "Twitter",
            description = "Browse Twitter videos",
            iconRes = R.drawable.ic_twitter,
            baseUrl = "https://www.twitter.com"
        )
    )
    
    fun handleIntent(intent: SitePickerIntent) {
        when (intent) {
            is SitePickerIntent.LoadSites -> {
                loadSites()
            }
            is SitePickerIntent.OnSiteSelected -> {
                handleSiteSelected(intent.siteInfo)
            }
        }
    }
    
    private fun loadSites() {
        _state.value = SitePickerState.Loading
        
        // Simulate loading delay
        _state.value = if (supportedSites.isNotEmpty()) {
            SitePickerState.Loaded(supportedSites)
        } else {
            SitePickerState.Error
        }
    }
    
    private fun handleSiteSelected(siteInfo: SiteInfo) {
        _state.value = SitePickerState.SiteSelected(siteInfo)
    }
}
