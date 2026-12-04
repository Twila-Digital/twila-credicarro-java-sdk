package twila.credicarro.proposals;

import java.util.Objects;
import java.util.UUID;
import twila.credicarro.ListRequest;
import twila.credicarro.PagedResult;
import twila.credicarro.internal.generated.proposal.ProposalIdResponseWire;
import twila.credicarro.internal.generated.proposal.ProposalV2Wire;
import twila.credicarro.internal.generated.proposal.ProposalWire;
import twila.credicarro.internal.http.ApiRequestExecutor;
import twila.credicarro.internal.http.ApiResponse;
import twila.credicarro.internal.http.JsonSupport;
import twila.credicarro.internal.http.Routes;
import twila.credicarro.internal.mapping.ProposalMapper;
import twila.credicarro.proposals.model.CreateProposalRequest;
import twila.credicarro.proposals.model.DepositAccount;
import twila.credicarro.proposals.model.ProposalDetails;
import twila.credicarro.proposals.model.ProposalDocumentUpload;
import twila.credicarro.proposals.model.ProposalSummary;
import twila.credicarro.proposals.model.SellerCompany;
import twila.credicarro.proposals.model.SellerDecision;
import twila.credicarro.proposals.model.SellerDepositAccount;
import twila.credicarro.proposals.model.SellerInfo;
import twila.credicarro.proposals.model.SellerNotificationRequest;
import twila.credicarro.proposals.model.SellerPersonType;
import twila.credicarro.proposals.model.VehicleDetails;

public final class ProposalsClientImpl implements ProposalsClient {

    private final ApiRequestExecutor executor;

    public ProposalsClientImpl(ApiRequestExecutor executor) {
        this.executor = executor;
    }

    @Override
    public UUID create(CreateProposalRequest request) {
        Objects.requireNonNull(request, "request é obrigatório.");

        ApiResponse response = executor.post(Routes.V2_PROPOSALS, JsonSupport.write(ProposalMapper.toWire(request)));
        ApiRequestExecutor.ensureSuccess(response);

        return JsonSupport.read(response, ProposalIdResponseWire.class).idProposta;
    }

    @Override
    public ProposalDetails get(UUID proposalId) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");

        ApiResponse response = executor.get(Routes.format(Routes.V2_PROPOSAL_BY_ID, proposalId));
        ApiRequestExecutor.ensureSuccess(response);

        return ProposalMapper.toPublic(JsonSupport.read(response, ProposalV2Wire.class));
    }

    @Override
    public PagedResult<ProposalSummary> list(ListRequest request) {
        ApiResponse response = executor.get(JsonSupport.pagedPath(Routes.V1_PROPOSALS, request));
        ApiRequestExecutor.ensureSuccess(response);

        return JsonSupport.readPaged(response, ProposalWire.class, ProposalMapper::toPublic);
    }

    @Override
    public void sendVehicleDetails(UUID proposalId, VehicleDetails details) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(details, "details é obrigatório.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_VEHICLE_DETAIL, proposalId),
                JsonSupport.write(ProposalMapper.toWire(details)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void sendDepositAccount(UUID proposalId, DepositAccount account) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(account, "account é obrigatório.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_DEPOSIT_ACCOUNT, proposalId),
                JsonSupport.write(ProposalMapper.toWire(account)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void uploadDocument(UUID proposalId, ProposalDocumentUpload upload) {
        uploadDocument(proposalId, upload, null);
    }

    @Override
    public void uploadDocument(UUID proposalId, ProposalDocumentUpload upload, String idempotencyKey) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(upload, "upload é obrigatório.");
        Objects.requireNonNull(upload.getParticipant(), "upload.participant é obrigatório.");
        Objects.requireNonNull(upload.getDocumentType(), "upload.documentType é obrigatório.");
        Objects.requireNonNull(upload.getFile(), "upload.file é obrigatório.");

        ApiResponse response = executor.postDocument(Routes.format(Routes.V2_PROPOSAL_DOCUMENT, proposalId),
                JsonSupport.write(ProposalMapper.toWire(upload)), idempotencyKey);
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void requestSellerNotification(UUID proposalId, SellerNotificationRequest request) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(request, "request é obrigatório.");
        requireKnownPersonType(request.getPersonType(), "request.personType");
        Objects.requireNonNull(request.getEmail(), "request.email é obrigatório.");
        Objects.requireNonNull(request.getPhoneNumber(), "request.phoneNumber é obrigatório.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_SELLER_NOTIFICATION, proposalId),
                JsonSupport.write(ProposalMapper.toWire(request)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void sendSeller(UUID proposalId, SellerInfo seller) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(seller, "seller é obrigatório.");
        requireKnownPersonType(seller.getPersonType(), "seller.personType");
        Objects.requireNonNull(seller.getName(), "seller.name é obrigatório.");
        Objects.requireNonNull(seller.getEmail(), "seller.email é obrigatório.");
        Objects.requireNonNull(seller.getPhoneNumber(), "seller.phoneNumber é obrigatório.");

        if (seller.getPersonType() == SellerPersonType.INDIVIDUAL && isBlank(seller.getCpf()))
            throw new IllegalArgumentException("seller.cpf é obrigatório para o vendedor pessoa física.");

        if (seller.getPersonType() == SellerPersonType.COMPANY && isBlank(seller.getCnpj()))
            throw new IllegalArgumentException("seller.cnpj é obrigatório para o vendedor lojista.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_SELLER, proposalId),
                JsonSupport.write(ProposalMapper.toWire(seller)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void sendSellerDecision(UUID proposalId, SellerDecision decision) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(decision, "decision é obrigatório.");

        if (decision != SellerDecision.ACCEPTED && decision != SellerDecision.REJECTED)
            throw new IllegalArgumentException("decision deve ser ACCEPTED ou REJECTED.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_SELLER_DECISION, proposalId),
                JsonSupport.write(ProposalMapper.toWire(decision)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void sendSellerDepositAccount(UUID proposalId, SellerDepositAccount account) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(account, "account é obrigatório.");
        Objects.requireNonNull(account.getAccountType(), "account.accountType é obrigatório.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_SELLER_DEPOSIT_ACCOUNT, proposalId),
                JsonSupport.write(ProposalMapper.toWire(account)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    @Override
    public void sendSellerCompany(UUID proposalId, SellerCompany company) {
        Objects.requireNonNull(proposalId, "proposalId é obrigatório.");
        Objects.requireNonNull(company, "company é obrigatório.");
        Objects.requireNonNull(company.getOpeningDate(), "company.openingDate é obrigatório.");

        ApiResponse response = executor.post(Routes.format(Routes.V2_PROPOSAL_SELLER_COMPANY, proposalId),
                JsonSupport.write(ProposalMapper.toWire(company)));
        ApiRequestExecutor.ensureSuccess(response);
    }

    private static void requireKnownPersonType(SellerPersonType personType, String name) {
        Objects.requireNonNull(personType, name + " é obrigatório.");

        if (personType == SellerPersonType.UNKNOWN)
            throw new IllegalArgumentException(name + " deve ser INDIVIDUAL ou COMPANY.");
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
