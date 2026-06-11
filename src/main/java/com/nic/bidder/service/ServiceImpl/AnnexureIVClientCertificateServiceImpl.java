package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.AnnexureIVClientCertificateRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.AnnexureIVClientCertificateService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AnnexureIVClientCertificateServiceImpl
        implements AnnexureIVClientCertificateService {

    private final AnnexureIVClientCertificateRepository repository;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson) {
        AnnexureIVClientCertificateRequest request;
        try {
            request = objectMapper.readValue(dataJson, AnnexureIVClientCertificateRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid , request.getApplicationId() , request.getApplicationUuid());
        AnnexureIVClientCertificate entity =
                AnnexureIVClientCertificate.builder()
                        .applicationId(application)
                        .applicationUuid(application.getApplicationUuid())
                        .applicationNo(application.getApplicationNo())
                        .workName(request.getWorkName())
                        .agreementNo(request.getAgreementNo())
                        .agreementDate(request.getAgreementDate())
                        .agreementAmount(request.getAgreementAmount())
                        .commencementDate(request.getCommencementDate())
                        .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                        .actualCompletionDate(request.getActualCompletionDate())
                        .compensationLevied(request.getCompensationLevied())
                        .grossAmountCompletedAndPaid(request.getGrossAmountCompletedAndPaid())
                        .authorityNameAndAddress(request.getAuthorityNameAndAddress())
                        .overallGrade(request.getOverallGrade())
                        .internalElectricalInstallationIncluded(
                                request.getInternalElectricalInstallationIncluded())
                        .emServicesIncluded(
                                request.getEmServicesIncluded())
                        .build();

        return ApiResponse.created("Annexure IV client certificate saved successfully", repository.save(entity));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid, String dataJson) {
        return null;
    }


    @Override
    public AnnexureIVClientCertificate update(
            Long id,
            AnnexureIVClientCertificateRequest request) {

        AnnexureIVClientCertificate entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Record not found"));

        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setAgreementAmount(request.getAgreementAmount());
        entity.setCommencementDate(request.getCommencementDate());
        entity.setStipulatedCompletionDate(
                request.getStipulatedCompletionDate());
        entity.setActualCompletionDate(
                request.getActualCompletionDate());
        entity.setCompensationLevied(
                request.getCompensationLevied());
        entity.setGrossAmountCompletedAndPaid(
                request.getGrossAmountCompletedAndPaid());
        entity.setAuthorityNameAndAddress(
                request.getAuthorityNameAndAddress());
        entity.setOverallGrade(
                request.getOverallGrade());
        entity.setInternalElectricalInstallationIncluded(
                request.getInternalElectricalInstallationIncluded());
        entity.setEmServicesIncluded(
                request.getEmServicesIncluded());

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private ApplicationCoreDetails getLatestDraftApplication(Long userId, String uuid, Long applicationId, String applicationUuid) {
        Users user = authService.getUserDetails(userId, uuid);
        return applicationCoreDetailsRepository.findByUserAndUuidAndApplicationUuid(user, uuid , applicationId ,applicationUuid )
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Application core details not found"));
    }
}
