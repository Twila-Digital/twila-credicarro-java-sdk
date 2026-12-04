package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corpo de POST v2/proposal/{id}/seller/notification.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SellerNotificationRequestWire {

    @JsonProperty("tipo_pessoa")
    public String tipoPessoa;

    @JsonProperty("email")
    public String email;

    @JsonProperty("celular")
    public String celular;
}
