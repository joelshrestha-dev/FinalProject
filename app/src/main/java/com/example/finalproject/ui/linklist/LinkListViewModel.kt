package com.example.finalproject.ui.linklist

import android.app.Application
import android.util.Log
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.ILinkRepository
import com.example.finalproject.data.impl.LinkDatabaseRepository
import com.example.finalproject.data.impl.LinkRepository
import com.example.finalproject.data.model.Link
import com.example.finalproject.network.ILinkFetcher
import com.example.finalproject.network.LinkFetcher
import com.example.finalproject.notifications.LinkNotifications
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.collections.listOf
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class LinkListViewModel(app: Application) : AndroidViewModel(app) {
    private val _links: MutableState<List<Link>> = mutableStateOf(listOf())
    val links = _links

    private val _selected: MutableState<Link?>
    val selectedLink: State<Link?>
    private val _waiting: MutableState<Boolean>
    val waiting: State<Boolean>

    private val _repository = LinkDatabaseRepository(app)
    private val _linkFetcher: ILinkFetcher = LinkFetcher()

    init {
        viewModelScope.launch {
            var linksFromApi = listOf<Link>()
            try {
                linksFromApi = _linkFetcher.fetchLinks()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LinkListViewModel", "Error fetching links from API", e)
            }

            _links.value = _repository.getLinks()
            if(_links.value.size == 0) {
                linksFromApi.forEach { link ->
                    _repository.addLink(link)
                }
                if (linksFromApi.any { it.url.toHttpUrlOrNull() != null }) {
                    LinkNotifications.examplesLoaded(app)
                }
            }

            _repository.getLinksAsFlow().collect { links ->
                _links.value = links
            }
        }
        _selected = mutableStateOf(null)
        selectedLink = _selected
        _waiting = mutableStateOf(false)
        waiting = _waiting
    }

    suspend fun loadIcon(url: String) = _repository.findIcon(url)

    fun addLink (link: Link) {
        viewModelScope.launch {
            _waiting.value = true
            try {
                _repository.addLink(link)
                LinkNotifications.linkCleaned(getApplication())
            } finally {
                _waiting.value = false
            }
        }
    }

    fun deleteLink (link: Link) {
        _waiting.value = true
        viewModelScope.launch {
            _repository.deleteLink(link)
            _links.value = _repository.getLinks()
            _waiting.value = false
        }
    }

    fun selectLink (link: Link) {
        _selected.value = link
    }
}
