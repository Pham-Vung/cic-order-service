package vn.gov.cic.cicorderservice.api.dto.response;

import lombok.Builder;
import lombok.Data;
import vn.gov.cic.ciccorecommon.payloads.BasePayload;
import vn.gov.cic.cicorderservice.shared.enumeration.ProvisionStatus;
import vn.gov.cic.cicorderservice.shared.enumeration.SubjectType;

import java.time.LocalDateTime;

@Builder
@Data
public class InquiryRes implements BasePayload {
    private Long id;
    private LocalDateTime inquiryDate;
    private SubjectType subjectType;
    private String productName;
    private ProvisionStatus provisionStatus;
    private String requesterUsername;
    private String fileName;
    private String assigneeName;
}
