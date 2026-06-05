package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterBankDTO {
    private Long id;
    private String bankName;
    private String bankCode;
    private String ifscPrefix;
    private Boolean active;
}
