package twila.credicarro.proposals;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import twila.credicarro.proposals.model.ActionOwner;
import twila.credicarro.proposals.model.DocumentStatus;
import twila.credicarro.proposals.model.DocumentType;
import twila.credicarro.proposals.model.PendingAction;
import twila.credicarro.proposals.model.PendingActionKind;
import twila.credicarro.proposals.model.ProposalActiveStep;
import twila.credicarro.proposals.model.ProposalCompletedStep;
import twila.credicarro.proposals.model.ProposalDetails;
import twila.credicarro.proposals.model.ProposalDocumentState;
import twila.credicarro.proposals.model.ProposalParticipant;
import twila.credicarro.proposals.model.ProposalParticipantState;
import twila.credicarro.proposals.model.ProposalSellerState;
import twila.credicarro.proposals.model.ProposalStatus;
import twila.credicarro.proposals.model.ProposalStep;
import twila.credicarro.proposals.model.ProposalType;
import twila.credicarro.proposals.model.SellerDecision;
import twila.credicarro.proposals.model.SellerPersonType;
import twila.credicarro.proposals.model.StepSituation;

class PendingActionsTest {

    private static ProposalActiveStep active(ProposalStep step, ActionOwner owner) {
        return new ProposalActiveStep(step, step.wireValue(), step.name(), StepSituation.AWAITING_SUBMISSION, 1, "AGUARDANDO_ENVIO",
                owner, owner.wireValue(), owner.name());
    }

    private static ProposalDocumentState document(DocumentType type, DocumentStatus status) {
        return new ProposalDocumentState(type, type.wireValue(), type.name(), status, status.wireValue(), status.name(), null);
    }

    private static ProposalParticipantState participant(ProposalActiveStep step, ProposalDocumentState... documents) {
        return new ProposalParticipantState("doc", null, null, null, step,
                Collections.<ProposalCompletedStep>emptyList(), Arrays.asList(documents));
    }

    private static ProposalSellerState seller(ProposalActiveStep step, ProposalDocumentState... documents) {
        return new ProposalSellerState("doc", null, null, null, step, Collections.<ProposalCompletedStep>emptyList(), Arrays.asList(documents),
                SellerPersonType.INDIVIDUAL, "FISICA", null, SellerDecision.INFORMED, "INFORMADO", null, null, null);
    }

    private static ProposalDetails details(ProposalParticipantState buyer, ProposalSellerState seller, ProposalParticipantState store) {
        return new ProposalDetails(null, 1L, null, ProposalStatus.APPROVED, 2, "APROVADA", ProposalType.FINANCING, null, null, null,
                buyer, seller, store, seller != null);
    }

    @Test
    void documentSubmissionListsOnlyThePendingDocuments() {
        ProposalDetails details = details(
                participant(active(ProposalStep.DOCUMENT_SUBMISSION, ActionOwner.INTEGRATOR),
                        document(DocumentType.PROOF_OF_ADDRESS, DocumentStatus.PENDING),
                        document(DocumentType.CNH, DocumentStatus.VALID),
                        document(DocumentType.PROOF_OF_INCOME, DocumentStatus.PENDING)),
                null, null);

        List<PendingAction> actions = details.getPendingActions();

        assertThat(actions).hasSize(1);
        assertThat(actions.get(0).getParticipant()).isEqualTo(ProposalParticipant.BUYER);
        assertThat(actions.get(0).getStep()).isEqualTo(ProposalStep.DOCUMENT_SUBMISSION);
        assertThat(actions.get(0).getKind()).isEqualTo(PendingActionKind.SEND_DOCUMENTS);
        assertThat(actions.get(0).getDocumentTypes()).containsExactly(DocumentType.PROOF_OF_ADDRESS, DocumentType.PROOF_OF_INCOME);
    }

    @Test
    void documentCorrectionListsOnlyTheInvalidDocuments() {
        ProposalDetails details = details(
                participant(active(ProposalStep.DOCUMENT_CORRECTION, ActionOwner.INTEGRATOR),
                        document(DocumentType.CNH, DocumentStatus.INVALID),
                        document(DocumentType.PROOF_OF_ADDRESS, DocumentStatus.VALID)),
                null, null);

        PendingAction action = details.getPendingActions().get(0);

        assertThat(action.getKind()).isEqualTo(PendingActionKind.CORRECT_DOCUMENTS);
        assertThat(action.getDocumentTypes()).containsExactly(DocumentType.CNH);
    }

    @Test
    void vehicleDetailsAndDepositAccountHaveNoDocumentTypes() {
        ProposalDetails details = details(
                participant(active(ProposalStep.DEPOSIT_ACCOUNT, ActionOwner.INTEGRATOR)),
                null,
                participant(active(ProposalStep.VEHICLE_DETAILS, ActionOwner.INTEGRATOR)));

        List<PendingAction> actions = details.getPendingActions();

        assertThat(actions).hasSize(2);
        assertThat(actions.get(0).getParticipant()).isEqualTo(ProposalParticipant.BUYER);
        assertThat(actions.get(0).getKind()).isEqualTo(PendingActionKind.SEND_DEPOSIT_ACCOUNT);
        assertThat(actions.get(0).getDocumentTypes()).isEmpty();
        assertThat(actions.get(1).getParticipant()).isEqualTo(ProposalParticipant.STORE);
        assertThat(actions.get(1).getKind()).isEqualTo(PendingActionKind.SEND_VEHICLE_DETAILS);
    }

