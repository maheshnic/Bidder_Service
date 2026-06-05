package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;

import java.util.List;

public interface AnnexureIVClientCertificateService {

    AnnexureIVClientCertificate save(
            AnnexureIVClientCertificateRequest request);

    List<AnnexureIVClientCertificate> getByBidderId(
            Long bidderId);

    AnnexureIVClientCertificate update(
            Long id,
            AnnexureIVClientCertificateRequest request);

    void delete(Long id);
}