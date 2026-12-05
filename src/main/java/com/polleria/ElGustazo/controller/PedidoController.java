package com.polleria.ElGustazo.controller;

import com.polleria.ElGustazo.dto.EstadoPedidoDTO;
import com.polleria.ElGustazo.dto.PedidoRequestDTO;
import com.polleria.ElGustazo.dto.PedidoResponseDTO;

import com.polleria.ElGustazo.repository.PedidoRepository;
import com.polleria.ElGustazo.service.PedidoService;
import com.polleria.ElGustazo.service.ReportePdfService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;
    private final ReportePdfService reportePdfService;

    public PedidoController(PedidoService pedidoService,
                            PedidoRepository pedidoRepository,
                            ReportePdfService reportePdfService) {
        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
        this.reportePdfService = reportePdfService;
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidos() {
        return ResponseEntity.ok(pedidoService.obtenerTodosLosPedidos());
    }

    @GetMapping("/por-estado")
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidosPorEstado(@RequestParam String estado) {
        return ResponseEntity.ok(pedidoService.buscarPorEstado(estado));
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> registrarPedido(@Valid @RequestBody PedidoRequestDTO requestDTO) {
        PedidoResponseDTO nuevoPedido = pedidoService.guardarPedido(requestDTO);
        return new ResponseEntity<>(nuevoPedido, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> obtenerPedidoPorId(@PathVariable Long id) {
        return pedidoService.obtenerPedidoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarBoletaPdf(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    byte[] pdfBytes = reportePdfService.generarBoletaPedido(pedido);
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pedido_" + id + ".pdf")
                            .contentType(MediaType.APPLICATION_PDF)
                            .body(pdfBytes);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> actualizarEstado(@PathVariable Long id,
                                                              @Valid @RequestBody EstadoPedidoDTO dto) {
        return pedidoService.actualizarEstado(id, dto.getEstado())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPedido(@PathVariable Long id) {
        if (pedidoService.eliminarPedido(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
