package com.javier.detectibeat.elementos;

import android.graphics.Bitmap;
import android.graphics.Paint;
import android.graphics.Rect;

import java.security.InvalidParameterException;

/**
 * Es un Boton que muestra un solo caracter alfanumerico, el cual puede cambiarse facilmente para
 * simular un recorrido del alfabeto. Ademas su caja de colisiones esta dividida en mitades inferior
 * y superior.
 *
 * @author Javier AN
 */
public class BotonLetra extends Boton {

    /**
     * Hitbox de la mitad superior.
     */
    private Rect hitboxSuperior;
    /**
     * Hitbox de la mitad inferior.
     */
    private Rect hitboxInferior;
    /**
     * Letra mostrada.
     */
    private char letra;

    /**
     * @param imagen Imagen que se ajusta a las dimensiones del Boton.
     * @param letra  Texto que aparece en el centro del Boton.
     * @param alto   Altura del Boton.
     * @param ancho  Ancho del Boton.
     * @param posX   Posicion en el eje X.
     * @param posY   Posicion en el eje Y.
     * @param fuente Se usa para dibujar la letra.
     * @throws InvalidParameterException Si el String letra tiene una longitud mayor que 1.
     */
    public BotonLetra(Bitmap imagen, char letra, int alto, int ancho, int posX, int posY, Paint fuente) {
        super(imagen, letra + "", alto, ancho, posX, posY, fuente);
        this.letra = letra;

        hitboxSuperior = new Rect(posX, posY, posX + ancho, posY + alto / 2);
        hitboxInferior = new Rect(posX, posY + alto / 2, posX + ancho, posY + alto);
    }


    /**
     * Ajusta las cajas de colisiones del Boton a su posicion y dimensiones actuales.
     * Solo es necesario si el Boton se ha movido.
     */
    @Override
    public void actualizarFisica() {
        super.actualizarFisica();
        hitboxSuperior = new Rect(posX, posY, posX + ancho, posY + alto / 2);
        hitboxInferior = new Rect(posX, posY + alto / 2, posX + ancho, posY + alto / 2);
    }


    /**
     * @return Un Boolean que indica si las coordenadas indicadas estan contenidas por la mitad
     * superior del Boton.
     */
    public Boolean containsSuperior(int x, int y) {
        return hitboxSuperior.contains(x, y);
    }

    /**
     * @return Un Boolean que indica si las coordenadas indicadas estan contenidas por la mitad
     * inferior del Boton.
     */
    public Boolean containsInferior(int x, int y) {
        return hitboxInferior.contains(x, y);
    }


    /**
     * Pasa el caracter que muestra el Boton a la siguiente posicion.
     */
    public void aumentarLetra() {
        if (letra == '9') {
            letra = '_';
        } else if (letra == '_') {
            letra = 'A';
        } else if (letra == 'Z') {
            letra = '0';
        } else {
            letra++;
        }
        actualizaTexto();
    }

    /**
     * Pasa el caracter que muestra el Boton a la anterior posicion.
     */
    public void reducirLetra() {
        if (letra == '_') {
            letra = '9';
        } else if (letra == 'A') {
            letra = '_';
        } else if (letra == '0') {
            letra = 'Z';
        } else {
            letra--;
        }
        actualizaTexto();
    }

    /**
     * @return La letra actual.
     */
    public char getLetra() {
        return (char) letra;
    }

    /**
     * Establece la letra del BotonLetra.
     *
     * @param letra Nueva letra.
     */
    public void setLetra(char letra) {
        this.letra = letra;
        actualizaTexto();
    }

    /**
     *
     */
    private void actualizaTexto() {
        setTexto(letra + "");
    }
}
