package com.nic.bidder.service.ServiceImpl;



import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIResponse;
import com.nic.bidder.service.Entity.Application.AnnexureIII;
import com.nic.bidder.service.Repository.Appliction.AnnexureIIIRepository;
import com.nic.bidder.service.Service.AnnexureIIIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnexureIIIServiceImpl implements AnnexureIIIService {

    private final AnnexureIIIRepository repository;

    @Override
    public AnnexureIIIResponse save(AnnexureIIIRequest request) {

        AnnexureIII entity = mapToEntity(request);

        return mapToResponse(repository.save(entity));
    }

    @Override
    public AnnexureIIIResponse getById(Long id) {

        AnnexureIII entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        return mapToResponse(entity);
    }

    @Override
    public List<AnnexureIIIResponse> getByBidderId(Long bidderId) {

        return repository.findByBidderId(bidderId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AnnexureIIIResponse update(Long id,
                                      AnnexureIIIRequest request) {

        AnnexureIII entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        entity.setBidderId(request.getBidderId());
        entity.setWorkName(request.getWorkName());
        entity.setAgreementNo(request.getAgreementNo());
        entity.setAgreementDate(request.getAgreementDate());
        entity.setTenderedAmount(request.getTenderedAmount());
        entity.setCompletedWorkAmount(request.getCompletedWorkAmount());
        entity.setWorkDurationMonths(request.getWorkDurationMonths());
        entity.setActualCompletionTimeMonths(request.getActualCompletionTimeMonths());
        entity.setAuthorityDetails(request.getAuthorityDetails());
        entity.setArbitration(request.getArbitration());
        entity.setLitigation(request.getLitigation());
        entity.setStartDate(request.getStartDate());
        entity.setStipulatedCompletionDate(request.getStipulatedCompletionDate());
        entity.setActualCompletionDate(request.getActualCompletionDate());
        entity.setDelayReason(request.getDelayReason());

        return mapToResponse(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private AnnexureIII mapToEntity(AnnexureIIIRequest request) {

        return AnnexureIII.builder()
                .bidderId(request.getBidderId())
                .workName(request.getWorkName())
                .agreementNo(request.getAgreementNo())
                .agreementDate(request.getAgreementDate())
                .tenderedAmount(request.getTenderedAmount())
                .completedWorkAmount(request.getCompletedWorkAmount())
                .workDurationMonths(request.getWorkDurationMonths())
                .actualCompletionTimeMonths(request.getActualCompletionTimeMonths())
                .authorityDetails(request.getAuthorityDetails())
                .arbitration(request.getArbitration())
                .litigation(request.getLitigation())
                .startDate(request.getStartDate())
                .stipulatedCompletionDate(request.getStipulatedCompletionDate())
                .actualCompletionDate(request.getActualCompletionDate())
                .delayReason(request.getDelayReason())
                .build();
    }

    private AnnexureIIIResponse mapToResponse(AnnexureIII entity) {

        return AnnexureIIIResponse.builder()
                .id(entity.getId())
                .bidderId(entity.getBidderId())
                .workName(entity.getWorkName())
                .agreementNo(entity.getAgreementNo())
                .agreementDate(entity.getAgreementDate())
                .tenderedAmount(entity.getTenderedAmount())
                .completedWorkAmount(entity.getCompletedWorkAmount())
                .workDurationMonths(entity.getWorkDurationMonths())
                .actualCompletionTimeMonths(entity.getActualCompletionTimeMonths())
                .authorityDetails(entity.getAuthorityDetails())
                .arbitration(entity.getArbitration())
                .litigation(entity.getLitigation())
                .startDate(entity.getStartDate())
                .stipulatedCompletionDate(entity.getStipulatedCompletionDate())
                .actualCompletionDate(entity.getActualCompletionDate())
                .delayReason(entity.getDelayReason())
                .build();
    }
}