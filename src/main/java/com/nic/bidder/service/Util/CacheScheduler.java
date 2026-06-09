package com.nic.bidder.service.Util;

import com.nic.bidder.service.Component.FinClientDepartment;
import com.nic.bidder.service.Department.BasicDetailsDTO;
import com.nic.bidder.service.Department.BankDetailsDTO;
import com.nic.bidder.service.Department.EnlistmentDetailsDTO;
import com.nic.bidder.service.Department.EnlistmentDocumentDTO;
import com.nic.bidder.service.Department.OfficeAddressDTO;
import com.nic.bidder.service.Entity.Enlistment.BankDetails;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDetails;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDocument;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentOfficeAddressDetails;
import com.nic.bidder.service.Repository.Enlistment.BankDetailsRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDetailsRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDocumentRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentOfficeAddressRepository;
import com.nic.bidder.service.Response.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class CacheScheduler {

    private static final String DEPARTMENT_SYNC_PENDING = "PENDING";
    private static final String DEPARTMENT_SYNC_IN_PROGRESS = "IN_PROGRESS";
    private static final String DEPARTMENT_SYNC_SYNCED = "SYNCED";
    private static final String DEPARTMENT_SYNC_FAILED = "FAILED";

    private final EnlistmentDetailsRepository enlistmentDetailsRepository;
    private final EnlistmentOfficeAddressRepository officeAddressRepository;
    private final BankDetailsRepository bankDetailsRepository;
    private final EnlistmentDocumentRepository enlistmentDocumentRepository;
    private final FinClientDepartment finClientDepartment;

    @Scheduled(cron = "0 */10 * * * *", zone = "Asia/Kolkata")
    public void submittedEnlistmentsToDepartment() {
        List<EnlistmentDetails> enlistments = enlistmentDetailsRepository.findDepartmentSyncCandidates(
                List.of(DEPARTMENT_SYNC_PENDING, DEPARTMENT_SYNC_FAILED)
        );

        for (EnlistmentDetails enlistment : enlistments) {
            if (!Boolean.TRUE.equals(enlistment.getIsSubmitted())) {
                continue;
            }
            if (Boolean.TRUE.equals(enlistment.getSendForVerification())) {
                continue;
            }

            try {
                enlistment.setDepartmentSyncStatus(DEPARTMENT_SYNC_IN_PROGRESS);
                enlistment.setDepartmentSyncAttempts(
                        enlistment.getDepartmentSyncAttempts() == null ? 1 : enlistment.getDepartmentSyncAttempts() + 1
                );
                enlistment.setDepartmentSyncLastError(null);
                enlistmentDetailsRepository.save(enlistment);

                BasicDetailsDTO payload = mapToDepartmentPayload(enlistment);
                Response<Object> response = finClientDepartment.enlistRegister(payload);

                if (response == null || !Boolean.TRUE.equals(response.getStatus())) {
                    String message = response != null && response.getMessage() != null && !response.getMessage().isBlank()
                            ? response.getMessage()
                            : "Department registration sync failed";
                    markDepartmentSyncFailed(enlistment, message);
                    continue;
                }

                enlistment.setDepartmentSyncStatus(DEPARTMENT_SYNC_SYNCED);
                enlistment.setDepartmentSyncLastError(null);
                enlistment.setDepartmentSyncedOn(LocalDateTime.now());
                enlistment.setApplicationStatus("DEPARTMENT_SYNCED");
                enlistment.setSendForVerification(Boolean.TRUE);
                enlistmentDetailsRepository.save(enlistment);
                log.info("Department sync completed for applicationId={} applicationNo={}",
                        enlistment.getId(), enlistment.getApplicationNo());
            } catch (Exception ex) {
                markDepartmentSyncFailed(enlistment, ex.getMessage());
                log.warn("Department sync failed for applicationId={} applicationNo={}: {}",
                        enlistment.getId(), enlistment.getApplicationNo(), ex.getMessage());
            }
        }
    }

    private void markDepartmentSyncFailed(EnlistmentDetails enlistment, String message) {
        enlistment.setDepartmentSyncStatus(DEPARTMENT_SYNC_FAILED);
        enlistment.setDepartmentSyncLastError(trimToMax(message));
        enlistmentDetailsRepository.save(enlistment);
    }

    private BasicDetailsDTO mapToDepartmentPayload(EnlistmentDetails enlistmentDetails) {
        BasicDetailsDTO dto = new BasicDetailsDTO();
        dto.setUserId(enlistmentDetails.getUserId().getId());
        dto.setUserUUID(enlistmentDetails.getUserUuid());
        dto.setApplicationId(enlistmentDetails.getId());
        dto.setApplicationUUID(enlistmentDetails.getApplicationUuid());
        dto.setApplicationNumber(enlistmentDetails.getApplicationNo());
        dto.setEnlistmentDetails(mapToDepartmentEnlistmentDetails(enlistmentDetails));
        return dto;
    }

    private EnlistmentDetailsDTO mapToDepartmentEnlistmentDetails(EnlistmentDetails entity) {
        EnlistmentDetailsDTO dto = new EnlistmentDetailsDTO();
        dto.setClassOfContractor(entity.getClassOfContractor());
        dto.setEnlistmentNumber(entity.getEnlistmentNumber());
        dto.setExpiryDate(entity.getExpiryDate());
        dto.setApplicantName(entity.getApplicantName());
        dto.setDateOfBirth(entity.getDateOfBirth());
        dto.setFatherName(entity.getFatherName());
        dto.setPanNumber(entity.getPanNumber());
        dto.setAadhaarNumber(entity.getAadhaarNumber());
        dto.setGstNumber(entity.getGstNumber());
        dto.setIsOutsideTripura(entity.getIsOutsideTripura());
        dto.setOfficeAddress(mapToDepartmentOfficeAddress(entity.getId()));
        dto.setBankDetails(mapToDepartmentBankDetails(entity.getId()));
        dto.setEnlistmentDocument(mapToDepartmentEnlistmentDocument(entity.getId()));
        dto.setMobileNumber(entity.getMobileNumber());
        dto.setEmailAddress(entity.getEmailAddress());
        dto.setSubmittedOn(entity.getSubmittedOn() != null ? entity.getSubmittedOn() : LocalDateTime.now());
        return dto;
    }

    private OfficeAddressDTO mapToDepartmentOfficeAddress(Long applicationId) {
        Optional<EnlistmentOfficeAddressDetails> officeAddress = officeAddressRepository.findByApplicationId_Id(applicationId);
        if (officeAddress.isEmpty()) {
            return null;
        }

        EnlistmentOfficeAddressDetails entity = officeAddress.get();
        OfficeAddressDTO dto = new OfficeAddressDTO();
        dto.setStateLgdCode(entity.getStateLgd());
        dto.setDistrictLgdCode(entity.getDistrictLgd());
        dto.setSubDistrictLgdCode(entity.getSubDivisionId());
        dto.setLocationType(entity.getLocationType());
        dto.setBlock(entity.getBlockName());
        dto.setMunicipalityCorporation(entity.getMunicipalCorporationName());
        dto.setMunicipality(entity.getMunicipalityName());
        dto.setNagarPanchayat(entity.getNagarPanchayatName());
        dto.setAdcBlock(entity.getAdcBlockName());
        dto.setVillageCouncil(entity.getVillageCouncilName());
        dto.setWard(entity.getWardName());
        dto.setGramPanchayat(entity.getGramPanchayatName());
        dto.setHabitatAreaHouse(entity.getHabitation());
        dto.setPoliceStation(entity.getPoliceStationName());
        dto.setPostOffice(entity.getPostOfficeName());
        dto.setTownVillageWard(entity.getTownVillageWardNo());
        dto.setFlatStreetArea(entity.getFlatNoStreetNo());
        dto.setPinCode(entity.getPinCode());
        dto.setAddressSame(Boolean.TRUE.equals(entity.getIsHeadOfficeSameAsRegdOffice()));
        dto.setHeadOfficeAddress(entity.getHeadOfficeAddress());
        return dto;
    }

    private BankDetailsDTO mapToDepartmentBankDetails(Long applicationId) {
        Optional<BankDetails> bankDetails = bankDetailsRepository.findByApplicationId_Id(applicationId);
        if (bankDetails.isEmpty()) {
            return null;
        }

        BankDetails entity = bankDetails.get();
        BankDetailsDTO dto = new BankDetailsDTO();
        dto.setBankId(entity.getBankId());
        dto.setBankName(entity.getBankName());
        dto.setAccountNumber(entity.getBankAccountNumber());
        dto.setConfirmAccountNumber(entity.getBankAccountNumber());
        dto.setIfscCode(entity.getIfscCode());
        dto.setBankBranchName(entity.getBankBranchName());
        dto.setAccountHolderName(entity.getAccountHolderName());
        return dto;
    }

    private EnlistmentDocumentDTO mapToDepartmentEnlistmentDocument(Long applicationId) {
        Optional<EnlistmentDocument> enlistmentDocument = enlistmentDocumentRepository.findByApplicationId_Id(applicationId);
        if (enlistmentDocument.isEmpty()) {
            return null;
        }

        EnlistmentDocument entity = enlistmentDocument.get();
        return new EnlistmentDocumentDTO(
                entity.getBankDocumentUuid(),
                entity.getAadhaarCardDocUuid(),
                entity.getPanCardDocUuid(),
                entity.getEnlistmentDocumentUuid()
        );
    }

    private String trimToMax(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= 500) {
            return trimmed;
        }
        return trimmed.substring(0, 500);
    }
}
