package ma.formations.msa.tp3.consumer;

import jakarta.jms.Message;
import ma.formations.msa.tp3.model.Commande;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/** Tests unitaires : ils n'ont pas besoin d'ActiveMQ. */
class CommandeConsumerTest {

    private final CommandeConsumer consumer = new CommandeConsumer();

    @Test
    void accepteUneCommandeValide() {
        Commande commande = new Commande("CMD-001", "Alice", new BigDecimal("99.90"));
        assertDoesNotThrow(() -> consumer.recevoirCommande(commande, mock(Message.class)));
    }

    @Test
    void rejetteUnMontantNegatif() {
        Commande commande = new Commande("CMD-ERR", "Bob", new BigDecimal("-5"));
        assertThrows(IllegalArgumentException.class,
                () -> consumer.recevoirCommande(commande, mock(Message.class)));
    }
}
