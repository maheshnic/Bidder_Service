package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.SmsGatewayClient;
import com.nic.bidder.service.Component.SmsProperties;
import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.CoreDetails.ApplicationCoreDetailsDTO;
import com.nic.bidder.service.DTO.CoreDetails.EntityDetailsDTO;
import com.nic.bidder.service.DTO.CoreDetails.OfficeAddressDTO;
import com.nic.bidder.service.DTO.CoreDetails.PowerOfAttorneyDTO;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.OfficeAddressDetails;
import com.nic.bidder.service.Entity.Application.PowerOfAttorneyDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Exception.BadRequestException;
import com.nic.bidder.service.Repository.Appliction.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Appliction.OfficeAddressDetailsRepository;
import com.nic.bidder.service.Repository.Appliction.PowerOfAttorneyDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Master.MasterDistrictDTO;
import com.nic.bidder.service.Master.MasterLocationType;
import com.nic.bidder.service.Master.MasterStateDTO;
import com.nic.bidder.service.Master.MasterSubDistrictDTO;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.CommonUtilityService;
import com.nic.bidder.service.Service.EBGRegistrationService;
import com.nic.bidder.service.Service.FinClientService;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EBGRegistrationServiceImpl implements EBGRegistrationService {

    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final PowerOfAttorneyDetailsRepository powerOfAttorneyDetailsRepository;
    private final OfficeAddressDetailsRepository officeAddressDetailsRepository;
    private final AuthService authService;
    private final FinClientService finClientService;
    private final CommonUtilityService commonUtilityService;
    private final StringRedisTemplate redis;
    private final SmsProperties smsProps;
    private final SmsGatewayClient smsClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> applicationCoreDetails(Long userId, String uuid, String dataJson) {
        ApplicationCoreDetailsDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ApplicationCoreDetailsDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        normalizeApplicationCoreDetails(dto);

        if (!Boolean.TRUE.equals(dto.getHasPowerOfAttorney())) {
            dto.setPowerOfAttorney(null);
        }

        Set<ConstraintViolation<ApplicationCoreDetailsDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + ebgMobileOtpKeySuffix(user, mobile);
        if (redis.opsForValue().get(verifiedKey) == null) {
            return ApiResponse.badRequest("Mobile number is not verified. Please verify OTP first.");
        }

        if (dto.getEntityDetails() == null) {
            return ApiResponse.badRequest("Entity details are required.");
        }
        if (dto.getOfficeAddress() == null) {
            return ApiResponse.badRequest("Office address details are required.");
        }
        if (Boolean.TRUE.equals(dto.getHasPowerOfAttorney()) && dto.getPowerOfAttorney() == null) {
            return ApiResponse.badRequest("Power of attorney details are required.");
        }
        if (Boolean.TRUE.equals(dto.getIsOutsideTripura())) {
            ResponseEntity<ApiResponse<Object>> officeValidationResponse = validateOutsideTripuraOfficeAddress(dto.getOfficeAddress());
            if (officeValidationResponse != null) {
                return officeValidationResponse;
            }
        } else {
            ResponseEntity<ApiResponse<Object>> officeValidationResponse = validateTripuraOfficeAddress(dto.getOfficeAddress());
            if (officeValidationResponse != null) {
                return officeValidationResponse;
            }
        }

        if (applicationCoreDetailsRepository.existsByPanNumberIgnoreCase(dto.getPanNumber())) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Long classOfContractorId = finClientService.getClassById(dto.getClassOfContractor()).getId();
        Long natureOfEntityId = finClientService.getNatureOfEntityById(dto.getNatureOfEntity()).getId();
        EntityDetailsDTO entityDetails = dto.getEntityDetails();
        boolean isIndividualEntity = isIndividualEntity(natureOfEntityId);

        if (isIndividualEntity) {
            if (entityDetails.getAppliedAs() == null) {
                return ApiResponse.badRequest("Applied as is required for Individual entity.");
            }
            if (isBlank(entityDetails.getTradeLicenceNo())) {
                return ApiResponse.badRequest("Trade licence number is required for Individual entity.");
            }
        } else {
            if (isBlank(entityDetails.getRegistrationNo())) {
                return ApiResponse.badRequest("Registration number is required for this entity type.");
            }
        }

        ApplicationCoreDetails applicationCoreDetails = new ApplicationCoreDetails();
        applicationCoreDetails.setUserId(user);
        applicationCoreDetails.setUserUuid(uuid);
        applicationCoreDetails.setApplicationUuid(authService.generateUUId());
        applicationCoreDetails.setApplicationNo(generateApplicationNo());
        applicationCoreDetails.setClassOfContractor(classOfContractorId);
        applicationCoreDetails.setApplicantName(trim(dto.getApplicantName()));
        applicationCoreDetails.setDateOfBirth(dto.getDateOfBirth());
        applicationCoreDetails.setFatherName(trimToNull(dto.getFatherName()));
        applicationCoreDetails.setPanNumber(trim(dto.getPanNumber()));
        applicationCoreDetails.setNatureOfEntity(natureOfEntityId);
        applicationCoreDetails.setContractorOrFirmName(trim(entityDetails.getContractorOrFirmName()));
        applicationCoreDetails.setAppliedAs(isIndividualEntity
                ? finClientService.getAppliedAsById(entityDetails.getAppliedAs()).getId()
                : null);
        applicationCoreDetails.setTradeLicenceNo(isIndividualEntity ? trimToNull(entityDetails.getTradeLicenceNo()) : null);
        applicationCoreDetails.setGstNumber(trimToNull(dto.getGstNumber()));
        applicationCoreDetails.setRegistrationNo(isIndividualEntity ? null : trimToNull(entityDetails.getRegistrationNo()));
        applicationCoreDetails.setIsOutsideTripura(Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        applicationCoreDetails.setHasPowerOfAttorney(Boolean.TRUE.equals(dto.getHasPowerOfAttorney()));
        applicationCoreDetails.setMobileNumber(mobile);
        applicationCoreDetails.setEmailAddress(normalizeEmail(dto.getEmailAddress()));

        try {
            applicationCoreDetails = applicationCoreDetailsRepository.save(applicationCoreDetails);
            officeAddressDetailsRepository.save(buildOfficeAddressDetails(applicationCoreDetails, dto.getOfficeAddress(), dto));
            if (Boolean.TRUE.equals(dto.getHasPowerOfAttorney())) {
                powerOfAttorneyDetailsRepository.save(buildPowerOfAttorneyDetails(applicationCoreDetails, dto.getPowerOfAttorney()));
            }
        } catch (DataIntegrityViolationException ex) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("applicationNo", applicationCoreDetails.getApplicationNo());

        return ApiResponse.created("Application core details saved in Draft successfully", response);
    }

    private void normalizeApplicationCoreDetails(ApplicationCoreDetailsDTO dto) {
        dto.setApplicantName(trim(dto.getApplicantName()));
        dto.setFatherName(trimToNull(dto.getFatherName()));
        dto.setPanNumber(uppercaseTrim(dto.getPanNumber()));
        dto.setGstNumber(uppercaseTrimToNull(dto.getGstNumber()));
        dto.setMobileNumber(trim(dto.getMobileNumber()));
        dto.setEmailAddress(trimToNull(dto.getEmailAddress()));

        if (dto.getEntityDetails() != null) {
            dto.getEntityDetails().setContractorOrFirmName(trim(dto.getEntityDetails().getContractorOrFirmName()));
            dto.getEntityDetails().setRegistrationNo(trimToNull(dto.getEntityDetails().getRegistrationNo()));
            dto.getEntityDetails().setTradeLicenceNo(trimToNull(dto.getEntityDetails().getTradeLicenceNo()));
        }

        if (dto.getOfficeAddress() != null) {
            if (!Boolean.TRUE.equals(dto.getIsOutsideTripura())) {
                dto.getOfficeAddress().setStateLgdCode(Constants.TRIPURA_STATE_LGD_CODE);
            } else {
                clearInsideTripuraOfficeFields(dto.getOfficeAddress());
            }
            dto.getOfficeAddress().setBlock(trimToNull(dto.getOfficeAddress().getBlock()));
            dto.getOfficeAddress().setMunicipalityCorporation(trimToNull(dto.getOfficeAddress().getMunicipalityCorporation()));
            dto.getOfficeAddress().setMunicipality(trimToNull(dto.getOfficeAddress().getMunicipality()));
            dto.getOfficeAddress().setNagarPanchayat(trimToNull(dto.getOfficeAddress().getNagarPanchayat()));
            dto.getOfficeAddress().setAdcBlock(trimToNull(dto.getOfficeAddress().getAdcBlock()));
            dto.getOfficeAddress().setVillageCouncil(trimToNull(dto.getOfficeAddress().getVillageCouncil()));
            dto.getOfficeAddress().setWard(trimToNull(dto.getOfficeAddress().getWard()));
            dto.getOfficeAddress().setGramPanchayat(trimToNull(dto.getOfficeAddress().getGramPanchayat()));
            dto.getOfficeAddress().setHabitatAreaHouse(trimToNull(dto.getOfficeAddress().getHabitatAreaHouse()));
            dto.getOfficeAddress().setPoliceStation(trimToNull(dto.getOfficeAddress().getPoliceStation()));
            dto.getOfficeAddress().setPostOffice(trimToNull(dto.getOfficeAddress().getPostOffice()));
            dto.getOfficeAddress().setTownVillageWard(trimToNull(dto.getOfficeAddress().getTownVillageWard()));
            dto.getOfficeAddress().setFlatStreetArea(trimToNull(dto.getOfficeAddress().getFlatStreetArea()));
            dto.getOfficeAddress().setPinCode(trimToNull(dto.getOfficeAddress().getPinCode()));
            dto.getOfficeAddress().setHeadOfficeAddress(trimToNull(dto.getOfficeAddress().getHeadOfficeAddress()));
        }

        if (dto.getPowerOfAttorney() != null) {
            dto.getPowerOfAttorney().setPowerOfAttorneyName(trimToNull(dto.getPowerOfAttorney().getPowerOfAttorneyName()));
            dto.getPowerOfAttorney().setLiabilities(trimToNull(dto.getPowerOfAttorney().getLiabilities()));
            dto.getPowerOfAttorney().setRegistrationNumber(trimToNull(dto.getPowerOfAttorney().getRegistrationNumber()));
            dto.getPowerOfAttorney().setNationality(trimToNull(dto.getPowerOfAttorney().getNationality()));
        }
    }

    private OfficeAddressDetails buildOfficeAddressDetails(ApplicationCoreDetails applicationCoreDetails,
                                                           OfficeAddressDTO officeAddressDTO,
                                                           ApplicationCoreDetailsDTO dto) {
        OfficeAddressDetails officeAddressDetails = new OfficeAddressDetails();
        officeAddressDetails.setApplicationId(applicationCoreDetails);
        officeAddressDetails.setApplicationUuid(applicationCoreDetails.getApplicationUuid());
        officeAddressDetails.setApplicationNo(applicationCoreDetails.getApplicationNo());
        officeAddressDetails.setIsHeadOfficeSameAsRegdOffice(officeAddressDTO.isAddressSame());
        officeAddressDetails.setPinCode(trimToNull(officeAddressDTO.getPinCode()));

        if (Boolean.TRUE.equals(dto.getIsOutsideTripura())) {
            MasterStateDTO state = finClientService.stateLgd(officeAddressDTO.getStateLgdCode());
            MasterDistrictDTO district = finClientService.districtLgd(state.getLgdCode(), officeAddressDTO.getDistrictLgdCode());
            MasterSubDistrictDTO subDistrict = finClientService.subDistrictLgd(officeAddressDTO.getSubDistrictLgdCode());

            officeAddressDetails.setStateLgd(state.getLgdCode());
            officeAddressDetails.setStateName(state.getStateName());
            officeAddressDetails.setDistrictLgd(district.getLgdCode());
            officeAddressDetails.setDistrictName(district.getDistrictName());
            officeAddressDetails.setSubDivisionId(subDistrict.getSubDistrictLgdCode());
            officeAddressDetails.setSubDivisionName(subDistrict.getSubDistrictEnglishName());
            officeAddressDetails.setLocationType(null);
            officeAddressDetails.setLocationTypeName(null);
            officeAddressDetails.setHeadOfficeAddress(officeAddressDTO.isAddressSame()
                    ? composeOutsideTripuraHeadOfficeAddress(state, district, subDistrict, officeAddressDTO)
                    : trimToNull(officeAddressDTO.getHeadOfficeAddress()));
            officeAddressDetails.setTownVillageWardNo(trimToNull(officeAddressDTO.getTownVillageWard()));
            officeAddressDetails.setFlatNoStreetNo(trimToNull(officeAddressDTO.getFlatStreetArea()));
        } else {
            MasterStateDTO state = finClientService.stateLgd(Constants.TRIPURA_STATE_LGD_CODE);
            MasterDistrictDTO district = finClientService.districtLgd(state.getLgdCode(), officeAddressDTO.getDistrictLgdCode());
            MasterSubDistrictDTO subDistrict = finClientService.subDistrictLgd(officeAddressDTO.getSubDistrictLgdCode());
            MasterLocationType locationType = finClientService.getLocationTypeById(officeAddressDTO.getLocationType());

            officeAddressDetails.setStateLgd(state.getLgdCode());
            officeAddressDetails.setStateName(state.getStateName());
            officeAddressDetails.setDistrictLgd(district.getLgdCode());
            officeAddressDetails.setDistrictName(district.getDistrictName());
            officeAddressDetails.setSubDivisionId(subDistrict.getSubDistrictLgdCode());
            officeAddressDetails.setSubDivisionName(subDistrict.getSubDistrictEnglishName());
            officeAddressDetails.setLocationType(locationType.getId());
            officeAddressDetails.setLocationTypeName(locationTypeDisplayName(locationType));

            applyTripuraLocationTypeDetails(officeAddressDetails, officeAddressDTO, locationType);
            officeAddressDetails.setHeadOfficeAddress(officeAddressDTO.isAddressSame()
                    ? composeTripuraHeadOfficeAddress(state, district, subDistrict, officeAddressDTO, locationType)
                    : trimToNull(officeAddressDTO.getHeadOfficeAddress()));
        }

        return officeAddressDetails;
    }

    private void clearInsideTripuraOfficeFields(OfficeAddressDTO officeAddressDTO) {
        officeAddressDTO.setBlock(null);
        officeAddressDTO.setMunicipalityCorporation(null);
        officeAddressDTO.setMunicipality(null);
        officeAddressDTO.setNagarPanchayat(null);
        officeAddressDTO.setAdcBlock(null);
        officeAddressDTO.setVillageCouncil(null);
        officeAddressDTO.setWard(null);
        officeAddressDTO.setGramPanchayat(null);
        officeAddressDTO.setHabitatAreaHouse(null);
        officeAddressDTO.setPoliceStation(null);
        officeAddressDTO.setPostOffice(null);
    }

    private void applyTripuraLocationTypeDetails(OfficeAddressDetails officeAddressDetails,
                                                 OfficeAddressDTO officeAddressDTO,
                                                 MasterLocationType locationType) {
        String locationTypeKey = normalizeLocationTypeKey(locationType);
        if (locationTypeKey == null) {
            return;
        }

        switch (locationTypeKey) {
            case "block" -> {
                officeAddressDetails.setBlockName(trimToNull(officeAddressDTO.getBlock()));
                officeAddressDetails.setGramPanchayatName(trimToNull(officeAddressDTO.getGramPanchayat()));
            }
            case "municipalcorporation" -> {
                officeAddressDetails.setMunicipalCorporationName(trimToNull(officeAddressDTO.getMunicipalityCorporation()));
                officeAddressDetails.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "municipality" -> {
                officeAddressDetails.setMunicipalityName(trimToNull(officeAddressDTO.getMunicipality()));
                officeAddressDetails.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "nagarpanchayat" -> {
                officeAddressDetails.setNagarPanchayatName(trimToNull(officeAddressDTO.getNagarPanchayat()));
                officeAddressDetails.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "adcblock" -> {
                officeAddressDetails.setAdcBlockName(trimToNull(officeAddressDTO.getAdcBlock()));
                officeAddressDetails.setVillageCouncilName(trimToNull(officeAddressDTO.getVillageCouncil()));
            }
            default -> {
                return;
            }
        }

        officeAddressDetails.setHabitation(trimToNull(officeAddressDTO.getHabitatAreaHouse()));
        officeAddressDetails.setPoliceStationName(trimToNull(officeAddressDTO.getPoliceStation()));
        officeAddressDetails.setPostOfficeName(trimToNull(officeAddressDTO.getPostOffice()));
    }

    private PowerOfAttorneyDetails buildPowerOfAttorneyDetails(ApplicationCoreDetails applicationCoreDetails,
                                                               PowerOfAttorneyDTO powerOfAttorneyDTO) {
        PowerOfAttorneyDetails powerOfAttorneyDetails = new PowerOfAttorneyDetails();
        powerOfAttorneyDetails.setApplicationId(applicationCoreDetails);
        powerOfAttorneyDetails.setApplicationUuid(applicationCoreDetails.getApplicationUuid());
        powerOfAttorneyDetails.setApplicationNo(applicationCoreDetails.getApplicationNo());
        powerOfAttorneyDetails.setAttorneyHolderName(trimToNull(powerOfAttorneyDTO.getPowerOfAttorneyName()));
        powerOfAttorneyDetails.setLiabilities(trimToNull(powerOfAttorneyDTO.getLiabilities()));
        powerOfAttorneyDetails.setRegistrationNo(trimToNull(powerOfAttorneyDTO.getRegistrationNumber()));
        powerOfAttorneyDetails.setNationalityName(trimToNull(powerOfAttorneyDTO.getNationality()));
        return powerOfAttorneyDetails;
    }

    private ResponseEntity<ApiResponse<Object>> validateTripuraOfficeAddress(OfficeAddressDTO officeAddressDTO) {
        if (isBlank(officeAddressDTO.getDistrictLgdCode())) {
            return ApiResponse.badRequest("District LGD code is required when office is inside Tripura.");
        }
        if (isBlank(officeAddressDTO.getSubDistrictLgdCode())) {
            return ApiResponse.badRequest("Sub district LGD code is required when office is inside Tripura.");
        }
        if (officeAddressDTO.getLocationType() == null) {
            return ApiResponse.badRequest("Location type is required when office is inside Tripura.");
        }
        MasterLocationType locationType;
        try {
            locationType = finClientService.getLocationTypeById(officeAddressDTO.getLocationType());
        } catch (RuntimeException ex) {
            return ApiResponse.badRequest("Invalid location type.");
        }
        String locationTypeKey = normalizeLocationTypeKey(locationType);
        if (locationTypeKey == null) {
            return ApiResponse.badRequest("Invalid location type.");
        }
        switch (locationTypeKey) {
            case "block" -> {
                if (isBlank(officeAddressDTO.getBlock())) {
                    return ApiResponse.badRequest("Block is required when location type is block.");
                }
                if (isBlank(officeAddressDTO.getGramPanchayat())) {
                    return ApiResponse.badRequest("Gram Panchayat is required when location type is block.");
                }
            }
            case "municipalcorporation" -> {
                if (isBlank(officeAddressDTO.getMunicipalityCorporation())) {
                    return ApiResponse.badRequest("Municipal corporation is required when location type is municipality corporation.");
                }
                if (isBlank(officeAddressDTO.getWard())) {
                    return ApiResponse.badRequest("Ward is required when location type is municipality corporation.");
                }
            }
            case "municipality" -> {
                if (isBlank(officeAddressDTO.getMunicipality())) {
                    return ApiResponse.badRequest("Municipality is required when location type is Municipality.");
                }
                if (isBlank(officeAddressDTO.getWard())) {
                    return ApiResponse.badRequest("Ward is required when location type is Municipality.");
                }
            }
            case "nagarpanchayat" -> {
                if (isBlank(officeAddressDTO.getNagarPanchayat())) {
                    return ApiResponse.badRequest("Nagar Panchayat is required when location type is Nagar Panchayat.");
                }
                if (isBlank(officeAddressDTO.getWard())) {
                    return ApiResponse.badRequest("Ward is required when location type is Nagar Panchayat.");
                }
            }
            case "adcblock" -> {
                if (isBlank(officeAddressDTO.getAdcBlock())) {
                    return ApiResponse.badRequest("ADC block is required when location type is ADC block.");
                }
                if (isBlank(officeAddressDTO.getVillageCouncil())) {
                    return ApiResponse.badRequest("Village council is required when location type is ADC block.");
                }
            }
            default -> {
                return ApiResponse.badRequest("Unsupported location type for office address.");
            }
        }

        if (isBlank(officeAddressDTO.getHabitatAreaHouse())) {
            return ApiResponse.badRequest("Habitat/area/house is required when office is inside Tripura.");
        }
        if (isBlank(officeAddressDTO.getPoliceStation())) {
            return ApiResponse.badRequest("Police station is required when office is inside Tripura.");
        }
        if (isBlank(officeAddressDTO.getPostOffice())) {
            return ApiResponse.badRequest("Post office is required when office is inside Tripura.");
        }
        if (isBlank(officeAddressDTO.getPinCode())) {
            return ApiResponse.badRequest("PIN code is required when office is inside Tripura.");
        }
        if (!officeAddressDTO.isAddressSame() && isBlank(officeAddressDTO.getHeadOfficeAddress())) {
            return ApiResponse.badRequest("Head office address is required when head office is different from the registered office.");
        }
        return null;
    }

    private ResponseEntity<ApiResponse<Object>> validateOutsideTripuraOfficeAddress(OfficeAddressDTO officeAddressDTO) {
        if (isBlank(officeAddressDTO.getStateLgdCode())) {
            return ApiResponse.badRequest("State LGD code is required when office is outside Tripura.");
        }
        if (isBlank(officeAddressDTO.getDistrictLgdCode())) {
            return ApiResponse.badRequest("District LGD code is required when office is outside Tripura.");
        }
        if (isBlank(officeAddressDTO.getSubDistrictLgdCode())) {
            return ApiResponse.badRequest("Sub district LGD code is required when office is outside Tripura.");
        }
        if (isBlank(officeAddressDTO.getTownVillageWard())) {
            return ApiResponse.badRequest("Town/village/ward is required when office is outside Tripura.");
        }
        if (isBlank(officeAddressDTO.getFlatStreetArea())) {
            return ApiResponse.badRequest("Flat/street/area is required when office is outside Tripura.");
        }
        if (isBlank(officeAddressDTO.getPinCode())) {
            return ApiResponse.badRequest("PIN code is required when office is outside Tripura.");
        }
        if (!officeAddressDTO.isAddressSame() && isBlank(officeAddressDTO.getHeadOfficeAddress())) {
            return ApiResponse.badRequest("Head office address is required when head office is different from the registered office.");
        }
        return null;
    }

    private String composeOutsideTripuraHeadOfficeAddress(MasterStateDTO state,
                                                          MasterDistrictDTO district,
                                                          MasterSubDistrictDTO subDistrict,
                                                          OfficeAddressDTO officeAddressDTO) {
        StringBuilder builder = new StringBuilder();
        appendAddressPart(builder, "State", state.getStateName());
        appendAddressPart(builder, "District", district.getDistrictName());
        appendAddressPart(builder, "Sub District", subDistrict.getSubDistrictEnglishName());
        appendAddressPart(builder, "Town/Village/Ward", officeAddressDTO.getTownVillageWard());
        appendAddressPart(builder, "Flat/Street/Area", officeAddressDTO.getFlatStreetArea());
        appendAddressPart(builder, "PIN", officeAddressDTO.getPinCode());
        return builder.isEmpty() ? null : builder.toString();
    }

    private String composeTripuraHeadOfficeAddress(MasterStateDTO state,
                                                   MasterDistrictDTO district,
                                                   MasterSubDistrictDTO subDistrict,
                                                   OfficeAddressDTO officeAddressDTO,
                                                   MasterLocationType locationType) {
        StringBuilder builder = new StringBuilder();
        appendAddressPart(builder, "State", state.getStateName());
        appendAddressPart(builder, "District", district.getDistrictName());
        appendAddressPart(builder, "Sub District", subDistrict.getSubDistrictEnglishName());
        appendAddressPart(builder, "Location Type", locationTypeDisplayName(locationType));

        String locationTypeKey = normalizeLocationTypeKey(locationType);
        if ("block".equals(locationTypeKey)) {
            appendAddressPart(builder, "Block", officeAddressDTO.getBlock());
            appendAddressPart(builder, "Gram Panchayat", officeAddressDTO.getGramPanchayat());
        } else if ("municipalcorporation".equals(locationTypeKey)) {
            appendAddressPart(builder, "Municipal Corporation", officeAddressDTO.getMunicipalityCorporation());
            appendAddressPart(builder, "Ward", officeAddressDTO.getWard());
        } else if ("municipality".equals(locationTypeKey)) {
            appendAddressPart(builder, "Municipality", officeAddressDTO.getMunicipality());
            appendAddressPart(builder, "Ward", officeAddressDTO.getWard());
        } else if ("nagarpanchayat".equals(locationTypeKey)) {
            appendAddressPart(builder, "Nagar Panchayat", officeAddressDTO.getNagarPanchayat());
            appendAddressPart(builder, "Ward", officeAddressDTO.getWard());
        } else if ("adcblock".equals(locationTypeKey)) {
            appendAddressPart(builder, "ADC Block", officeAddressDTO.getAdcBlock());
            appendAddressPart(builder, "Village Council", officeAddressDTO.getVillageCouncil());
        }
        appendAddressPart(builder, "Habitat/Area/House", officeAddressDTO.getHabitatAreaHouse());
        appendAddressPart(builder, "Police Station", officeAddressDTO.getPoliceStation());
        appendAddressPart(builder, "Post Office", officeAddressDTO.getPostOffice());
        appendAddressPart(builder, "PIN", officeAddressDTO.getPinCode());
        return builder.isEmpty() ? null : builder.toString();
    }

    private void appendAddressPart(StringBuilder builder, String label, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        if (!builder.isEmpty()) {
            builder.append(", ");
        }
        builder.append(label).append(": ").append(normalized);
    }

    private String uppercaseTrim(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String uppercaseTrimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isIndividualEntity(Long natureOfEntityId) {
        return Long.valueOf(1L).equals(natureOfEntityId);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isBlank(Long value) {
        return value == null;
    }

    private String normalizeLocationTypeKey(MasterLocationType locationType) {
        if (locationType == null) {
            return null;
        }
        String code = trimToNull(locationType.getLocationTypeCode());
        if (code != null) {
            return switch (code.toUpperCase(Locale.ROOT)) {
                case "BLK" -> "block";
                case "MC" -> "municipalcorporation";
                case "MUN" -> "municipality";
                case "NP" -> "nagarpanchayat";
                case "ADC" -> "adcblock";
                default -> null;
            };
        }

        String normalized = trimToNull(locationType.getLocationTypeName());
        if (normalized == null) {
            return null;
        }
        return normalized.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    private String locationTypeDisplayName(MasterLocationType locationType) {
        if (locationType == null) {
            return null;
        }
        String displayName = trimToNull(locationType.getLocationTypeName());
        if (displayName != null) {
            return displayName;
        }
        return trimToNull(locationType.getLocationTypeCode());
    }

    private String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "APP-" + timestamp + "-" + suffix;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return sendEbgMobileOtp(user, mobile);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);

        String otp = dto.getOtp() == null ? null : dto.getOtp().trim();
        if (otp == null || otp.isBlank()) {
            return ApiResponse.badRequest("OTP is required");
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return confirmEbgMobileOtp(user, mobile, otp);
    }

    private ResponseEntity<ApiResponse<Object>> sendEbgMobileOtp(Users user, String mobile) {
        String keySuffix = ebgMobileOtpKeySuffix(user, mobile);
        String lastSentKey = Constants.EBG_MOBILE_OTP_LAST_SENT + keySuffix;
        if (redis.opsForValue().get(lastSentKey) != null) {
            Long ttl = redis.getExpire(lastSentKey, TimeUnit.SECONDS);
            return ApiResponse.badRequest(
                    ttl != null && ttl > 0
                            ? "Please wait " + ttl + "s before requesting another OTP"
                            : "Please wait before requesting another OTP");
        }

        String otp = commonUtilityService.generateOTP();
        String otpKey = Constants.EBG_MOBILE_OTP + keySuffix;
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + keySuffix;

        redis.delete(verifiedKey);
        redis.opsForValue().set(otpKey, authService.sha256(otp), smsProps.getOtpTtlMinutes(), TimeUnit.MINUTES);

        try {
            smsClient.sendWhatsapp(mobile, otp);
        } catch (RuntimeException ex) {
            redis.delete(otpKey);
            throw ex;
        }

        redis.opsForValue().set(lastSentKey, "1", smsProps.getResendCooldownSeconds(), TimeUnit.SECONDS);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mobileNumber", authService.maskMobile(mobile));
        response.put("expiresInMinutes", smsProps.getOtpTtlMinutes());

        log.info("EBG registration mobile OTP sent to userId={} mobile={}", user.getId(), authService.maskMobile(mobile));
        return ApiResponse.success("OTP sent to your mobile", response);
    }

    private ResponseEntity<ApiResponse<Object>> confirmEbgMobileOtp(Users user, String mobile, String otp) {
        String keySuffix = ebgMobileOtpKeySuffix(user, mobile);
        String otpKey = Constants.EBG_MOBILE_OTP + keySuffix;
        String attemptsKey = Constants.EBG_MOBILE_OTP_ATTEMPTS + keySuffix;
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + keySuffix;

        ResponseEntity<ApiResponse<Object>> otpStateResponse =
                commonUtilityService.validateOtpState(otpKey, attemptsKey, smsProps.getMaxAttempts());
        if (otpStateResponse != null) {
            return otpStateResponse;
        }

        String storedOtpHash = redis.opsForValue().get(otpKey);
        assert storedOtpHash != null;
        if (!storedOtpHash.equals(authService.sha256(otp))) {
            commonUtilityService.incrementOtpAttempts(attemptsKey, smsProps.getAttemptsTtlMinutes());
            return ApiResponse.badRequest("Invalid OTP");
        }

        redis.delete(otpKey);
        redis.delete(attemptsKey);
        redis.opsForValue().set(verifiedKey, "1", Constants.VERIFIED_TTL_MIN, TimeUnit.MINUTES);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mobileNumber", authService.maskMobile(mobile));
        response.put("verified", true);

        log.info("EBG registration mobile OTP verified for userId={} mobile={}", user.getId(), authService.maskMobile(mobile));
        return ApiResponse.success("Mobile number verified successfully", response);
    }

    private String ebgMobileOtpKeySuffix(Users user, String mobile) {
        return user.getId() + ":" + user.getUserId() + ":" + mobile;
    }

    private String normalizeIndianMobile(String mobile) {
        if (mobile == null) {
            throw new IllegalArgumentException("Mobile number is required");
        }
        String normalized = mobile.trim();
        if (normalized.startsWith("+91")) {
            normalized = normalized.substring(3);
        }
        if (normalized.startsWith("0")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.matches("^[6-9][0-9]{9}$")) {
            throw new IllegalArgumentException("Enter valid 10-digit mobile number");
        }
        return normalized;
    }

    private VerifyMobileDTO parseAndValidateFormRequest(String dataJson) {
        final VerifyMobileDTO req;
        try {
            req = objectMapper.readValue(dataJson, VerifyMobileDTO.class);
        } catch (Exception e) {
            log.error("Invalid JSON for VerifyMobileDTO", e);
            throw new BadRequestException("Invalid JSON data");
        }

        Set<ConstraintViolation<VerifyMobileDTO>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            throw new BadRequestException(ValidationUtil.getFirstErrorMessage(violations));
        }
        return req;
    }
}
