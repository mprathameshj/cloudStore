package com.prathamesh.CloudStore.Repository;

import com.prathamesh.CloudStore.Entity.Files;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<Files,String> {

    List<Files> findByOwnerUserId(Long userId);


    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END " +
            "FROM Files f " +
            "WHERE f.fileId = :fileId AND f.owner.userId = :userId")
    boolean doesFileBelongToUser(@Param("fileId") String fileId,
                                 @Param("userId") Long userId);
    @Query("SELECT f.fileUrl FROM Files f WHERE f.owner.userId = :userId AND f.fileId = :fileId")
    Optional<String> findFileUrlByOwnerIdAndFileId(@Param("userId") Long userId,
                                                   @Param("fileId") String fileId);

    @Query("SELECT f.fileUrl FROM Files f WHERE f.fileId = :fileId")
    Optional<String> findFileUrlByFileId(@Param("fileId") String fileId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Files f WHERE f.fileId = :fileId AND f.owner.userId = :userId")
    int deleteByFileIdAndUserId(@Param("fileId") String fileId, @Param("userId") Long userId);
}


