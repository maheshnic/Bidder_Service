package com.nic.bidder.service.ServiceImpl;



import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIResponse;
import com.nic.bidder.service.Entity.Application.AnnexureIII;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Appliction.AnnexureIIIRepository;
import com.nic.bidder.service.Repository.Appliction.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.AnnexureIIIService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.stream.Collectors;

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

        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);
        AnnexureIII entity = mapToEntity(application, request);

        return ApiResponse.created("Annexure III saved successfully", mapToResponse(repository.save(entity)));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid) {
        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);

        List<AnnexureIIIResponse> response = repository.findByUserId(application.getUserId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ApiResponse.success(response);
    }

    @Override
    public AnnexureIIIResponse update(Long id,
                                      AnnexureIIIRequest request) {

        AnnexureIII entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setTenderedAmount(request.getTenderedAmount());
        entity.setCompletedWorkAmount(request.getCompletedWorkAmount());
        entity.setWorkDurationMonths(request.getWorkDurationMonths());
        entity.setActualCompletionTimeMonths(request.getActualCompletionTimeMonths());
        entity.setAuthorityDetails(request.getAuthorityDetails());
        entity.setArbitration(request.getArbitration());
        entity.setLitigation(request.getLitigation());
        entity.setStartDate(request.getStartDate());
        entity.setStipulatedCompletionDate(request.getStipulatedCompletionDate());
        entity.setActualCompletionDate(request.getActualCompletionDate());
        entity.setDelayReason(request.getDelayReason());

        return mapToResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private AnnexureIII mapToEntity(ApplicationCoreDetails application, AnnexureIIIRequest request) {

        return AnnexureIII.builder()
                .userId(application.getUserId())
                .userUuid(application.getUserUuid())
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

    private AnnexureIIIResponse mapToResponse(AnnexureIII entity) {

        return AnnexureIIIResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId().getId())
                .applicationUuid(entity.getApplicationUuid())
                .applicationNo(entity.getApplicationNo())
                .workName(entity.getWorkName())
                .agreementNo(entity.getAgreementNo())
                .agreementDate(entity.getAgreementDate())
                .tenderedAmount(entity.getTenderedAmount())
                .completedWorkAmount(entity.getCompletedWorkAmount())
                .workDurationMonths(entity.getWorkDurationMonths())
                .actualCompletionTimeMonths(entity.getActualCompletionTimeMonths())
                .authorityDetails(entity.getAuthorityDetails())
                .arbitration(entity.getArbitration())
                .litigation(entity.getLitigation())
                .startDate(entity.getStartDate())
                .stipulatedCompletionDate(entity.getStipulatedCompletionDate())
                .actualCompletionDate(entity.getActualCompletionDate())
                .delayReason(entity.getDelayReason())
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
