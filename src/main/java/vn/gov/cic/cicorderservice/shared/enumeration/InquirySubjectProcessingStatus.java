package vn.gov.cic.cicorderservice.shared.enumeration;

public enum InquirySubjectProcessingStatus {
    PENDING,                // Chờ xử lý
    DATA_NORMALIZING,       // Đang chuẩn hóa dữ liệu
    AGGREGATED,             // Đã tổng hợp
    AGGREGATION_STOPPED     // Dừng tổng hợp
}
