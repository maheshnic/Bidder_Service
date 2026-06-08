package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.PwdGeneralDeclarations;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Appliction.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Appliction.PwdGeneralDeclarationsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PwdGeneralDeclarationsServiceImpl
                implements PwdGeneralDeclarationsService {

        private final PwdGeneralDeclarationsRepository repository;
        private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
        private final AuthService authService;
        private final ObjectMapper objectMapper;

        @Override
        public ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson) {
                PwdGeneralDeclarationsRequest request;
                try {
                        request = objectMapper.readValue(dataJson, PwdGeneralDeclarationsRequest.class);
                } catch (Exception ex) {
                        return ApiResponse.badRequest("Invalid JSON data", null);
                }

                ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);
                PwdGeneralDeclarations entity = PwdGeneralDeclarations.builder()
                                .applicationId(application)
                                .applicationUuid(application.getApplicationUuid())
                                .applicationNo(application.getApplicationNo())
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
        public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid) {
                ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);

                PwdGeneralDeclarations entity = repository.findByApplicationId_Id(application.getId())
                                .orElseThrow(() -> new RuntimeException("Data not found"));

                return ApiResponse.success(map(entity));
        }

        @Override
        public PwdGeneralDeclarationsResponse update(
                        Long id,
                        PwdGeneralDeclarationsRequest request) {

                PwdGeneralDeclarations entity = repository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Data not found"));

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
                                .applicationId(entity.getApplicationUuid())
                                .alreadyEnlistedWithPwd(entity.getAlreadyEnlistedWithPwd())
                                .nearRelativeWorkingInPwd(entity.getNearRelativeWorkingInPwd())
                                .totalTechnicalStaff(entity.getTotalTechnicalStaff())
                                .graduateEngineers(entity.getGraduateEngineers())
                                .diplomaEngineers(entity.getDiplomaEngineers())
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
