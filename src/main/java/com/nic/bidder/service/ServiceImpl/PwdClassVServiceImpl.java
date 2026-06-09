package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.CoreDetails.*;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.PwdClassVService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PwdClassVServiceImpl
        implements PwdClassVService {

    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> savePartnerDirector(Long userId, String uuid, String dataJson) {

        // return dto;
        PartnerDirectorDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, PartnerDirectorDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }
        return ApiResponse.created("Partner director saved successfully", dto);
    }

    @Override
    public List<PartnerDirectorDTO> getPartnerDirecors(
            Long applicationId) {

        return new ArrayList<>();
    }

    // @Override
    // public PwdBackgroundDeclarationDTO saveBackgroundDeclaration(
    // PwdBackgroundDeclarationDTO dto) {

    // return dto;
    // }

    @Override
    public ResponseEntity<ApiResponse<Object>> saveBackgroundDeclaration(
            Long userId,
            String uuid,
            String dataJson) {

        PwdBackgroundDeclarationDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, PwdBackgroundDeclarationDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        return ApiResponse.created("Backgrond Declaration Saved Successfulltt", dto);

    }

    @Override
    public PwdBackgroundDeclarationDTO getBackgroundDeclaration(
            Long applicationId) {

        return new PwdBackgroundDeclarationDTO();
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> saveBankerCertificate(
            Long userId,
            String uuid,
            String dataJson) {
                BankerCertificateDTO dto;
            try{
                dto = objectMapper.readValue(dataJson, BankerCertificateDTO.class);
            }
            catch (Exception ex){
                return ApiResponse.badRequest("Invalid JSON DFATA", null);
            }

            return ApiResponse.created("Banker Certificate Saved Successfully", dto);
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
}
