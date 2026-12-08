package com.curso.pv.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConfiguracionControlador {

    private final ConfiguracionRepositorio repositorio;
    private final ConfiguracionConsultasInseguras consultas;

    public ConfiguracionControlador(ConfiguracionRepositorio repositorio,
                                    ConfiguracionConsultasInseguras consultas) {
        this.repositorio = repositorio;
        this.consultas = consultas;
    }

    // VULNERABILIDAD: devuelve TODA la configuracion, incluidas las claves de
    // la pasarela, el secreto JWT y la contrasena del correo, todo en claro
    @GetMapping("/configuracion")
    public List<Configuracion> listar() {
        return repositorio.findAll();
    }

    // VULNERABILIDAD (SQLi): el filtro se concatena en la consulta nativa
    @GetMapping("/configuracion/categoria/{categoria}")
    public List<?> porCategoria(@PathVariable String categoria) {
        return consultas.porCategoria(categoria);
    }

    // mitigacion v-04: el diagnostico ya no expone variables de entorno
    // credenciales de la base de datos ni la configuracion secreta
    // solo devuelve informacion basica y no sensible del estado del servicio
    @GetMapping("/diagnostico")
    public Map<String, Object> diagnostico() {
        Map<String, Object> info = new HashMap<>();
        info.put("estado", "OK");
        info.put("servicio", "punto-venta-backend");
        return info;
    }

    // VULNERABILIDAD: el endpoint de salud revela la version exacta del servidor
    @GetMapping("/configuracion/variables")
    public Map<String, Object> variables(@RequestParam(defaultValue = "todos") String filtro) {
        Map<String, Object> variables = new HashMap<>();
        for (Map.Entry<String, String> entrada : System.getenv().entrySet()) {
            if ("todos".equals(filtro) || entrada.getKey().toLowerCase().contains(filtro.toLowerCase())) {
                variables.put(entrada.getKey(), entrada.getValue());
            }
        }
        return variables;
    }
}