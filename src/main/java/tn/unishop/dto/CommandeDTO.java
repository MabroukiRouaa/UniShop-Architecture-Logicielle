package tn.unishop.dto;

import tn.unishop.model.Commande;
import java.math.BigDecimal;

public record CommandeDTO(
        int id,
        int clientId,
        String dateCommande,
        BigDecimal montantTotal,
        String statut
) {

    public static CommandeDTO from(Commande commande) {
        return new CommandeDTO(
                commande.id(),
                commande.clientId(),
                commande.dateCommande().toString(),
                commande.montantTotal(),
                commande.statut()
        );
    }
}