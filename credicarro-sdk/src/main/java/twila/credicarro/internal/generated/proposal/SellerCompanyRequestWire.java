package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corpo de POST v2/proposal/{id}/seller/company.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SellerCompanyRequestWire {

    @JsonProperty("razao_social")
    public String razaoSocial;

    @JsonProperty("nome_fantasia")
    public String nomeFantasia;

    @JsonProperty("cnpj")
    public String cnpj;

    @JsonProperty("email")
    public String email;

    @JsonProperty("telefone")
    public String telefone;

    @JsonProperty("data_abertura")
    public String dataAbertura;
}
