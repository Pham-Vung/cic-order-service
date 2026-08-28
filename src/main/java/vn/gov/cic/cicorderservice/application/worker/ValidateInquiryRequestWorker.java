package vn.gov.cic.cicorderservice.application.worker;

import io.camunda.client.annotation.JobWorker;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vn.gov.cic.ciccorecommon.camunda.worker.BaseJobWorker;
import vn.gov.cic.ciccorecommon.factory.ResponseFactory;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryCreationRes;
import vn.gov.cic.cicorderservice.application.service.InquiryOrderApplicationService;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class ValidateInquiryRequestWorker extends BaseJobWorker {

    public static final String JOB_TYPE = "validateInquiryRequestDelegate";

    private final InquiryOrderApplicationService inquiryOrderApplicationService;

    protected ValidateInquiryRequestWorker(
            ResponseFactory responseFactory,
            InquiryOrderApplicationService inquiryOrderApplicationService
    ) {
        super(responseFactory);
        this.inquiryOrderApplicationService = inquiryOrderApplicationService;
    }

    @JobWorker(type = JOB_TYPE, autoComplete = false)
    public void handleValidateInquiryRequest(JobClient client, ActivatedJob job) {
        processJob(client, job);
    }

    @Override
    protected Map<String, Object> execute(ActivatedJob job, Map<String, Object> variables) {
        Long inquiryOrderId = parseInquiryOrderId(variables);
        log.info("Validate inquiry request file: inquiryOrderId={}, jobKey={}", inquiryOrderId, job.getKey());

        InquiryCreationRes result = inquiryOrderApplicationService.validateRequestFile(inquiryOrderId);

        Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("businessKey", String.valueOf(inquiryOrderId));
        outputVariables.put("inquiryOrderId", inquiryOrderId);
        outputVariables.put("fileValid", result.getFileValid());
        outputVariables.put("dataValid", result.getDataValid());
        outputVariables.put("totalSubjects", result.getTotalSubjects());
        outputVariables.put("validSubjects", result.getValidSubjects());
        outputVariables.put("invalidSubjects", result.getInvalidSubjects());
        outputVariables.put("provisionStatus", result.getProvisionStatus());
        return outputVariables;
    }

    private Long parseInquiryOrderId(Map<String, Object> variables) {
        Object value = firstPresent(
                variables.get("businessKey"),
                variables.get("inquiryOrderId"),
                variables.get("YCHT_ID"),
                variables.get("ychtId")
        );
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            return Long.parseLong(text);
        }
        throw new IllegalArgumentException("Missing process variable: businessKey");
    }

    private Object firstPresent(Object... values) {
        for (Object value : values) {
            if (value != null && StringUtils.hasText(value.toString())) {
                return value;
            }
        }
        return null;
    }
}
