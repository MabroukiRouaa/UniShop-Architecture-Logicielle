package tn.unishop.dao;

import tn.unishop.model.Commande;
import tn.unishop.util.DBUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
public class CommandeDAO {

    public record ProduitVerrouille(
            BigDecimal prix,
            int stock
    ) {
    }

    // 1. Récupérer et verrouiller le produit
    public ProduitVerrouille verrouillerProduit(
            Connection c, int produitId)
            throws SQLException {

        String sql = """
                SELECT prix, stock FROM produit
                WHERE id = ? FOR UPDATE
                """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, produitId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new ProduitVerrouille(
                        rs.getBigDecimal("prix"),
                        rs.getInt("stock")
                );
            }
        }
    }

    // 2. Enregistrer le client
    public int creerClient(Connection c,
                           String nom, String email)
            throws SQLException {

        String sql = """
                INSERT INTO client(nom, email)
                VALUES (?, ?)
                """;

        try (PreparedStatement ps = c.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nom);
            ps.setString(2, email);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "ID client non généré."
                    );
                }

                return keys.getInt(1);
            }
        }
    }

    // 3. Enregistrer la commande
    public int creerCommande(Connection c,
                             int clientId,
                             BigDecimal total)
            throws SQLException {

        String sql = """
                INSERT INTO commande(client_id, montant_total)
                VALUES (?, ?)
                """;

        try (PreparedStatement ps = c.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, clientId);
            ps.setBigDecimal(2, total);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException(
                            "ID commande non généré."
                    );
                }

                return keys.getInt(1);
            }
        }
    }

    // 4. Enregistrer la ligne de commande
    public void creerLigneCommande(
            Connection c,
            int commandeId,
            int produitId,
            int quantite,
            BigDecimal prix)
            throws SQLException {

        String sql = """
                INSERT INTO lignecommande
                (commande_id, produit_id, quantite, prix_unitaire)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, commandeId);
            ps.setInt(2, produitId);
            ps.setInt(3, quantite);
            ps.setBigDecimal(4, prix);

            ps.executeUpdate();
        }
    }

    // 5. Mettre à jour le stock
    public int diminuerStock(Connection c,
                             int produitId,
                             int quantite)
            throws SQLException {

        String sql = """
                UPDATE produit
                SET stock = stock - ?
                WHERE id = ? AND stock >= ?
                """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setInt(2, produitId);
            ps.setInt(3, quantite);

            return ps.executeUpdate();
        }
    }

    // 6. Lister toutes les commandes
    public List<Commande> lister()
            throws SQLException {

        List<Commande> commandes = new ArrayList<>();

        String sql = """
                SELECT id, client_id, date_commande,
                       montant_total, statut
                FROM commande
                ORDER BY id DESC
                """;

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                commandes.add(convertirCommande(rs));
            }
        }

        return commandes;
    }

    // 7. Rechercher une commande par identifiant
    public Optional<Commande> trouverParId(int id)
            throws SQLException {

        String sql = """
                SELECT id, client_id, date_commande,
                       montant_total, statut
                FROM commande
                WHERE id = ?
                """;

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(
                            convertirCommande(rs)
                    );
                }

                return Optional.empty();
            }
        }
    }

    // 8. Convertir un résultat SQL en objet Commande
    private Commande convertirCommande(ResultSet rs)
            throws SQLException {

        return new Commande(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getObject("date_commande", LocalDateTime.class),
                rs.getBigDecimal("montant_total"),
                rs.getString("statut")
        );
    }
}