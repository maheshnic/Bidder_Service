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

                Users user = authService.getUserDetails(userId, uuid);

                ApplicationCoreDetails application = getLatestDraftApplication(
                                user,
                                uuid,
                                request.getApplicationId(),
                                request.getApplicationUuid());
                AnnexureIVClientCertificate entity = AnnexureIVClientCertificate.builder()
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

                return ApiResponse.created("Annexure IV client certificate saved successfully",
                                repository.save(entity));
        }

        @Override
        public ResponseEntity<ApiResponse<Object>> getByUserId(
                        Long userId,
                        String uuid,
                        String dataJson) {

                return ApiResponse.success("Annexure IV client certificate fetched successfully", null);
        }

        @Override
        public ApplicationCoreDetails getLatestDraftApplication(
                        Users users,
                        String uuid,
                        Long applicationId,
                        String applicationUuid) {

                return applicationCoreDetailsRepository
                                .findByUserAndUuidAndApplicationUuid(
                                                users,
                                                uuid,
                                                applicationId,
                                                applicationUuid)
                                .orElseThrow(() -> new RuntimeException("Application core details not found"));
        }
}
