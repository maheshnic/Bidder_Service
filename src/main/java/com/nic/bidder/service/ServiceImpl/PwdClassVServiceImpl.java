package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.*;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.PwdBackgroundDeclaration;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Application.PwdBackgroundDeclarationRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.PwdClassVService;

import com.nic.bidder.service.Entity.Application.PartnerDirectorDetails;
import com.nic.bidder.service.Entity.Application.PwdBankerCertificate;
import com.nic.bidder.service.Repository.Application.PartnerDirectorRepository;
import com.nic.bidder.service.Repository.Application.BankerCertificateRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PwdClassVServiceImpl
        implements PwdClassVService {

    private final ObjectMapper objectMapper;
    private final AuthService authService;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final PwdBackgroundDeclarationRepository pwdBackgroundDeclarationRepository;
    private final PartnerDirectorRepository partnerDirectorRepository;
    private final BankerCertificateRepository bankerCertificateRepository;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> savePartnerDirector(Long userId, String uuid, String dataJson) {
        PartnerDirectorDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, PartnerDirectorDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(
                userId,
                uuid,
                dto.getApplicationId(),
                dto.getApplicationUuid());

        PartnerDirectorDetails entity = PartnerDirectorDetails.builder()
                .applicationId(application)
                .userUuid(uuid)
                .applicationUuid(application.getApplicationUuid())
                .applicationNo(application.getApplicationNo())
                .partnerDirectorName(dto.getPartnerDirectorName())
                .build();

        entity = partnerDirectorRepository.save(entity);

        return ApiResponse.created("Partner director saved successfully", entity);
    }

    @Override
    public List<PartnerDirectorDTO> getPartnerDirecors(
            Long applicationId) {

        return new ArrayList<>();
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> saveBackgroundDeclaration(Long userId, String uuid, String dataJson) {
        PwdBackgroundDeclarationDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, PwdBackgroundDeclarationDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(
                userId,
                uuid,
                dto.getApplicationId(),
                dto.getApplicationUuid());

        PwdBackgroundDeclaration entity = pwdBackgroundDeclarationRepository
                .findByApplicationId_Id(application.getId())
                .orElseGet(PwdBackgroundDeclaration::new);

        entity.setApplicationId(application);
        entity.setApplicationUuid(application.getApplicationUuid());
        entity.setApplicationNo(application.getApplicationNo());
        entity.setDismissedGovernmentServant(dto.getDismissedGovernmentServant());
        entity.setDismissedGovernmentServantRemarks(dto.getDismissedGovernmentServantRemarks());
        entity.setRemovedFromApprovedContractorList(dto.getRemovedFromApprovedContractorList());
        entity.setRemovedFromApprovedContractorListRemarks(dto.getRemovedFromApprovedContractorListRemarks());
        entity.setDemotedToLowerClassContractor(dto.getDemotedToLowerClassContractor());
        entity.setDemotedToLowerClassContractorRemarks(dto.getDemotedToLowerClassContractorRemarks());
        entity.setBuisnessBannedOrSuspended(dto.getBuisnessBannedOrSuspended());
        entity.setBuisnessBannedOrSuspendedRemarks(dto.getBuisnessBannedOrSuspendedRemarks());
        entity.setConvictedByCourt(dto.getConvictedByCourt());
        entity.setConvictedByCourtRemarks(dto.getConvictedByCourtRemarks());
        entity.setRetiredEngineerWithinTwoYears(dto.getRetiredEngineerWithinTwoYears());
        entity.setRetiredEngineerWithinTwoYearsRemarks(dto.getRetiredEngineerWithinTwoYearsRemarks());
        entity.setDirectorOrPartnerOtherEnlistedFirm(dto.getDirectorOrPartnerOtherEnlistedFirm());
        entity.setDirectorOrPartnerOtherEnlistedFirmRemarks(dto.getDirectorOrPartnerOtherEnlistedFirmRemarks());
        entity.setMemberOfParliamentOrMla(dto.getMemberOfParliamentOrMla());
        entity.setMemberOfParliamentOrMlaRemarks(dto.getMemberOfParliamentOrMlaRemarks());

        entity = pwdBackgroundDeclarationRepository.save(entity);

        return ApiResponse.created("Background declaration saved successfully", mapBackgroundDeclaration(entity));

    }

    @Override
    public PwdBackgroundDeclarationDTO getBackgroundDeclaration(Long applicationId) {
        return pwdBackgroundDeclarationRepository.findByApplicationId_Id(applicationId)
                .map(this::mapBackgroundDeclaration)
                .orElseGet(PwdBackgroundDeclarationDTO::new);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> saveBankerCertificate(Long userId, String uuid, String dataJson) {
        BankerCertificateDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, BankerCertificateDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(
                userId,
                uuid,
                dto.getApplicationId(),
                dto.getApplicationUuid());

        PwdBankerCertificate entity = bankerCertificateRepository
                .findByApplicationId_Id(application.getId())
                .orElseGet(PwdBankerCertificate::new);

        entity.setApplicationId(application);
        entity.setApplicationUuid(application.getApplicationUuid());
        entity.setApplicationNo(application.getApplicationNo());
        entity.setBankName(dto.getBankName());
        entity.setBankCertificateNo(dto.getBankCertificateNo());
        entity.setIssuedDate(dto.getIssuedDate());
        entity.setCertificateAmount(dto.getCertificateAmount());

        entity = bankerCertificateRepository.save(entity);

        return ApiResponse.created("Banker certificate saved successfully", entity);
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getBankerCertificate(
            Long applicationId,
            String token) {

        return ApiResponse.success(
                "Banker certificate fetched successfully",
                new BankerCertificateDTO());
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> saveBankerDetails(
            BankerDetailsDTO dto,
            String token) {

        return ApiResponse.success(
                "Banker details saved successfully",
                dto);
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getBankerDetails(
            Long applicationId,
            String token) {

        return ApiResponse.success(
                "Banker details fetched successfully",
                new BankerDetailsDTO());
    }

    private ApplicationCoreDetails getLatestDraftApplication(
            Long userId,
            String uuid,
            Long applicationId,
            String applicationUuid) {

        Users user = authService.getUserDetails(userId, uuid);

        return applicationCoreDetailsRepository
                .findByUserAndUuidAndApplicationUuid(user, uuid, applicationId, applicationUuid)
                .orElseThrow(() -> new RuntimeException("Application core details not found"));
    }

    private PwdBackgroundDeclarationDTO mapBackgroundDeclaration(PwdBackgroundDeclaration entity) {
        PwdBackgroundDeclarationDTO dto = new PwdBackgroundDeclarationDTO();
        dto.setApplicationId(entity.getApplicationId().getId());
        dto.setApplicationUuid(entity.getApplicationUuid());
        dto.setApplicationNo(entity.getApplicationNo());
        dto.setDismissedGovernmentServant(entity.getDismissedGovernmentServant());
        dto.setDismissedGovernmentServantRemarks(entity.getDismissedGovernmentServantRemarks());
        dto.setRemovedFromApprovedContractorList(entity.getRemovedFromApprovedContractorList());
        dto.setRemovedFromApprovedContractorListRemarks(entity.getRemovedFromApprovedContractorListRemarks());
        dto.setDemotedToLowerClassContractor(entity.getDemotedToLowerClassContractor());
        dto.setDemotedToLowerClassContractorRemarks(entity.getDemotedToLowerClassContractorRemarks());
        dto.setBuisnessBannedOrSuspended(entity.getBuisnessBannedOrSuspended());
        dto.setBuisnessBannedOrSuspendedRemarks(entity.getBuisnessBannedOrSuspendedRemarks());
        dto.setConvictedByCourt(entity.getConvictedByCourt());
        dto.setConvictedByCourtRemarks(entity.getConvictedByCourtRemarks());
        dto.setRetiredEngineerWithinTwoYears(entity.getRetiredEngineerWithinTwoYears());
        dto.setRetiredEngineerWithinTwoYearsRemarks(entity.getRetiredEngineerWithinTwoYearsRemarks());
        dto.setDirectorOrPartnerOtherEnlistedFirm(entity.getDirectorOrPartnerOtherEnlistedFirm());
        dto.setDirectorOrPartnerOtherEnlistedFirmRemarks(entity.getDirectorOrPartnerOtherEnlistedFirmRemarks());
        dto.setMemberOfParliamentOrMla(entity.getMemberOfParliamentOrMla());
        dto.setMemberOfParliamentOrMlaRemarks(entity.getMemberOfParliamentOrMlaRemarks());
        return dto;
    }
}
