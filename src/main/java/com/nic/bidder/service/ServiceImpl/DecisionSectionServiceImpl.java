package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.DecisionSectionRequest;
import com.nic.bidder.service.DTO.CoreDetails.FooterNoteRequest;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.DecisionFooterNote;
import com.nic.bidder.service.Entity.Application.DecisionSection;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.DecisionFooterNoteRepository;
import com.nic.bidder.service.Repository.Application.DecisionSectionRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.DecisionSectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DecisionSectionServiceImpl implements DecisionSectionService {

    private final DecisionSectionRepository decisionSectionRepository;
    private final DecisionFooterNoteRepository decisionFooterNoteRepository;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;

    @Override
    public ResponseEntity<ApiResponse<Object>> saveDecisionSection(DecisionSectionRequest request) {

        ApplicationCoreDetails application = applicationCoreDetailsRepository
                .findAll()
                .stream()
                .filter(app -> request.getApplicationId().equals(app.getApplicationUuid()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Application not found"));

        DecisionSection decisionSection = DecisionSection.builder()
                .applicationId(application)
                .applicationUuid(application.getApplicationUuid())
                .applicationNo(application.getApplicationNo())
                .action(request.getAction())
                .remarks(request.getRemarks())
                .addFooterNote(request.getAddFooterNote())
                .build();

        decisionSection = decisionSectionRepository.save(decisionSection);

        if (Boolean.TRUE.equals(request.getAddFooterNote())) {
            FooterNoteRequest footerNote = request.getFooterNote();

            if (footerNote == null) {
                return ApiResponse.badRequest("Footer note details are required");
            }

            DecisionFooterNote decisionFooterNote = DecisionFooterNote.builder()
                    .applicationId(application)
                    .applicationUuid(application.getApplicationUuid())
                    .applicationNo(application.getApplicationNo())
                    .enlistmentAuthorityAndAddress(footerNote.getEnlistmentAuthorityAndAddress())
                    .enlistmentNo(footerNote.getEnlistmentNo())
                    .partnerOrDirectorName(footerNote.getPartnerOrDirectorName())
                    .build();

            decisionFooterNoteRepository.save(decisionFooterNote);
        }

        return ApiResponse.created("Decision section saved successfully", decisionSection);
    }
}