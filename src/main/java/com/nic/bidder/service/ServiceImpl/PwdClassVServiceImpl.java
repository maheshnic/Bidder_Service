package com.nic.bidder.service.ServiceImpl;


import com.nic.bidder.service.DTO.CoreDetails.*;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.PwdClassVService;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class PwdClassVServiceImpl
        implements PwdClassVService {

    @Override
    public PartnerDirectorDTO savePartnerDirector(
            PartnerDirectorDTO dto) {

        return dto;
    }

    @Override
    public List<PartnerDirectorDTO> getPartnerDirecors(
            Long applicationId) {

        return new ArrayList<>();
    }

    @Override
    public PwdBackgroundDeclarationDTO saveBackgroundDeclaration(
            PwdBackgroundDeclarationDTO dto) {

        return dto;
    }

    @Override
    public PwdBackgroundDeclarationDTO getBackgroundDeclaration(
            Long applicationId) {

        return new PwdBackgroundDeclarationDTO();
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> saveBankerCertificate(
            BankerCertificateDTO dto,
            String token) {

        return ApiResponse.success(
                "Banker certificate saved successfully",
                dto);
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
