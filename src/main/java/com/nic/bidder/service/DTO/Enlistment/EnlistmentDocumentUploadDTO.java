package com.nic.bidder.service.DTO.Enlistment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnlistmentDocumentUploadDTO {

    @NotNull(message = "Application id is required")
    private Long applicationId;

    @NotBlank(message = "Application number is required")
    private String applicationNo;

    @NotNull(message = "Document type is required")
    private EnlistmentDocumentType documentType;

    @NotBlank(message = "Base64 document is required")
    private String base64Document;
}
