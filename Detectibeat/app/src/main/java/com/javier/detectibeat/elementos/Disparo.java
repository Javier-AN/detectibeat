package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;

/**
 * Un Disparo es un Elemento simple cuya unica especialidad es que se mueve hacia el lado positivo
 * del eje horizontal.
 *
 * @author Javier AN
 */

public class Disparo extends Elemento {

    /**
     * @param imagen    Imagen de la bala.
     * @param nFrames   Número de columnas/filas de frames de la imagen.
     * @param posicionX Posicion X desde donde se realiza el disparo.
     * @param posicionY Posicion Y desde donde se realiza el disparo.
     * @param alto      Ancho al que se redimensionará la imagen.
     * @param velocidad Velocidad a la que se moverá la bala.
     */
    public Disparo(Bitmap imagen, int nFrames, int posicionX, int posicionY, int alto, int velocidad) {
        super(imagen, nFrames, posicionX, posicionY, alto, velocidad);
    }

    /**
     * Mueve la bala o Disparo hacia la derecha segun su velocidad.
     */
    @Override
    public void actualizarFisica() {
        posicionX += velocidad;
        super.actualizarFisica();
    }
}
