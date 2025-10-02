package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;

/**
 * Protagonista es el Elemento que representa al jugador. Tiene un movimiento vertical que controla
 * el usuario y que esta suavizado por una aceleracion y una velocidad maxima.
 *
 * @author Javier AN
 */
public class Protagonista extends Elemento {

    /**
     * Indica si esta volando o cayendo.
     */
    private boolean volando;
    /**
     * Velocidad maxima.
     */
    private int vMax;
    /**
     * Aceleracion.
     */
    private int aceleracion;

    /**
     * @param imagen    Imagen completa con todos los frames.
     * @param nFrames   Numero de columnas/filas de frames de la imagen.
     * @param posicionX Posicion fija en el eje horizontal.
     * @param posicionY Posicion inicial en el eje vertical.
     * @param alto      Altura a la que se redimensiona la imagen.
     */
    public Protagonista(Bitmap imagen, int nFrames, int posicionX, int posicionY, int alto) {
        super(imagen, nFrames, posicionX, posicionY, alto, 0);
        volando = false;
        vMax = getAncho() / 8 > 0 ? getAncho() / 8 : 1;
        aceleracion = getAncho() / 100 > 0 ? getAncho() / 100 : 1;
    }

    /**
     * Cambia de frame segun su velocidad.
     */
    @Override
    public void actualizaFrame() {
        if (velocidad < -vMax * 2 / 3) {
            frameActual = new int[]{1, 1};
        } else if (velocidad < 0) {
            frameActual = new int[]{1, 0};
        } else if (velocidad < vMax * 2 / 3) {
            frameActual = new int[]{0, 1};
        } else {
            frameActual = new int[]{0, 0};
        }
    }

    /**
     * Cambia su velocidad y posicion segun este volando o cayendo.
     */
    @Override
    public void actualizarFisica() {
        velocidad += volando ? -aceleracion : aceleracion;
        velocidad = velocidad < vMax ? velocidad : vMax;
        velocidad = velocidad > -vMax ? velocidad : -vMax;
        posicionY += velocidad;
        super.actualizarFisica();
    }

    /**
     * @return True si el personaje esta volando, false si esta cayendo.
     */
    public boolean isVolando() {
        return volando;
    }

    /**
     * Establece si el personaje debe tener aceleracion positiva o negativa.
     *
     * @param volando True para volar (negativa) y false para caer (positiva).
     */
    public void setVolando(boolean volando) {
        this.volando = volando;
    }

}
