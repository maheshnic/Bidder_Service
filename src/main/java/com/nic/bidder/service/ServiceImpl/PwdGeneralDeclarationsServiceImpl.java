package com.nic.bidder.service.ServiceImpl;



import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;
import com.nic.bidder.service.Entity.Application.PwdGeneralDeclarations;
import com.nic.bidder.service.Repository.Appliction.PwdGeneralDeclarationsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PwdGeneralDeclarationsServiceImpl
        implements PwdGeneralDeclarationsService {

    private final PwdGeneralDeclarationsRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String dataJson) {
        PwdGeneralDeclarationsRequest request;
        try {
            request = objectMapper.readValue(dataJson, PwdGeneralDeclarationsRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        PwdGeneralDeclarations entity =
                PwdGeneralDeclarations.builder()
                        .userId(userId)
                        .alreadyEnlistedWithPwd(request.getAlreadyEnlistedWithPwd())
                        .nearRelativeWorkingInPwd(request.getNearRelativeWorkingInPwd())
                        .totalTechnicalStaff(request.getTotalTechnicalStaff())
                        .graduateEngineers(request.getGraduateEngineers())
                        .diplomaEngineers(request.getDiplomaEngineers())
                        .build();

        entity = repository.save(entity);

        return ApiResponse.created("PWD general declarations saved successfully", map(entity));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId) {

        PwdGeneralDeclarations entity =
                repository.findByUserId(userId)
                        .orElseThrow(() ->
                                new RuntimeException("Data not found"));

        return ApiResponse.success(map(entity));
    }

    @Override
    public PwdGeneralDeclarationsResponse update(
            Long id,
            PwdGeneralDeclarationsRequest request) {

        PwdGeneralDeclarations entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Data not found"));

        entity.setAlreadyEnlistedWithPwd(
                request.getAlreadyEnlistedWithPwd());

        entity.setNearRelativeWorkingInPwd(
                request.getNearRelativeWorkingInPwd());

        entity.setTotalTechnicalStaff(
                request.getTotalTechnicalStaff());

        entity.setGraduateEngineers(
                request.getGraduateEngineers());

        entity.setDiplomaEngineers(
                request.getDiplomaEngineers());

        repository.save(entity);

        return map(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private PwdGeneralDeclarationsResponse map(
            PwdGeneralDeclarations entity) {

        return PwdGeneralDeclarationsResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .alreadyEnlistedWithPwd(entity.getAlreadyEnlistedWithPwd())
                .nearRelativeWorkingInPwd(entity.getNearRelativeWorkingInPwd())
                .totalTechnicalStaff(entity.getTotalTechnicalStaff())
                .graduateEngineers(entity.getGraduateEngineers())
                .diplomaEngineers(entity.getDiplomaEngineers())
                .build();
    }
}
