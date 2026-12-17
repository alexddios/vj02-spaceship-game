package model.motor;

import model.objetos.DatosDinamicObject;


/**
 * Cómo se mueve un objeto (patrón Strategy). DinamicObject no hace las cuentas: se las pide
 * al motor que recibe al crearse, así cada objeto puede moverse de una forma distinta.
 * Los motores no guardan nada de ningún objeto, por eso varios pueden compartir el mismo.
 */
public interface MotorFisico {
    /**
     * Un paso de movimiento: a partir de los datos actuales devuelve los nuevos.
     * ahora = instante de este paso; dt = segundos desde el anterior.
     */
    DatosDinamicObject mover(DatosDinamicObject d, long ahora, double dt, double empuje, double giro);
}