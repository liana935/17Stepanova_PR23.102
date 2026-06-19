package com.example.soundapp;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    // ============================================================
    // 1. ОБЪЯВЛЯЕМ ПЕРЕМЕННЫЕ
    // ============================================================

    private SoundPool mSoundPool;
    private AssetManager mAssetManager;

    private int mCatSound = -1;
    private int mChickenSound = -1;
    private int mCowSound = -1;
    private int mDogSound = -1;
    private int mDuckSound = -1;
    private int mSheepSound = -1;

    private int mStreamID = 0;

    // ============================================================
    // 2. onCreate()
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ============================================================
        // 3. НАХОДИМ ВСЕ 6 КАРТИНОК
        // ============================================================

        ImageView imageCat = findViewById(R.id.image_cat);
        ImageView imageChicken = findViewById(R.id.image_chicken);
        ImageView imageCow = findViewById(R.id.image_cow);
        ImageView imageDog = findViewById(R.id.image_dog);
        ImageView imageDuck = findViewById(R.id.image_duck);
        ImageView imageSheep = findViewById(R.id.image_sheep);

        // ============================================================
        // 4. СОЗДАЕМ ОБРАБОТЧИК ДЛЯ ВСЕХ КАРТИНОК
        // ============================================================

        View.OnClickListener animalClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();

                if (id == R.id.image_cat) {
                    playSound(mCatSound, "cat.ogg");
                } else if (id == R.id.image_chicken) {
                    playSound(mChickenSound, "chicken.ogg");
                } else if (id == R.id.image_cow) {
                    playSound(mCowSound, "cow.ogg");
                } else if (id == R.id.image_dog) {
                    playSound(mDogSound, "dog.ogg");
                } else if (id == R.id.image_duck) {
                    playSound(mDuckSound, "duck.ogg");
                } else if (id == R.id.image_sheep) {
                    playSound(mSheepSound, "sheep.ogg");
                } else {
                    Toast.makeText(MainActivity.this, "Неизвестное животное!", Toast.LENGTH_SHORT).show();
                }
            }
        };

        // ============================================================
        // 5. ПРИВЯЗЫВАЕМ ОБРАБОТЧИК К КАРТИНКАМ
        // ============================================================

        imageCat.setOnClickListener(animalClickListener);
        imageChicken.setOnClickListener(animalClickListener);
        imageCow.setOnClickListener(animalClickListener);
        imageDog.setOnClickListener(animalClickListener);
        imageDuck.setOnClickListener(animalClickListener);
        imageSheep.setOnClickListener(animalClickListener);
    }

    // ============================================================
    // 6. onResume()
    // ============================================================

    @Override
    protected void onResume() {
        super.onResume();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            createOldSoundPool();
        } else {
            createNewSoundPool();
        }

        mAssetManager = getAssets();

        mCatSound = loadSound("cat.ogg");
        mChickenSound = loadSound("chicken.ogg");
        mCowSound = loadSound("cow.ogg");
        mDogSound = loadSound("dog.ogg");
        mDuckSound = loadSound("duck.ogg");
        mSheepSound = loadSound("sheep.ogg");

        if (mCatSound == -1 || mChickenSound == -1 || mCowSound == -1 ||
                mDogSound == -1 || mDuckSound == -1 || mSheepSound == -1) {
            Toast.makeText(this, "Некоторые звуки не загружены! Проверьте папку assets.", Toast.LENGTH_LONG).show();
        }
    }

    // ============================================================
    // 7. onPause()
    // ============================================================

    @Override
    protected void onPause() {
        super.onPause();

        if (mSoundPool != null) {
            mSoundPool.release();
            mSoundPool = null;
        }
    }

    // ============================================================
    // 8. СОЗДАНИЕ SoundPool ДЛЯ НОВЫХ УСТРОЙСТВ (Android 5.0+)
    // ============================================================

    private void createNewSoundPool() {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        mSoundPool = new SoundPool.Builder()
                .setAudioAttributes(attributes)
                .setMaxStreams(3)
                .build();
    }

    // ============================================================
    // 9. СОЗДАНИЕ SoundPool ДЛЯ СТАРЫХ УСТРОЙСТВ
    // ============================================================

    @SuppressWarnings("deprecation")
    private void createOldSoundPool() {
        mSoundPool = new SoundPool(3, AudioManager.STREAM_MUSIC, 0);
    }

    // ============================================================
    // 10. ЗАГРУЗКА ЗВУКА ИЗ ПАПКИ assets
    // ============================================================

    private int loadSound(String fileName) {
        try {
            AssetFileDescriptor afd = mAssetManager.openFd(fileName);
            return mSoundPool.load(afd, 1);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(
                    getApplicationContext(),
                    "Не могу загрузить файл " + fileName,
                    Toast.LENGTH_SHORT
            ).show();
            return -1;
        }
    }

    // ============================================================
    // 11. ПРОИГРЫВАНИЕ ЗВУКА
    // ============================================================

    private void playSound(int soundId, String fileName) {
        if (soundId == -1) {
            Toast.makeText(
                    this,
                    "Звук не загружен: " + fileName,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (mSoundPool == null) {
            Toast.makeText(
                    this,
                    "SoundPool не инициализирован!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        mStreamID = mSoundPool.play(
                soundId,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
        );

        if (mStreamID == 0) {
            Toast.makeText(
                    this,
                    "Ошибка проигрывания: " + fileName,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}