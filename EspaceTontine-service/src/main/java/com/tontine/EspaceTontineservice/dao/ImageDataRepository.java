package com.tontine.EspaceTontineservice.dao;

import com.tontine.EspaceTontineservice.entities.ImageData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;

@RepositoryRestResource
public interface ImageDataRepository extends MongoRepository<ImageData, String> {

}
