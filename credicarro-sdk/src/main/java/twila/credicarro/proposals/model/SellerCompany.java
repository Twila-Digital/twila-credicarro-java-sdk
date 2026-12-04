package twila.credicarro.proposals.model;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;
import twila.credicarro.internal.util.Masking;

/**
 * Dados da empresa do vendedor lojista ({@code POST v2/proposal/{id}/seller/company}), aceitos na etapa DADOS_EMPRESA (14).
 */
@Value
@Builder
public class SellerCompany {
    String legalName;
    String tradeName;
    String cnpj;
    String email;
    String phoneNumber;
    LocalDate openingDate;
    /**
     * Dados pessoais, bancários e credenciais aparecem mascarados.
     */
    @Override
    public String toString() {
        return Masking.describe("SellerCompany", "legalName", legalName, "tradeName", tradeName, "cnpj", cnpj,
                "email", Masking.mask(email), "phoneNumber", Masking.mask(phoneNumber), "openingDate", openingDate);
    }
}
