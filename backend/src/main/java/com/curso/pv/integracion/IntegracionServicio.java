package com.curso.pv.integracion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.InetAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Service
public class IntegracionServicio {

    private static final Logger log = LoggerFactory.getLogger(IntegracionServicio.class);

    private final RestTemplate cliente = new RestTemplate();

    /**
     * mitigacion v-04 (ssrf): antes de hacer cualquier peticion validamos el destino
     * solo se permite http o https y se bloquean las direcciones internas o privadas
     * (localhost 127.0.0.1 rangos internos y metadatos de la nube)
     * de esta forma el servidor ya no puede ser forzado a consultar servicios internos
     */
    private boolean destinoPermitido(String url) {
        try {
            URI uri = URI.create(url);
            String esquema = uri.getScheme();
            if (esquema == null || !(esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"))) {
                return false;
            }
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            // resolvemos el host y bloqueamos loopback cualquier local enlace local y rangos privados
            InetAddress ip = InetAddress.getByName(host);
            if (ip.isLoopbackAddress() || ip.isAnyLocalAddress()
                    || ip.isLinkLocalAddress() || ip.isSiteLocalAddress()) {
                return false;
            }
            return true;
        } catch (Exception error) {
            return false;
        }
    }

    // respuesta estandar cuando el destino no pasa la validacion
    private Map<String, Object> destinoNoPermitido(String url) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("url", url);
        respuesta.put("estado", "BLOQUEADO");
        respuesta.put("error", "destino no permitido se bloquean direcciones internas o privadas");
        return respuesta;
    }

    public Map<String, Object> consultarUrl(String url) {
        if (!destinoPermitido(url)) {
            return destinoNoPermitido(url);
        }
        Map<String, Object> respuesta = new HashMap<>();
        log.info("consultando url externa permitida");
        try {
            String cuerpo = cliente.getForObject(url, String.class);
            respuesta.put("url", url);
            respuesta.put("estado", "OK");
            respuesta.put("contenido", cuerpo);
            respuesta.put("longitud", cuerpo != null ? cuerpo.length() : 0);
        } catch (Exception error) {
            respuesta.put("url", url);
            respuesta.put("estado", "ERROR");
            // mensaje generico para no revelar detalles internos
            respuesta.put("error", "no se pudo consultar la url");
        }
        return respuesta;
    }

    public Map<String, Object> enviarPost(String url, Map<String, Object> cuerpo) {
        if (!destinoPermitido(url)) {
            return destinoNoPermitido(url);
        }
        Map<String, Object> respuesta = new HashMap<>();
        log.info("post a url externa permitida");
        try {
            String resultado = cliente.postForObject(url, cuerpo, String.class);
            respuesta.put("url", url);
            respuesta.put("estado", "OK");
            respuesta.put("contenido", resultado);
        } catch (Exception error) {
            respuesta.put("url", url);
            respuesta.put("estado", "ERROR");
            respuesta.put("error", "no se pudo enviar la peticion");
        }
        return respuesta;
    }

    public Map<String, Object> verificarHost(String host, Integer puerto) {
        Map<String, Object> respuesta = new HashMap<>();
        String url = "http://" + host + ":" + puerto + "/";
        if (!destinoPermitido(url)) {
            return destinoNoPermitido(url);
        }
        try {
            cliente.getForObject(url, String.class);
            respuesta.put("host", host);
            respuesta.put("puerto", puerto);
            respuesta.put("abierto", true);
        } catch (Exception error) {
            respuesta.put("host", host);
            respuesta.put("puerto", puerto);
            respuesta.put("abierto", false);
            respuesta.put("error", "no se pudo verificar el host");
        }
        return respuesta;
    }
}
