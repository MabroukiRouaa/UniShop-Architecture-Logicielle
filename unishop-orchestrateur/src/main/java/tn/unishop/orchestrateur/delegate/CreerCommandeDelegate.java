package tn.unishop.orchestrateur.delegate;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import tn.unishop.orchestrateur.client.UniShopClient;

import java.util.LinkedHashMap;
import java.util.Map;

/** Service Task 2 : POST /api/commandes (la transaction reste dans UniShop). */
@Component("creerCommandeDelegate")
public class CreerCommandeDelegate implements JavaDelegate {

    private final UniShopClient client;

    public CreerCommandeDelegate(UniShopClient client) { this.client = client; }

    @Override
    public void execute(DelegateExecution execution) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("nom", execution.getVariable("nom"));
        corps.put("email", execution.getVariable("email"));
        corps.put("produitId", ((Number) execution.getVariable("produitId")).intValue());
        corps.put("quantite", ((Number) execution.getVariable("quantite")).intValue());

        var r = client.post("/commandes", corps);

        if (r.status() == 409) {
            // un autre client a pris le stock entre la consultation et la creation
            throw new BpmnError("STOCK_CONFLIT", "Stock insuffisant");
        }
        if (r.status() != 201) {
            String msg = r.body() != null && r.body().has("message") ? r.body().get("message").asText() : "";
            throw new IllegalStateException("UniShop a repondu HTTP " + r.status() + " : " + msg);
        }
        execution.setVariable("commandeId", r.body().get("commandeId").asLong());
    }
}
