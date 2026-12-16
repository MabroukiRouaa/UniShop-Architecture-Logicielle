package tn.unishop.rest;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.dto.ProduitDTO;
import tn.unishop.dto.ErreurDTO;
import tn.unishop.service.ProduitService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/produits/*")
public class ProduitRestServlet extends HttpServlet {

    private final ProduitService produitService =
            new ProduitService();

    private final ObjectMapper mapper =
            new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        try {

            // 1. Liste ou recherche des produits
            if (path == null || path.equals("/")) {

                String q = request.getParameter("q");

                List<ProduitDTO> produits;

                if (q == null || q.isBlank()) {

                    produits = produitService.lister()
                            .stream()
                            .map(ProduitDTO::from)
                            .toList();

                } else {

                    produits = produitService.rechercher(q)
                            .stream()
                            .map(ProduitDTO::from)
                            .toList();
                }

                response.setStatus(
                        HttpServletResponse.SC_OK
                );

                mapper.writeValue(
                        response.getWriter(), produits
                );

                return;
            }

            // 2. Consultation par identifiant
            if (!path.matches("/[0-9]+")) {
                envoyerErreur(response, 400,
                        "Bad Request",
                        "Identifiant du produit invalide.");
                return;
            }

            int id = Integer.parseInt(path.substring(1));

            if (id <= 0) {
                envoyerErreur(response, 400,
                        "Bad Request",
                        "Identifiant du produit invalide.");
                return;
            }

            var produit = produitService.trouverParId(id);

            // 3. Produit introuvable
            if (produit.isEmpty()) {

                envoyerErreur(response, 404,
                        "Not Found",
                        "Produit introuvable.");

                return;
            }

            // 4. Retourner le produit
            response.setStatus(
                    HttpServletResponse.SC_OK
            );

            mapper.writeValue(
                    response.getWriter(),
                    ProduitDTO.from(produit.get())
            );

        } catch (NumberFormatException e) {

            envoyerErreur(response, 400,
                    "Bad Request",
                    "Identifiant du produit invalide.");

        } catch (SQLException e) {

            getServletContext().log(
                    "Erreur API produits", e
            );

            envoyerErreur(response, 500,
                    "Internal Server Error",
                    "Erreur interne du serveur.");
        }
    }

    private void envoyerErreur(
            HttpServletResponse response,
            int status,
            String erreur,
            String message) throws IOException {

        response.setStatus(status);

        mapper.writeValue(
                response.getWriter(),
                new ErreurDTO(status, erreur, message)
        );
    }
}