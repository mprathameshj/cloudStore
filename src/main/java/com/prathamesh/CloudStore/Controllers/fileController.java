package com.prathamesh.CloudStore.Controllers;


import com.prathamesh.CloudStore.DatabaseService.BackblazeService;
import com.prathamesh.CloudStore.Entity.Files;
import com.prathamesh.CloudStore.Repository.FileRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/files")
public class fileController {

    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${b2.bucket}")
    private String bucketName;


    private final BackblazeService backblazeService;
    private final FileRepository fileRepository;

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,@RequestHeader("Authorization") String authHeader) {
        try {

            // 1. Extract token from header
            String token = authHeader.replace("Bearer ", "");

            // 2. Get claims (decode token)
            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET)  // your same secret
                    .parseClaimsJws(token)
                    .getBody();

            // 3. Extract userId
            Long userId = claims.get("id", Long.class);


            backblazeService.uploadFile(userId.toString(),file);

        } catch (Exception e) {
            return "Upload failed: " + e.getMessage();
        }

        return "ok";
    }


    //load all files for a user
    @GetMapping("/load")
    public ResponseEntity<?> load_all_files(@RequestHeader("Authorization") String jwt){

        try{
            String token = jwt.replace("Bearer ", "");

            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET)  // your same secret
                    .parseClaimsJws(token)
                    .getBody();

            Long userId = claims.get("id", Long.class);

            List<Files> data=fileRepository.findByOwnerUserId(userId);

            return new ResponseEntity<>(data,HttpStatus.OK);

        }catch (Exception e){
            return  new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/openFile")
    public ResponseEntity<?> loadFile(@RequestBody Map<String, String> request, @RequestHeader("Authorization") String jwt){
        try{

            String token = jwt.replace("Bearer ", "");

            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET)  // your same secret
                    .parseClaimsJws(token)
                    .getBody();

            Long userId = claims.get("id", Long.class);

            // Fetch only fileUrl from DB
            String fileKey = fileRepository.findFileUrlByOwnerIdAndFileId(userId, request.get("file_url"))
                    .orElseThrow(() -> new RuntimeException("File not found or not owned by user"));



            // Download file from Backblaze
            byte[] fileBytes = backblazeService.downloadFile(fileKey);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileKey + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM) // generic binary
                    .body(fileBytes);

        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteFile(@RequestBody Map<String,String> request,@RequestHeader("Authorization")String jwt){
        try{

            String token = jwt.replace("Bearer ", "");

            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET)  // your same secret
                    .parseClaimsJws(token)
                    .getBody();

            Long userId = claims.get("id", Long.class);

            Optional<String> options=fileRepository.findFileUrlByOwnerIdAndFileId(userId,request.get("fileId"));
            if(options.isEmpty())         return new ResponseEntity<>("File does not exist or does not belong to user",HttpStatus.OK);


            backblazeService.deleteFile(options.get());


            int delete= fileRepository.deleteByFileIdAndUserId(request.get("fileId"),userId);

            if(delete==1) return new ResponseEntity<>("Deleted",HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>("File does not exist or does not belong to user",HttpStatus.OK);

    }


}
