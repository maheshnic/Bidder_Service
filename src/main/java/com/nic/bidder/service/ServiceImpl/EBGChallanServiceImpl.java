package com.nic.bidder.service.ServiceImpl;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.nic.bidder.service.DTO.EBGInitiate.GetEBGChallanDocDTO;
import com.nic.bidder.service.Document.EBGChallanDTO;
import com.nic.bidder.service.Document.GetEBGChallanDTO;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.nic.bidder.service.Component.FinClientDocument;
import com.nic.bidder.service.DTO.EBGInitiate.OrderEntryDTO;
import com.nic.bidder.service.Entity.EBGInitiate.Initiate;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Response.Response;
import com.nic.bidder.service.Repository.EBGInitiate.InitiateRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDetailsRepository;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.QrCodeService;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.EBGChallanService;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class EBGChallanServiceImpl implements EBGChallanService {

    private final AuthService authService;
    private final FinClientDocument finClientDocument;
    private final EnlistmentDetailsRepository enlistmentDetailsRepository;
    private final InitiateRepository initiateRepository;
    private final QrCodeService qrCodeService;
    private final SpringTemplateEngine springTemplateEngine;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Value("${portal.id}")
    private String portalId;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> generateChallan(Long userId, String uuid, String dataJson) {
        OrderEntryDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, OrderEntryDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Set<ConstraintViolation<OrderEntryDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        EnlistmentDetails enlistment = enlistmentDetailsRepository
                .findByUserAndStatus(user.getId(), uuid, trimToNull(dto.getVendorCode()))
                .orElseThrow(() -> new IllegalArgumentException("Enlistment not found"));

        if (dto.getNatureOfEntity() == null) {
            return ApiResponse.badRequest("Nature of entity is required");
        }

        Initiate initiate = new Initiate();
        initiate.setUserId(user);
        initiate.setUserUuid(uuid);
        initiate.setEnlistApplicationId(enlistment.getId());
        initiate.setEnlistApplicationUuid(enlistment.getApplicationUuid());
        initiate.setEnlistApplicationNo(enlistment.getApplicationNo());
        initiate.setInitiateUuid(authService.generateUUId());
        initiate.setVendorCode(trimToNull(dto.getVendorCode()));
        initiate.setOrderType(trimToNull(dto.getOrderType()));
        initiate.setOrderReference(trimToNull(dto.getOrderReference()));
        initiate.setTenderId(trimToNull(dto.getTenderId()));
        initiate.setTenderDate(dto.getTenderDate());
        initiate.setNatureOfEntity(dto.getNatureOfEntity());
        initiate.setGuaranteeAmount(trimToNull(dto.getBgAmount()));
        initiate.setGuaranteeAmountWord(trimToNull(dto.getGuaranteeAmountWord()));
        initiate.setBusinessUnitCode(trimToNull(dto.getBusinessUnitCode()));
        initiate.setRelationship(trimToNull(dto.getRelationship()));
        initiate.setPortalId(portalId);
        initiate.setEbgChallanNo(generateTransactionNo());
        initiate.setContactRefNo(generateContactRefNo());
        initiate.setEbgGeneratedOn(LocalDateTime.now());
        initiate.setExpiryDate(dto.getExpiryDate());
        initiate.setClaimExpiryDate(dto.getClaimExpiryDate());
        initiate.setEbgChallanDocUuid(authService.generateUUId());

        Initiate saved = initiateRepository.save(initiate);
        String qrCodeDataUri = qrCodeService.generatePngDataUri(buildQrPayload(saved));
        String html = renderChallanHtml(saved, enlistment, qrCodeDataUri);
        byte[] pdfBytes = renderPdf(html);
        try {
            pdfBytes = addWatermarkToPdf(pdfBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to watermark challan PDF", e);
        }
        String pdfBase64 = Base64.getEncoder().encodeToString(pdfBytes);
        uploadChallanPdf(user, saved, pdfBase64);

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("ebgChallanNo", saved.getEbgChallanNo());
        response.put("document", pdfBase64);
        response.put("generatedOn", saved.getEbgGeneratedOn());
        response.put("pdfGenerated", Boolean.TRUE);

        return ApiResponse.created("Challan generated successfully", response);
    }

    private String renderChallanHtml(Initiate saved, EnlistmentDetails enlistment, String qrCodeDataUri) {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("qrCodeBase64", qrCodeDataUri);
        context.setVariable("ebgChallanNo", saved.getEbgChallanNo());
        context.setVariable("portalId", saved.getPortalId());
        context.setVariable("entityPanNumber", enlistment.getPanNumber());
        context.setVariable("entityName", enlistment.getApplicantName());
        context.setVariable("entityEmailId", enlistment.getEmailAddress());
        context.setVariable("businessUnitCode", saved.getBusinessUnitCode());
        context.setVariable("representativeName", getRepresentativeName(saved.getUserId()));
        context.setVariable("relationship", saved.getRelationship());
        context.setVariable("primaryEmailId", enlistment.getUserId().getEmailAddress());
        context.setVariable("primaryMobileNumber", enlistment.getUserId().getContactNumber());
        context.setVariable("bgAmount", saved.getGuaranteeAmount());
        context.setVariable("bgAmountInWords", saved.getGuaranteeAmountWord());
        context.setVariable("expiryDate", formatDate(saved.getExpiryDate()));
        context.setVariable("claimExpiryDate", formatDate(saved.getClaimExpiryDate()));
        context.setVariable("contractReferenceNumber", saved.getContactRefNo());
        context.setVariable("vendorCode", saved.getVendorCode());
        context.setVariable("generatedOn", formatDateTime(saved.getEbgGeneratedOn()));
        context.setVariable("orderType", saved.getOrderType());
        context.setVariable("orderReference", saved.getOrderReference());
        context.setVariable("tenderId", saved.getTenderId());
        context.setVariable("tenderDate", formatDate(saved.getTenderDate()));
        return springTemplateEngine.process("EBGChallan", context);
    }

    private byte[] renderPdf(String html) {
        try {
            return renderPdfInternal(html, resolveBaseUri());
        } catch (Exception firstFailure) {
            try {
                return renderPdfInternal(html, "");
            } catch (Exception secondFailure) {
                throw new IllegalStateException("Unable to render challan PDF", secondFailure);
            }
        }
    }

    private byte[] renderPdfInternal(String html, String baseUri) throws Exception {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, baseUri);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        }
    }

    private void uploadChallanPdf(Users user, Initiate saved, String pdfBase64) {
        EBGChallanDTO dto = EBGChallanDTO.builder()
                .userId(user.getId())
                .ebgChallanId(saved.getId())
                .ebgChallanNo(saved.getEbgChallanNo())
                .ebgChallanUUID(saved.getEbgChallanDocUuid())
                .document(pdfBase64)
                .build();

        Response<Object> response;
        try {
            response = finClientDocument.uploadEBGChallanDoc(dto);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Challan PDF upload failed", ex);
        }

        if (response == null || !Boolean.TRUE.equals(response.getStatus())) {
            String message = response != null && response.getMessage() != null && !response.getMessage().isBlank()
                    ? response.getMessage()
                    : "Challan PDF upload failed";
            throw new IllegalStateException(message);
        }
    }

    private String resolveBaseUri() {
        try {
            return new ClassPathResource("templates/").getURL().toExternalForm();
        } catch (IOException e) {
            return "";
        }
    }

    private String buildQrPayload(Initiate saved) {
        return String.join(" | ",
                "eBG Challan",
                "ChallanNo=" + safe(saved.getEbgChallanNo()),
                "Amount=" + safe(saved.getGuaranteeAmount()),
                "VendorCode=" + safe(saved.getVendorCode()),
                "PortalId=" + safe(saved.getPortalId()));
    }

    private String getRepresentativeName(Users user) {

        String firstName = trimToNull(user.getFirstName());
        String middleName = trimToNull(user.getMiddleName());
        String lastName = trimToNull(user.getLastName());

        StringBuilder fullName = new StringBuilder();

        if (firstName != null) {
            fullName.append(firstName);
        }

        if (middleName != null) {
            if (!fullName.isEmpty()) {
                fullName.append(" ");
            }
            fullName.append(middleName);
        }

        if (lastName != null) {
            if (!fullName.isEmpty()) {
                fullName.append(" ");
            }
            fullName.append(lastName);
        }

        if (!fullName.isEmpty()) {
            return fullName.toString();
        }
        fullName.setLength(0);

        if (trimToNull(user.getFirstName()) != null) {
            fullName.append(user.getFirstName().trim());
        }

        if (trimToNull(user.getMiddleName()) != null) {
            if (!fullName.isEmpty()) {
                fullName.append(" ");
            }
            fullName.append(user.getMiddleName().trim());
        }

        if (trimToNull(user.getLastName()) != null) {
            if (!fullName.isEmpty()) {
                fullName.append(" ");
            }
            fullName.append(user.getLastName().trim());
        }

        return !fullName.isEmpty()
                ? fullName.toString()
                : user.getUsername();
    }

    private String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"));
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss"));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String generateContactRefNo() {
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));

        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder(portalId);
        sb.append(year);

        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String generateTransactionNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder("TRP");
        sb.append(date);

        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private byte[] addWatermarkToPdf(byte[] originalPdfBytes) throws Exception {
        if (originalPdfBytes == null || originalPdfBytes.length == 0) {
            return originalPdfBytes;
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PdfReader reader = new PdfReader(new ByteArrayInputStream(originalPdfBytes));
             PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdfDoc = new PdfDocument(reader, writer)) {

            PdfFont font = PdfFontFactory.createFont();
            String watermarkText = safe(portalId);
            float fontSize = 60;
            float opacity = 0.12f;

            for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
                PdfPage page = pdfDoc.getPage(i);
                Rectangle pageSize = page.getPageSize();

                PdfCanvas pdfCanvas = new PdfCanvas(
                        page.newContentStreamAfter(),
                        page.getResources(),
                        pdfDoc
                );

                PdfExtGState gs = new PdfExtGState();
                gs.setFillOpacity(opacity);

                pdfCanvas.saveState();
                pdfCanvas.setExtGState(gs);

                try (Canvas canvas = new Canvas(pdfCanvas, pageSize)) {
                    canvas.setFont(font).setFontSize(fontSize);
                    canvas.showTextAligned(
                            watermarkText,
                            pageSize.getWidth() / 2,
                            pageSize.getHeight() / 2,
                            TextAlignment.CENTER,
                            VerticalAlignment.MIDDLE,
                            (float) Math.toRadians(45)
                    );
                }

                pdfCanvas.restoreState();
            }

            return outputStream.toByteArray();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getChallanList(Long userId, String uuid) {
        Users user = authService.getUserDetails(userId, uuid);

        List<Initiate> challans = initiateRepository
                .findByUserId_IdAndUserUuidAndEbgChallanNoIsNotNullOrderByCreatedAtDesc(user.getId(), uuid);

        if (challans.isEmpty()) {
            return ApiResponse.success("EBG challan list fetched successfully", List.of());
        }

        List<LinkedHashMap<String, Object>> response = challans.stream()
                .map(initiate -> {
                    LinkedHashMap<String, Object> challan = new LinkedHashMap<>();
                    challan.put("ebgChallanId", initiate.getId());
                    challan.put("ebgChallanNo", initiate.getEbgChallanNo());
                    challan.put("ebgChallanUUID", initiate.getEbgChallanDocUuid());
                    challan.put("generatedOn", initiate.getEbgGeneratedOn());
                    challan.put("vendorCode", initiate.getVendorCode());
                    challan.put("orderType", initiate.getOrderType());
                    challan.put("orderReference", initiate.getOrderReference());
                    challan.put("tenderId", initiate.getTenderId());
                    challan.put("tenderDate", initiate.getTenderDate());
                    challan.put("businessUnitCode", initiate.getBusinessUnitCode());
                    challan.put("relationship", initiate.getRelationship());
                    challan.put("guaranteeAmount", initiate.getGuaranteeAmount());
                    challan.put("expiryDate", initiate.getExpiryDate());
                    challan.put("claimExpiryDate", initiate.getClaimExpiryDate());
                    challan.put("generatedChallanUUID", initiate.getEbgChallanDocUuid());
                    return challan;
                })
                .toList();

        return ApiResponse.success("EBG challan list fetched successfully", response);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getChallanDoc(Long userId, String uuid, String dataJson) {
        GetEBGChallanDocDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, GetEBGChallanDocDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Users user = authService.getUserDetails(userId, uuid);

        String challanUuid = trimToNull(dto.getEbgChallanUUID());
        String documentUuid = trimToNull(dto.getDocumentUUID());
        if (challanUuid == null || documentUuid == null) {
            return ApiResponse.badRequest("Challan UUID and document UUID are required.");
        }

        Initiate initiate = initiateRepository
                .findByIdAndUserId_IdAndUserUuidAndEbgChallanDocUuidAndEbgChallanNoIsNotNull(
                        dto.getEbgChallanId(),
                        user.getId(),
                        uuid,
                        documentUuid
                )
                .orElse(null);

        if (initiate == null) {
            return ApiResponse.badRequest("EBG challan not found.");
        }

        Response<Object> documentResponse;
        try {
            documentResponse = finClientDocument.getEBGChallanDoc(new GetEBGChallanDTO(
                    user.getId(),
                    initiate.getId(),
                    challanUuid,
                    documentUuid
            ));
        } catch (RuntimeException ex) {
            return ApiResponse.internalServerError(ex.getMessage());
        }

        if (documentResponse == null) {
            return ApiResponse.badRequest("Document service returned no response");
        }
        if (!Boolean.TRUE.equals(documentResponse.getStatus())) {
            String message = documentResponse.getMessage() != null && !documentResponse.getMessage().isBlank()
                    ? documentResponse.getMessage()
                    : "Unable to fetch EBG challan document";
            return ApiResponse.badRequest(message);
        }

        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("document", documentResponse.getData());

        return ApiResponse.success("EBG challan document fetched successfully", response);
    }
}
