package vn.gov.cic.cicorderservice.domain.entity.primary;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "order_files",
        indexes = {
                @Index(name = "idx_order_files_order_id", columnList = "ORDER_ID"),
                @Index(name = "idx_order_files_subject_id", columnList = "SUBJECT_ID"),
                @Index(name = "idx_order_files_parent_file_id", columnList = "PARENT_FILE_ID"),
                @Index(name = "idx_order_files_file_type", columnList = "FILE_TYPE")
        }
)
public class OrderFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ORDER_ID", nullable = false)
    private Long orderId;

    @Column(name = "SUBJECT_ID")
    private Long subjectId;

    @Column(name = "PARENT_FILE_ID")
    private Long parentFileId;

    @Column(name = "FILE_TYPE", nullable = false, length = 30)
    private String fileType;

    @Column(name = "FILE_ID", nullable = false, length = 100)
    private String fileId;

    @Column(name = "FILE_NAME", nullable = false)
    private String fileName;

    @Column(name = "FILE_EXTENSION", length = 20)
    private String fileExtension;

    @Column(name = "FILE_SIZE")
    private Long fileSize;

    @Column(name = "CONTENT_TYPE", length = 100)
    private String contentType;

    @Column(name = "STORAGE_KEY", length = 500)
    private String storageKey;

    @Column(name = "UPLOADED_BY", length = 100)
    private String uploadedBy;

    @Column(name = "UPLOADED_AT", nullable = false)
    private Instant uploadedAt;
}
