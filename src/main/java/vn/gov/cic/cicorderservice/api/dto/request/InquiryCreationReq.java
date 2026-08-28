package vn.gov.cic.cicorderservice.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.cic.cicorderservice.shared.enumeration.InquiryType;
import vn.gov.cic.cicorderservice.shared.enumeration.SubjectType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryCreationReq {

    @NotNull
    private InquiryType inquiryType;

    @NotNull
    private SubjectType subjectType;

    @NotNull
    private Long organizationId;

    @NotBlank
    private String organizationCode;

    @NotBlank
    private String organizationName;

    private Long requesterId;

    private String requesterUsername;

    private Long contractId;

    private String contractCode;

    @NotNull
    private Long productId;

    @NotBlank
    private String productCode;

    private String productName;

    @NotBlank
    private String purposeCode;

    private String purposeName;

    private Integer totalSubjects;
}
