
package com.example.afterme.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface TrustedContactDao {

    @Insert
    void insert(TrustedContact contact);

    @Query("SELECT EXISTS(SELECT 1 FROM trusted_contacts WHERE name = :name COLLATE NOCASE "
            + "AND relationship = :relationship COLLATE NOCASE AND phoneNumber = :phone)")
    boolean contains(String name, String relationship, String phone);

    @Transaction
    default boolean insertIfNew(TrustedContact contact) {
        if (contains(contact.name, contact.relationship, contact.phoneNumber)) {
            return false;
        }
        insert(contact);
        return true;
    }

    @Query("SELECT * FROM trusted_contacts ORDER BY id DESC")
    List<TrustedContact> getAllContacts();
}
