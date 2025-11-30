package com.prathamesh.CloudStore.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor


public class FileShare {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "file_id", nullable = false)
    private Files file;

    private String password;

    @Column(nullable = false)
    private String permission; // READ, WRITE, OWNER


    public void setId(String id) {
        this.id = id;
    }

    public void setFile(Files file) {
        this.file = file;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public String getId() {
        return id;
    }


    public Files getFile() {
        return file;
    }

    public String getPassword() {
        return password;
    }

    public String getPermission() {
        return permission;
    }
}
