package tn.unishop.service;

import tn.unishop.dao.ProduitDAO;
import tn.unishop.model.Produit;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProduitService {

    private final ProduitDAO produitDAO;

    public ProduitService() {
        this.produitDAO = new ProduitDAO();
    }

    public List<Produit> lister() throws SQLException {
        return produitDAO.lister();
    }

    public List<Produit> rechercher(String terme) throws SQLException {
        if (terme == null) {
            terme = "";
        }

        return produitDAO.rechercher(terme.trim());
    }

    public Optional<Produit> trouverParId(int id) throws SQLException {
        return produitDAO.trouverParId(id);
    }
}