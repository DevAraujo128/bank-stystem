package org.example.bank.system.model;

import org.example.bank.system.exceptions.ClienteInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClienteTest {

    @Test
    void deveCriarClienteComDadosValidos() {
        Cliente cliente = new Cliente(
                1L,
                "Ana",
                "98765432109",
                "ana@exemplo.com"
        );

        assertEquals("Ana", cliente.getNome());
        assertEquals("98765432109", cliente.getCpf());
        assertEquals("ana@exemplo.com", cliente.getEmail());
    }

    @Test
    void deveRejeitarClienteComIdNulo() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(null, "Ana", "98765432109", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarIdZero() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(0L, "Ana", "98765432109", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarIdNegativo() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(-1L, "Ana", "98765432109", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarNomeNulo() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, null, "98765432109", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarNomeEmBranco() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "   ", "98765432109", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarCpfNulo() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "Ana", null, "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarCpfEmBranco() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "Ana", "   ", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarCpfComFormatoInvalido() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "Ana", "12345", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarCpfComTodosOsDigitosIguais() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "Ana", "11111111111", "ana@exemplo.com")
        );
    }

    @Test
    void deveRejeitarEmailNulo() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(
                        1L, "Ana", "98765432109", null)
        );
    }

    @Test
    void deveRejeitarEmailComFormatoInvalido() {
        assertThrows(
                ClienteInvalidoException.class,
                () -> new Cliente(1L, "Ana", "98765432109", "email-invalido")
        );
    }
}