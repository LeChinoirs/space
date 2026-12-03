package com.spatialcontacts.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import com.spatialcontacts.data.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

class SharedViewModel(private val repository: ContactRepository) : ViewModel() {
    // Contacts
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts
        .distinctUntilChanged()
        .map { it.sortedBy { it.name.lowercase() } }

    // Links
    private val _links = MutableStateFlow<List<Link>>(emptyList())
    val links = _links.distinctUntilChanged()

    // UI State
    private val _selectedContact = MutableStateFlow<Contact?>(null)
    val selectedContact = _selectedContact.distinctUntilChanged()

    private val _editingContact = MutableStateFlow<Contact?>(null)
    val editingContact = _editingContact.distinctUntilChanged()

    private val _mapCenterRequest = MutableStateFlow<Contact?>(null)
    val mapCenterRequest = _mapCenterRequest.distinctUntilChanged()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.allContacts.observeForever { contacts ->
                _contacts.value = contacts
            }
            repository.allLinks.observeForever { links ->
                _links.value = links
            }
        }
    }

    // Contact operations
    suspend fun addContact(contact: Contact) {
        repository.insertContact(contact)
        _contacts.value = _contacts.value + contact
    }

    suspend fun updateContact(contact: Contact) {
        repository.updateContact(contact)
        _contacts.value = _contacts.value.map { if (it.id == contact.id) contact else it }
    }

    suspend fun deleteContact(id: UUID) {
        repository.deleteContact(id)
        _contacts.value = _contacts.value.filter { it.id != id }
        if (_selectedContact.value?.id == id) _selectedContact.value = null
        if (_editingContact.value?.id == id) _editingContact.value = null
        if (_mapCenterRequest.value?.id == id) _mapCenterRequest.value = null
    }

    // Link operations
    suspend fun toggleLink(source: UUID, target: UUID): Boolean {
        val created = repository.toggleLink(source, target)
        if (created) {
            _links.value = _links.value + Link.create(source, target)
        } else {
            _links.value = _links.value.filter { !(it.sourceId == source && it.targetId == target) && !(it.sourceId == target && it.targetId == source) }
        }
        return created
    }

    suspend fun deleteLink(source: UUID, target: UUID) {
        repository.deleteLink(source, target)
        _links.value = _links.value.filter { !(it.sourceId == source && it.targetId == target) && !(it.sourceId == target && it.targetId == source) }
    }

    // UI actions
    fun selectContact(contact: Contact?) {
        _selectedContact.value = contact
    }

    fun startEditing(contact: Contact) {
        _editingContact.value = contact
        _selectedContact.value = null
    }

    fun stopEditing() {
        _editingContact.value = null
    }

    fun requestMapCenter(contact: Contact) {
        _mapCenterRequest.value = contact
    }

    fun clearMapCenterRequest() {
        _mapCenterRequest.value = null
    }

    // Get links for a contact
    fun getLinksForContact(contactId: UUID): List<Link> {
        return _links.value.filter { it.sourceId == contactId || it.targetId == contactId }
    }

    // Check if two contacts are linked
    fun areLinked(id1: UUID, id2: UUID): Boolean {
        return _links.value.any { (it.sourceId == id1 && it.targetId == id2) || (it.sourceId == id2 && it.targetId == id1) }
    }
}