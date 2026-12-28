package ma.formations.msa.tp3.producer;

import ma.formations.msa.tp3.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class CommandeProducer {

    private static final Logger log = LoggerFactory.getLogger(CommandeProducer.class);

    private final JmsTemplate queueTemplate;
    private final JmsTemplate topicTemplate;
    private final String queue;
    private final String topic;

    public CommandeProducer(@Qualifier("queueJmsTemplate") JmsTemplate queueTemplate,
                            @Qualifier("topicJmsTemplate") JmsTemplate topicTemplate,
                            @Value("${app.queue.commandes}") String queue,
                            @Value("${app.topic.notifications}") String topic) {
        this.queueTemplate = queueTemplate;
        this.topicTemplate = topicTemplate;
        this.queue = queue;
        this.topic = topic;
    }

    public void envoyerCommande(Commande commande) {
        log.info("Envoi vers la queue {} : {}", queue, commande);
        queueTemplate.convertAndSend(queue, commande);
    }

    public void publierNotification(String texte) {
        log.info("Publication sur le topic {} : {}", topic, texte);
        topicTemplate.convertAndSend(topic, texte);
    }
}
