package ma.formations.msa.tp3.controller;

import ma.formations.msa.tp3.model.Commande;
import ma.formations.msa.tp3.producer.CommandeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Répond 202 Accepted : le message est déposé, son traitement se fait après. */
@RestController
@RequestMapping("/api")
public class CommandeController {

    private final CommandeProducer producer;

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/commandes")
    public ResponseEntity<String> envoyerCommande(@RequestBody Commande commande) {
        producer.envoyerCommande(commande);
        return ResponseEntity.accepted().body("Commande envoyee : " + commande.id());
    }

    @PostMapping("/notifications")
    public ResponseEntity<String> publierNotification(@RequestParam String message) {
        producer.publierNotification(message);
        return ResponseEntity.accepted().body("Notification publiee");
    }
}
