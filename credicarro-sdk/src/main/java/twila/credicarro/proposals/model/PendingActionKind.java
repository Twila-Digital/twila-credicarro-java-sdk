package twila.credicarro.proposals.model;

/**
 * Ação que o integrador precisa executar (ver {@link ProposalDetails#getPendingActions()}).
 */
public enum PendingActionKind {

    /**
     * Etapa {@code ENVIO_DOCUMENTOS} (6): enviar os documentos pendentes.
     */
    SEND_DOCUMENTS,

    /**
     * Etapa {@code CORRECAO_DOCUMENTOS} (7): reenviar os documentos recusados (com nova chave de idempotência).
     */
    CORRECT_DOCUMENTS,

    /**
     * Etapa {@code DADOS_VEICULO} (8): enviar os dados do veículo.
     */
    SEND_VEHICLE_DETAILS,

    /**
     * Etapa {@code CONTA_RECEBIMENTO} (5) do comprador: enviar a conta de recebimento (refinanciamento).
     */
    SEND_DEPOSIT_ACCOUNT,

    /**
     * Etapa {@code NOTIFICACAO_VENDEDOR} (3) da loja: pedir a notificação ou informar o vendedor (intermediação).
     */
    NOTIFY_SELLER,

    /**
     * Etapa {@code ACEITE_VENDEDOR} (13) do vendedor: registrar a decisão, só na notificação própria (intermediação).
     */
    SEND_SELLER_DECISION,

    /**
     * Etapa {@code CONTA_RECEBIMENTO} (5) do vendedor: enviar a conta de recebimento do vendedor (intermediação).
     */
    SEND_SELLER_DEPOSIT_ACCOUNT,

    /**
     * Etapa {@code DADOS_EMPRESA} (14) do vendedor lojista: enviar os dados da empresa (intermediação).
     */
    SEND_SELLER_COMPANY
}
