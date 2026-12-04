package twila.credicarro.proposals.model;

import lombok.Builder;
import lombok.Value;
import twila.credicarro.internal.util.Masking;

/**
 * Vendedor informado na intermediação ({@code POST v2/proposal/{id}/seller}).
 */
@Value
@Builder
public class SellerInfo {
    SellerPersonType personType;
    String name;
    String cpf;
    String cnpj;
    String email;
    String phoneNumber;
    /**
     * Dados pessoais, bancários e credenciais aparecem mascarados.
     */
    @Override
    public String toString() {
        return Masking.describe("SellerInfo", "personType", personType, "name", Masking.mask(name), "cpf", Masking.cpf(cpf),
                "cnpj", cnpj, "email", Masking.mask(email), "phoneNumber", Masking.mask(phoneNumber));
    }
}
