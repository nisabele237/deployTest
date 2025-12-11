package com.tontine.EspaceTontineservice.dao;


import com.tontine.EspaceTontineservice.entities.EspaceTontine;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface EspaceTontineRepository extends MongoRepository<EspaceTontine, String> {

    EspaceTontine findByIdTontine(String id);

    Optional<EspaceTontine> findByIdTontineAndActived(String idTontine,String actived);
    List<EspaceTontine> findByActived(String actived);


}

