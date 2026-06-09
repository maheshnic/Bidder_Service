package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.CoreDetails.PwdBackgroundDeclarationDTO;
import com.nic.bidder.service.DTO.CoreDetails.BankerCertificateDTO;
import com.nic.bidder.service.DTO.CoreDetails.BankerDetailsDTO;
import com.nic.bidder.service.DTO.CoreDetails.PartnerDirectorDTO;
import com.nic.bidder.service.Response.ApiResponse;

import java.util.List;

import org.springframework.http.ResponseEntity;

public interface PwdClassVService {
        ResponseEntity<ApiResponse<Object>> savePartnerDirector(Long userId, String uuid, String dataJson);

        List<PartnerDirectorDTO> getPartnerDirecors(
                        Long applicationId);

        ResponseEntity<ApiResponse<Object>> saveBackgroundDeclaration(
                        Long userId,
                        String uuid,
                        String dataJson);

        PwdBackgroundDeclarationDTO getBackgroundDeclaration(
                        Long applicationId);

        ResponseEntity<ApiResponse<Object>> saveBankerCertificate(
                        Long userId,
                        String uuid,
                        String token);

        ResponseEntity<ApiResponse<Object>> getBankerCertificate(
                        Long applicationId,
                        String token);

        ResponseEntity<ApiResponse<Object>> saveBankerDetails(
                        BankerDetailsDTO dto,
                        String token);

        ResponseEntity<ApiResponse<Object>> getBankerDetails(
                        Long applicationId,
                        String token);
}
