package com.nic.bidder.service.Document;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageDTO {
    private Long userId;
    private Long applicationId;
    private String applicationUUID;
    private String contentType;
    private String fileName;
    private String fileUUID;
    private String base64;
}
