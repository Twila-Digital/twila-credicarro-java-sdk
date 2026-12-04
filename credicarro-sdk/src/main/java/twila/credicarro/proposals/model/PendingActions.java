package twila.credicarro.proposals.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Regra das ações pendentes do integrador, compartilhada entre {@link ProposalDetails} e o evento detalhado do webhook.
 */
public final class PendingActions {

    private PendingActions() {
    }

    /**
     * Ações por participante conforme o "próximo passo por etapa" da documentação. Com responsável
     * {@link ActionOwner#INTEGRATOR}: etapa 6 gera SEND_DOCUMENTS (documentos PENDING); 7 gera CORRECT_DOCUMENTS
     * (documentos INVALID); 8 gera SEND_VEHICLE_DETAILS; 5 gera SEND_DEPOSIT_ACCOUNT no comprador e
     * SEND_SELLER_DEPOSIT_ACCOUNT no vendedor; 3 na loja gera NOTIFY_SELLER; 14 no vendedor gera SEND_SELLER_COMPANY.
     * A etapa 13 do vendedor com responsável {@link ActionOwner#CUSTOMER} gera SEND_SELLER_DECISION, que só se aplica na
     * notificação própria (a API não expõe o modo de notificação).
     */
    public static List<PendingAction> of(ProposalParticipantState buyer, ProposalParticipantState seller, ProposalParticipantState store) {
        List<PendingAction> actions = new ArrayList<>();

        add(actions, ProposalParticipant.BUYER, buyer);
        add(actions, ProposalParticipant.SELLER, seller);
        add(actions, ProposalParticipant.STORE, store);

        return Collections.unmodifiableList(actions);
    }

    private static void add(List<PendingAction> actions, ProposalParticipant participant, ProposalParticipantState state) {
        if (state == null || state.getActiveStep() == null)
            return;

        ProposalActiveStep active = state.getActiveStep();

        if (participant == ProposalParticipant.SELLER && active.getStep() == ProposalStep.SELLER_ACCEPTANCE
                && active.getActionOwner() == ActionOwner.CUSTOMER) {
            actions.add(withoutDocuments(participant, active.getStep(), PendingActionKind.SEND_SELLER_DECISION));
            return;
        }

        if (active.getActionOwner() != ActionOwner.INTEGRATOR)
            return;

        PendingAction action = integratorAction(participant, state, active.getStep());
        if (action != null)
            actions.add(action);
    }

    private static PendingAction integratorAction(ProposalParticipant participant, ProposalParticipantState state, ProposalStep step) {
        switch (step) {
            case DOCUMENT_SUBMISSION:
                return new PendingAction(participant, step, PendingActionKind.SEND_DOCUMENTS, typesWithStatus(state, DocumentStatus.PENDING));
            case DOCUMENT_CORRECTION:
                return new PendingAction(participant, step, PendingActionKind.CORRECT_DOCUMENTS, typesWithStatus(state, DocumentStatus.INVALID));
            case VEHICLE_DETAILS:
                return withoutDocuments(participant, step, PendingActionKind.SEND_VEHICLE_DETAILS);
            case DEPOSIT_ACCOUNT:
                return withoutDocuments(participant, step, participant == ProposalParticipant.SELLER
                        ? PendingActionKind.SEND_SELLER_DEPOSIT_ACCOUNT
                        : PendingActionKind.SEND_DEPOSIT_ACCOUNT);
            case SELLER_NOTIFICATION:
                return participant == ProposalParticipant.STORE ? withoutDocuments(participant, step, PendingActionKind.NOTIFY_SELLER) : null;
            case COMPANY_DETAILS:
                return participant == ProposalParticipant.SELLER ? withoutDocuments(participant, step, PendingActionKind.SEND_SELLER_COMPANY) : null;
            default:
                return null;
        }
    }

    private static PendingAction withoutDocuments(ProposalParticipant participant, ProposalStep step, PendingActionKind kind) {
        return new PendingAction(participant, step, kind, Collections.<DocumentType>emptyList());
    }

    private static List<DocumentType> typesWithStatus(ProposalParticipantState state, DocumentStatus status) {
        List<DocumentType> types = new ArrayList<>();

        if (state.getDocuments() != null) {
            for (ProposalDocumentState document : state.getDocuments()) {
                if (document.getStatus() == status)
                    types.add(document.getType());
            }
        }

        return Collections.unmodifiableList(types);
    }
}
