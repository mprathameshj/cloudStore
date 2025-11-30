package com.prathamesh.CloudStore;


import com.prathamesh.CloudStore.DatabaseService.BackblazeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class CloudStoreApplication {

    @Autowired
    private BackblazeService backblazeService;


    public static void main(String[] args) {
		SpringApplication.run(CloudStoreApplication.class, args);
	}

}
