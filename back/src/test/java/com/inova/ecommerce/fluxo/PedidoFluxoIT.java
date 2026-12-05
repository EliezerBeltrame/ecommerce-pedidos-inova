
package com.inova.ecommerce.fluxo;

import com.inova.ecommerce.modelo.Cliente;
import com.inova.ecommerce.modelo.Pedido;
import com.inova.ecommerce.modelo.Produto;
import com.inova.ecommerce.modelo.SituacaoDoPedido;
import com.inova.ecommerce.modelo.pagamento.ProcessadorPagamento;
import com.inova.ecommerce.excecao.EstoqueInsuficienteException;
import com.inova.ecommerce.excecao.PagamentoRecusadoException;
import com.inova.ecommerce.excecao.PedidoInvalidoException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoFluxoIT {

    @Mock
    private ProcessadorPagamento processador;

    private Cliente criarCliente() {
        return new Cliente(
            "João Silva",
            "12345678900",
            "joao@email.com",
            "11999999999",
            "Rua Central"
        );
    }

    @Test
    void deveRealizarFluxoCompletoDePedidoComPagamentoAprovado() throws Exception {
        Cliente cliente = criarCliente();

        Produto produto = new Produto(
            "P001", "Notebook",
            new BigDecimal("2500.00"), 10
        );

        Pedido pedido = new Pedido("PED001", cliente);
        pedido.adicionarItem(produto, 2);

        when(processador.processar(new BigDecimal("5000.00")))
            .thenReturn(true);
        when(processador.getComprovante()).thenReturn("COMP-001");

        assertAll(
            () -> assertTrue(pedido.pagar(processador)),
            () -> assertEquals(SituacaoDoPedido.PAGO, pedido.getSituacao()),
            () -> assertEquals("COMP-001", pedido.getComprovante()),
            () -> assertEquals(8, produto.getQuantidadeEmEstoque()),
            () -> assertEquals(
                new BigDecimal("5000.00"),
                pedido.calcularValorTotal()
            )
        );

        verify(processador).processar(new BigDecimal("5000.00"));
        verify(processador).getComprovante();
    }

    @Test
    void deveManterPedidoAbertoQuandoPagamentoForRecusado() throws Exception {
        Produto produto = new Produto(
            "P002", "Mouse",
            new BigDecimal("100.00"), 5
        );

        Pedido pedido = new Pedido("PED002", criarCliente());
        pedido.adicionarItem(produto, 2);

        when(processador.processar(new BigDecimal("200.00")))
            .thenReturn(false);

        PagamentoRecusadoException excecao = assertThrows(
            PagamentoRecusadoException.class,
            () -> pedido.pagar(processador)
        );

        assertAll(
            () -> assertEquals(
                "Pagamento não foi aprovado",
                excecao.getMotivo()
            ),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO,
                pedido.getSituacao()
            ),
            () -> assertNull(pedido.getComprovante()),
            () -> assertEquals(3, produto.getQuantidadeEmEstoque()),
            () -> assertEquals(
                new BigDecimal("200.00"),
                pedido.calcularValorTotal()
            )
        );

        verify(processador).processar(new BigDecimal("200.00"));
        verify(processador, never()).getComprovante();
    }

    @Test
    void naoDevePermitirPagamentoDePedidoSemItens() {
        Pedido pedido = new Pedido("PED003", criarCliente());

        assertAll(
            () -> assertThrows(
                PedidoInvalidoException.class,
                () -> pedido.pagar(processador)
            ),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO,
                pedido.getSituacao()
            ),
            () -> assertEquals(BigDecimal.ZERO, pedido.calcularValorTotal())
        );

        verifyNoInteractions(processador);
    }

    @Test
    void naoDeveAdicionarItemQuandoEstoqueForInsuficiente() {
        Produto produto = new Produto(
            "P003", "Teclado",
            new BigDecimal("150.00"), 2
        );

        Pedido pedido = new Pedido("PED004", criarCliente());

        EstoqueInsuficienteException excecao = assertThrows(
            EstoqueInsuficienteException.class,
            () -> pedido.adicionarItem(produto, 3)
        );

        assertAll(
            () -> assertSame(produto, excecao.getProduto()),
            () -> assertEquals(3, excecao.getQuantidadeSolicitada()),
            () -> assertEquals(2, produto.getQuantidadeEmEstoque()),
            () -> assertTrue(pedido.getItens().isEmpty()),
            () -> assertEquals(BigDecimal.ZERO, pedido.calcularValorTotal())
        );

        verifyNoInteractions(processador);
    }
}
