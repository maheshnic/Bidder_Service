package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.IndicateActionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionResponse;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.IndicateAction;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.IndicateActionRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.IndicateActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class IndicateActionServiceImpl
                implements IndicateActionService {

        private final IndicateActionRepository indicateActionRepository;
        private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
        private final AuthService authService;
        private final ObjectMapper objectMapper;

        @Override
        public ResponseEntity<ApiResponse<Object>> saveIndicateAction(
                        Long userId,
                        String uuid,
                        String dataJson) {

                IndicateActionRequest request;
                try {
                        request = objectMapper.readValue(dataJson, IndicateActionRequest.class);
                } catch (Exception ex) {
                        return ApiResponse.badRequest("Invalid JSON data", null);
                }

                ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid , request.getApplicationId() , request.getApplicationUuid());

                IndicateAction entity = IndicateAction.builder()
                                .applicationId(application)
                                .applicationUuid(application.getApplicationUuid())
                                .applicationNo(application.getApplicationNo())
                                .action(request.getAction())
                                .recommendation(request.getRecommendation())
                                .remarks(request.getRemarks())
                                .inspectionReportDocument(request.getInspectionReportDocument())
                                .build();

                entity = indicateActionRepository.save(entity);

                IndicateActionResponse response = IndicateActionResponse.builder()
                                .applicationUuid(entity.getApplicationUuid())
                                .applicationNo(entity.getApplicationNo())
                                .message("Indicate Action saved successfully")
                                .build();

                return ApiResponse.created("Indicate Action saved successfully", response);
        }

        private ApplicationCoreDetails getLatestDraftApplication(Long userId, String uuid, Long applicationId , String applicationUuid) {
                Users user = authService.getUserDetails(userId, uuid);
                return applicationCoreDetailsRepository.findByUserIdAndUsersUuidAndIdAndApplicationUuid(user, uuid, applicationId , applicationUuid )
                                .stream()
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException("Application core details not found"));
        }
}
