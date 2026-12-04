package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corpo de POST v2/proposal/{id}/seller.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SellerRequestWire {

    @JsonProperty("tipo_pessoa")
    public String tipoPessoa;

    @JsonProperty("nome")
    public String nome;

    @JsonProperty("cpf")
    public String cpf;

    @JsonProperty("cnpj")
    public String cnpj;

    @JsonProperty("email")
    public String email;

    @JsonProperty("celular")
    public String celular;
}
