package model.persistence;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import model.Docente;
import model.Estudiante;
import model.FuncionarioAudiovisuales;
import model.FuncionarioSolicitante;
import model.Prestamo;
import model.Recurso;
import model.Usuario;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class PersistenciaPrestamo {

    private static final String CAMPO_TIPO_CLASE = "_tipoClase";

    // Instancia base sin adaptadores polimórficos para evitar recursión infinita al serializar
    private static final Gson GSON_BASE = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                    LocalDateTime.parse(json.getAsString()))
            .create();

    private static <T> JsonSerializer<T> serializadorPolimorfico() {
        return (src, typeOfSrc, context) -> {
            if (src == null) {
                return JsonNull.INSTANCE;
            }
            JsonElement elemento = GSON_BASE.toJsonTree(src, src.getClass());
            if (elemento.isJsonObject()) {
                JsonObject obj = elemento.getAsJsonObject();
                obj.addProperty(CAMPO_TIPO_CLASE, src.getClass().getName());
                return obj;
            }
            return elemento;
        };
    }

    private static <T> JsonDeserializer<T> deserializadorPolimorfico(Class<T> claseBase, Class<? extends T> subclaseRespaldo) {
        return (json, typeOfT, context) -> {
            if (json == null || json.isJsonNull()) {
                return null;
            }
            JsonObject obj = json.getAsJsonObject();
            JsonElement tipoElem = obj.get(CAMPO_TIPO_CLASE);

            if (tipoElem != null && !tipoElem.isJsonNull()) {
                String nombreClase = tipoElem.getAsString();
                try {
                    Class<?> clazz = Class.forName(nombreClase);
                    if (!claseBase.isAssignableFrom(clazz)) {
                        throw new JsonParseException("La clase " + nombreClase + " no es compatible con " + claseBase.getName());
                    }
                    return claseBase.cast(GSON_BASE.fromJson(obj, clazz));
                } catch (ClassNotFoundException e) {
                    throw new JsonParseException("No se encontró la clase: " + nombreClase, e);
                }
            }

            if (claseBase == Usuario.class) {
                Class<?> inferida = inferirSubclaseUsuario(obj);
                if (inferida != null && claseBase.isAssignableFrom(inferida)) {
                    return claseBase.cast(GSON_BASE.fromJson(obj, inferida));
                }
            }

            if (subclaseRespaldo != null) {
                return claseBase.cast(GSON_BASE.fromJson(obj, subclaseRespaldo));
            }

            throw new JsonParseException(
                    "No se puede instanciar la clase abstracta " + claseBase.getName()
                            + " porque falta '" + CAMPO_TIPO_CLASE + "' en el JSON."
            );
        };
    }

    private static Class<?> inferirSubclaseUsuario(JsonObject obj) {
        if (obj.has("contrasena") || obj.has("password")) {
            return FuncionarioAudiovisuales.class;
        }
        if (obj.has("codigoEstudiantil") || obj.has("programaAcademico") || obj.has("programa")) {
            return Estudiante.class;
        }
        if (obj.has("codigoDocente") || obj.has("departamento")) {
            return Docente.class;
        }
        if (obj.has("codigoFuncionario") || obj.has("dependencia")) {
            return FuncionarioSolicitante.class;
        }
        return Estudiante.class;
    }

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                    LocalDateTime.parse(json.getAsString()))
            .registerTypeAdapter(Usuario.class, serializadorPolimorfico())
            .registerTypeAdapter(Usuario.class, deserializadorPolimorfico(Usuario.class, Estudiante.class))
            .registerTypeAdapter(Recurso.class, serializadorPolimorfico())
            .registerTypeAdapter(Recurso.class, deserializadorPolimorfico(Recurso.class, null))
            .setPrettyPrinting()
            .create();

    private final String ruta = "datos/prestamos.json";

    public ArrayList<Prestamo> leer() {
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        Type tipoLista = new TypeToken<ArrayList<Prestamo>>() {}.getType();

        try (FileReader lector = new FileReader(archivo)) {
            ArrayList<Prestamo> lista = gson.fromJson(lector, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void escribir(ArrayList<Prestamo> prestamos) {
        File archivo = new File(ruta);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        try (FileWriter escritor = new FileWriter(archivo)) {
            gson.toJson(prestamos != null ? prestamos : new ArrayList<>(), escritor);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}