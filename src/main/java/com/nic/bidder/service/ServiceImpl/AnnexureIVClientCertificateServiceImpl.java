package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import com.nic.bidder.service.Repository.Appliction.AnnexureIVClientCertificateRepository;
import com.nic.bidder.service.Service.AnnexureIVClientCertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnexureIVClientCertificateServiceImpl
        implements AnnexureIVClientCertificateService {

    private final AnnexureIVClientCertificateRepository repository;

    @Override
    public AnnexureIVClientCertificate save(
            AnnexureIVClientCertificateRequest request) {

        AnnexureIVClientCertificate entity =
                AnnexureIVClientCertificate.builder()
                        .bidderId(request.getBidderId())
                        .workName(request.getWorkName())
                        .agreementNo(request.getAgreementNo())
                        .agreementDate(request.getAgreementDate())
                        .agreementAmount(request.getAgreementAmount())
                        .commencementDate(request.getCommencementDate())
                        .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                        .actualCompletionDate(request.getActualCompletionDate())
                        .compensationLevied(request.getCompensationLevied())
                        .grossAmountCompletedAndPaid(request.getGrossAmountCompletedAndPaid())
                        .authorityNameAndAddress(request.getAuthorityNameAndAddress())
                        .overallGrade(request.getOverallGrade())
                        .internalElectricalInstallationIncluded(
                                request.getInternalElectricalInstallationIncluded())
                        .emServicesIncluded(
                                request.getEmServicesIncluded())
                        .build();

        return repository.save(entity);
    }

    @Override
    public List<AnnexureIVClientCertificate> getByBidderId(
            Long bidderId) {

        return repository.findByBidderId(bidderId);
    }

    @Override
    public AnnexureIVClientCertificate update(
            Long id,
            AnnexureIVClientCertificateRequest request) {

        AnnexureIVClientCertificate entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Record not found"));

        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setAgreementAmount(request.getAgreementAmount());
        entity.setCommencementDate(request.getCommencementDate());
        entity.setStipulatedCompletionDate(
                request.getStipulatedCompletionDate());
        entity.setActualCompletionDate(
                request.getActualCompletionDate());
        entity.setCompensationLevied(
                request.getCompensationLevied());
        entity.setGrossAmountCompletedAndPaid(
                request.getGrossAmountCompletedAndPaid());
        entity.setAuthorityNameAndAddress(
                request.getAuthorityNameAndAddress());
        entity.setOverallGrade(
                request.getOverallGrade());
        entity.setInternalElectricalInstallationIncluded(
                request.getInternalElectricalInstallationIncluded());
        entity.setEmServicesIncluded(
                request.getEmServicesIncluded());

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}