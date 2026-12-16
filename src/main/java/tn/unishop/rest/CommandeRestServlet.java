package tn.unishop.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.unishop.dto.CommandeDTO;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.dto.CommandeResponse;
import tn.unishop.dto.ErreurDTO;
import tn.unishop.exception.BusinessException;
import tn.unishop.service.CommandeService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/commandes/*")
public class CommandeRestServlet extends HttpServlet {

    private final CommandeService commandeService =
            new CommandeService();

    private final ObjectMapper mapper =
            new ObjectMapper();

    // GET : consulter les commandes
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        try {

            // Lister toutes les commandes
            if (path == null || path.equals("/")) {

                List<CommandeDTO> commandes =
                        commandeService.lister()
                                .stream()
                                .map(CommandeDTO::from)
                                .toList();

                response.setStatus(
                        HttpServletResponse.SC_OK
                );

                mapper.writeValue(
                        response.getWriter(),
                        commandes
                );

                return;
            }

            // Vérifier le format de l'identifiant
            if (!path.matches("/[0-9]+")) {

                envoyerErreur(response, 400,
                        "Bad Request",
                        "Identifiant de commande invalide.");

                return;
            }

            int id = Integer.parseInt(path.substring(1));

            // Rechercher la commande
            var commande = commandeService.trouverParId(id);

            if (commande.isEmpty()) {

                envoyerErreur(response, 404,
                        "Not Found",
                        "Commande introuvable.");

                return;
            }

            // Retourner la commande
            response.setStatus(
                    HttpServletResponse.SC_OK
            );

            mapper.writeValue(
                    response.getWriter(),
                    CommandeDTO.from(commande.get())
            );

        } catch (IllegalArgumentException e) {

            envoyerErreur(response, 400,
                    "Bad Request",
                    "Identifiant de commande invalide.");

        } catch (SQLException e) {

            getServletContext().log(
                    "Erreur de consultation des commandes", e
            );

            envoyerErreur(response, 500,
                    "Internal Server Error",
                    "Impossible de consulter les commandes.");
        }
    }

    // POST : créer une commande
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if (path != null && !path.equals("/")) {

            response.setHeader("Allow", "GET, HEAD, OPTIONS");

            envoyerErreur(response, 405,
                    "Method Not Allowed",
                    "Utilisez POST /api/commandes.");

            return;
        }

        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.split(";")[0].trim()
                        .equalsIgnoreCase("application/json")) {

            envoyerErreur(response, 415,
                    "Unsupported Media Type",
                    "Le format application/json est obligatoire.");

            return;
        }

        try {

            CommandeRequest dto = mapper.readValue(
                    request.getInputStream(),
                    CommandeRequest.class
            );

            if (dto == null) {

                envoyerErreur(response, 400,
                        "Bad Request",
                        "Le corps de la requête est obligatoire.");

                return;
            }

            int commandeId = commandeService.enregistrer(
                    dto.nom(),
                    dto.email(),
                    dto.produitId(),
                    dto.quantite()
            );

            CommandeResponse resultat =
                    new CommandeResponse(
                            commandeId,
                            "Commande enregistrée avec succès."
                    );

            response.setStatus(
                    HttpServletResponse.SC_CREATED
            );

            response.setHeader(
                    "Location",
                    request.getContextPath()
                            + "/api/commandes/"
                            + commandeId
            );

            mapper.writeValue(
                    response.getWriter(),
                    resultat
            );

        } catch (JsonProcessingException e) {

            envoyerErreur(response, 400,
                    "Bad Request",
                    "Le contenu JSON est invalide.");

        } catch (BusinessException e) {

            String erreur = e.getStatus() == 404
                    ? "Not Found" : "Conflict";

            envoyerErreur(response,
                    e.getStatus(),
                    erreur,
                    e.getMessage());

        } catch (IllegalArgumentException e) {

            envoyerErreur(response, 400,
                    "Bad Request",
                    e.getMessage());

        } catch (SQLException e) {

            getServletContext().log(
                    "Erreur API commandes", e
            );

            envoyerErreur(response, 500,
                    "Internal Server Error",
                    "Impossible d'enregistrer la commande.");
        }
    }

    // Méthode commune de gestion des erreurs
    private void envoyerErreur(
            HttpServletResponse response,
            int status,
            String erreur,
            String message) throws IOException {

        response.setStatus(status);

        mapper.writeValue(
                response.getWriter(),
                new ErreurDTO(
                        status, erreur, message
                )
        );
    }
}