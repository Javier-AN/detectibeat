package com.javier.detectibeat;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.javier.detectibeat.escenas.Escena;
import com.javier.detectibeat.escenas.EscenaAyuda;
import com.javier.detectibeat.escenas.EscenaCreditos;
import com.javier.detectibeat.escenas.EscenaJugando;
import com.javier.detectibeat.escenas.EscenaMenu;
import com.javier.detectibeat.escenas.EscenaOpciones;
import com.javier.detectibeat.escenas.EscenaPulsa;
import com.javier.detectibeat.escenas.EscenaRecords;

/**
 * Una Superficie que hereda de SurfaceView y que consiste principalmente en un control de escenas y
 * un hilo que actualiza las fisicas y dibuja en pantalla. Ademas gestiona la musica de fondo.
 *
 * @author Javier AN
 */
public class Superficie extends SurfaceView implements Runnable, SurfaceHolder.Callback, SensorEventListener {

    /**
     * Contexto en el se crea la superficie.
     */
    private Context context;
    /**
     * Surface holder.
     */
    private SurfaceHolder holder;
    /**
     * Hilo que actualiza la fisica y dibuja.
     */
    private Thread hilo;
    /**
     * Escena actual.
     */
    private Escena escena;
    /**
     * Dimensiones de la pantalla en pixeles.
     */
    private int anchoPantalla, altoPantalla;
    /**
     * Se usa para controlar el hilo.
     */
    private Boolean enEjecucion;
    /**
     * Indica de que tipo es la escena actual.
     */
    private Escena.eEscena actual;
    /**
     * Gestor de sensores.
     */
    private SensorManager mSensorManager;
    /**
     * Sensor de proximidad.
     */
    private Sensor mProximity;
    /**
     * Musica que se reproduce en los menus.
     */
    private MediaPlayer musicaMenu;
    /**
     * Musica que se reproduce en el juego.
     */
    private MediaPlayer musicaJuego;
    /**
     * Indica si la musica esta activada en las preferencias.
     */
    private Boolean musicaActiva;
    /**
     * Preferencias.
     */
    private SharedPreferences preferences;


    /**
     * @param context Contexto en el que se crea la Superficie.
     */
    public Superficie(Context context) {
        super(context);
        this.context = context;
        holder = getHolder();
        holder.addCallback(this);
        setFocusable(true);

        mSensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        mProximity = mSensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        musicaMenu = MediaPlayer.create(context, R.raw.menu_tangobango);
        musicaJuego = MediaPlayer.create(context, R.raw.juego_singswingbadabing);
        musicaMenu.setLooping(true);
        musicaJuego.setLooping(true);

        preferences = context.getSharedPreferences("Detectibeat", Context.MODE_PRIVATE);
        musicaActiva = preferences.getBoolean("musica", true);
    }


