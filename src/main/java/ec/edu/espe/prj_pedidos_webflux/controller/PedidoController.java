package ec.edu.espe.prj_pedidos_webflux.controller;

import ec.edu.espe.prj_pedidos_webflux.model.Pedido;
import ec.edu.espe.prj_pedidos_webflux.service.PedidoService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.awt.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private PedidoService service;

    public PedidoController(PedidoService service){
        this.service = service;
    }

    @GetMapping
    public Flux<Pedido> traerPedidos (){
        return service.traerPedidos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> pedidosAprobados (){
        return service.pedidosAprobados();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Pedido>> traerPedidoPorId (@PathVariable Long id){
        return service.buscarPedidoPorId(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Pedido> eventos (){
        return service.eventosPedidos();
    }
}

