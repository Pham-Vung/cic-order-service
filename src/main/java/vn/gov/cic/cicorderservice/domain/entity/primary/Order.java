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

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "OrderEntity")
@Table(
        name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_orders_order_code", columnNames = "ORDER_CODE")
        },
        indexes = {
                @Index(name = "idx_orders_order_type", columnList = "ORDER_TYPE"),
                @Index(name = "idx_orders_organization_id", columnList = "ORGANIZATION_ID"),
                @Index(name = "idx_orders_status", columnList = "STATUS_ORDER"),
                @Index(name = "idx_orders_current_assignee_id", columnList = "CURRENT_ASSIGNEE_ID")
        }
)
public class Order extends BaseHistoricalEntity<Long> implements BaseEntityHasStatus<Boolean> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ORDER_CODE", nullable = false, length = 50)
    private String orderCode;

    @Column(name = "ORDER_TYPE", nullable = false, length = 30)
    private String orderType;

    @Column(name = "ORGANIZATION_ID", nullable = false)
    private Long organizationId;

    @Column(name = "ORGANIZATION_CODE", nullable = false, length = 50)
    private String organizationCode;

    @Column(name = "ORGANIZATION_NAME", nullable = false)
    private String organizationName;

    @Column(name = "CHANNEL", nullable = false, length = 20)
    private String channel;

    @Column(name = "STATUS_ORDER", nullable = false, length = 30)
    private String statusOrder;

    @Column(name = "CURRENT_DEPARTMENT_ID")
    private Long currentDepartmentId;

    @Column(name = "CURRENT_ASSIGNEE_ID")
    private Long currentAssigneeId;

    @Column(name = "SUBMITTED_AT")
    private Instant submittedAt;

    @Column(name = "COMPLETED_AT")
    private Instant completedAt;

    @Column(name = "CANCELLED_AT")
    private Instant cancelledAt;

    @Builder.Default
    @Column(name = "STATUS", nullable = false)
    private Boolean status = false;

    @Override
    public String getTableName() {
        return "orders";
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
