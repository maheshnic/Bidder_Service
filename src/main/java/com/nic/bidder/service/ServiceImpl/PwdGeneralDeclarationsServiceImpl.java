package com.nic.bidder.service.ServiceImpl;



import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;
import com.nic.bidder.service.Entity.Application.PwdGeneralDeclarations;
import com.nic.bidder.service.Repository.Appliction.PwdGeneralDeclarationsRepository;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PwdGeneralDeclarationsServiceImpl
        implements PwdGeneralDeclarationsService {

    private final PwdGeneralDeclarationsRepository repository;

    @Override
    public PwdGeneralDeclarationsResponse save(
            PwdGeneralDeclarationsRequest request) {

        PwdGeneralDeclarations entity =
                PwdGeneralDeclarations.builder()
                        .bidderId(request.getBidderId())
                        .alreadyEnlistedWithPwd(request.getAlreadyEnlistedWithPwd())
                        .nearRelativeWorkingInPwd(request.getNearRelativeWorkingInPwd())
                        .totalTechnicalStaff(request.getTotalTechnicalStaff())
                        .graduateEngineers(request.getGraduateEngineers())
                        .diplomaEngineers(request.getDiplomaEngineers())
                        .build();

        entity = repository.save(entity);

        return map(entity);
    }

    @Override
    public PwdGeneralDeclarationsResponse getByBidderId(
            Long bidderId) {

        PwdGeneralDeclarations entity =
                repository.findByBidderId(bidderId)
                        .orElseThrow(() ->
                                new RuntimeException("Data not found"));

        return map(entity);
    }

    @Override
    public PwdGeneralDeclarationsResponse update(
            Long id,
            PwdGeneralDeclarationsRequest request) {

        PwdGeneralDeclarations entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Data not found"));

        entity.setAlreadyEnlistedWithPwd(
                request.getAlreadyEnlistedWithPwd());

        entity.setNearRelativeWorkingInPwd(
                request.getNearRelativeWorkingInPwd());

        entity.setTotalTechnicalStaff(
                request.getTotalTechnicalStaff());

        entity.setGraduateEngineers(
                request.getGraduateEngineers());

        entity.setDiplomaEngineers(
                request.getDiplomaEngineers());

        repository.save(entity);

        return map(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private PwdGeneralDeclarationsResponse map(
            PwdGeneralDeclarations entity) {

        return PwdGeneralDeclarationsResponse.builder()
                .id(entity.getId())
                .bidderId(entity.getBidderId())
                .alreadyEnlistedWithPwd(entity.getAlreadyEnlistedWithPwd())
                .nearRelativeWorkingInPwd(entity.getNearRelativeWorkingInPwd())
                .totalTechnicalStaff(entity.getTotalTechnicalStaff())
                .graduateEngineers(entity.getGraduateEngineers())
                .diplomaEngineers(entity.getDiplomaEngineers())
                .build();
    }
}
