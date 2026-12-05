
package com.inova.ecommerce.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PedidoUtilsTest {

    @Test
    void deveCalcularSubtotal() {
        double[] precos = {10.0, 20.0, 30.0};
        int[] quantidades = {2, 1, 3};

        assertEquals(130.0,
                PedidoUtils.calcularSubtotal(precos, quantidades));
    }

    @Test
    void deveCalcularSubtotalComListasVazias() {
        assertEquals(0.0,
                PedidoUtils.calcularSubtotal(new double[]{}, new int[]{}));
    }

    @Test
    void deveRejeitarPrecosNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> PedidoUtils.calcularSubtotal(null, new int[]{1}));
    }

    @Test
    void deveRejeitarQuantidadesNulas() {
        assertThrows(IllegalArgumentException.class,
                () -> PedidoUtils.calcularSubtotal(new double[]{10.0}, null));
    }

    @Test
    void deveRejeitarArraysComTamanhosDiferentes() {
        assertThrows(IllegalArgumentException.class,
                () -> PedidoUtils.calcularSubtotal(
                        new double[]{10.0, 20.0}, new int[]{1}));
    }

    @Test
    void deveCalcularFretePeloPeso() {
        assertEquals(22.50,
                PedidoUtils.calcularFrete(2.2, 100.0));
    }

    @Test
    void deveAplicarFreteMinimo() {
        assertEquals(15.0,
                PedidoUtils.calcularFrete(0.5, 100.0));
    }

    @Test
    void deveOferecerFreteGratisAcimaDeTrezentosReais() {
        assertEquals(0.0,
                PedidoUtils.calcularFrete(5.0, 301.0));
    }

    @Test
    void deveCobrarFreteQuandoSubtotalForTrezentosReais() {
        assertEquals(15.0,
                PedidoUtils.calcularFrete(1.0, 300.0));
    }

    @Test
    void deveRejeitarPesoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> PedidoUtils.calcularFrete(-1.0, 100.0));
    }

    @Test
    void deveGerarNumeroDoPedidoNoFormatoCorreto() {
        String numero = PedidoUtils.gerarNumeroDoPedido();

        assertTrue(numero.matches("PED-\\d{4}-\\d{5}"));
        assertTrue(numero.startsWith("PED-" + LocalDate.now().getYear()));
    }

    @Test
    void deveFormatarLinhaDoRecibo() {
        String recibo =
                PedidoUtils.formatarLinhaDoRecibo("Produto", 12.50, 2);

        assertTrue(recibo.startsWith("Produto"));
        assertTrue(recibo.contains("R$"));
        assertTrue(recibo.endsWith("x  2"));
        assertEquals(37, recibo.length());
    }

    @Test
    void deveCalcularDescontoDeDezPorCento() {
        assertEquals(10.0, PedidoUtils.calcularDesconto(100.0));
    }

    @Test
    void deveRespeitarDescontoMaximo() {
        assertEquals(50.0, PedidoUtils.calcularDesconto(1000.0));
    }
}
