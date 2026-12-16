package tn.unishop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Commande(
        int id,
        int clientId,
        LocalDateTime dateCommande,
        BigDecimal montantTotal,
        String statut
) {
}