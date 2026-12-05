package com.polleria.ElGustazo.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.polleria.ElGustazo.model.DetallePedido;
import com.polleria.ElGustazo.model.Pedido;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service 
public class ReportePdfService {
    private static  final Logger logger = LoggerFactory.getLogger(ReportePdfService.class);

    public byte [] generarBoletaPedido(Pedido pedido){
        logger.info("Generando reporte PDF para el pedido ID: {}", pedido.getId());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 11);

            document.add(new Paragraph("POLLERIA EL GUSTAZO - COMPROBANTE DE PEDIDO", fontTitulo));
            document.add(new Paragraph("Pedido N°: " + pedido.getId(), fontNormal));
            document.add(new Paragraph("Estado: " + StringUtils.upperCase(pedido.getEstado()), fontNormal));
            document.add(new Paragraph("Fecha: " + pedido.getFecha(), fontNormal));
            document.add(Chunk.NEWLINE);

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.addCell("Plato");
            tabla.addCell("Cant.");
            tabla.addCell("P. Unit (S/)");
            tabla.addCell("Subtotal (S/)");

            for (DetallePedido det :  pedido.getDetalles()){
                tabla.addCell(det.getPlato().getNombre());
                tabla.addCell(String.valueOf(det.getPrecioUnitario()));
                tabla.addCell(String.format("%.2f", det.getPrecioUnitario()));
                tabla.addCell(String.format("%.2f", det.getSubtotal()));

            }

            document.add(tabla);
            document.add(Chunk.NEWLINE);
            document.add(new Paragraph("TOTAL A PAGAR: S/ " + String.format("%,2f",pedido.getTotal()),fontTitulo));
            document.close();

        } catch (Exception e) {
            logger.error("Error al generar  PDF: {}", e.getMessage());
        }
        return out.toByteArray();

    }
}
