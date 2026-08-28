package vn.gov.cic.cicorderservice.application.service;

import org.springframework.web.multipart.MultipartFile;
import vn.gov.cic.ciccorecommon.payloads.BaseListPayload;
import vn.gov.cic.ciccorecommon.services.BaseService;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryCreationReq;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryFilterReq;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryCreationRes;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryRes;

public interface InquiryOrderApplicationService extends BaseService {

    InquiryCreationRes createBatchFileInquiry(
            InquiryCreationReq request,
            MultipartFile file
    );

    BaseListPayload<InquiryRes> getInquiryOrdersForAdmin(InquiryFilterReq request);

    BaseListPayload<InquiryRes> getInquiryOrdersForOrganization(Long organizationId, InquiryFilterReq request);

    InquiryCreationRes validateRequestFile(Long inquiryOrderId);
}
