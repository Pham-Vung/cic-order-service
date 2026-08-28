package vn.gov.cic.cicorderservice.application.excel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.gov.cic.ciccorecommon.exceptions.BadRequestException;
import vn.gov.cic.cicorderservice.api.dto.response.InquiryValidationFileRes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class InquiryRequestExcelProcessor {

    private static final Pattern CCCD_PATTERN = Pattern.compile("^\\d{12}$");
    private static final String EXCEL_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    public InquiryRequestExcelResult parse(MultipartFile file) {
        try (var inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new BadRequestException("Inquiry request file is empty");
            }

            DataFormatter formatter = new DataFormatter();
            HeaderIndexes headers = resolveHeaders(sheet.getRow(0), formatter);
            List<InquiryRequestRow> validRows = new ArrayList<>();
            List<InquiryRequestInvalidRow> invalidRows = new ArrayList<>();

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (isBlankRow(row, formatter)) {
                    continue;
                }

                String subjectName = cellValue(row, headers.nameIndex(), formatter);
                String identityNo = normalizeIdentityNo(cellValue(row, headers.identityNoIndex(), formatter));
                String errorMessage = validateRow(subjectName, identityNo);

                if (errorMessage == null) {
                    validRows.add(new InquiryRequestRow(rowIndex + 1, subjectName, identityNo));
                } else {
                    invalidRows.add(new InquiryRequestInvalidRow(rowIndex + 1, subjectName, identityNo, errorMessage));
                }
            }

            return new InquiryRequestExcelResult(validRows, invalidRows);
        } catch (IOException ex) {
            throw new BadRequestException("Cannot read inquiry request file");
        }
    }

    public InquiryValidationFileRes buildValidFile(List<InquiryRequestRow> rows) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("valid_data");
            writeHeader(sheet.createRow(0), "Họ Và Tên", "CCCD");
            for (int i = 0; i < rows.size(); i++) {
                InquiryRequestRow rowData = rows.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(rowData.subjectName());
                row.createCell(1, CellType.STRING).setCellValue(rowData.identityNo());
            }
            autosize(sheet, 2);
            workbook.write(outputStream);
            return toFileRes("valid_inquiry_request.xlsx", outputStream);
        } catch (IOException ex) {
            throw new BadRequestException("Cannot build valid inquiry request file");
        }
    }

    public InquiryValidationFileRes buildInvalidFile(List<InquiryRequestInvalidRow> rows) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("invalid_data");
            writeHeader(sheet.createRow(0), "Họ Và Tên", "CCCD", "ERROR_MESSAGE");
            for (int i = 0; i < rows.size(); i++) {
                InquiryRequestInvalidRow rowData = rows.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(rowData.subjectName());
                row.createCell(1, CellType.STRING).setCellValue(rowData.identityNo());
                row.createCell(2).setCellValue(rowData.errorMessage());
            }
            autosize(sheet, 3);
            workbook.write(outputStream);
            return toFileRes("invalid_inquiry_request.xlsx", outputStream);
        } catch (IOException ex) {
            throw new BadRequestException("Cannot build invalid inquiry request file");
        }
    }

    private HeaderIndexes resolveHeaders(Row headerRow, DataFormatter formatter) {
        if (headerRow == null) {
            throw new BadRequestException("Inquiry request file header is required");
        }

        Integer nameIndex = null;
        Integer identityNoIndex = null;
        for (Cell cell : headerRow) {
            String header = normalizeHeader(formatter.formatCellValue(cell));
            if ("hovaten".equals(header)) {
                nameIndex = cell.getColumnIndex();
            } else if ("cccd".equals(header)) {
                identityNoIndex = cell.getColumnIndex();
            }
        }

        if (nameIndex == null || identityNoIndex == null) {
            throw new BadRequestException("Inquiry request file must contain Ho Va Ten and CCCD columns");
        }
        return new HeaderIndexes(nameIndex, identityNoIndex);
    }

    private String validateRow(String subjectName, String identityNo) {
        if (!StringUtils.hasText(subjectName)) {
            return "TEN is required";
        }
        if (!StringUtils.hasText(identityNo)) {
            return "CCCD is required";
        }
        if (!CCCD_PATTERN.matcher(identityNo).matches()) {
            return "CCCD must contain exactly 12 digits";
        }
        return null;
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        if (row == null) {
            return true;
        }
        for (Cell cell : row) {
            if (StringUtils.hasText(formatter.formatCellValue(cell))) {
                return false;
            }
        }
        return true;
    }

    private String cellValue(Row row, int cellIndex, DataFormatter formatter) {
        if (row == null) {
            return null;
        }
        Cell cell = row.getCell(cellIndex);
        return cell == null ? null : formatter.formatCellValue(cell).trim();
    }

    private String normalizeIdentityNo(String value) {
        return value == null ? null : value.replaceAll("\\s+", "");
    }

    private String normalizeHeader(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return normalized.replaceAll("[^a-z0-9]", "");
    }

    private void writeHeader(Row row, String... headers) {
        for (int i = 0; i < headers.length; i++) {
            row.createCell(i).setCellValue(headers[i]);
        }
    }

    private void autosize(Sheet sheet, int numberOfColumns) {
        for (int i = 0; i < numberOfColumns; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private InquiryValidationFileRes toFileRes(String fileName, ByteArrayOutputStream outputStream) {
        return new InquiryValidationFileRes(
                fileName,
                EXCEL_CONTENT_TYPE,
                Base64.getEncoder().encodeToString(outputStream.toByteArray())
        );
    }

    private record HeaderIndexes(int nameIndex, int identityNoIndex) {
    }

    public record InquiryRequestRow(int rowNumber, String subjectName, String identityNo) {
    }

    public record InquiryRequestInvalidRow(int rowNumber, String subjectName, String identityNo, String errorMessage) {
    }

    public record InquiryRequestExcelResult(
            List<InquiryRequestRow> validRows,
            List<InquiryRequestInvalidRow> invalidRows
    ) {
        public boolean hasInvalidRows() {
            return !invalidRows.isEmpty();
        }

        public int totalRows() {
            return validRows.size() + invalidRows.size();
        }
    }
}