    @Test
    void ignoresParticipantsWhoseActionOwnerIsNotTheIntegrator() {
        ProposalDetails details = details(
                participant(active(ProposalStep.DOCUMENT_SUBMISSION, ActionOwner.CUSTOMER)),
                seller(active(ProposalStep.DOCUMENT_SUBMISSION, ActionOwner.CREDICARRO)),
                participant(active(ProposalStep.DOCUMENT_SUBMISSION, ActionOwner.NONE)));

        assertThat(details.getPendingActions()).isEmpty();
    }

    @Test
    void ignoresStepsThatNeedNoIntegratorAction() {
        ProposalDetails details = details(
                participant(active(ProposalStep.SIGNATURE, ActionOwner.INTEGRATOR)),
                seller(active(ProposalStep.BIOMETRY_ANALYSIS, ActionOwner.INTEGRATOR)),
                participant(active(ProposalStep.PAYMENT, ActionOwner.INTEGRATOR)));

        assertThat(details.getPendingActions()).isEmpty();
    }

    @Test
    void toleratesMissingParticipantsAndActiveSteps() {
        assertThat(details(null, null, null).getPendingActions()).isEmpty();
        assertThat(details(participant(null), null, null).getPendingActions()).isEmpty();
    }

    @Test
    void storeInSellerNotificationMustNotifyTheSeller() {
        ProposalDetails details = details(null, null, participant(active(ProposalStep.SELLER_NOTIFICATION, ActionOwner.INTEGRATOR)));

        List<PendingAction> actions = details.getPendingActions();

        assertThat(actions).hasSize(1);
        assertThat(actions.get(0).getParticipant()).isEqualTo(ProposalParticipant.STORE);
        assertThat(actions.get(0).getStep()).isEqualTo(ProposalStep.SELLER_NOTIFICATION);
        assertThat(actions.get(0).getKind()).isEqualTo(PendingActionKind.NOTIFY_SELLER);
        assertThat(actions.get(0).getDocumentTypes()).isEmpty();
    }

    @Test
    void sellerAcceptanceOwnedByTheCustomerSuggestsTheDecision() {
        ProposalDetails details = details(null, seller(active(ProposalStep.SELLER_ACCEPTANCE, ActionOwner.CUSTOMER)), null);

        PendingAction action = details.getPendingActions().get(0);

        assertThat(action.getParticipant()).isEqualTo(ProposalParticipant.SELLER);
        assertThat(action.getStep()).isEqualTo(ProposalStep.SELLER_ACCEPTANCE);
        assertThat(action.getKind()).isEqualTo(PendingActionKind.SEND_SELLER_DECISION);
    }

    @Test
    void sellerDepositAccountAndCompanyUseTheSellerRoutes() {
        assertThat(details(null, seller(active(ProposalStep.DEPOSIT_ACCOUNT, ActionOwner.INTEGRATOR)), null).getPendingActions().get(0).getKind())
                .isEqualTo(PendingActionKind.SEND_SELLER_DEPOSIT_ACCOUNT);
        assertThat(details(null, seller(active(ProposalStep.COMPANY_DETAILS, ActionOwner.INTEGRATOR)), null).getPendingActions().get(0).getKind())
                .isEqualTo(PendingActionKind.SEND_SELLER_COMPANY);
    }

    @Test
    void sellerDocumentsAndVehicleDetailsFollowTheCommonSteps() {
        ProposalDetails documents = details(null, seller(active(ProposalStep.DOCUMENT_SUBMISSION, ActionOwner.INTEGRATOR),
                document(DocumentType.CNPJ_CARD, DocumentStatus.PENDING), document(DocumentType.ECV_REPORT, DocumentStatus.RECEIVED)), null);

        assertThat(documents.getPendingActions().get(0).getParticipant()).isEqualTo(ProposalParticipant.SELLER);
        assertThat(documents.getPendingActions().get(0).getKind()).isEqualTo(PendingActionKind.SEND_DOCUMENTS);
        assertThat(documents.getPendingActions().get(0).getDocumentTypes()).containsExactly(DocumentType.CNPJ_CARD);
        assertThat(details(null, seller(active(ProposalStep.VEHICLE_DETAILS, ActionOwner.INTEGRATOR)), null).getPendingActions().get(0).getKind())
                .isEqualTo(PendingActionKind.SEND_VEHICLE_DETAILS);
    }

    @Test
    void sellerStepsOutsideTheirParticipantAreIgnored() {
        ProposalDetails details = details(
                participant(active(ProposalStep.COMPANY_DETAILS, ActionOwner.INTEGRATOR)),
                seller(active(ProposalStep.SELLER_NOTIFICATION, ActionOwner.INTEGRATOR)),
                participant(active(ProposalStep.SELLER_ACCEPTANCE, ActionOwner.CUSTOMER)));

        assertThat(details.getPendingActions()).isEmpty();
    }

    @Test
    void sellerAcceptanceOfAClosedProposalNeedsNoDecision() {
        assertThat(details(null, seller(active(ProposalStep.SELLER_ACCEPTANCE, ActionOwner.NONE)), null).getPendingActions()).isEmpty();
        assertThat(details(null, seller(active(ProposalStep.SELLER_ACCEPTANCE, ActionOwner.CREDICARRO)), null).getPendingActions()).isEmpty();
    }
}
