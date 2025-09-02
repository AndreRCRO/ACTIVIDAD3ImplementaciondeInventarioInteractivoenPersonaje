package com.example.trabajopersonaje;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;



public class MainActivity extends AppCompatActivity {

    private ImageView layerSombrero, layerPolera, layerPantalones, layerZapatos;
    Button btnPolera, btnPantalon, btnSombrero, btnZapatos;
    private ProgressBar progressBar;

    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private Thread threadSombrero, threadPolera, threadPantalon, threadZapatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layerSombrero   = findViewById(R.id.layerSombrero);
        layerPolera     = findViewById(R.id.layerPolera);
        layerPantalones = findViewById(R.id.layerPantalones);
        layerZapatos    = findViewById(R.id.layerZapatos);
        progressBar     = findViewById(R.id.progressBar);

        btnSombrero = findViewById(R.id.btnSombrero);
        btnPolera   = findViewById(R.id.btnPolera);
        btnPantalon = findViewById(R.id.btnPantalon);
        btnZapatos  = findViewById(R.id.btnZapatos);


        btnSombrero.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                SombreroThread();
            }
        });

        btnPolera.setOnClickListener(v   -> PoleraThread());
        btnPantalon.setOnClickListener(v -> PantalonThread());
        btnZapatos.setOnClickListener(v  -> ZapatosThread());
    }

    private void setButtonsEnabled(boolean enabled) {
        btnSombrero.setEnabled(enabled);
        btnPolera.setEnabled(enabled);
        btnPantalon.setEnabled(enabled);
        btnZapatos.setEnabled(enabled);
    }


    private void SombreroThread() {
        if (threadSombrero != null ) threadSombrero.interrupt();
        threadSombrero = CambioThread(layerSombrero, R.drawable.sombrero);
        threadSombrero.start();
    }

    private void PoleraThread() {
        if (threadPolera != null && threadPolera.isAlive()) threadPolera.interrupt();
        threadPolera = CambioThread(layerPolera, R.drawable.polera);
        threadPolera.start();
    }

    private void PantalonThread() {
        if (threadPantalon != null && threadPantalon.isAlive()) threadPantalon.interrupt();
        threadPantalon = CambioThread(layerPantalones, R.drawable.pantalones);
        threadPantalon.start();
    }

    private void ZapatosThread() {
        if (threadZapatos != null && threadZapatos.isAlive()) threadZapatos.interrupt();
        threadZapatos = CambioThread(layerZapatos, R.drawable.zapatos);
        threadZapatos.start();
    }


    private Thread CambioThread(ImageView layer, @DrawableRes int drawableId) {
        setButtonsEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);

        return new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i++) {
                    if (Thread.currentThread().isInterrupted()) {
                        mainHandler.post(() -> {
                            progressBar.setProgress(0);
                            progressBar.setVisibility(View.INVISIBLE);
                            setButtonsEnabled(true);
                        });
                        return;
                    }

                    int valor = i;
                    mainHandler.post(() -> progressBar.setProgress(valor));

                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        mainHandler.post(() -> {
                            progressBar.setProgress(0);
                            progressBar.setVisibility(View.INVISIBLE);
                            setButtonsEnabled(true);
                        });
                        return;
                    }
                }

                mainHandler.post(() -> {
                    layer.setImageResource(drawableId);
                    layer.setAlpha(0f);
                    layer.animate().alpha(1f).setDuration(180).start();
                    progressBar.setProgress(0);
                    progressBar.setVisibility(View.INVISIBLE);
                    setButtonsEnabled(true);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                   progressBar.setVisibility(View.INVISIBLE);
                   progressBar.setProgress(0);
                   setButtonsEnabled(true);
                });
            }
        });
    }


}

