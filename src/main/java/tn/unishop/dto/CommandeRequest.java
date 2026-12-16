package tn.unishop.dto;

public record CommandeRequest(
        String nom,
        String email,
        int produitId,
        int quantite
) {
}