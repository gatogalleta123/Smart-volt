package cl.smartvolt.smartvolt_api.service.validacion;

/** Cálculo de distancias para la geocerca. Misma fórmula (Haversine) que la app Android. */
public final class Geocerca {

    private static final double RADIO_TIERRA_METROS = 6_371_000.0;

    private Geocerca() {
    }

    /** Distancia en metros entre dos coordenadas. */
    public static double distanciaMetros(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * RADIO_TIERRA_METROS * Math.asin(Math.sqrt(a));
    }
}