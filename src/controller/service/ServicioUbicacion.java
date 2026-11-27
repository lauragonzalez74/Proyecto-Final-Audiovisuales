package controller.service;

import model.Ubicacion;
import java.util.ArrayList;
import java.util.List;

public class ServicioUbicacion {

    private List<Ubicacion> ubicaciones;

    public ServicioUbicacion() {
        this.ubicaciones = new ArrayList<>();
    }

    public boolean agregarUbicacion(String bloque, String salon) {
        for (Ubicacion u : ubicaciones) {
            if (u.getBloqueEdificio().equalsIgnoreCase(bloque.trim())
                    && u.getNumeroSalon().equalsIgnoreCase(salon.trim())) {
                return false;
            }
        }
        ubicaciones.add(new Ubicacion(bloque.trim(), salon.trim()));
        return true;
    }

    public List<Ubicacion> obtenerTodas() {
        return ubicaciones;
    }
}