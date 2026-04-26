package com.example.studentapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etDate;
    private Spinner spGroup;
    private SeekBar sbAge;
    private TextView tvAge;
    private Button btnSave, btnLoad, btnPhoto;
    private ImageView imageView;

    private int age = 0;
    private static final int CAMERA_PERMISSION_CODE = 100;
    private String currentPhotoPath = "";

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap bitmap = (Bitmap) extras.get("data");
                        imageView.setImageBitmap(bitmap);
                        saveImageToInternalStorage(bitmap);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etDate = findViewById(R.id.etDate);
        spGroup = findViewById(R.id.spGroup);
        sbAge = findViewById(R.id.sbAge);
        tvAge = findViewById(R.id.tvAge);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        btnPhoto = findViewById(R.id.btnPhoto);
        imageView = findViewById(R.id.imageView);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        }


        String[] groups = {"VT-37", "VT-35", "VT-33", "VT-31"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                groups
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGroup.setAdapter(adapter);


        sbAge.setMax(100);
        sbAge.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                age = progress;
                tvAge.setText("Возраст: " + age);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        btnSave.setOnClickListener(v -> saveData());
        btnLoad.setOnClickListener(v -> loadData());
        btnPhoto.setOnClickListener(v -> openCamera());
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                cameraLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Не удалось открыть камеру", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }

        } else {
            Toast.makeText(this, "Нет разрешения на камеру", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageToInternalStorage(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "photo.jpg");
            FileOutputStream fos = new FileOutputStream(file);

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();

            currentPhotoPath = file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка сохранения фото", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveData() {
        SharedPreferences.Editor ed = getPreferences(MODE_PRIVATE).edit();

        ed.putString("name", etName.getText().toString());
        ed.putString("group", spGroup.getSelectedItem().toString());
        ed.putInt("age", age);
        ed.putString("date", etDate.getText().toString());
        ed.putString("photoPath", currentPhotoPath);

        ed.apply();
        Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show();
    }

    private void loadData() {
        SharedPreferences pref = getPreferences(MODE_PRIVATE);

        String name = pref.getString("name", "");
        String group = pref.getString("group", "");
        int savedAge = pref.getInt("age", 0);
        String date = pref.getString("date", "");
        currentPhotoPath = pref.getString("photoPath", "");

        etName.setText(name);
        etDate.setText(date);

        sbAge.setProgress(savedAge);
        tvAge.setText("Возраст: " + savedAge);

        if (spGroup.getAdapter() != null && !group.isEmpty()) {
            ArrayAdapter adapter = (ArrayAdapter) spGroup.getAdapter();
            int position = adapter.getPosition(group);
            spGroup.setSelection(position);
        }


        if (!currentPhotoPath.isEmpty()) {
            File file = new File(currentPhotoPath);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath);
                imageView.setImageBitmap(bitmap);
            }
        }
    }


    @Override
    protected void onPause() {
        super.onPause();
        saveData();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}