package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

/**
 * Esta clase proporciona la base para crear diferentes elementos que aparecen en la pantalla y
 * tiene un comportamiento similar (pueden cambiar de posicion, estar animados y tiene caja de
 * colisiones).
 *
 * @author Javier AN
 */
public class Elemento {

    /**
     * Indices de la matriz del frame que debe mostarse.
     */
    protected int[] frameActual;
    /**
     * Matriz con todos los frames del elemento.
     */
    protected Bitmap[][] frames;
    /**
     * Numero de filas / columnas de la matriz de frames.
     */
    protected int nFrames;
    /**
     * Temporizador.
     */
    private int temporizador;
    /**
     * Posicion en el eje horizontal.
     */
    protected int posicionX;
    /**
     * Posicion en el eje horizontal.
     */
    protected int posicionY;
    /**
     * Ancho del elemento.
     */
    private int ancho;
    /**
     * Altura del elemento.
     */
    private int alto;
    /**
     * Velocidad a la que se mueve.
     */
    protected int velocidad;
    /**
     * Caja de colisiones.
     */
    private Rect hitbox;

    /**
     * @param imagenCompleta Imagen completa con todos los frames.
     * @param nFrames        Numero de columnas/filas de frames de la imagen.
     * @param posicionX      Posicion inicial en el eje horizontal.
     * @param posicionY      Posicion fija en el eje vertical.
     * @param alto           Altura a la que se redimensiona la imagen.
     * @param velocidad      Velocidad a la que se mueve.
     */
    protected Elemento(Bitmap imagenCompleta, int nFrames, int posicionX, int posicionY, int alto, int velocidad) {
        this.frames = dividirBitmap(imagenCompleta, nFrames, nFrames, alto);
        this.frameActual = new int[]{0, 0};
        this.nFrames = nFrames;
        this.temporizador = 0;
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.ancho = frames[0][0].getWidth();
        this.alto = alto;
        this.velocidad = velocidad;
        hitbox = new Rect(posicionX, posicionY, posicionX + ancho, posicionY + alto);
    }

    /**
     * Divide una imagen en varios frames.
     *
     * @param bitmap La imagen completa.
     * @param nX     Numero de columnas.
     * @param nY     Numero de filas.
     * @param alto   Alto al que se redimensiona cada frame.
     * @return Una matriz de dimensiones [nX][nY] con los frames obtenidos.
     */
    public static Bitmap[][] dividirBitmap(Bitmap bitmap, int nX, int nY, int alto) {
        Bitmap[][] bitmaps = new Bitmap[nX][nY];
        int anchoFrame, altoFrame;
        anchoFrame = bitmap.getWidth() / nX;
        altoFrame = bitmap.getHeight() / nY;
        for (int x = 0; x < nX; ++x) {
            for (int y = 0; y < nY; ++y) {
                bitmaps[x][y] = escalarBitmap(Bitmap.createBitmap(bitmap,
                        x * anchoFrame, y * altoFrame, anchoFrame, altoFrame), alto);
            }
        }
        return bitmaps;
    }

    /**
     * Escala una imagen proporcionalmente segun la altura.
     *
     * @param bitmap Imagen a reescalar.
     * @param altura Altura nueva.
     * @return La imagen reescalada.
     */
    public static Bitmap escalarBitmap(Bitmap bitmap, int altura) {
        Bitmap b = Bitmap.createScaledBitmap(bitmap,
                bitmap.getWidth() * altura / bitmap.getHeight(), altura, false);
        return b;
    }

    /**
     * Pasa al siguiente frame.
     */
    public void actualizaFrame() {
        temporizador++;
        if (temporizador % 10 == 0) {
            temporizador = 0;
            if (frameActual[0] == nFrames - 1) {
                if (frameActual[1] == nFrames - 1) frameActual[1] = 0;
                else frameActual[1]++;
                frameActual[0] = 0;
            } else {
                frameActual[0]++;
            }
        }
    }

    /**
     * Recalcula la posicion, frame, caja de colisiones y demas caracteristicas del elemento.
     */
    public void actualizarFisica() {
        hitbox.set(posicionX, posicionY, posicionX + ancho, posicionY + alto);
        actualizaFrame();
    }

    /**
     * Muestra el elemento por pantalla.
     *
     * @param canvas El canvas en el que se dibujará.
     */
    public void dibujar(Canvas canvas) {
        canvas.drawBitmap(frames[frameActual[0]][frameActual[1]], posicionX, posicionY, null);
    }

    /**
     * @return La posicion en el eje horizontal.
     */
    public int getPosicionX() {
        return posicionX;
    }

    /**
     * @return La posicion en el eje vertical.
     */
    public int getPosicionY() {
        return posicionY;
    }

    /**
     * @return El ancho del elemento.
     */
    public int getAncho() {
        return ancho;
    }

    /**
     * @return La altura del elemento.
     */
    public int getAlto() {
        return alto;
    }

    /**
     * @return La caja de colisiones.
     */
    public Rect getHitbox() {
        return hitbox;
    }

    /**
     * Establece la posicion en el eje horizontal.
     *
     * @param posicionX Nueva posicion.
     */
    public void setPosicionX(int posicionX) {
        this.posicionX = posicionX;
    }

    /**
     * Establece la posicion en el eje vertical.
     *
     * @param posicionY Nueva posicion.
     */
    public void setPosicionY(int posicionY) {
        this.posicionY = posicionY;
    }

    /**
     * @return La velocidad actual.
     */
    public int getVelocidad() {
        return velocidad;
    }

    /**
     * Establece la velocidad.
     *
     * @param velocidad Nueva velocidad.
     */
    public void setVelocidad(int velocidad) {
        this.velocidad = velocidad;
    }
}
