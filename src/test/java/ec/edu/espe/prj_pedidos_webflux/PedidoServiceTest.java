package ec.edu.espe.prj_pedidos_webflux;

import ec.edu.espe.prj_pedidos_webflux.model.Pedido;
import ec.edu.espe.prj_pedidos_webflux.service.PedidoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class PedidoServiceTest {
    private final PedidoService service = new PedidoService();

    @Test
    @DisplayName("Debería: Pedidos Aprobados con Total >= 100")
    void pedidosAprobados(){
        //Arrange
        int esperado = 4;

        //Act
        Mono<List<Pedido>> resultado = service.pedidosAprobados().collectList();

        //Assert
        StepVerifier.create(resultado)
                .assertNext(lista -> {
                    assertEquals(esperado, lista.size());
                    assertTrue(lista.stream().allMatch(
                            p-> p.getEstado()
                                    .equals("APROBADO")&& p.getTotal() >= 100));
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debería: Excluir pedidos pendientes")
    void pedidosPendientes(){
        //Arrange
        Long idPendiente = 2L;

        //Act
        Flux<Pedido> resultado = service.pedidosAprobados();

        //Assert
        StepVerifier.create(resultado.collectList())
                .assertNext(lista -> {
                    boolean contienePendiente = lista.stream()
                            .anyMatch( p -> p.getId().equals(idPendiente));
                    assertFalse(contienePendiente);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debería: Ordenar y Eliminar nombres duplicados")
    void nombresDuplicados(){
        //Arrange
        List<String> esperado = List.of("CARLOS M.", "JULIO J.", "MARCO M.");

        //Act
        List<String> actual = service.clientesAprobadosOrdenados();

        //Assert
        assertEquals(esperado,actual);
    }

    @Test
    @DisplayName("Debería: Retornar vacío cuando el ID no exista")
    void idNoExiste(){
        //Arrage
        Long idInexistente = 99L;

        //Act
        Mono<Pedido> resultado = service.buscarPedidoPorId(idInexistente);

        //Assert
        StepVerifier.create(resultado)
                .verifyComplete();
    }
}
