package ec.edu.espe.prj_pedidos_webflux.service;

import ec.edu.espe.prj_pedidos_webflux.model.Pedido;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Service
public class PedidoService {
    private final List<Pedido> pedidos = new ArrayList<>(
            List.of(
                    new Pedido(1L, "Carlos M.", 120.00, "APROBADO"),
                    new Pedido(2L, "Rosa Y.", 110.00, "PENDIENTE"),
                    new Pedido(3L, "Carlos M.", 150.00, "APROBADO"), // Cliente repetido y aprobado
                    new Pedido(4L, "Marco M.", 240.00, "APROBADO"),
                    new Pedido(5L, "Mary G.", 100.00, "PENDIENTE"),   // Total exacto == 100
                    new Pedido(6L, "Nestor N.", 50.00, "PENDIENTE"),  // Total < 100
                    new Pedido(7L, "Julio J.", 130.00, "APROBADO")
            )
    );

    private final Predicate<Pedido> aprobados = pedido -> pedido.getEstado().equals("APROBADO") && pedido.getTotal() >= 100;

    private final Function<Pedido,String> mayusculas = pedido -> pedido.getCliente().toUpperCase();

    private final Consumer<String> resumen = cliente -> System.out.println("Resumen: Cliente aprobado: "+cliente);

    private final Supplier<String> estado = () -> "PROCESANDO";


    public List<String> clientesAprobadosOrdenados (){
        return pedidos.stream()
                .filter(aprobados)
                .map(mayusculas)
                .distinct()
                .sorted()
                .toList();
    }

    // Uso de Consumer y Supplier
    public void imprimirResumenAprobados() {
        System.out.println("Estado del proceso: " + estado.get());
        clientesAprobadosOrdenados().forEach(resumen);
}
    public Mono<Pedido> buscarPedidoPorId (Long id){
        return Mono.justOrEmpty(
                pedidos.stream()
                        .filter(pedido -> pedido.getId().equals(id))
                        .findFirst()
        );
    }

    public Flux<Pedido> traerPedidos(){
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> pedidosAprobados (){
        return Flux.fromIterable(pedidos)
                .filter(aprobados);
    }

    public Flux<Pedido> eventosPedidos (){
        return Flux.fromIterable(pedidos)
                .take(5)
                .delayElements(Duration.ofSeconds(1));
    }
}

