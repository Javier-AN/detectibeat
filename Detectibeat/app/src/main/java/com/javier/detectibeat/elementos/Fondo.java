package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/**
 * Un Fondo es una capa de Parallax. Consiste principalmente en una imagen con una velocidad.
 *
 * @author Javier AN
 */

public class Fondo {

    /**
     * Posiciones en las que se debe dibujar el fondo.
     */
    private int[] posicion;
    /**
     * Imagen del fondo.
     */
    private Bitmap imagen;
    /**
     * Velocidad a la que avanza.
     */
    private int velocidad;
    /**
     * Posicion del eje vertical en la que se dibuja.
     */
    private int y;

    /**
     * @param imagen    La imagen de fondo.
     * @param velocidad La velocidad a la que se mueve.
     * @param alto      La altura que ocupa el fondo.
     * @param y         Posicion fija en el eje vertical.
     */
    public Fondo(Bitmap imagen, int velocidad, int alto, int y) {
        this.imagen = Elemento.escalarBitmap(imagen, alto);
        this.velocidad = velocidad;
        this.y = y;
        posicion = new int[2];
        posicion[0] = 0;
        posicion[1] = this.imagen.getWidth();
    }

    /**
     * Muestra el fondo en la posición actual. Lo muetsra duplicado para no dejar partes de la
     * pantalla 'en blanco'.
     *
     * @param canvas El canvas en el que se dibuja.
     */
    public void dibujar(Canvas canvas) {
        canvas.drawBitmap(imagen, posicion[0], y, null);
        canvas.drawBitmap(imagen, posicion[1], y, null);
    }

    /**
     * Calcula la siguiente posicion del fondo segun su velocidad.
     */
    public void actualizarFisica() {
        posicion[0] -= velocidad;
        posicion[1] -= velocidad;

        if (posicion[0] + imagen.getWidth() < 0) posicion[0] = posicion[1] + imagen.getWidth();
        if (posicion[1] + imagen.getWidth() < 0) posicion[1] = posicion[0] + imagen.getWidth();
    }
}
