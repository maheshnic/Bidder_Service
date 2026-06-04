package com.nic.bidder.service.Entity.Enlistment;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "enlistment_document", schema = "enlistment")
public class EnlistmentDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private EnlistmentDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "enlistment_document_uuid", nullable = false)
    private String enlistmentDocumentUuid;

    @Column(name = "bank_document_uuid", nullable = false)
    private String bankDocumentUuid;

    @Column(name = "aadhaar_card_doc_uuid", nullable = false)
    private String aadhaarCardDocUuid;

    @Column(name = "pan_card_doc_uuid", nullable = false)
    private String panCardDocUuid;
}
