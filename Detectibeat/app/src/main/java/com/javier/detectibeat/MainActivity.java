package com.javier.detectibeat;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

/**
 * Actividad principal.
 *
 * @author Javier AN
 */

public class MainActivity extends AppCompatActivity {

    /**
     * Instancia de Superficie.
     */
    private Superficie superficie;

    /**
     * Pone la app en pantalla completa y establece superficie como el contenido.
     *
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pongo la app en pantalla completa.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        getSupportActionBar().hide();

        superficie = new Superficie(this);
        superficie.setKeepScreenOn(true);
        setContentView(superficie);
    }

    /**
     * Para el hilo, la musica y pausa el juego.
     */
    @Override
    protected void onPause() {
        super.onPause();
        superficie.pausa();
    }

    /**
     * Esconde los botones virtuales.
     */
    @Override
    protected void onResume() {
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );
    }

    /**
     * Llama a la Superficie para que gestione la pulsacion.
     */
    @Override
    public void onBackPressed() {
        superficie.onBackPressed();
    }
}
