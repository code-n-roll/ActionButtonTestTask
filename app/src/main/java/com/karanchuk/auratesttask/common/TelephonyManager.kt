package com.karanchuk.auratesttask.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.net.toUri

fun Context.callPhone(
    contactUri: Uri,
) {
    val idCursor = contentResolver.query(
        contactUri,
        arrayOf(ContactsContract.Contacts._ID), null, null, null
    )
    idCursor?.use { idCursor ->
        if (idCursor.moveToFirst()) {
            val contactId = idCursor.getString(idCursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))

            // Now query for phone numbers associated with this contact ID
            val phoneCursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?", // Selection
                arrayOf(contactId), // Selection args
                null
            )

            phoneCursor?.use { phoneCursor ->
                if (phoneCursor.moveToFirst()) {
                    val phoneNumber =
                        phoneCursor.getString(phoneCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                    val dialIntent = Intent(Intent.ACTION_CALL).apply {
                        data = "tel:$phoneNumber".toUri()
                    }
                    startActivity(dialIntent, null)
                }
            }
        }
    }
}