package com.spatialcontacts.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.spatialcontacts.data.local.AppDatabase
import com.spatialcontacts.data.local.ContactDao
import com.spatialcontacts.data.local.LinkDao
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class ContactRepository(private val db: AppDatabase) {
    private val contactDao: ContactDao = db.contactDao()
    private val linkDao: LinkDao = db.linkDao()

    // Contacts
    val allContacts: LiveData<List<Contact>> = contactDao.getAllContacts()

    suspend fun getContact(id: UUID): Contact? = withContext(Dispatchers.IO) {
        contactDao.getContactById(id).value
    }

    suspend fun insertContact(contact: Contact) = withContext(Dispatchers.IO) {
        contactDao.insertContact(contact)
    }

    suspend fun updateContact(contact: Contact) = withContext(Dispatchers.IO) {
        contactDao.updateContact(contact)
    }

    suspend fun deleteContact(id: UUID) = withContext(Dispatchers.IO) {
        linkDao.deleteLinksForContact(id)
        contactDao.deleteContact(id)
    }

    // Links
    val allLinks: LiveData<List<Link>> = linkDao.getAllLinks()

    fun getLinksForContact(id: UUID): LiveData<List<Link>> = linkDao.getLinksForContact(id)

    suspend fun toggleLink(source: UUID, target: UUID): Boolean = withContext(Dispatchers.IO) {
        val exists = linkDao.linkExists(source, target) > 0
        if (exists) {
            linkDao.deleteLink(source, target)
            false // deleted
        } else {
            linkDao.insertLink(Link.create(source, target))
            true // created
        }
    }

    suspend fun deleteLink(source: UUID, target: UUID) = withContext(Dispatchers.IO) {
        linkDao.deleteLink(source, target)
    }
}