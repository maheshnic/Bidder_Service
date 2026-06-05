package com.nic.bidder.service.Service;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIResponse;
import java.util.List;

public interface AnnexureIIIService {

    AnnexureIIIResponse save(AnnexureIIIRequest request);

    AnnexureIIIResponse getById(Long id);

    List<AnnexureIIIResponse> getByBidderId(Long bidderId);

    AnnexureIIIResponse update(Long id, AnnexureIIIRequest request);

    void delete(Long id);
}