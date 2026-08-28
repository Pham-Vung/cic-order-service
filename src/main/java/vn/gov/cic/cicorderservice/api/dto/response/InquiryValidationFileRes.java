package vn.gov.cic.cicorderservice.api.dto.response;

import vn.gov.cic.ciccorecommon.payloads.BasePayload;

public record InquiryValidationFileRes(
        String fileName,
        String contentType,
        String base64Content
) implements BasePayload {
}
