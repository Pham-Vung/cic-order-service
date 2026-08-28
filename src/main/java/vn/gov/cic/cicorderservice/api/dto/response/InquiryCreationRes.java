package vn.gov.cic.cicorderservice.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import vn.gov.cic.ciccorecommon.payloads.BaseHistoricalPayload;
import vn.gov.cic.ciccorecommon.payloads.BasePayloadHasId;
import vn.gov.cic.ciccorecommon.payloads.BasePayloadHasStatus;
import vn.gov.cic.ciccorecommon.payloads.BasePayloadHasVersion;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InquiryCreationRes extends BaseHistoricalPayload
        implements BasePayloadHasId<Long>, BasePayloadHasStatus<Boolean>, BasePayloadHasVersion {

    private Long id;
    private Long orderId;
    private String orderCode;
    private Long inquiryOrderId;
    private String inquiryCode;
    private Long requestFileId;
    private String fileId;
    private String fileName;
    private String inquiryType;
    private String subjectType;
    private String provisionStatus;
    private Integer totalSubjects;
    private Integer validSubjects;
    private Integer invalidSubjects;
    private Integer answeredSubjects;
    private Boolean status;
    private Long version;
    private Boolean created;
    private Boolean fileValid;
    private Boolean dataValid;
    private String businessKey;
    private String processInstanceId;
    private String activeTaskId;
    private String activeTaskDefKey;
    private InquiryValidationFileRes validDataFile;
    private InquiryValidationFileRes invalidDataFile;
}
