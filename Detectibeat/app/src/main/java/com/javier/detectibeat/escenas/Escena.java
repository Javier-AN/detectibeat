package com.javier.detectibeat.escenas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.MotionEvent;

/**
 * Clase base para crear las diferentes escenas del juego.
 *
 * @author Javier AN
 */

public class Escena {

    /**
     * Enumerado de los distintos tipos de escena.
     */
    public enum eEscena {
        PULSA,
        MENU,
        OPCIONES,
        RECORDS,
        AYUDA,
        CREDITOS,
        JUGANDO
    }

    /**
     * Contexto en el que se crea la escena.
     */
    protected Context context;
    /**
     * Tipo de escena.
     */
    protected eEscena tipo;
    /**
     * Fuente resaltada: mayusculas, color negro y tamano grande.
     */
    protected Paint textoMayus;
    /**
     * Fuente estandar: color gris y tamano normal.
     */
    protected Paint textoNormal;
    /**
     * El ancho de la pantalla en pixeles.
     */
    protected int anchoPantalla;
    /**
     * El alto de la pantalla en pixeles.
     */
    protected int altoPantalla;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     * @param tipo          Tipo de escena.
     */
    public Escena(Context context, int anchoPantalla, int altoPantalla, eEscena tipo) {
        this.context = context;
        this.anchoPantalla = anchoPantalla;
        this.altoPantalla = altoPantalla;
        this.tipo = tipo;

        // Cojo las fuentes de los recursos
        Typeface fuenteMayus = Typeface.createFromAsset(
                context.getAssets(), "fonts/EightyCaps.ttf");
        Typeface fuenteNormal = Typeface.createFromAsset(
                context.getAssets(), "fonts/Thi.otf");

        // Paint de fuente en mayusculas
        textoMayus = new Paint();
        textoMayus.setTypeface(fuenteMayus);
        textoMayus.setColor(Color.BLACK);
        textoMayus.setTextSize(getPixels(3));
        textoMayus.setTextAlign(Paint.Align.CENTER);

        // Paint de fuente normal
        textoNormal = new Paint();
        textoNormal.setTypeface(fuenteNormal);
        textoNormal.setColor(Color.DKGRAY);
        textoNormal.setTextSize(getPixels(2));
        textoNormal.setTextAlign(Paint.Align.CENTER);
    }

    /**
     * Gestiona las pulsaciones en pantalla.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    public void onTouchEvent(MotionEvent motionEvent) {
    }

    /**
     * Gestiona los cambios en el sensor de proximidad.
     *
     * @param b True si se detecta proximidad, false si no.
     */
    public void onProximity(Boolean b) {
    }

    /**
     * Gestiona la pulsacion en el boton retroceso. Por defecto vuelve al menu principal.
     */
    public void onBackPressed() {
        tipo = eEscena.MENU;
    }

    /**
     * Recalcula las posiciones y caracteristicas de los objetos de los que sea necesario.
     */
    public void actualizarFisica() {
    }

    /**
     * Dibuja en pantalla todos los elementos (colorea la pantalla de gris claro).
     *
     * @param canvas Canvas en el que se pinta.
     */
    public void dibujar(Canvas canvas) {
        canvas.drawColor(Color.LTGRAY);
    }

    /**
     * Estandariza las medidas en funcion de las dimensiones de la pantalla.
     *
     * @param f Medida.
     * @return Cantidad de pixeles en tantos cuarentayochoavos del ancho de la pantalla.
     */
    public int getPixels(float f) {
        int p = (int) (f * anchoPantalla / 48);
        return p != 0 ? p : 1;
    }

    /**
     * Obtiene un Bitmap de un recurso.
     *
     * @param resource Recurso imagen.
     * @return Obejto Bipmap obtenido del recurso.
     */
    public Bitmap getImagen(int resource) {
        return BitmapFactory.decodeResource(context.getResources(), resource);
    }

    /**
     * Obtiene una cadena de caracteres de un recurso.
     *
     * @param resource Recurso.
     * @return String obtenida del recurso.
     */
    public String getString(int resource) {
        return context.getResources().getString(resource);
    }

    /**
     * @return El tipo de escena que deberia estar mostrandose.
     */
    public eEscena getTipo() {
        return tipo;
    }

}
