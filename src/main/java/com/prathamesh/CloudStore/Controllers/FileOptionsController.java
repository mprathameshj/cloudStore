package com.prathamesh.CloudStore.Controllers;

import com.prathamesh.CloudStore.DatabaseService.BackblazeService;
import com.prathamesh.CloudStore.Entity.FileShare;
import com.prathamesh.CloudStore.Entity.Files;
import com.prathamesh.CloudStore.Repository.FileRepository;
import com.prathamesh.CloudStore.Repository.FileShareRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/file")


public class FileOptionsController {

    @Value("${jwt.secret}")
    private String SECRET;


    private final FileShareRepository fileShareRepository;
    private final BackblazeService backblazeService;
    private final FileRepository fileRepository;
    private final PasswordEncoder passwordEncoder;



    @PostMapping("/share")
    public ResponseEntity<String> shareFile(@RequestHeader("Authorization")String jwt,
                                            @RequestBody Map<String,String> request){
        try{
            String token = jwt.replace("Bearer ", "");

            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET)  // your same secret
                    .parseClaimsJws(token)
                    .getBody();

            Long userId = claims.get("id", Long.class);

            if(!(fileRepository.doesFileBelongToUser(request.get("fileId"), userId))){
                return new ResponseEntity<>("Uauthorised Access",HttpStatus.UNAUTHORIZED);
            };

            Optional<FileShare> optionalShare = fileShareRepository.findByFile_FileId(request.get("fileId"));
            if (optionalShare.isPresent()) {
                FileShare fileShare = optionalShare.get();
                return new ResponseEntity<>(fileShare.getId(), HttpStatus.OK);
            } ;

            FileShare share=new FileShare();
            share.setPermission(request.get("permission"));
            if (request.get("password") != null) {
                String hashedPassword = passwordEncoder.encode(request.get("password"));
                share.setPassword(hashedPassword);
            }
            Files file = fileRepository.findById(request.get("fileId"))
                    .orElseThrow(() -> new RuntimeException("File not found"));
            share.setFile(file);

            fileShareRepository.save(share);

            return new ResponseEntity<>(share.getId(),HttpStatus.OK);

        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping("/share/acces")
    public ResponseEntity<?> readSharedFile(@RequestBody Map<String,String> request){
        try {

            Optional<String> optionalS=fileShareRepository.findFileIdByShareId(request.get("shareToken"));

            if(optionalS.isEmpty()) return new ResponseEntity<>("Invalid Share Token",HttpStatus.INTERNAL_SERVER_ERROR);

            // Fetch only fileUrl from DB
            String fileKey = fileRepository.findFileUrlByFileId(optionalS.get())
                    .orElseThrow(() -> new RuntimeException("File not found or not owned by user"));



            // Download file from Backblaze
            byte[] fileBytes = backblazeService.downloadFile(fileKey);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileKey + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM) // generic binary
                    .body(fileBytes);

        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    @GetMapping("/share/load")
    public ResponseEntity<?> LoadSharedFile(@RequestBody Map<String,String> request){
        try {

            Optional<FileShare> optionalS=fileShareRepository.findById(request.get("shareToken"));

            if(optionalS.isEmpty()) return new ResponseEntity<>("Invalid Share Token",HttpStatus.INTERNAL_SERVER_ERROR);

            FileShare share= optionalS.get();
            if(!passwordEncoder.matches(request.get("password"),share.getPassword())){
                if(request.get("password").equals("NULL")) return new ResponseEntity<>("Please enter password",HttpStatus.UNAUTHORIZED);
                return new ResponseEntity<>("Wrong password",HttpStatus.UNAUTHORIZED);
            }


            if(share.getFile()==null) return new ResponseEntity<>("File no longer exists",HttpStatus.NOT_FOUND);

            Files fileData=share.getFile();


            return new ResponseEntity<>(fileData,HttpStatus.OK);

        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

}
