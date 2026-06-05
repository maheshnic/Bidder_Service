package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;
import com.nic.bidder.service.Repository.Appliction.MachineryToolsPlantRepository;
import com.nic.bidder.service.Service.MachineryToolsPlantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MachineryToolsPlantServiceImpl
        implements MachineryToolsPlantService {

    private final MachineryToolsPlantRepository repository;

    @Override
    public MachineryToolsPlant save(
            MachineryToolsPlantRequest request) {

        MachineryToolsPlant entity =
                MachineryToolsPlant.builder()
                        .bidderId(request.getBidderId())
                        .machineryName(request.getMachineryName())
                        .purchaseDate(request.getPurchaseDate())
                        .quantity(request.getQuantity())
                        .remarks(request.getRemarks())
                        .build();

        return repository.save(entity);
    }

    @Override
    public List<MachineryToolsPlant> getByBidderId(
            Long bidderId) {

        return repository.findByBidderId(bidderId);
    }

    @Override
    public MachineryToolsPlant update(
            Long id,
            MachineryToolsPlantRequest request) {

        MachineryToolsPlant entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Record not found"));

        entity.setMachineryName(
                request.getMachineryName());

        entity.setPurchaseDate(
                request.getPurchaseDate());

        entity.setQuantity(
                request.getQuantity());

        entity.setRemarks(
                request.getRemarks());

        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}