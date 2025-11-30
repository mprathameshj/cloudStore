package com.prathamesh.CloudStore.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Files")
public class Files {

    public String getFileId() {
        return fileId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String fileId;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileUrl;

    @Column(nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    private String type;

    private Long fileSize;

    // Many files can belong to one user
    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", referencedColumnName = "user_id",nullable = false)  // foreign key
    private AppUser owner;


    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public void setOwner(AppUser owner) {
        this.owner = owner;
    }
}
