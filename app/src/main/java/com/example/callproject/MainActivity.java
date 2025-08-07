package com.example.callproject;


import static android.Manifest.permission.*;
import static android.content.pm.PackageManager.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;

import android.database.Cursor;
import android.net.Uri;

import android.os.Bundle;
import android.os.Environment;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.callproject.models.Contact;
import com.google.gson.Gson;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ListView contactsListView;
    private ArrayList<Contact> contactList;
    private ContactAdapter contactAdapter;

    private static final int MY_PERMISSIONS_REQUEST_READ_CONTACTS = 1;
    private static final int MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE = 100;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView textView =  findViewById(R.id.title_text_view);
        textView.setText(R.string.contacts);
        contactsListView = findViewById(R.id.contact_list_view);
        if (ContextCompat.checkSelfPermission(this, READ_CONTACTS) == PERMISSION_GRANTED) {
            contactList = getContacts();
        }
        else {
            ActivityCompat.requestPermissions(this, new String[] { READ_CONTACTS }, MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
        }
        contactAdapter = new ContactAdapter(this, contactList);
        contactsListView.setAdapter(contactAdapter);
        contactsListView.setOnItemClickListener((adapterView, view, position, id) -> {
            Contact contact = (Contact) adapterView.getItemAtPosition(position);
            String phoneNumber = contact.getPhoneNumber();
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phoneNumber, null));
            startActivity(dialIntent);
        });
        Button exportButton = findViewById(R.id.export_button);
        exportButton.setText(R.string.export);
        exportButton.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(this, WRITE_EXTERNAL_STORAGE) == PERMISSION_GRANTED) {
                exportContacts();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{WRITE_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
            }

        });
    }

    private ArrayList<Contact> getContacts() {
        ArrayList<Contact> contacts = new ArrayList<>();
        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY, ContactsContract.CommonDataKinds.Phone.NUMBER},
                null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY + " ASC"
        );

        while (cursor.moveToNext()) {
            @SuppressLint("Range") String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY));
            @SuppressLint("Range") String number = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));
            contacts.add(new Contact(name, "", number));
        }
        cursor.close();
        return contacts;
    }

    private void exportContacts() {
        List<Contact> contacts = getContacts();
        String json = new Gson().toJson(contacts);

        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "contacts.json");
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        ContentResolver contentResolver = getContentResolver();
        Uri uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);

        try (OutputStream outputStream = contentResolver.openOutputStream(uri)) {
            outputStream.write(json.getBytes());
            Toast.makeText(this, "Контакты успешно экспортированы", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.d("FF", "exportContacts: "+ e.getMessage());
            Toast.makeText(this, "Не удалось экспортировать контакты", Toast.LENGTH_SHORT).show();
        }
    }



}