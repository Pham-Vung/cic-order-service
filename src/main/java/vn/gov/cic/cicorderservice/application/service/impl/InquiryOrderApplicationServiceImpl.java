package vn.gov.cic.cicorderservice.application.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.cic.ciccorecommon.exceptions.BadRequestException;
import vn.gov.cic.ciccorecommon.payloads.BaseListPayload;
import vn.gov.cic.ciccorecommon.storage.dto.FileUploadResponse;
import vn.gov.cic.ciccorecommon.storage.port.FileStoragePort;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryCreationReq;
import vn.gov.cic.cicorderservice.api.dto.request.InquiryFilterReq;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryCreationRes;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryRes;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryValidationFileRes;
import vn.gov.cic.cicorderservice.application.excel.InquiryRequestExcelProcessor;
import vn.gov.cic.cicorderservice.application.excel.InquiryRequestExcelProcessor.InquiryRequestExcelResult;
import vn.gov.cic.cicorderservice.application.excel.InquiryRequestExcelProcessor.InquiryRequestRow;
import vn.gov.cic.cicorderservice.application.service.InquiryOrderApplicationService;
import vn.gov.cic.cicorderservice.application.validator.InquiryRequestExcelValidator;
import vn.gov.cic.cicorderservice.domain.entity.primary.InquiryOrder;
import vn.gov.cic.cicorderservice.domain.entity.primary.InquirySubject;
import vn.gov.cic.cicorderservice.domain.entity.primary.Order;
import vn.gov.cic.cicorderservice.domain.entity.primary.OrderFile;
import vn.gov.cic.cicorderservice.infrastructure.repository.primary.InquiryOrderRepository;
import vn.gov.cic.cicorderservice.infrastructure.repository.primary.InquirySubjectRepository;
import vn.gov.cic.cicorderservice.infrastructure.repository.primary.OrderFileRepository;
import vn.gov.cic.cicorderservice.infrastructure.repository.primary.OrderRepository;
import vn.gov.cic.cicorderservice.shared.enumeration.InquiryType;
import vn.gov.cic.cicorderservice.shared.enumeration.ProvisionStatus;
import vn.gov.cic.cicorderservice.shared.enumeration.SubjectType;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InquiryOrderApplicationServiceImpl implements InquiryOrderApplicationService {

    private static final String ORDER_TYPE_INQUIRY = "INQUIRY";
    private static final String ORDER_STATUS_RECEIVED = "RECEIVED";
    private static final String PROVISION_STATUS_RECEIVED = "RECEIVED";
    private static final String FILE_TYPE_INQUIRY_REQUEST = "INQUIRY_REQUEST";
    private static final String FILE_TYPE_INQUIRY_VALID_DATA = "INQUIRY_VALID_DATA";
    private static final String FILE_TYPE_INQUIRY_INVALID_DATA = "INQUIRY_INVALID_DATA";
    private static final String SUBJECT_PROCESSING_STATUS_RECEIVED = "RECEIVED";
    private static final String DEFAULT_CHANNEL = "WEB";
    private static final String MAIN_PROCESS_DEF_KEY = "main-process";
    private static final String FIRST_TASK_DEF_KEY = "VALIDATE_INQUIRY_REQUEST";

    private final InquiryRequestExcelValidator inquiryRequestExcelValidator;
    private final InquiryRequestExcelProcessor inquiryRequestExcelProcessor;
    private final FileStoragePort fileStoragePort;
    private final OrderRepository orderRepository;
    private final InquiryOrderRepository inquiryOrderRepository;
    private final InquirySubjectRepository inquirySubjectRepository;
    private final OrderFileRepository orderFileRepository;

    @Override
    @Transactional
    public InquiryCreationRes createBatchFileInquiry(
            InquiryCreationReq request,
            MultipartFile file
    ) {
        validateFile(file);
        inquiryRequestExcelValidator.validate(file);

        String suffix = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
        String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String orderCode = "ORD-" + suffix + "-" + randomPart;
        String inquiryCode = "INQ-" + suffix + "-" + randomPart;
        String fileId = UUID.randomUUID().toString();
        String storageKey = buildStorageKey(orderCode, fileId, file.getOriginalFilename());

        Order order = orderRepository.save(Order.builder()
                .orderCode(orderCode)
                .orderType(ORDER_TYPE_INQUIRY)
                .organizationId(request.getOrganizationId())
                .organizationCode(request.getOrganizationCode())
                .organizationName(request.getOrganizationName())
                .channel(DEFAULT_CHANNEL)
                .statusOrder(ORDER_STATUS_RECEIVED)
                .submittedAt(Instant.now())
                .build());

        InquiryOrder inquiryOrder = inquiryOrderRepository.save(InquiryOrder.builder()
                .orderId(order.getId())
                .inquiryCode(inquiryCode)
                .requesterId(request.getRequesterId())
                .requesterUsername(request.getRequesterUsername())
                .contractId(request.getContractId())
                .contractCode(request.getContractCode())
                .productId(request.getProductId())
                .productCode(request.getProductCode())
                .productName(request.getProductName())
                .inquiryType(InquiryType.BATCH_FILE.name())
                .subjectType(request.getSubjectType().name())
                .purposeCode(request.getPurposeCode())
                .purposeName(request.getPurposeName())
                .provisionStatus(PROVISION_STATUS_RECEIVED)
                .totalSubjects(0)
                .validSubjects(0)
                .invalidSubjects(0)
                .answeredSubjects(0)
                .build());

        FileUploadResponse uploadResponse = fileStoragePort.uploadFile(file, storageKey, false);

        OrderFile orderFile = orderFileRepository.save(OrderFile.builder()
                .orderId(order.getId())
                .fileType(FILE_TYPE_INQUIRY_REQUEST)
                .fileId(fileId)
                .fileName(uploadResponse.getFileName())
                .fileExtension(resolveExtension(file.getOriginalFilename()))
                .fileSize(uploadResponse.getFileSize())
                .contentType(file.getContentType())
                .storageKey(uploadResponse.getFilePath())
                .uploadedBy(request.getRequesterUsername())
                .uploadedAt(Instant.now())
                .build());

        inquiryOrder.setRequestFileId(orderFile.getId());
        inquiryOrder = inquiryOrderRepository.save(inquiryOrder);
        MainProcessStartResult processStartResult = startMainProcessMock(inquiryOrder.getId());

        return InquiryCreationRes.builder()
                .id(inquiryOrder.getId())
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .inquiryOrderId(inquiryOrder.getId())
                .inquiryCode(inquiryOrder.getInquiryCode())
                .requestFileId(orderFile.getId())
                .fileId(orderFile.getFileId())
                .fileName(orderFile.getFileName())
                .inquiryType(inquiryOrder.getInquiryType())
                .subjectType(inquiryOrder.getSubjectType())
                .provisionStatus(inquiryOrder.getProvisionStatus())
                .totalSubjects(inquiryOrder.getTotalSubjects())
                .validSubjects(inquiryOrder.getValidSubjects())
                .invalidSubjects(inquiryOrder.getInvalidSubjects())
                .answeredSubjects(inquiryOrder.getAnsweredSubjects())
                .status(inquiryOrder.getStatus())
                .version(inquiryOrder.getVersion())
                .created(true)
                .fileValid(true)
                .dataValid(null)
                .businessKey(processStartResult.businessKey())
                .processInstanceId(processStartResult.processInstanceId())
                .activeTaskId(processStartResult.activeTaskId())
                .activeTaskDefKey(processStartResult.activeTaskDefKey())
                .build();
    }

    @Override
    @Transactional
    public InquiryCreationRes validateRequestFile(Long inquiryOrderId) {
        InquiryOrder inquiryOrder = inquiryOrderRepository.findById(inquiryOrderId)
                .orElseThrow(() -> new BadRequestException("Inquiry order is not found"));
        if (inquiryOrder.getRequestFileId() == null) {
            throw new BadRequestException("Inquiry request file is not found");
        }

        OrderFile requestFile = orderFileRepository.findById(inquiryOrder.getRequestFileId())
                .orElseThrow(() -> new BadRequestException("Inquiry request file is not found"));
        if (!StringUtils.hasText(requestFile.getStorageKey())) {
            throw new BadRequestException("Inquiry request file storage key is required");
        }

        MultipartFile downloadedFile = downloadAsMultipartFile(requestFile);
        InquiryRequestExcelResult excelResult;
        try {
            inquiryRequestExcelValidator.validate(downloadedFile);
            excelResult = inquiryRequestExcelProcessor.parse(downloadedFile);
        } catch (RuntimeException ex) {
            sendInvalidInquiryRequestNotificationMock(
                    inquiryOrder,
                    "File yeu cau hoi tin khong dung dinh dang Excel hoac khong doc duoc du lieu"
            );
            throw ex;
        }

        inquiryOrder.setTotalSubjects(excelResult.totalRows());
        inquiryOrder.setValidSubjects(excelResult.validRows().size());
        inquiryOrder.setInvalidSubjects(excelResult.invalidRows().size());
        inquiryOrder.setAnsweredSubjects(0);

        InquiryValidationFileRes validDataFile = null;
        InquiryValidationFileRes invalidDataFile = null;
        if (excelResult.hasInvalidRows()) {
            validDataFile = uploadValidationResultFile(
                    inquiryOrder,
                    requestFile,
                    inquiryRequestExcelProcessor.buildValidFile(excelResult.validRows()),
                    FILE_TYPE_INQUIRY_VALID_DATA
            );
            invalidDataFile = uploadValidationResultFile(
                    inquiryOrder,
                    requestFile,
                    inquiryRequestExcelProcessor.buildInvalidFile(excelResult.invalidRows()),
                    FILE_TYPE_INQUIRY_INVALID_DATA
            );
            sendInvalidInquiryRequestNotificationMock(
                    inquiryOrder,
                    "File yeu cau hoi tin co du lieu khong hop le"
            );
        } else {
            processValidInquiryRequestFile(inquiryOrder, excelResult.validRows());
        }
        inquiryOrder = inquiryOrderRepository.save(inquiryOrder);

        return buildValidationResponse(inquiryOrder, requestFile, validDataFile, invalidDataFile);
    }

    private MultipartFile downloadAsMultipartFile(OrderFile requestFile) {
        try {
            Resource resource = fileStoragePort.downloadFile(requestFile.getStorageKey(), false);
            return new StoredMultipartFile(
                    "file",
                    requestFile.getFileName(),
                    requestFile.getContentType(),
                    resource.getInputStream().readAllBytes()
            );
        } catch (IOException ex) {
            throw new BadRequestException("Cannot read inquiry request file from storage");
        }
    }

    private InquiryValidationFileRes uploadValidationResultFile(
            InquiryOrder inquiryOrder,
            OrderFile requestFile,
            InquiryValidationFileRes fileResult,
            String fileType
    ) {
        byte[] content = Base64.getDecoder().decode(fileResult.base64Content());
        String fileId = UUID.randomUUID().toString();
        MultipartFile resultFile = new StoredMultipartFile(
                "file",
                fileResult.fileName(),
                fileResult.contentType(),
                content
        );
        String storageKey = buildStorageKey("INQ-" + inquiryOrder.getId(), fileId, fileResult.fileName());
        FileUploadResponse uploadResponse = fileStoragePort.uploadFile(resultFile, storageKey, false);

        orderFileRepository.save(OrderFile.builder()
                .orderId(inquiryOrder.getOrderId())
                .parentFileId(requestFile.getId())
                .fileType(fileType)
                .fileId(fileId)
                .fileName(uploadResponse.getFileName())
                .fileExtension(resolveExtension(fileResult.fileName()))
                .fileSize(uploadResponse.getFileSize())
                .contentType(fileResult.contentType())
                .storageKey(uploadResponse.getFilePath())
                .uploadedBy(inquiryOrder.getRequesterUsername())
                .uploadedAt(Instant.now())
                .build());

        return fileResult;
    }

    private void processValidInquiryRequestFile(InquiryOrder inquiryOrder, List<InquiryRequestRow> validRows) {
        inquiryOrder.setProvisionStatus(ProvisionStatus.PROCESSING.name());
        saveInquirySubjects(inquiryOrder, validRows);
    }

    private void saveInquirySubjects(InquiryOrder inquiryOrder, List<InquiryRequestRow> validRows) {
        List<InquirySubject> subjects = validRows.stream()
                .map(row -> InquirySubject.builder()
                        .inquiryOrderId(inquiryOrder.getId())
                        .rowNo(row.rowNumber())
                        .subjectType(inquiryOrder.getSubjectType())
                        .subjectName(row.subjectName())
                        .identityNo(row.identityNo())
                        .processingStatus(SUBJECT_PROCESSING_STATUS_RECEIVED)
                        .build())
                .toList();
        inquirySubjectRepository.saveAll(subjects);
    }

    private void sendInvalidInquiryRequestNotificationMock(InquiryOrder inquiryOrder, String reason) {
        log.info(
                "[MOCK_NOTIFY] Send invalid inquiry request notification: inquiryOrderId={}, inquiryCode={}, organization/requester={}, reason={}",
                inquiryOrder.getId(),
                inquiryOrder.getInquiryCode(),
                inquiryOrder.getRequesterUsername(),
                reason
        );
    }

    private InquiryCreationRes buildValidationResponse(
            InquiryOrder inquiryOrder,
            OrderFile requestFile,
            InquiryValidationFileRes validDataFile,
            InquiryValidationFileRes invalidDataFile
    ) {
        return InquiryCreationRes.builder()
                .id(inquiryOrder.getId())
                .orderId(inquiryOrder.getOrderId())
                .inquiryOrderId(inquiryOrder.getId())
                .inquiryCode(inquiryOrder.getInquiryCode())
                .requestFileId(requestFile.getId())
                .fileId(requestFile.getFileId())
                .fileName(requestFile.getFileName())
                .inquiryType(inquiryOrder.getInquiryType())
                .subjectType(inquiryOrder.getSubjectType())
                .provisionStatus(inquiryOrder.getProvisionStatus())
                .totalSubjects(inquiryOrder.getTotalSubjects())
                .validSubjects(inquiryOrder.getValidSubjects())
                .invalidSubjects(inquiryOrder.getInvalidSubjects())
                .answeredSubjects(inquiryOrder.getAnsweredSubjects())
                .status(inquiryOrder.getStatus())
                .version(inquiryOrder.getVersion())
                .created(true)
                .fileValid(true)
                .dataValid(inquiryOrder.getInvalidSubjects() == 0)
                .validDataFile(validDataFile)
                .invalidDataFile(invalidDataFile)
                .businessKey(String.valueOf(inquiryOrder.getId()))
                .build();
    }

    private MainProcessStartResult startMainProcessMock(Long inquiryOrderId) {
        String businessKey = String.valueOf(inquiryOrderId);
        String processIdSuffix = UUID.randomUUID().toString();
        return new MainProcessStartResult(
                businessKey,
                MAIN_PROCESS_DEF_KEY + "-" + businessKey + "-" + processIdSuffix,
                "task-" + businessKey + "-" + UUID.randomUUID(),
                FIRST_TASK_DEF_KEY
        );
    }

    private record MainProcessStartResult(
            String businessKey,
            String processInstanceId,
            String activeTaskId,
            String activeTaskDefKey
    ) {
    }

    @Override
    @Transactional(readOnly = true)
    public BaseListPayload<InquiryRes> getInquiryOrdersForAdmin(InquiryFilterReq request) {
        return searchInquiryOrders(null, request);
    }

    @Override
    @Transactional(readOnly = true)
    public BaseListPayload<InquiryRes> getInquiryOrdersForOrganization(Long organizationId, InquiryFilterReq request) {
        if (organizationId == null) {
            throw new BadRequestException("Organization id is required");
        }
        return searchInquiryOrders(organizationId, request);
    }

    private BaseListPayload<InquiryRes> searchInquiryOrders(Long organizationId, InquiryFilterReq request) {
        InquiryFilterReq filter = request == null ? InquiryFilterReq.builder().build() : request;
        List<InquiryOrder> inquiryOrders = inquiryOrderRepository.searchInquiryOrders(
                organizationId,
                enumName(filter.getInquiryType()),
                filter.getInquiryFromDateTime(),
                filter.getInquiryToDateTime(),
                filter.getProductId(),
                enumName(filter.getProvisionStatus()),
                enumName(filter.getSubjectType()),
                filter.getRequesterId(),
                filter.getRequestFileId(),
                filter.getAssigneeId()
        );

        Map<Long, OrderFile> orderFilesById = loadOrderFilesById(inquiryOrders);
        List<InquiryRes> results = inquiryOrders.stream()
                .map(inquiryOrder -> toInquiryRes(inquiryOrder, orderFilesById.get(inquiryOrder.getRequestFileId())))
                .toList();

        BaseListPayload<InquiryRes> response = new BaseListPayload<>(results);
        response.setTotalElements((long) results.size());
        response.setTotalPages(1);
        response.setCurrentPage(1);
        response.setPageSize(results.size());
        return response;
    }

    private Map<Long, OrderFile> loadOrderFilesById(List<InquiryOrder> inquiryOrders) {
        List<Long> fileIds = inquiryOrders.stream()
                .map(InquiryOrder::getRequestFileId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (fileIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return orderFileRepository.findAllByIdIn(fileIds).stream()
                .collect(Collectors.toMap(OrderFile::getId, Function.identity()));
    }

    private InquiryRes toInquiryRes(InquiryOrder inquiryOrder, OrderFile orderFile) {
        return InquiryRes.builder()
                .id(inquiryOrder.getId())
                .inquiryDate(inquiryOrder.getCreatedDate())
                .subjectType(parseEnum(SubjectType.class, inquiryOrder.getSubjectType()))
                .productName(inquiryOrder.getProductName())
                .provisionStatus(parseEnum(ProvisionStatus.class, inquiryOrder.getProvisionStatus()))
                .requesterUsername(inquiryOrder.getRequesterUsername())
                .fileName(orderFile == null ? null : orderFile.getFileName())
                .assigneeName(null)
                .build();
    }

    private String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }

    private <T extends Enum<T>> T parseEnum(Class<T> enumType, String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Inquiry request file is required");
        }
    }

    private String resolveExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return null;
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(dotIndex + 1);
    }

    private String buildStorageKey(String orderCode, String fileId, String fileName) {
        String extension = resolveExtension(fileName);
        String storedFileName = StringUtils.hasText(extension) ? fileId + "." + extension : fileId;
        return "inquiries/" + orderCode + "/" + storedFileName;
    }

    private record StoredMultipartFile(
            String name,
            String originalFilename,
            String contentType,
            byte[] bytes
    ) implements MultipartFile {

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return bytes.length == 0;
        }

        @Override
        public long getSize() {
            return bytes.length;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(bytes);
        }

        @Override
        public byte[] getBytes() {
            return bytes;
        }

        @Override
        public void transferTo(java.io.File dest) {
            throw new UnsupportedOperationException("File transfer is not supported");
        }
    }
}
