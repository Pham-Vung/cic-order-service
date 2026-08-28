package vn.gov.cic.cicorderservice.application.validator;

import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.cic.ciccorecommon.exceptions.BadRequestException;
import vn.gov.cic.ciccorecommon.validator.AbstractFileValidator;

import java.io.IOException;
import java.util.Set;

@Component
public class InquiryRequestExcelValidator extends AbstractFileValidator {

    private static final Set<String> EXCEL_EXTENSIONS = Set.of("xls", "xlsx");

    @Override
    public String supportedType() {
        return "INQUIRY_REQUEST";
    }

    @Override
    public String directory() {
        return "inquiries";
    }

    @Override
    public boolean isPublic() {
        return false;
    }

    @Override
    protected Set<String> allowedExtensions() {
        return EXCEL_EXTENSIONS;
    }

    @Override
    protected RuntimeException invalidExtensionException(String ext) {
        return new BadRequestException("Invalid file format. Excel file is required");
    }

    @Override
    protected void validateContent(MultipartFile file) {
        try (var inputStream = file.getInputStream();
             var ignored = WorkbookFactory.create(inputStream)) {
            // Open workbook to make sure the binary content is a real Excel file.
        } catch (IOException | RuntimeException ex) {
            throw new BadRequestException("Invalid file format. Excel file is required");
        }
    }
}
