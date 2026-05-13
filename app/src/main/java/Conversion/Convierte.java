package Conversion;

import com.google.gson.Gson;
import DTO.DatosDTO;

public class Convierte {
    private Gson gson = new Gson();

    public DatosDTO JsonToObj(String json){
        return gson.fromJson(json, DatosDTO.class);
    }

    public String ObjToJson(DatosDTO datosDTO){
        return gson.toJson(datosDTO);
    }
}