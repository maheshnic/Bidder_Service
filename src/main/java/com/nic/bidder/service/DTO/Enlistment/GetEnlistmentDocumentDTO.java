package com.nic.bidder.service.DTO.Enlistment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetEnlistmentDocumentDTO {
    private String bankDocumentUuid;
    private String aadhaarCardDocUuid;
    private String panCardDocUuid;
    private String enlistmentDocumentUuid;
}
