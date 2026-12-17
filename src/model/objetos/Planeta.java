package model.objetos;

/**
 * Un planeta. No se mueve, así que solo son números: qué imagen usa en el Catalogo,
 * su esquina de arriba a la izquierda, su tamaño en píxeles, cuánto atrae (gravedad, px/s²)
 * y hasta qué distancia de su centro llega esa atracción (alcance, píxeles).
 */
public record Planeta(String idImagen, double x, double y, int size, double gravedad, double alcance) {
}
