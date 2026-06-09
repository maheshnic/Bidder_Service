package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.IndicateActionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionResponse;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.IndicateAction;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.IndicateActionRepository;
import com.nic.bidder.service.Service.IndicateActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IndicateActionServiceImpl
                implements IndicateActionService {

        private final IndicateActionRepository indicateActionRepository;
        private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;

        @Override
        public IndicateActionResponse saveIndicateAction(
                        IndicateActionRequest request) {

                ApplicationCoreDetails application = applicationCoreDetailsRepository
                                .findAll()
                                .stream()
                                .filter(app -> request.getApplicationId().equals(app.getApplicationUuid()))
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException("Application not found"));

                IndicateAction entity = IndicateAction.builder()
                                .applicationId(application)
                                .applicationUuid(application.getApplicationUuid())
                                .applicationNo(application.getApplicationNo())
                                .action(request.getAction())
                                .recommendation(request.getRecommendation())
                                .remarks(request.getRemarks())
                                .inspectionReportDocument(
                                                request.getInspectionReportDocument())
                                .build();

                entity = indicateActionRepository.save(entity);

                return IndicateActionResponse.builder()
                                // .indicateActionId(entity.getIndicateActionId())
                                .applicationUuid(entity.getApplicationUuid())
                                .applicationNo(entity.getApplicationNo())
                                .message("Indicate Action saved successfully")
                                .build();
        }
}