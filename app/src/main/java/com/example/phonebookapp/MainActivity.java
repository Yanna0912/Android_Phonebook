package com.example.phonebookapp;

import android.Manifest;
import android.content.ContentProviderOperation;
import android.content.ContentProviderResult;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.phonebookapp.databinding.ActivityMainBinding;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    //View binding
    private ActivityMainBinding binding;

    //TAG
    private static final String TAG = "CONTACT_TAG";

    //Write contact permission request constant
    private static final int WRITE_CONTACT_PERMISSION_CODE = 100;

    //Image pick (gallery) intent constant
    private static final int IMAGE_PICK_GALLERY_CODE = 200;

    //array of permissions to request for Write contact
    private String[] contactPermissions;

    //image uri
    private Uri image_uri;
    EditText fname,lname,mobile,home,email,address;
    ImageView pic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fname = findViewById(R.id.firstNameEt);
        lname = findViewById(R.id.lastNameEt);
        mobile = findViewById(R.id.phoneMobileEt);
        home = findViewById(R.id.phoneHomeEt);
        email = findViewById(R.id.emailEt);
        address = findViewById(R.id.addressEt);
        pic = findViewById(R.id.thumbnailIv);

        contactPermissions = new String[]{Manifest.permission.WRITE_CONTACTS};


        binding.thumbnailIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGalleryIntent();
            }
        });

        binding.fabSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isWriteContactPermissionEnabled())
                {
                    saveContact();
                    fname.setText("");
                    lname.setText("");
                    mobile.setText("");
                    home.setText("");
                    address.setText("");
                    email.setText("");
                    pic.setImageResource(R.drawable.baseline_person_24);
                }
                else
                {
                    requestWriteContactPermission();
                }

            }
        });

    }

    private void saveContact() {
        //input data
        String firstName = binding.firstNameEt.getText().toString().trim();
        String lastName = binding.lastNameEt.getText().toString().trim();
        String phoneMobile = binding.phoneMobileEt.getText().toString().trim();
        String phoneHome = binding.phoneHomeEt.getText().toString().trim();
        String email = binding.emailEt.getText().toString().trim();
        String address = binding.addressEt.getText().toString().trim();

        ArrayList<ContentProviderOperation> cpo = new ArrayList<>();


        int rawContactId = cpo.size();
        cpo.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build());

        //Add First Name, Last name
        cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, firstName)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, lastName)
                .build());

        //Add Phone number (Mobile)
        cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phoneMobile)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                .build());

        //Add Phone number (Home)
        cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phoneHome)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_HOME)
                .build());

        //Add email
        cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Email.DATA, email)
                .withValue(ContactsContract.CommonDataKinds.Email.TYPE,
                        ContactsContract.CommonDataKinds.Email.TYPE_WORK) //add/change any type
                .build());


        cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.SipAddress.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.SipAddress.DATA, address)
                .withValue(ContactsContract.CommonDataKinds.SipAddress.TYPE,
                        ContactsContract.CommonDataKinds.Email.TYPE_WORK) //add/change any type
                .build());

        //get image, convert image to bytes to store in contact
        byte[] imageBytes = imageUriToBytes();
        if (imageBytes != null){
            //contact with image
            //add image
            cpo.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, rawContactId)
                    .withValue(ContactsContract.RawContacts.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE)
                    .withValue(ContactsContract.CommonDataKinds.Photo.PHOTO, imageBytes)
                    .build());
        } else {
            //contact without image
        }

        //save contact
        try {
            ContentProviderResult[] results = getContentResolver().applyBatch(ContactsContract.AUTHORITY, cpo);
            Log.d(TAG, "saveContact: Saved...");
            Toast.makeText(this, "Contact Saved...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Log.d(TAG, "saveContact: " + e.getMessage());
            Toast.makeText(this, "..." + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }
    private byte[] imageUriToBytes() {
        Bitmap bitmap;
        ByteArrayOutputStream baos = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), image_uri);

            baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
            return baos.toByteArray();
        } catch (Exception e){
            Log.d(TAG, "imageUriToBytes: " + e.getMessage());
            return null;
        }
    }
    private void openGalleryIntent() {
        //intent to pick image from gallery
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_PICK_GALLERY_CODE);
    }

    private boolean isWriteContactPermissionEnabled(){
        boolean RESULT = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_CONTACTS) == (PackageManager.PERMISSION_GRANTED);

        return RESULT;
    }

    private void requestWriteContactPermission(){
        ActivityCompat.requestPermissions(this, contactPermissions, WRITE_CONTACT_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        //handle permission results

        if (grantResults.length > 0){
            if (requestCode == WRITE_CONTACT_PERMISSION_CODE){
                boolean haveWriteContactPermission = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                if (haveWriteContactPermission){
                    //permission granted, save contact
                    saveContact();
                } else {
                    //permission denied, can't save contact
                    Toast.makeText(this, "Permission denied...", Toast.LENGTH_SHORT).show();
                }
            }
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        //handle result either image picked or not
        if (resultCode == RESULT_OK){
            if (requestCode == IMAGE_PICK_GALLERY_CODE){
                //image picked
                image_uri = data.getData();
                //set to imageview
                binding.thumbnailIv.setImageURI(image_uri);
            }
        } else {
            //cancelled
            Toast.makeText(this, "Cancelled...", Toast.LENGTH_SHORT).show();
        }
    }

}

