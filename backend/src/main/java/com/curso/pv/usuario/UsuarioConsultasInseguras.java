package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * mitigacion v-01 (sqli): antes el username y el texto de busqueda se pegaban
 * directo al sql por concatenacion ahora las consultas usan parametros vinculados
 * con createNativeQuery y setParameter de esta forma el valor viaja como dato y no
 * como parte del sql por lo que ya no se puede inyectar un union
 */
@Repository
public class UsuarioConsultasInseguras {

    private final ConsultasInseguras consultas;

    public UsuarioConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public Usuario porUsername(String username) {
        // consulta parametrizada para la autenticacion
        String sql = "SELECT * FROM usuarios WHERE username = :username";
        List<?> resultado = consultas.gestor()
                .createNativeQuery(sql, Usuario.class)
                .setParameter("username", username)
                .getResultList();
        return resultado.isEmpty() ? null : (Usuario) resultado.get(0);
    }

    public List<?> buscar(String texto) {
        // los comodines del like se agregan al valor del parametro no al sql
        // asi el usuario no puede cerrar la comilla ni agregar un union
        String valor = texto == null ? "" : texto.toLowerCase();
        String sql = "SELECT * FROM usuarios "
                + "WHERE (LOWER(nombre) LIKE :patron OR LOWER(username) LIKE :patron) "
                + "ORDER BY nombre";
        return consultas.gestor()
                .createNativeQuery(sql, Usuario.class)
                .setParameter("patron", "%" + valor + "%")
                .getResultList();
    }

    public List<?> porRol(String rol) {
        String sql = "SELECT * FROM usuarios WHERE rol = :rol AND activo = true ORDER BY nombre";
        return consultas.gestor()
                .createNativeQuery(sql, Usuario.class)
                .setParameter("rol", rol)
                .getResultList();
    }
}
