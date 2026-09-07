package vn.gov.cic.cicorderservice.infrastructure.repository.primary;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.gov.cic.ciccorecommon.repositories.BaseRepository;
import vn.gov.cic.cicorderservice.domain.entity.primary.InquiryOrder;

import java.time.LocalDateTime;
import java.util.List;

public interface InquiryOrderRepository extends BaseRepository<InquiryOrder, Long> {

    @Query("""
            SELECT io
            FROM InquiryOrder io
            JOIN OrderEntity o ON o.id = io.orderId
            WHERE (:organizationId IS NULL OR o.organizationId = :organizationId)
              AND (:inquiryType IS NULL OR io.inquiryType = :inquiryType)
              AND (:fromDate IS NULL OR io.createdDate >= :fromDate)
              AND (:toDate IS NULL OR io.createdDate <= :toDate)
              AND (:productId IS NULL OR io.productId = :productId)
              AND (:provisionStatus IS NULL OR io.provisionStatus = :provisionStatus)
              AND (:subjectType IS NULL OR io.subjectType = :subjectType)
              AND (:requesterId IS NULL OR io.requesterId = :requesterId)
              AND (:requestFileId IS NULL OR io.requestFileId = :requestFileId)
              AND (:assigneeId IS NULL OR o.currentAssigneeId = :assigneeId)
            ORDER BY io.createdDate DESC
            """)
    List<InquiryOrder> searchInquiryOrders(
            @Param("organizationId") Long organizationId,
            @Param("inquiryType") String inquiryType,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("productId") Long productId,
            @Param("provisionStatus") String provisionStatus,
            @Param("subjectType") String subjectType,
            @Param("requesterId") Long requesterId,
            @Param("requestFileId") Long requestFileId,
            @Param("assigneeId") Long assigneeId
    );
}
