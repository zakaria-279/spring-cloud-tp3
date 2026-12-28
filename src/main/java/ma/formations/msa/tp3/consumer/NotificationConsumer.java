package ma.formations.msa.tp3.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/** Deux abonnés indépendants : chacun reçoit sa copie de chaque notification. */
@Component
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneEmail(String texte) {
        log.info("[Email] Notification reçue : {}", texte);
    }

    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneSms(String texte) {
        log.info("[SMS] Notification reçue : {}", texte);
    }
}
