package vn.gov.cic.cicorderservice.application.excel;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import vn.gov.cic.cicorderservice.application.validator.InquiryRequestExcelValidator;

import java.nio.file.Files;
import java.nio.file.Path;

class InquiryRequestExcelProcessorTest {

    private final InquiryRequestExcelValidator validator = new InquiryRequestExcelValidator();
    private final InquiryRequestExcelProcessor processor = new InquiryRequestExcelProcessor();

    @Test
    void printValidAndInvalidRowsFromSampleFile() throws Exception {
        Path filePath = Path.of("mau_yeu_cau_hoi_tin.xlsx");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                filePath.getFileName().toString(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                Files.readAllBytes(filePath)
        );

        validator.validate(file);
        InquiryRequestExcelProcessor.InquiryRequestExcelResult result = processor.parse(file);

        System.out.println("===== EXCEL VALIDATION RESULT =====");
        System.out.println("Total rows: " + result.totalRows());
        System.out.println("Valid rows: " + result.validRows().size());
        for (InquiryRequestExcelProcessor.InquiryRequestRow row : result.validRows()) {
            System.out.printf(
                    "  Row %d | name=%s | cccd=%s%n",
                    row.rowNumber(),
                    row.subjectName(),
                    row.identityNo()
            );
        }

        System.out.println("Invalid rows: " + result.invalidRows().size());
        for (InquiryRequestExcelProcessor.InquiryRequestInvalidRow row : result.invalidRows()) {
            System.out.printf(
                    "  Row %d | name=%s | cccd=%s | error=%s%n",
                    row.rowNumber(),
                    row.subjectName(),
                    row.identityNo(),
                    row.errorMessage()
            );
        }
        System.out.println("===================================");
    }
}
