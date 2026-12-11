package model;

/**
 * Objeto que vuela solo por el mundo, por inercia, con la velocidad con la que se crea.
 * No tiene motor ni giro ni vida limitada: son los valores por defecto de DinamicObject.
 */
public class Meteorito extends DinamicObject {
    public Meteorito(String idImagen, double x, double y, double vx, double vy, int size, int anchoMundo, int altoMundo) {
        super(idImagen, x, y, vx, vy, Math.toDegrees(Math.atan2(vy,vx)), size, anchoMundo, altoMundo);
    }
}
