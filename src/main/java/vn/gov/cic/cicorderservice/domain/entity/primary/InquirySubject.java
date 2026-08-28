package vn.gov.cic.cicorderservice.domain.entity.primary;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.cic.ciccorecommon.entities.BaseEntityHasStatus;
import vn.gov.cic.ciccorecommon.entities.BaseHistoricalEntity;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "inquiry_subjects",
        indexes = {
                @Index(name = "idx_inquiry_subjects_inquiry_order_id", columnList = "INQUIRY_ORDER_ID"),
                @Index(name = "idx_inquiry_subjects_cic_code", columnList = "CIC_CODE"),
                @Index(name = "idx_inquiry_subjects_identity_no", columnList = "IDENTITY_NO"),
                @Index(name = "idx_inquiry_subjects_business_registration_no", columnList = "BUSINESS_REGISTRATION_NO"),
                @Index(name = "idx_inquiry_subjects_processing_status", columnList = "PROCESSING_STATUS"),
                @Index(name = "idx_inquiry_subjects_assigned_user_id", columnList = "ASSIGNED_USER_ID")
        }
)
public class InquirySubject extends BaseHistoricalEntity<Long> implements BaseEntityHasStatus<Boolean> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "INQUIRY_ORDER_ID", nullable = false)
    private Long inquiryOrderId;

    @Column(name = "ROW_NO")
    private Integer rowNo;

    @Column(name = "SUBJECT_TYPE", nullable = false, length = 30)
    private String subjectType;

    @Column(name = "SUBJECT_NAME", nullable = false)
    private String subjectName;

    @Column(name = "CIC_CODE", length = 50)
    private String cicCode;

    @Column(name = "TEMPORARY_CIC_CODE", length = 50)
    private String temporaryCicCode;

    @Column(name = "IDENTITY_NO", length = 50)
    private String identityNo;

    @Column(name = "BUSINESS_REGISTRATION_NO", length = 50)
    private String businessRegistrationNo;

    @Column(name = "ESTABLISHMENT_DECISION_NO", length = 50)
    private String establishmentDecisionNo;

    @Column(name = "INVESTMENT_LICENSE_NO", length = 50)
    private String investmentLicenseNo;

    @Column(name = "PROCESSING_STATUS", nullable = false, length = 30)
    private String processingStatus;

    @Column(name = "ASSIGNED_USER_ID")
    private Long assignedUserId;

    @Column(name = "RESPONDED_AT")
    private Instant respondedAt;

    @Builder.Default
    @Column(name = "STATUS", nullable = false)
    private Boolean status = false;

    @Override
    public String getTableName() {
        return "inquiry_subjects";
    }

    @Override
    public Boolean getStatus() {
        return this.status;
    }

    @Override
    public void setStatus(Boolean status) {
        this.status = status;
    }
}
