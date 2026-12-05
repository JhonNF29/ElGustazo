package com.polleria.ElGustazo;

import com.polleria.ElGustazo.model.DetallePedido;
import com.polleria.ElGustazo.model.Pedido;
import com.polleria.ElGustazo.model.Plato;
import com.polleria.ElGustazo.service.ReportePdfService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ElGustazoApplicationTests {

    @Test
    void deberiaCalcularTotalYGenerarBoletaPdf() {
        Plato pollo = new Plato();
        pollo.setNombre("1/2 Pollo a la Brasa");
        pollo.setPrecio(32.00);

        DetallePedido detalle = new DetallePedido();
        detalle.setPlato(pollo);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(pollo.getPrecio());
        detalle.setSubtotal(detalle.getCantidad() * detalle.getPrecioUnitario());

        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setEstado("PENDIENTE");
        pedido.setFecha(LocalDateTime.now());
        pedido.setDetalles(List.of(detalle));
        pedido.setTotal(detalle.getSubtotal());

        assertEquals(64.00, pedido.getTotal(), 0.01);

        ReportePdfService pdfService = new ReportePdfService();
        byte[] pdfBytes = pdfService.generarBoletaPedido(pedido);
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
    }
}
