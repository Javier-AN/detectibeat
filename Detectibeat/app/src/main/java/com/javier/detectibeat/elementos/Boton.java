package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;

/**
 * Un Boton consiste en un rectangulo con imagen y texto y facilidad para detectar cuando se pulsa.
 *
 * @author Javier AN
 */
public class Boton {

    /**
     * Imagen del boton.
     */
    private Bitmap imagen;
    /**
     * Hitbox del boton.
     */
    private Rect superficie;
    /**
     * Posicion/dimensiones del boton.
     */
    protected int posX, posY, ancho, alto;
    /**
     * Fuente con la que se escribira el texto del boton.
     */
    private Paint pintura;
    /**
     * Texto del boton.
     */
    private String texto;

    /**
     * @param imagen Imagen que se ajusta a las dimensiones del Boton.
     * @param texto  Texto que aparece en el centro del Boton.
     * @param alto   Altura del Boton.
     * @param ancho  Ancho del Boton.
     * @param posX   Posicion en el eje X.
     * @param posY   Posicion en el eje Y.
     * @param fuente Se usa para dibujar el texto.
     */
    public Boton(Bitmap imagen, String texto, int alto, int ancho, int posX, int posY, Paint fuente) {
        superficie = new Rect(posX, posY, posX + ancho, posY + alto);
        setImagen(imagen);
        this.texto = texto;
        this.posX = posX;
        this.posY = posY;
        this.ancho = ancho;
        this.alto = alto;
        setPintura(fuente);
    }

    /**
     * Muestra el Boton en pantalla.
     *
     * @param canvas El Canvas en el que se pinta el Boton.
     */
    public void dibujar(Canvas canvas) {
        canvas.drawBitmap(imagen, posX, posY, null);
        canvas.drawText(texto, superficie.centerX(),
                superficie.centerY() + ((pintura.descent() - pintura.ascent() / 2) / 2), pintura);
    }

    /**
     * Ajusta la caja de impactos del Boton a su posicion y dimensiones actuales.
     * Solo es necesario si el Boton se ha movido.
     */
    public void actualizarFisica() {
        superficie = new Rect(posX, posY, posX + ancho, posY + alto);
    }

    /**
     * Establece la imagen del Boton y la redimensiona.
     *
     * @param imagen Nueva imagen para el Boton.
     */
    public void setImagen(Bitmap imagen) {
        this.imagen = Bitmap.createScaledBitmap(imagen,
                superficie.width(), superficie.height(), false);
    }

    /**
     * Establece la fuente con la que se pinta el texto. El color siempre es negro.
     *
     * @param fuente Objeto Paint con el 'size' y la 'typeface' deseados.
     */
    public void setPintura(Paint fuente) {
        pintura = new Paint(fuente);
        pintura.setColor(Color.BLACK);
        pintura.setTextAlign(Paint.Align.CENTER);
    }

    /**
     * Comprueba colisiones.
     *
     * @param x Posicion en el eje horizontal.
     * @param y Posicion en el eje vertical.
     * @return True si el Boton contiene la posicion especificada, false si no.
     */
    public Boolean contains(int x, int y) {
        return superficie.contains(x, y);
    }

    /**
     * Establece si el texto debe estar en negrita o no.
     *
     * @param b True activa la negrita y false la desactiva.
     */
    public void setBold(Boolean b) {
        if (b) {
            pintura.setTypeface(Typeface.create(pintura.getTypeface(), Typeface.BOLD));
        } else {
            pintura.setTypeface(Typeface.create(pintura.getTypeface(), Typeface.NORMAL));
        }
    }

    /**
     * Indica si el texto esta en negrita.
     *
     * @return True si lo esta, false si no o si resulta imposible comprobarlo.
     */
    public Boolean isTxtBold() {
        try {
            return pintura.getTypeface().isBold();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * @return La posicion en el eje vertical.
     */
    public int getPosY() {
        return posY;
    }

    /**
     * Establece la posicion en el eje vertical.
     *
     * @param posY La nueva posicion.
     */
    public void setPosY(int posY) {
        this.posY = posY;
    }

    /**
     * @return El texto del Boton.
     */
    public String getTexto() {
        return texto;
    }

    /**
     * Establece el texto del Boton.
     *
     * @param texto Nuevo texto.
     */
    public void setTexto(String texto) {
        this.texto = texto;
    }
}
