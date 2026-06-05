package com.nic.bidder.service.Service;
import com.nic.bidder.service.DTO.CoreDetails.PwdBackgroundDeclarationDTO;
import com.nic.bidder.service.DTO.CoreDetails.BankerCertificateDTO;
import com.nic.bidder.service.DTO.CoreDetails.BankerDetailsDTO;
import com.nic.bidder.service.DTO.CoreDetails.PartnerDirectorDTO;
import com.nic.bidder.service.Response.ApiResponse;

import java.util.List;

import org.springframework.http.ResponseEntity;

public interface PwdClassVService {
    PartnerDirectorDTO savePartnerDirector(PartnerDirectorDTO dto);
    List<PartnerDirectorDTO> getPartnerDirecors(
        Long applicationId
    );
    PwdBackgroundDeclarationDTO saveBackgroundDeclaration(
            PwdBackgroundDeclarationDTO dto
    );
    PwdBackgroundDeclarationDTO getBackgroundDeclaration(
            Long applicationId
    );
    

        ResponseEntity<ApiResponse<Object>>
        saveBankerCertificate(
                BankerCertificateDTO dto,
                String token);

        ResponseEntity<ApiResponse<Object>>
        getBankerCertificate(
                Long applicationId,
                String token);

        ResponseEntity<ApiResponse<Object>>
        saveBankerDetails(
                BankerDetailsDTO dto,
                String token);

        ResponseEntity<ApiResponse<Object>>
        getBankerDetails(
                Long applicationId,
                String token);
}
