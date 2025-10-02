package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;

/**
 * Un Enemigo es un Elemento con puntos de vida y puntos de recompensa que se mueve hacia el lado
 * negativo del eje horizontal.
 *
 * @author Javier AN
 */

public class Enemigo extends Elemento {

    /**
     * Puntos de vida iniciales.
     */
    private int vidaInicial;
    /**
     * Puntos de vida actuales.
     */
    private int vida;
    /**
     * Puntos de recompensa por vencer al enemigo.
     */
    private int puntos;

    /**
     * @param imagen    Imagen completa con todos los frames.
     * @param nFrames   Numero de columnas/filas de frames de la imagen.
     * @param posicionX Posicion inicial en el eje horizontal.
     * @param posicionY Posicion fija en el eje vertical.
     * @param alto      Altura a la que se redimensiona la imagen.
     * @param velocidad Velocidad a la que se mueve.
     * @param vida      Puntos de vida inicial.
     * @param puntos    Los puntos de recompensa por vencer a este enemigo.
     */
    public Enemigo(Bitmap imagen, int nFrames, int posicionX, int posicionY, int alto, int velocidad, int vida, int puntos) {
        super(imagen, nFrames, posicionX, posicionY, alto, velocidad);
        this.vidaInicial = vida;
        this.vida = vida;
        this.puntos = puntos;
    }


    /**
     * Se pone en rojo cuando le queda una sola vida.
     */
    @Override
    public void actualizaFrame() {
        super.actualizaFrame();
        if (vida == 1 && vidaInicial != 1) {
            frameActual = new int[]{nFrames - 1, nFrames - 1};
        } else if (frameActual[0] == nFrames - 1 && frameActual[1] == nFrames - 1) {
            frameActual = new int[]{0, 0};
        }
    }

    /**
     * Mueve el Enemigo hacia la izquierda en funcion de su velocidad.
     */
    @Override
    public void actualizarFisica() {
        posicionX -= velocidad;
        super.actualizarFisica();
    }

    /**
     * Resta 1 a la vida del Enemigo.
     */
    public void restarVida() {
        vida--;
    }

    /**
     * @return La vida actual.
     */
    public int getVida() {
        return vida;
    }

    /**
     * @return Los puntos de recompensa.
     */
    public int getPuntos() {
        return puntos;
    }

    /**
     * Establece los puntos de vida.
     *
     * @param vida Nueva cantidad.
     */
    public void setVida(int vida) {
        this.vida = vida;
    }
}
