package manedelivery.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TextoTest {
    @Test
    void dinheiro() {
        assertEquals("R$ 1.234,50", Texto.dinheiro(new BigDecimal("1234.5")));
        for (String certo : new String[]{"8,5", "8.50", "R$ 8,50", " 8,50 "})
            assertEquals(Optional.of(new BigDecimal("8.50")), Texto.lerDinheiro(certo), certo);
        assertEquals(Optional.of(new BigDecimal("1234.56")), Texto.lerDinheiro("1.234,56"));
        for (String errado : new String[]{"", "0", "0,00", "-3", "abc", "1,234", "1,2,3", "8,"})
            assertEquals(Optional.empty(), Texto.lerDinheiro(errado), errado);
    }

    @Test
    void mascaras() {
        assertEquals("", Texto.fone(""));
        assertEquals("(18", Texto.fone("18"));
        assertEquals("(18) 9", Texto.fone("189"));
        assertEquals("(18) 3222-1234", Texto.fone("1832221234"));
        assertEquals("(18) 90000-1234", Texto.fone("(18) 9000-01234"));
        assertEquals("(18) 90000-1234", Texto.fone("18900001234555"));
        assertEquals("19010", Texto.cep("19010-"));
        assertEquals("19010-0", Texto.cep("190100"));
        assertEquals("19010-000", Texto.cep("19010-0009"));
    }

    @Test
    void procura() {
        assertTrue(Texto.contem("Guaraná lata Bela Vista", "guarana vista"));
        assertTrue(Texto.contem("Qualquer", "  "));
        assertFalse(Texto.contem("Guaraná lata", "guarana garrafa"));
    }

    @Test
    void respostaDoViaCep() {
        assertEquals(Optional.of("Rua A, Centro, Prudente/SP"),
                ViaCep.ler("{\"logradouro\":\"Rua A\",\"bairro\":\"Centro\",\"localidade\":\"Prudente\",\"uf\":\"SP\"}"));
        assertEquals(Optional.of("Prudente/SP"), ViaCep.ler("{\"logradouro\":\"\",\"bairro\":\"\",\"localidade\":\"Prudente\",\"uf\":\"SP\"}"));
        assertEquals(Optional.empty(), ViaCep.ler("{\"erro\":\"true\"}"));
    }
}
