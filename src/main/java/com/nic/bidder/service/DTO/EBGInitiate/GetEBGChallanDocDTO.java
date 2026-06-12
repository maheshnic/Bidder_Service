package com.nic.bidder.service.DTO.EBGInitiate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetEBGChallanDocDTO {
    private Long ebgChallanId;
    private String ebgChallanUUID;
    private String documentUUID;
}
