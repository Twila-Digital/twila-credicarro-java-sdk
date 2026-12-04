package twila.credicarro.proposals.model;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import twila.credicarro.internal.util.Masking;

/**
 * Retrato do vendedor da intermediação: o do participante, mais tipo de pessoa, decisão, link de biometria e empresa.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public final class ProposalSellerState extends ProposalParticipantState {
    private final SellerPersonType personType;
    private final String personTypeName;
    private final String cnpj;
    private final SellerDecision decision;
    private final String decisionName;
    private final OffsetDateTime decisionDate;
    private final String biometryLink;
    private final SellerCompanyDetails company;

    public ProposalSellerState(String document, BiometryStatus biometry, Integer biometryRaw, String biometryName,
                               ProposalActiveStep activeStep, List<ProposalCompletedStep> completedSteps, List<ProposalDocumentState> documents,
                               SellerPersonType personType, String personTypeName, String cnpj, SellerDecision decision, String decisionName,
                               OffsetDateTime decisionDate, String biometryLink, SellerCompanyDetails company) {
        super(document, biometry, biometryRaw, biometryName, activeStep, completedSteps, documents);
        this.personType = personType;
        this.personTypeName = personTypeName;
        this.cnpj = cnpj;
        this.decision = decision;
        this.decisionName = decisionName;
        this.decisionDate = decisionDate;
        this.biometryLink = biometryLink;
        this.company = company;
    }

    /**
     * Dados pessoais, bancários e credenciais aparecem mascarados.
     */
    @Override
    public String toString() {
        return Masking.describe("ProposalSellerState", "document", Masking.cpf(getDocument()), "biometry", getBiometry(),
                "biometryRaw", getBiometryRaw(), "biometryName", getBiometryName(), "activeStep", getActiveStep(),
                "completedSteps", getCompletedSteps(), "documents", getDocuments(), "personType", personType,
                "personTypeName", personTypeName, "cnpj", cnpj, "decision", decision, "decisionName", decisionName,
                "decisionDate", decisionDate, "biometryLink", Masking.mask(biometryLink), "company", company);
    }
}
