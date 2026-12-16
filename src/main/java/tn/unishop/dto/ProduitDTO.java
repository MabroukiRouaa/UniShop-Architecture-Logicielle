package tn.unishop.dto;

import tn.unishop.model.Produit;
import java.math.BigDecimal;

public record ProduitDTO(
        int id,
        String nom,
        String description,
        BigDecimal prix,
        String categorie,
        int stock
)
{

    public static ProduitDTO from(Produit produit) {
        return new ProduitDTO(
                produit.getId(),
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getCategorie(),
                produit.getStock()
        );
    }
}