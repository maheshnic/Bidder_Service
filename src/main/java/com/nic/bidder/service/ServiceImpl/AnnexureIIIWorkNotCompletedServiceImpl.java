package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import com.nic.bidder.service.Repository.Appliction.AnnexureIIIWorkNotCompletedRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AnnexureIIIWorkNotCompletedServiceImpl
        implements AnnexureIIIWorkNotCompletedService {

    private final AnnexureIIIWorkNotCompletedRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String dataJson) {
        AnnexureIIIWorkNotCompletedRequest request;
        try {
            request = objectMapper.readValue(dataJson, AnnexureIIIWorkNotCompletedRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        return ApiResponse.created("Annexure III work not completed saved successfully", repository.save(mapToEntity(userId, request)));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId) {

        return ApiResponse.success(repository.findByUserId(userId));
    }

    @Override
    public AnnexureIIIWorkNotCompleted update(
            Long id,
            AnnexureIIIWorkNotCompletedRequest request) {

        AnnexureIIIWorkNotCompleted entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setStartDate(request.getStartDate());
        entity.setStipulatedCompletionDate(request.getStipulatedCompletionDate());
        entity.setReasonsForDelay(request.getReasonsForDelay());
        entity.setTenderAmount(request.getTenderAmount());
        entity.setTotalAmountPaid(request.getTotalAmountPaid());
        entity.setPercentageProgress(request.getPercentageProgress());
        entity.setAuthorityDetails(request.getAuthorityDetails());
        entity.setTargetCompletionDate(request.getTargetCompletionDate());

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private AnnexureIIIWorkNotCompleted mapToEntity(
            Long userId,
            AnnexureIIIWorkNotCompletedRequest request) {

        return AnnexureIIIWorkNotCompleted.builder()
                .userId(userId)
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
}
