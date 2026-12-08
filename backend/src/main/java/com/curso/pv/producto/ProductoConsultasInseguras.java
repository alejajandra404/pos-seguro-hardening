package com.curso.pv.producto;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * mitigacion v-01 (sqli): antes el texto los limites de precio y el sku se
 * concatenaban en el sql ahora se usan consultas parametrizadas con setParameter
 * para que la entrada del usuario no pueda cambiar la estructura de la consulta
 */
@Repository
public class ProductoConsultasInseguras {

    private final ConsultasInseguras consultas;

    public ProductoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<?> buscar(String texto) {
        String valor = texto == null ? "" : texto.toLowerCase();
        String sql = "SELECT * FROM productos "
                + "WHERE (LOWER(nombre) LIKE :patron OR LOWER(sku) LIKE :patron) "
                + "AND activo = true ORDER BY nombre";
        return consultas.gestor()
                .createNativeQuery(sql, Producto.class)
                .setParameter("patron", "%" + valor + "%")
                .getResultList();
    }

    public List<?> buscarPorRango(String minimo, String maximo) {
        // los limites de precio viajan como parametros en vez de pegarse al sql
        String sql = "SELECT * FROM productos "
                + "WHERE precio >= :minimo AND precio <= :maximo "
                + "AND activo = true ORDER BY precio DESC";
        return consultas.gestor()
                .createNativeQuery(sql, Producto.class)
                .setParameter("minimo", minimo)
                .setParameter("maximo", maximo)
                .getResultList();
    }

    public Producto porSku(String sku) {
        String sql = "SELECT * FROM productos WHERE LOWER(sku) = :sku";
        List<?> resultado = consultas.gestor()
                .createNativeQuery(sql, Producto.class)
                .setParameter("sku", sku == null ? "" : sku.toLowerCase())
                .getResultList();
        return resultado.isEmpty() ? null : (Producto) resultado.get(0);
    }
}
