package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import com.nic.bidder.service.Repository.Appliction.AnnexureIIIWorkNotCompletedRepository;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnexureIIIWorkNotCompletedServiceImpl
        implements AnnexureIIIWorkNotCompletedService {

    private final AnnexureIIIWorkNotCompletedRepository repository;

    @Override
    public AnnexureIIIWorkNotCompleted save(
            AnnexureIIIWorkNotCompletedRequest request) {

        return repository.save(mapToEntity(request));
    }

    @Override
    public List<AnnexureIIIWorkNotCompleted> getByBidderId(
            Long bidderId) {

        return repository.findByBidderId(bidderId);
    }

    @Override
    public AnnexureIIIWorkNotCompleted update(
            Long id,
            AnnexureIIIWorkNotCompletedRequest request) {

        AnnexureIIIWorkNotCompleted entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        entity.setBidderId(request.getBidderId());
        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setStartDate(request.getStartDate());
        entity.setStipulatedCompletionDate(request.getStipulatedCompletionDate());
        entity.setReasonsForDelay(request.getReasonsForDelay());
        entity.setTenderAmount(request.getTenderAmount());
        entity.setTotalAmountPaid(request.getTotalAmountPaid());
        entity.setPercentageProgress(request.getPercentageProgress());
        entity.setAuthorityDetails(request.getAuthorityDetails());
        entity.setTargetCompletionDate(request.getTargetCompletionDate());

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private AnnexureIIIWorkNotCompleted mapToEntity(
            AnnexureIIIWorkNotCompletedRequest request) {

        return AnnexureIIIWorkNotCompleted.builder()
                .bidderId(request.getBidderId())
                .workName(request.getWorkName())
                .agreementNo(request.getAgreementNo())
                .agreementDate(request.getAgreementDate())
                .startDate(request.getStartDate())
                .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                .reasonsForDelay(request.getReasonsForDelay())
                .tenderAmount(request.getTenderAmount())
                .totalAmountPaid(request.getTotalAmountPaid())
                .percentageProgress(request.getPercentageProgress())
                .authorityDetails(request.getAuthorityDetails())
                .targetCompletionDate(request.getTargetCompletionDate())
                .build();
    }
}
