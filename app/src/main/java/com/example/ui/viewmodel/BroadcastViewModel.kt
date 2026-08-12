package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.CampaignEntity
import com.example.data.entity.CampaignLogEntity
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageTemplateEntity
import com.example.data.repository.BroadcastRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BroadcastViewModel(
    private val repository: BroadcastRepository
) : ViewModel() {

    val allLists: StateFlow<List<BroadcastListEntity>> = repository.allLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allContacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalContacts: StateFlow<Int> = repository.totalContactCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allCampaigns: StateFlow<List<CampaignEntity>> = repository.allCampaigns
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTemplates: StateFlow<List<MessageTemplateEntity>> = repository.allTemplates
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected list for viewing contacts
    private val _selectedListId = MutableStateFlow<Long?>(null)
    val selectedListId: StateFlow<Long?> = _selectedListId.asStateFlow()

    private val _currentCampaignLogs = MutableStateFlow<List<CampaignLogEntity>>(emptyList())
    val currentCampaignLogs: StateFlow<List<CampaignLogEntity>> = _currentCampaignLogs.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    fun selectList(listId: Long?) {
        _selectedListId.value = listId
    }

    fun createList(name: String, description: String, colorHex: String, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createList(name, description, colorHex)
            onCreated(id)
        }
    }

    fun deleteList(list: BroadcastListEntity) {
        viewModelScope.launch {
            repository.deleteList(list)
            if (_selectedListId.value == list.id) {
                _selectedListId.value = null
            }
        }
    }

    fun addContact(listId: Long, name: String, phone: String, email: String? = null) {
        viewModelScope.launch {
            repository.addContact(listId, name, phone, email)
        }
    }

    fun importBatchNumbers(listId: Long, rawText: String, onImported: (Int) -> Unit) {
        viewModelScope.launch {
            val count = repository.addMultipleNumbers(listId, rawText)
            onImported(count)
        }
    }

    fun deleteContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    fun createCampaign(
        title: String,
        listId: Long,
        listName: String,
        messageText: String,
        mediaType: String,
        mediaUri: String?,
        intervalSeconds: Int,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = repository.createCampaign(
                title = title,
                listId = listId,
                listName = listName,
                messageText = messageText,
                mediaType = mediaType,
                mediaUri = mediaUri,
                intervalSeconds = intervalSeconds
            )
            onCreated(id)
        }
    }

    fun loadCampaignLogs(campaignId: Long) {
        viewModelScope.launch {
            repository.getCampaignLogs(campaignId).collect { logs ->
                _currentCampaignLogs.value = logs
            }
        }
    }

    fun startCampaignExecution(
        context: Context,
        campaignId: Long,
        isRealSms: Boolean = false
    ) {
        viewModelScope.launch {
            _isSending.value = true
            repository.executeBroadcastSending(
                context = context,
                campaignId = campaignId,
                isSmsRealEnabled = isRealSms,
                onProgressUpdate = { sent, total ->
                    // Progress logged via Flow observers
                }
            )
            _isSending.value = false
        }
    }

    fun pauseCampaign(campaignId: Long) {
        viewModelScope.launch {
            repository.pauseCampaign(campaignId)
            _isSending.value = false
        }
    }

    fun confirmLogReadStatus(log: CampaignLogEntity) {
        viewModelScope.launch {
            repository.confirmLogReadStatus(log)
        }
    }

    fun markAllLogsRead(campaignId: Long) {
        viewModelScope.launch {
            repository.markAllLogsRead(campaignId)
        }
    }

    fun createTemplate(title: String, content: String, category: String) {
        viewModelScope.launch {
            repository.createTemplate(title, content, category)
        }
    }

    fun deleteTemplate(template: MessageTemplateEntity) {
        viewModelScope.launch {
            repository.deleteTemplate(template)
        }
    }
}

class BroadcastViewModelFactory(
    private val repository: BroadcastRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BroadcastViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BroadcastViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
