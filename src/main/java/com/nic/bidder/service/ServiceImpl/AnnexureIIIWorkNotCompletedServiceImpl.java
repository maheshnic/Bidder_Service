package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.AnnexureIIIWorkNotCompletedRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AnnexureIIIWorkNotCompletedServiceImpl
        implements AnnexureIIIWorkNotCompletedService {

    private final AnnexureIIIWorkNotCompletedRepository repository;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson) {
        AnnexureIIIWorkNotCompletedRequest request;
        try {
            request = objectMapper.readValue(dataJson, AnnexureIIIWorkNotCompletedRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);
        repository.save(mapToEntity(application, request));
        return ApiResponse.created("Annexure III work not completed saved successfully");
    }

    private AnnexureIIIWorkNotCompleted mapToEntity(
            ApplicationCoreDetails application,
            AnnexureIIIWorkNotCompletedRequest request) {

        return AnnexureIIIWorkNotCompleted.builder()
                .applicationId(application)
                // .userUuid(application.getUserUuid())
                .applicationUuid(application.getApplicationUuid())
                .applicationNo(application.getApplicationNo())
                .workName(request.getWorkName())
                .agreementNo(request.getAgreementNo())
                .agreementDate(request.getAgreementDate())
                .startDate(request.getStartDate())
                .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                .reasonsForDelay(request.getReasonsForDelay())
                .tenderAmount(request.getTenderAmount())
                .totalAmountPaid(request.getTotalAmountPaid())
                .percentageProgress(request.getPercentageProgress())
                .authorityDetails(request.getAuthorityDetails())
                .targetCompletionDate(request.getTargetCompletionDate())
                .build();
    }

    private ApplicationCoreDetails getLatestDraftApplication(Long userId, String uuid) {
        Users user = authService.getUserDetails(userId, uuid);
        return applicationCoreDetailsRepository.findLatestDraftByUser(user, uuid, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Application core details not found"));
    }
}
