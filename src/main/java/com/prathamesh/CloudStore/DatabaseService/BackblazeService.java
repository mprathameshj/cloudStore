package com.prathamesh.CloudStore.DatabaseService;
import com.prathamesh.CloudStore.Entity.Files;
import com.prathamesh.CloudStore.Repository.FileRepository;
import com.prathamesh.CloudStore.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class BackblazeService {

    @Value("${b2.bucket}")
    private String bucketNameDB;

    private final String bucket="clouddataPrathamesh";

    private final S3Client s3Client;
    private final UserRepository userRepository;
    private final FileRepository fileRepository;


    public void uploadFile(String folderName, MultipartFile file) throws IOException {

        String key=folderName + "/" + file.getOriginalFilename();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketNameDB)
                .key(key)
                .build();

        s3Client.putObject(putObjectRequest,
                software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes()));

        //save file metadata in mysql
        Files newFile=new Files();
        newFile.setFileName(file.getOriginalFilename());
        newFile.setFileUrl(key);
        newFile.setType(file.getContentType());
        newFile.setFileSize(file.getSize());
        userRepository.findById(Long.parseLong(folderName)).ifPresent(newFile::setOwner);

        fileRepository.save(newFile);
    }

    public byte[] downloadFile(String fileKey) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketNameDB)
                .key(fileKey)
                .build();

        try (ResponseInputStream<GetObjectResponse> s3Object =
                     s3Client.getObject(getObjectRequest)) {
            return s3Object.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        }
    }


    public void deleteFile(String fileKey) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketNameDB)  // bucket name
                    .key(fileKey)          // file path inside bucket
                    .build();

            s3Client.deleteObject(deleteObjectRequest);

        } catch (Exception e) {
            throw new RuntimeException("Error deleting file from Backblaze: " + e.getMessage(), e);
        }
    }


}

