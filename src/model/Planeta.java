package model;

/**
 * El planeta del centro. No se mueve, así que solo son números: qué imagen usa en el Catalogo,
 * su esquina de arriba a la izquierda y su tamaño en píxeles.
 */
public record Planeta(String idImagen, double x, double y, int size) {
}
