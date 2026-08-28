package vn.gov.cic.cicorderservice.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.cic.ciccorecommon.controllers.BaseCommonController;
import vn.gov.cic.ciccorecommon.factory.ResponseFactory;
import vn.gov.cic.ciccorecommon.factory.ResponseStatus;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryCreationReq;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryFilterReq;
import vn.gov.cic.cicorderservice.application.service.InquiryOrderApplicationService;

@RestController
@RequestMapping("/api/v1/inquiry-orders")
public class InquiryOrderController extends BaseCommonController<InquiryOrderApplicationService> {

    private final ResponseFactory responseFactory;

    protected InquiryOrderController(InquiryOrderApplicationService mainService, ResponseFactory responseFactory) {
        super(mainService);
        this.responseFactory = responseFactory;
    }

    @PostMapping(
            value = "/batch-file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResponseStatus> createBatchFileInquiry(
            @Valid @RequestPart("request") InquiryCreationReq request,
            @RequestPart("file") MultipartFile file
    ) {
        return responseFactory.success(
                getMainService().createBatchFileInquiry(request, file)
        );
    }

    @PostMapping("/admin/search")
    public ResponseEntity<ResponseStatus> getInquiryOrdersForAdmin(
            @RequestBody(required = false) InquiryFilterReq request
    ) {
        return responseFactory.success(
                getMainService().getInquiryOrdersForAdmin(request)
        );
    }

    @PostMapping("/organization/search")
    public ResponseEntity<ResponseStatus> getInquiryOrdersForOrganization(
            @RequestParam("organizationId") Long organizationId,
            @RequestBody(required = false) InquiryFilterReq request
    ) {
        return responseFactory.success(
                getMainService().getInquiryOrdersForOrganization(organizationId, request)
        );
    }

}
