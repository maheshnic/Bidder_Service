package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIII;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;

import com.nic.bidder.service.Repository.Application.AnnexureIIIRepository;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.AnnexureIIIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AnnexureIIIServiceImpl implements AnnexureIIIService {

    private final AnnexureIIIRepository repository;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson) {
        AnnexureIIIRequest request;
        try {
            request = objectMapper.readValue(dataJson, AnnexureIIIRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Users user = authService.getUserDetails(userId, uuid);

        ApplicationCoreDetails application = getLatestDraftApplication(user, uuid, request.getApplicationId(), request.getApplicationUuid());
        AnnexureIII entity = mapToEntity(application, request);
        repository.save(entity);

        return ApiResponse.created("Annexure III saved successfully");
    }


    private AnnexureIII mapToEntity(ApplicationCoreDetails application, AnnexureIIIRequest request) {

        return AnnexureIII.builder()
                .applicationId(application)
                .applicationUuid(application.getApplicationUuid())
                .applicationNo(application.getApplicationNo())
                .workName(request.getWorkName())
                .agreementNo(request.getAgreementNo())
                .agreementDate(request.getAgreementDate())
                .tenderedAmount(request.getTenderedAmount())
                .completedWorkAmount(request.getCompletedWorkAmount())
                .workDurationMonths(request.getWorkDurationMonths())
                .actualCompletionTimeMonths(request.getActualCompletionTimeMonths())
                .authorityDetails(request.getAuthorityDetails())
                .arbitration(request.getArbitration())
                .litigation(request.getLitigation())
                .startDate(request.getStartDate())
                .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                .actualCompletionDate(request.getActualCompletionDate())
                .delayReason(request.getDelayReason())
                .build();
    }

    @Override
    public ApplicationCoreDetails getLatestDraftApplication(Users users, String uuid, Long applicationId, String applicationUuid) {
        return applicationCoreDetailsRepository.findByUserAndUuidAndApplicationUuid(users, uuid, applicationId, applicationUuid)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Application core details not found"));
    }
}
