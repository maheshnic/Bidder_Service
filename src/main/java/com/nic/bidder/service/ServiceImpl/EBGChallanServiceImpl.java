package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.EBGInitiate.OrderEntryDTO;
import com.nic.bidder.service.Entity.EBGInitiate.Initiate;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.EBGInitiate.InitiateRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDetailsRepository;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.EBGChallanService;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EBGChallanServiceImpl implements EBGChallanService {

    private final AuthService authService;
    private final EnlistmentDetailsRepository enlistmentDetailsRepository;
    private final InitiateRepository initiateRepository;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Value("${portal.id}")
    private String portalId;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> generateChallan(Long userId, String uuid, String dataJson) {
        OrderEntryDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, OrderEntryDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Set<ConstraintViolation<OrderEntryDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        EnlistmentDetails enlistment = enlistmentDetailsRepository
                .findByUserAndStatus(user.getId(), uuid, trimToNull(dto.getVendorCode()))
                .orElseThrow(() -> new IllegalArgumentException("Enlistment not found"));

        if (dto.getNatureOfEntity() == null) {
            return ApiResponse.badRequest("Nature of entity is required");
        }

        Initiate initiate = new Initiate();
        initiate.setUserId(user);
        initiate.setUserUuid(uuid);
        initiate.setEnlistApplicationId(enlistment.getId());
        initiate.setEnlistApplicationUuid(enlistment.getApplicationUuid());
        initiate.setEnlistApplicationNo(enlistment.getApplicationNo());
        initiate.setVendorCode(trimToNull(dto.getVendorCode()));
        initiate.setOrderType(trimToNull(dto.getOrderType()));
        initiate.setOrderReference(trimToNull(dto.getOrderReference()));
        initiate.setTenderId(trimToNull(dto.getTenderId()));
        initiate.setTenderDate(dto.getTenderDate());
        initiate.setNatureOfEntity(dto.getNatureOfEntity());
        initiate.setGuaranteeAmount(trimToNull(dto.getBgAmount()));
        initiate.setGuaranteeAmountWord(trimToNull(dto.getBgAmount()));
        initiate.setBusinessUnitCode(trimToNull(dto.getBusinessUnitCode()));
        initiate.setRelationship(trimToNull(dto.getRelationship()));
        initiate.setPortalId(portalId);
        initiate.setEbgChallan(generateChallanNumber());
        initiate.setTransactionNo(generateTransactionNo());
        initiate.setEbgGeneratedOn(LocalDateTime.now());
        initiate.setExpiryDate(dto.getExpiryDate());
        initiate.setClaimExpiryDate(dto.getClaimExpiryDate());
        initiate.setEbgChallanDocUuid(authService.generateUUId());

        Initiate saved = initiateRepository.save(initiate);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("generatedOn", saved.getEbgGeneratedOn());
        response.put("challanDoc", saved.getEbgGeneratedOn());

        return ApiResponse.created("Challan generated successfully", response);
    }

    private String generateChallanNumber() {
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int suffix = new SecureRandom().nextInt(9000) + 1000;
        return "EBG-CH-" + timestamp + "-" + suffix;
    }

    private String generateTransactionNo() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder("TR");

        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
