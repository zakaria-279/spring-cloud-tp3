package ma.formations.msa.tp3.consumer;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import ma.formations.msa.tp3.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private static final Logger log = LoggerFactory.getLogger(CommandeConsumer.class);

    /**
     * De 1 à app.queue.concurrency consommateurs se partagent la queue, selon la charge.
     * Une exception annule la session JMS : le broker relivre le message,
     * puis le place dans ActiveMQ.DLQ quand toutes les tentatives ont échoué.
     */
    @JmsListener(destination = "${app.queue.commandes}", concurrency = "${app.queue.concurrency}")
    public void recevoirCommande(Commande commande, Message message) throws JMSException {
        int tentative = message.getIntProperty("JMSXDeliveryCount");
        log.info("[{}] Tentative {} : {}", Thread.currentThread().getName(), tentative, commande);

        if (commande.montant() == null || commande.montant().signum() < 0) {
            throw new IllegalArgumentException("Montant invalide pour la commande " + commande.id());
        }

        log.info("[{}] Commande {} traitée pour {}",
                Thread.currentThread().getName(), commande.id(), commande.client());
    }
}
