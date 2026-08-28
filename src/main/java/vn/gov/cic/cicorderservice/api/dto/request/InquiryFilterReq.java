package vn.gov.cic.cicorderservice.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.cic.cicorderservice.shared.enumeration.InquiryType;
import vn.gov.cic.cicorderservice.shared.enumeration.ProvisionStatus;
import vn.gov.cic.cicorderservice.shared.enumeration.SubjectType;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryFilterReq {
    private InquiryType inquiryType;
    private LocalDateTime inquiryFromDateTime;
    private LocalDateTime inquiryToDateTime;
    private Long productId;
    private ProvisionStatus provisionStatus;
    private SubjectType subjectType; // loại khách hàng
    private Long requesterId; // người hỏi
    private Long requestFileId;
    private Long assigneeId; // người xủ lý
}
