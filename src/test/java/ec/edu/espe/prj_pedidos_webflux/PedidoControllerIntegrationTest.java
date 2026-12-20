package ec.edu.espe.prj_pedidos_webflux;

import ec.edu.espe.prj_pedidos_webflux.controller.PedidoController;
import ec.edu.espe.prj_pedidos_webflux.model.Pedido;
import ec.edu.espe.prj_pedidos_webflux.service.PedidoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertTrue;

@WebFluxTest(PedidoController.class)
@Import(PedidoService.class)
public class PedidoControllerIntegrationTest {
    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("Debería: Retornar Http 200 - pedidos aprobados")
    void http200Aprobados() {
        webTestClient.get()
                .uri("/api/pedidos/aprobados")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBodyList(Pedido.class)
                .hasSize(4)
                .consumeWith(response -> {
                    var pedidos = response.getResponseBody();
                    assertTrue(pedidos != null && pedidos.stream()
                            .allMatch(p -> p.getEstado().equals("APROBADO") && p.getTotal() >= 100));
                });
    }

    @Test
    @DisplayName("Deberíá: Retornar 404 cuando pedido no exista")
    void http404NoExiste (){
        Long idInexistente = 99L;

        webTestClient.get()
                .uri("/api/pedidos/{id}", idInexistente)
                .exchange()
                .expectStatus().isNotFound();
    }
}
