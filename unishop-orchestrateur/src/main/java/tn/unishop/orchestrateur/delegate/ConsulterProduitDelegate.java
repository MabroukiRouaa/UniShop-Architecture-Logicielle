package tn.unishop.orchestrateur.delegate;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import tn.unishop.orchestrateur.client.UniShopClient;

/** Service Task 1 : GET /api/produits/{id} puis calcul du montant. */
@Component("consulterProduitDelegate")
public class ConsulterProduitDelegate implements JavaDelegate {

    private final UniShopClient client;

    public ConsulterProduitDelegate(UniShopClient client) { this.client = client; }

    @Override
    public void execute(DelegateExecution execution) {
        long produitId = ((Number) execution.getVariable("produitId")).longValue();
        long quantite = ((Number) execution.getVariable("quantite")).longValue();

        var r = client.get("/produits/" + produitId);

        if (r.status() == 404) {
            throw new BpmnError("PRODUIT_INTROUVABLE", "Produit introuvable");
        }
        if (r.status() != 200) {
            throw new IllegalStateException("UniShop a repondu HTTP " + r.status());
        }

        double prix = r.body().get("prix").asDouble();
        execution.setVariable("produitNom", r.body().get("nom").asText());
        execution.setVariable("stock", r.body().get("stock").asLong());
        execution.setVariable("prix", prix);
        execution.setVariable("montant", Math.round(prix * quantite * 100.0) / 100.0);
    }
}
