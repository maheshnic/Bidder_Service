package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Repository.Appliction.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Repository.Appliction.MachineryToolsPlantRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.MachineryToolsPlantService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class MachineryToolsPlantServiceImpl
        implements MachineryToolsPlantService {

    private final MachineryToolsPlantRepository repository;
    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson) {
        MachineryToolsPlantRequest request;
        try {
            request = objectMapper.readValue(dataJson, MachineryToolsPlantRequest.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);
        MachineryToolsPlant entity =
                MachineryToolsPlant.builder()
                        .applicationId(application)
                        .userUuid(application.getUserUuid())
                        .applicationUuid(application.getApplicationUuid())
                        .applicationNo(application.getApplicationNo())
                        .machineryName(request.getMachineryName())
                        .purchaseDate(request.getPurchaseDate())
                        .quantity(request.getQuantity())
                        .remarks(request.getRemarks())
                        .build();

        return ApiResponse.created("Machinery tools plant saved successfully", repository.save(entity));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid) {
        ApplicationCoreDetails application = getLatestDraftApplication(userId, uuid);

        return ApiResponse.success(repository.findByApplicationId_Id(application.getId()));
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

    private ApplicationCoreDetails getLatestDraftApplication(Long userId, String uuid) {
        Users user = authService.getUserDetails(userId, uuid);
        return applicationCoreDetailsRepository.findLatestDraftByUser(user, uuid, PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Application core details not found"));
    }
}
