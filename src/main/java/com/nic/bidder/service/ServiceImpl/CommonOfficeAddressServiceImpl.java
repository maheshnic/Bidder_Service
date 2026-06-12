package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.CoreDetails.OfficeAddressDTO;
import com.nic.bidder.service.Entity.OfficeAddressFields;
import com.nic.bidder.service.Master.MasterDistrictDTO;
import com.nic.bidder.service.Master.MasterLocationType;
import com.nic.bidder.service.Master.MasterStateDTO;
import com.nic.bidder.service.Master.MasterSubDistrictDTO;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.CommonOfficeAddressService;
import com.nic.bidder.service.Service.FinClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CommonOfficeAddressServiceImpl implements CommonOfficeAddressService {

    private final FinClientService finClientService;

    @Override
    public void normalizeOfficeAddress(OfficeAddressDTO officeAddressDTO, boolean outsideTripura) {
        if (officeAddressDTO == null) {
            return;
        }

        if (!outsideTripura) {
            officeAddressDTO.setStateLgdCode(Constants.TRIPURA_STATE_LGD_CODE);
        } else {
            clearInsideTripuraOfficeFields(officeAddressDTO);
        }

        officeAddressDTO.setBlock(trimToNull(officeAddressDTO.getBlock()));
        officeAddressDTO.setMunicipalityCorporation(trimToNull(officeAddressDTO.getMunicipalityCorporation()));
        officeAddressDTO.setMunicipality(trimToNull(officeAddressDTO.getMunicipality()));
        officeAddressDTO.setNagarPanchayat(trimToNull(officeAddressDTO.getNagarPanchayat()));
        officeAddressDTO.setAdcBlock(trimToNull(officeAddressDTO.getAdcBlock()));
        officeAddressDTO.setVillageCouncil(trimToNull(officeAddressDTO.getVillageCouncil()));
        officeAddressDTO.setWard(trimToNull(officeAddressDTO.getWard()));
        officeAddressDTO.setGramPanchayat(trimToNull(officeAddressDTO.getGramPanchayat()));
        officeAddressDTO.setHabitatAreaHouse(trimToNull(officeAddressDTO.getHabitatAreaHouse()));
        officeAddressDTO.setPoliceStation(trimToNull(officeAddressDTO.getPoliceStation()));
        officeAddressDTO.setPostOffice(trimToNull(officeAddressDTO.getPostOffice()));
        officeAddressDTO.setTownVillageWard(trimToNull(officeAddressDTO.getTownVillageWard()));
        officeAddressDTO.setFlatStreetArea(trimToNull(officeAddressDTO.getFlatStreetArea()));
        officeAddressDTO.setPinCode(trimToNull(officeAddressDTO.getPinCode()));
        officeAddressDTO.setHeadOfficeAddress(trimToNull(officeAddressDTO.getHeadOfficeAddress()));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> validateOfficeAddress(OfficeAddressDTO officeAddressDTO,
                                                                      boolean outsideTripura) {
        if (officeAddressDTO == null) {
            return ApiResponse.badRequest("Office address details are required.");
        }
        return outsideTripura ? validateOutsideTripuraOfficeAddress(officeAddressDTO)
                : validateTripuraOfficeAddress(officeAddressDTO);
    }

    @Override
    public void populateOfficeAddressFields(OfficeAddressFields target,
                                            OfficeAddressDTO officeAddressDTO,
                                            boolean outsideTripura) {
        target.setIsHeadOfficeSameAsRegdOffice(officeAddressDTO.getIsAddressSame());
        target.setPinCode(trimToNull(officeAddressDTO.getPinCode()));

        if (outsideTripura) {
            MasterStateDTO state = finClientService.stateLgd(officeAddressDTO.getStateLgdCode());
            MasterDistrictDTO district = finClientService.districtLgd(state.getLgdCode(), officeAddressDTO.getDistrictLgdCode());
            MasterSubDistrictDTO subDistrict = finClientService.subDistrictLgd(officeAddressDTO.getSubDistrictLgdCode());

            target.setStateLgd(state.getLgdCode());
            target.setStateName(state.getStateName());
            target.setDistrictLgd(district.getLgdCode());
            target.setDistrictName(district.getDistrictName());
            target.setSubDivisionId(subDistrict.getSubDistrictLgdCode());
            target.setSubDivisionName(subDistrict.getSubDistrictEnglishName());
            target.setLocationType(null);
            target.setLocationTypeName(null);
            target.setHeadOfficeAddress(officeAddressDTO.getIsAddressSame()
                    ? composeOutsideTripuraHeadOfficeAddress(state, district, subDistrict, officeAddressDTO)
                    : trimToNull(officeAddressDTO.getHeadOfficeAddress()));
            target.setTownVillageWardNo(trimToNull(officeAddressDTO.getTownVillageWard()));
            target.setFlatNoStreetNo(trimToNull(officeAddressDTO.getFlatStreetArea()));
        } else {
            MasterStateDTO state = finClientService.stateLgd(Constants.TRIPURA_STATE_LGD_CODE);
            MasterDistrictDTO district = finClientService.districtLgd(state.getLgdCode(), officeAddressDTO.getDistrictLgdCode());
            MasterSubDistrictDTO subDistrict = finClientService.subDistrictLgd(officeAddressDTO.getSubDistrictLgdCode());
            MasterLocationType locationType = finClientService.getLocationTypeById(officeAddressDTO.getLocationType());

            target.setStateLgd(state.getLgdCode());
            target.setStateName(state.getStateName());
            target.setDistrictLgd(district.getLgdCode());
            target.setDistrictName(district.getDistrictName());
            target.setSubDivisionId(subDistrict.getSubDistrictLgdCode());
            target.setSubDivisionName(subDistrict.getSubDistrictEnglishName());
            target.setLocationType(locationType.getId());
            target.setLocationTypeName(locationTypeDisplayName(locationType));

            applyTripuraLocationTypeDetails(target, officeAddressDTO, locationType);
            target.setHeadOfficeAddress(officeAddressDTO.getIsAddressSame()
                    ? composeTripuraHeadOfficeAddress(state, district, subDistrict, officeAddressDTO, locationType)
                    : trimToNull(officeAddressDTO.getHeadOfficeAddress()));
        }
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
        if (!officeAddressDTO.getIsAddressSame() && isBlank(officeAddressDTO.getHeadOfficeAddress())) {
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
        if (!officeAddressDTO.getIsAddressSame() && isBlank(officeAddressDTO.getHeadOfficeAddress())) {
            return ApiResponse.badRequest("Head office address is required when head office is different from the registered office.");
        }
        return null;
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

    private void applyTripuraLocationTypeDetails(OfficeAddressFields target,
                                                 OfficeAddressDTO officeAddressDTO,
                                                 MasterLocationType locationType) {
        String locationTypeKey = normalizeLocationTypeKey(locationType);
        if (locationTypeKey == null) {
            return;
        }

        switch (locationTypeKey) {
            case "block" -> {
                target.setBlockName(trimToNull(officeAddressDTO.getBlock()));
                target.setGramPanchayatName(trimToNull(officeAddressDTO.getGramPanchayat()));
            }
            case "municipalcorporation" -> {
                target.setMunicipalCorporationName(trimToNull(officeAddressDTO.getMunicipalityCorporation()));
                target.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "municipality" -> {
                target.setMunicipalityName(trimToNull(officeAddressDTO.getMunicipality()));
                target.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "nagarpanchayat" -> {
                target.setNagarPanchayatName(trimToNull(officeAddressDTO.getNagarPanchayat()));
                target.setWardName(trimToNull(officeAddressDTO.getWard()));
            }
            case "adcblock" -> {
                target.setAdcBlockName(trimToNull(officeAddressDTO.getAdcBlock()));
                target.setVillageCouncilName(trimToNull(officeAddressDTO.getVillageCouncil()));
            }
            default -> {
                return;
            }
        }

        target.setHabitation(trimToNull(officeAddressDTO.getHabitatAreaHouse()));
        target.setPoliceStationName(trimToNull(officeAddressDTO.getPoliceStation()));
        target.setPostOfficeName(trimToNull(officeAddressDTO.getPostOffice()));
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
}
