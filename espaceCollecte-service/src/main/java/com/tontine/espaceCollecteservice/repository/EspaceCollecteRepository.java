package com.tontine.espaceCollecteservice.repository;

import com.tontine.espaceCollecteservice.entities.EspaceCollecte;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;

@RepositoryRestResource
public interface EspaceCollecteRepository  extends MongoRepository<EspaceCollecte,String> {
    Optional<EspaceCollecte> findByIdCollecteAndActivated(String idCollecte, boolean actived);

}
