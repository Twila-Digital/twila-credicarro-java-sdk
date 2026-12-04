package twila.credicarro.proposals.model;

import lombok.Builder;
import lombok.Value;
import twila.credicarro.internal.util.Masking;

/**
 * Conta de recebimento do vendedor da intermediação, aceita na etapa CONTA_RECEBIMENTO (5) do vendedor.
 */
@Value
@Builder
public class SellerDepositAccount {
    String holderDocument;
    String bankCode;
    String branch;
    String branchDigit;
    String accountNumber;
    String accountDigit;
    DepositAccountType accountType;
    /**
     * Dados pessoais, bancários e credenciais aparecem mascarados.
     */
    @Override
    public String toString() {
        return Masking.describe("SellerDepositAccount", "holderDocument", Masking.cpf(holderDocument), "bankCode", Masking.mask(bankCode),
                "branch", Masking.mask(branch), "branchDigit", Masking.mask(branchDigit), "accountNumber", Masking.mask(accountNumber),
                "accountDigit", Masking.mask(accountDigit), "accountType", accountType);
    }
}
