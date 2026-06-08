package com.transportistas.gestionguias.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;

@Service
public class S3Service {

    private final String bucketName = "gestionguias-felipe";
    private final Region region = Region.US_EAST_1;

    public String subirArchivo(File archivo, String fecha, String transportista) {

        String transportistaLimpio = transportista.replace(" ", "");

        String key = fecha + "/" + transportistaLimpio + "/" + archivo.getName();

        S3Client s3 = S3Client.builder()
                .region(region)
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3.putObject(request, RequestBody.fromFile(archivo));

        return key;
    }
}
