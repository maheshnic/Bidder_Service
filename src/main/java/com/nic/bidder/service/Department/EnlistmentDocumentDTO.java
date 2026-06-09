package com.nic.bidder.service.Department;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnlistmentDocumentDTO {

    @NotBlank(message = "bankDocumentUuid is required")
    private String bankDocumentUuid;

    @NotBlank(message = "aadhaarCardDocUuid is required")
    private String aadhaarCardDocUuid;

    @NotBlank(message = "panCardDocUuid is required")
    private String panCardDocUuid;

    @NotBlank(message = "enlistmentDocumentUuid is required")
    private String enlistmentDocumentUuid;
}
