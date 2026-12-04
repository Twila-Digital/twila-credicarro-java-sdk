package twila.credicarro.internal.generated.proposal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Schema ProposalV2Seller.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ProposalV2SellerWire {

    @JsonProperty("cpf")
    public String cpf;

    @JsonProperty("enum_biometria")
    public Integer enumBiometria;

    @JsonProperty("biometria")
    public String biometria;

    @JsonProperty("status_ativo")
    public ProposalV2ActiveStepWire statusAtivo;

    @JsonProperty("etapas_concluidas")
    public List<ProposalV2CompletedStepWire> etapasConcluidas;

    @JsonProperty("documentos")
    public List<ProposalV2DocumentWire> documentos;

    @JsonProperty("tipo_pessoa")
    public String tipoPessoa;

    @JsonProperty("cnpj")
    public String cnpj;

    @JsonProperty("decisao")
    public String decisao;

    @JsonProperty("data_decisao")
    public OffsetDateTime dataDecisao;

    @JsonProperty("link_biometria")
    public String linkBiometria;

    @JsonProperty("empresa")
    public ProposalV2SellerCompanyWire empresa;
}
