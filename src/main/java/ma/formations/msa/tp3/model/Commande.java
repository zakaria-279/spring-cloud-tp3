package ma.formations.msa.tp3.model;

import java.math.BigDecimal;

/** Message échangé sur la queue, converti en JSON. */
public record Commande(String id, String client, BigDecimal montant) {
}