    /**
     * @param surfaceHolder
     */
    @Override
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
    }

    /**
     * Guarda las dimensiones de la pantalla para su uso posterior, establece el sensor de
     * proximidad, inicia el hilo y comienza la reproduccion de la musica.
     *
     * @param width  Ancho de la pantalla.
     * @param heigth Alto de la pantalla.
     */
    @Override
    public void surfaceChanged(SurfaceHolder surfaceHolder, int format, int width, int heigth) {
        anchoPantalla = width;
        altoPantalla = heigth;

        mSensorManager.registerListener(this, mProximity, SensorManager.SENSOR_DELAY_GAME);
        if (escena == null) {
            escena = new EscenaPulsa(context, anchoPantalla, altoPantalla);
            actual = escena.getTipo();
        }

        enEjecucion = true;
        hilo = new Thread(this);
        hilo.start();

        if (musicaActiva) {
            if (actual == Escena.eEscena.JUGANDO) {
                musicaJuego.start();
            } else {
                musicaMenu.start();
            }
        }
    }

    /**
     * Para el hilo
     */
    @Override
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        enEjecucion = false;
        try {
            hilo.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    /**
     * Pone el juego en pausa si se esta jugando, para la musica y para el hilo.
     */
    public void pausa() {
        enEjecucion = false;
        if (escena.getTipo() == Escena.eEscena.JUGANDO) {
            if (musicaActiva) musicaJuego.pause();
            try {
                EscenaJugando ej = (EscenaJugando) escena;
                if (ej.getEstado() == EscenaJugando.eEstado.JUGANDO) {
                    ej.setEstado(EscenaJugando.eEstado.PAUSA);
                }
            } catch (Exception e) {
            }
        } else {
            if (musicaActiva) musicaMenu.pause();
        }
        try {
            hilo.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    /**
     * Actualiza la fisica, dibuja en pantalla y realiza el control de escenas.
     * Tiene control temporal, de modo que cada vuelta del bucle siempre tarda lo mismo en
     * ejecutarse (puede no funcionar en telefonos muy lentos).
     */
    @Override
    public void run() {
        Canvas canvas;
        long tiempoReferencia;
        long tiempoEspera;
        long tiempoRefresco = 33333;
        long milis;
        int nanos;
        while (enEjecucion) {
            tiempoReferencia = System.nanoTime() + tiempoRefresco;
            canvas = null;
            try {
                canvas = holder.lockCanvas();
                synchronized (holder) {
                    escena.actualizarFisica();
                    escena.dibujar(canvas);
                    controlEscenas(escena.getTipo());
                }

            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
            tiempoEspera = (int) (tiempoReferencia - System.nanoTime());

            if (tiempoEspera > 0) {
                try {
                    milis = tiempoEspera / 1000;
                    nanos = (int) (tiempoEspera - (milis * 1000));
                    Thread.sleep(milis, nanos);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * Le pasa los datos de pulsacion en pantalla en una llamada a la escena para que esta lo
     * gestione.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        synchronized (holder) {
            escena.onTouchEvent(event);
        }
        if (escena.getTipo() == Escena.eEscena.OPCIONES) {
            Boolean aux = preferences.getBoolean("musica", true);
            if (musicaActiva != aux) {
                musicaActiva = aux;
                if (musicaActiva) {
                    musicaMenu.start();
                } else {
                    musicaMenu.pause();
                    musicaMenu.seekTo(0);
                }
            }
        }
        return true;
    }


    /**
     * Llama a la Escena actual para que gestione la pulsacion.
     */
    public void onBackPressed() {
        escena.onBackPressed();
    }


    /**
     * Comprueba que la escena actual es la que deberia y, si no lo es, la cambia. Cambia tambien la
     * musica si es necesario.
     *
     * @param tipo Escena que deberia ser la actual.
     */
    public void controlEscenas(Escena.eEscena tipo) {
        if (tipo != actual) {
            switch (tipo) {
                case MENU:
                    escena = new EscenaMenu(context, anchoPantalla, altoPantalla);
                    break;
                case JUGANDO:
                    escena = new EscenaJugando(context, anchoPantalla, altoPantalla);
                    break;
                case OPCIONES:
                    escena = new EscenaOpciones(context, anchoPantalla, altoPantalla);
                    break;
                case RECORDS:
                    escena = new EscenaRecords(context, anchoPantalla, altoPantalla);
                    break;
                case AYUDA:
                    escena = new EscenaAyuda(context, anchoPantalla, altoPantalla);
                    break;
                case CREDITOS:
                    escena = new EscenaCreditos(context, anchoPantalla, altoPantalla);
                    break;
                case PULSA:
                    escena = new EscenaPulsa(context, anchoPantalla, altoPantalla);
                    break;
            }
            if (musicaActiva) {
                if (tipo == Escena.eEscena.JUGANDO) {
                    musicaMenu.pause();
                    musicaMenu.seekTo(0);
                    musicaJuego.start();
                } else if (actual == Escena.eEscena.JUGANDO) {
                    musicaJuego.pause();
                    musicaJuego.seekTo(0);
                    musicaMenu.start();
                }
            }
            actual = escena.getTipo();
        }
    }

    /**
     * Comprueba si se esta detectando proximidad o no y le pasa a la escena actual un Boolean que
     * lo indica.
     */
    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            Boolean b = sensorEvent.values[0] > -mProximity.getMaximumRange() && sensorEvent.values[0] < mProximity.getMaximumRange();
            escena.onProximity(b);
        }
    }

    /**
     * @param sensor
     * @param i
     */
    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {
    }
}
