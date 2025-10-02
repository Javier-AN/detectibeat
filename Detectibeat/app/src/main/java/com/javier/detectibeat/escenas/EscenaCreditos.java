package com.javier.detectibeat.escenas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;

import com.javier.detectibeat.R;
import com.javier.detectibeat.elementos.Boton;

import java.util.ArrayList;

/**
 * Escena que muestra los creditos de la app.
 *
 * @author Javier AN
 */
public class EscenaCreditos extends Escena {

    /**
     * Coleccion de las distintas secciones que forman los creditos.
     */
    private ArrayList<Seccion> secciones;
    /**
     * Posicion del scroll. Es la coordenada Y en la que empieza a dibujarse.
     */
    private int posicion;
    /**
     * Imagen del titulo.
     */
    private Bitmap titulo;
    /**
     * Boton que vuelve al menu.
     */
    private Boton btnSalir;
    /**
     * Velocidad a la que avanza el scroll.
     */
    private int velocidad;


    /**
     * @param context       Contexto en el que se crea esta Escena.
     * @param anchoPantalla Ancho de la pantalla.
     * @param altoPantalla  Alto de la pantalla.
     */
    public EscenaCreditos(Context context, int anchoPantalla, int altoPantalla) {
        super(context, anchoPantalla, altoPantalla, eEscena.CREDITOS);

        velocidad = getPixels(0.05f);
        posicion = altoPantalla;

        titulo = Bitmap.createScaledBitmap(getImagen(R.drawable.titulo),
                getPixels(24.18f), getPixels(6.96f), false);
        btnSalir = new Boton(getImagen(R.drawable.botonmicro), "x",
                getPixels(2.25f), getPixels(3),
                anchoPantalla - getPixels(3), 0, textoNormal);

        // Los creditos propiamente dichos
        secciones = new ArrayList();
        secciones.add(new Seccion(getString(R.string.everything), new String[]{
                getString(R.string.autor)
        }, anchoPantalla / 2));
        secciones.add(new Seccion(getString(R.string.graphics), new String[]{
                getString(R.string.handmade) + " " + getString(R.string.autor)
        }, anchoPantalla / 2));
        secciones.add(new Seccion(getString(R.string.music), new String[]{
                "Sing Swing Bada Bing##Doug Maxwell##Media Right Productions",
                "Tango Bango##E's Jammy Jams"
        }, anchoPantalla / 2));
        secciones.add(new Seccion(getString(R.string.fonts), new String[]{
                "Thi##Tudor Banciu##https://www.tudy1311.com/",
                "Eighty Percent Caps##Brandon S.##http://www.tepidmonkey.net/"
        }, anchoPantalla / 2));
        secciones.add(new Seccion(getString(R.string.food), new String[]{
                "Beatriz NF##(" + getString(R.string.thxmom) + ")"
        }, anchoPantalla / 2));
        secciones.add(new Seccion(getString(R.string.thanks), new String[]{
                "Javier Conde",
                "Samuel Figueirido"
        }, anchoPantalla / 2));
    }


    /**
     * Gestiona las pulsaciones en pantalla. Acelera los creditos mientras se mantiene pulsado y
     * vuelve al menu si se presiona el Boton salir.
     *
     * @param motionEvent Objeto con informacion acerca de la pulsacion.
     */
    @Override
    public void onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getActionMasked();
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (btnSalir.contains(x, y)) {
                    tipo = eEscena.MENU;
                } else {
                    velocidad = getPixels(0.3f);
                }
                break;
            case MotionEvent.ACTION_UP:
                velocidad = getPixels(0.05f);
                break;
        }
    }

    /**
     * Realiza un autoscroll de los creditos.
     */
    @Override
    public void actualizarFisica() {
        posicion -= velocidad;
    }

    /**
     * Dibuja en pantalla todos los elementos (los titulos y contenido de cada seccion de creditos
     * y el titulo del juego). Indica que se debe volver al menu cuando acaban los creditos.
     *
     * @param canvas Canvas en el que se pinta.
     */
    @Override
    public void dibujar(Canvas canvas) {
        super.dibujar(canvas);

        int y = 0;
        for (Seccion s : secciones) {
            y = s.dibujar(canvas, y, posicion);
        }
        canvas.drawBitmap(titulo, (anchoPantalla - titulo.getWidth()) / 2,
                getPixels(y) + posicion, null);

        btnSalir.dibujar(canvas);

        if (getPixels(y) + posicion <= getPixels(1)) {
            tipo = eEscena.MENU;
        }
    }


    /**
     * Consiste en un titulo y una lista de creditos.
     */
    private class Seccion {
        /**
         * Titulo de la seccion.
         */
        private String titulo;
        /**
         * Cadenas con los creditos.
         */
        private String[] creditos;
        /**
         * Centro de la pantalla.
         */
        private int centro;

        /**
         * @param titulo   Titulo de la seccion.
         * @param creditos Cadenas con los creditos. "##" representa un salto de linea.
         * @param centro   Centro de la pantalla.
         */
        Seccion(String titulo, String[] creditos, int centro) {
            this.titulo = titulo;
            this.creditos = creditos;
            this.centro = centro;
        }

        /**
         * Dibuja la seccion de creditos en la posicion indicada y calcula la posicion relativa de
         * la siguiente seccion.
         *
         * @param y        Posicion relativa donde comienza esta seccion de creditos.
         * @param posicion Posicion donde se comienzan a dibujar los creditos.
         * @return Posicion relativa donde acaba esta seccion de creditos.
         */
        int dibujar(Canvas canvas, int y, int posicion) {
            y += 5;
            canvas.drawText(titulo, centro, getPixels(y) + posicion, textoMayus);
            y += 1;
            for (String c : creditos) {
                y += 4;
                for (String s : c.split("##")) {
                    canvas.drawText(s, centro, getPixels(y) + posicion, textoNormal);
                    y += 3;
                }
            }
            return y + 10;
        }

    }
}
