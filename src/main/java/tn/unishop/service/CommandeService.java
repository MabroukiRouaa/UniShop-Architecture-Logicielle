package tn.unishop.service;

import tn.unishop.exception.BusinessException;
import tn.unishop.dao.CommandeDAO;
import tn.unishop.util.DBUtil;
import tn.unishop.model.Commande;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class CommandeService {

    private final CommandeDAO commandeDAO =
            new CommandeDAO();

    public int enregistrer(String nom,
                           String email,
                           int produitId,
                           int quantite)
            throws SQLException {

        // 1. Validation des données
        validerClient(nom, email);

        if (produitId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du produit invalide."
            );
        }

        if (quantite < 1) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro."
            );
        }

        // 2. Ouverture de la transaction
        try (Connection c = DBUtil.getConnection()) {

            c.setAutoCommit(false);

            try {

                // 3. Vérification de l'existence du produit
                var produit = commandeDAO.verrouillerProduit(
                        c, produitId
                );

                if (produit == null) {
                    throw new BusinessException(
                            404,
                            "Produit introuvable."
                    );
                }

                // 4. Vérification du stock
                if (produit.stock() < quantite) {
                    throw new BusinessException(
                            409,
                            "Stock insuffisant pour la quantité demandée."
                    );
                }

                // 5. Calcul du montant total
                BigDecimal total = produit.prix().multiply(
                        BigDecimal.valueOf(quantite)
                );

                // 6. Création du client
                int clientId = commandeDAO.creerClient(
                        c, nom.trim(), email.trim()
                );

                // 7. Création de la commande
                int commandeId = commandeDAO.creerCommande(
                        c, clientId, total
                );

                // 8. Création de la ligne
                commandeDAO.creerLigneCommande(
                        c,
                        commandeId,
                        produitId,
                        quantite,
                        produit.prix()
                );

                // 9. Mise à jour du stock
                int lignesModifiees = commandeDAO.diminuerStock(
                        c, produitId, quantite
                );

                if (lignesModifiees != 1) {
                    throw new SQLException(
                            "Impossible de mettre à jour le stock."
                    );
                }

                // 10. Validation de la transaction
                c.commit();

                return commandeId;

            } catch (SQLException | RuntimeException e) {

                // Annulation de la transaction en cas d'erreur
                try {
                    c.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    private void validerClient(String nom, String email) {

        if (nom == null || nom.isBlank()
                || email == null
                || !email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Veuillez saisir un nom et une adresse e-mail valide."
            );
        }

        if (nom.trim().length() > 120
                || email.trim().length() > 180) {

            throw new IllegalArgumentException(
                    "Les informations du client sont trop longues."
            );
        }
    }
    public List<Commande> lister() throws SQLException {
        return commandeDAO.lister();
    }

    public Optional<Commande> trouverParId(int id)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant de commande invalide."
            );
        }

        return commandeDAO.trouverParId(id);
    }
}