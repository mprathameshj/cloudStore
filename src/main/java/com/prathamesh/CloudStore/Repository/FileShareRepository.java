package com.prathamesh.CloudStore.Repository;

import com.prathamesh.CloudStore.Entity.FileShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FileShareRepository extends JpaRepository<FileShare,String> {

    Optional<FileShare> findByFile_FileId(String fileId);


    // This will fetch only the fileId from the Files entity
    @Query("SELECT fs.file.fileId FROM FileShare fs WHERE fs.id = :shareId")
    Optional<String> findFileIdByShareId(@Param("shareId") String shareId);
}
