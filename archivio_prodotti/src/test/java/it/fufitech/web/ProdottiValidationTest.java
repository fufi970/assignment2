package it.fufitech.web;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProdottiValidationTest {
    @Test
    void accettaSoloObjectIdValidi() {
        assertTrue(ObjectId.isValid("507f1f77bcf86cd799439011"));
        assertFalse(ObjectId.isValid("id-non-valido"));
        assertFalse(ObjectId.isValid(""));
    }

    @Test
    void validaIlPrezzo() {
        assertEquals(12.50, Double.parseDouble("12,50".replace(',', '.')));
        assertThrows(NumberFormatException.class, () -> Double.parseDouble("non-numerico"));
    }
}
