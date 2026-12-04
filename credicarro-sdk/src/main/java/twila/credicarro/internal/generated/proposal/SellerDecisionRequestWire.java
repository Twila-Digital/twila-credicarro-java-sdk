package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corpo de POST v2/proposal/{id}/seller/decision.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SellerDecisionRequestWire {

    @JsonProperty("decisao")
    public String decisao;
}
