package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Schema ProposalV2SellerCompany.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ProposalV2SellerCompanyWire {

    @JsonProperty("razao_social")
    public String razaoSocial;

    @JsonProperty("nome_fantasia")
    public String nomeFantasia;

    @JsonProperty("cnpj")
    public String cnpj;

    @JsonProperty("data_abertura")
    public String dataAbertura;
}
