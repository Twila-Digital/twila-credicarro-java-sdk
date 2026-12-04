package twila.credicarro.proposals.model;

import lombok.Builder;
import lombok.Value;
import twila.credicarro.internal.util.Masking;

/**
 * Pedido de notificação do vendedor pela Credicarro ({@code POST v2/proposal/{id}/seller/notification}).
 */
@Value
@Builder
public class SellerNotificationRequest {
    SellerPersonType personType;
    String email;
    String phoneNumber;
    /**
     * Dados pessoais, bancários e credenciais aparecem mascarados.
     */
    @Override
    public String toString() {
        return Masking.describe("SellerNotificationRequest", "personType", personType, "email", Masking.mask(email),
                "phoneNumber", Masking.mask(phoneNumber));
    }
}
