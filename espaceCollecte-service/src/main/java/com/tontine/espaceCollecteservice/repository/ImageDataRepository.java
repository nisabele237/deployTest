package com.tontine.espaceCollecteservice.repository;


import com.tontine.espaceCollecteservice.entities.ImageData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ImageDataRepository extends MongoRepository<ImageData, String> {

}
