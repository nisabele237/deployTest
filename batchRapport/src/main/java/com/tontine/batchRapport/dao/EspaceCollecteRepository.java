package com.tontine.batchRapport.dao;

import com.tontine.batchRapport.entities.EspaceCollecte;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface EspaceCollecteRepository extends MongoRepository<EspaceCollecte,String> {

    Optional<EspaceCollecte> findByIdCollecteAndActivated(String idCollecte, boolean actived);

    Optional<List<EspaceCollecte>> findByActivated(boolean actived);

}
