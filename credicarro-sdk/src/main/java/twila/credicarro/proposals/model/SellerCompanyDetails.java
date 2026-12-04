package twila.credicarro.proposals.model;

import lombok.Value;

/**
 * Dados da empresa do vendedor lojista na consulta e no webhook, depois da etapa DADOS_EMPRESA.
 */
@Value
public class SellerCompanyDetails {
    String legalName;
    String tradeName;
    String cnpj;
    String openingDate;
}
