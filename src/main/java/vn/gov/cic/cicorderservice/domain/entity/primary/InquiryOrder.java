package vn.gov.cic.cicorderservice.domain.entity.primary;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.cic.ciccorecommon.entities.BaseEntityHasStatus;
import vn.gov.cic.ciccorecommon.entities.BaseHistoricalEntity;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "inquiry_orders",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_inquiry_orders_order_id", columnNames = "ORDER_ID"),
                @UniqueConstraint(name = "uk_inquiry_orders_inquiry_code", columnNames = "INQUIRY_CODE")
        },
        indexes = {
                @Index(name = "idx_inquiry_orders_product_id", columnList = "PRODUCT_ID"),
                @Index(name = "idx_inquiry_orders_inquiry_type", columnList = "INQUIRY_TYPE"),
                @Index(name = "idx_inquiry_orders_subject_type", columnList = "SUBJECT_TYPE"),
                @Index(name = "idx_inquiry_orders_provision_status", columnList = "PROVISION_STATUS")
        }
)
public class InquiryOrder extends BaseHistoricalEntity<Long> implements BaseEntityHasStatus<Boolean> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ORDER_ID", nullable = false)
    private Long orderId;

    @Column(name = "INQUIRY_CODE", nullable = false, length = 50)
    private String inquiryCode;

    @Column(name = "REQUESTER_ID")
    private Long requesterId;

    @Column(name = "REQUESTER_USERNAME", length = 100)
    private String requesterUsername;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "CONTRACT_CODE", length = 50)
    private String contractCode;

    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    @Column(name = "PRODUCT_CODE", nullable = false, length = 50)
    private String productCode;

    @Column(name = "PRODUCT_NAME")
    private String productName;

    @Column(name = "INQUIRY_TYPE", nullable = false, length = 30)
    private String inquiryType;

    @Column(name = "SUBJECT_TYPE", nullable = false, length = 30)
    private String subjectType;

    @Column(name = "PURPOSE_CODE", length = 50)
    private String purposeCode;

    @Column(name = "PURPOSE_NAME")
    private String purposeName;

    @Column(name = "REQUEST_FILE_ID")
    private Long requestFileId;

    @Column(name = "PROVISION_STATUS", nullable = false, length = 30)
    private String provisionStatus;

    @Column(name = "TOTAL_SUBJECTS", nullable = false)
    private Integer totalSubjects;

    @Column(name = "VALID_SUBJECTS", nullable = false)
    private Integer validSubjects;

    @Column(name = "INVALID_SUBJECTS", nullable = false)
    private Integer invalidSubjects;

    @Column(name = "ANSWERED_SUBJECTS", nullable = false)
    private Integer answeredSubjects;

    @Builder.Default
    @Column(name = "STATUS", nullable = false)
    private Boolean status = false;

    @Override
    public String getTableName() {
        return "inquiry_orders";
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
