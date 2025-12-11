package com.tontine.batchRapport.dao;


import com.tontine.batchRapport.entities.EspaceTontine;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface EspaceTontineRepository extends MongoRepository<EspaceTontine, String> {

    Optional<List<EspaceTontine>> findByJourDelais(int jourDelais);
    Optional<List<EspaceTontine>> findByJourDelaisAndHeureDelais(int jourDelais, int heureDelais);
    Optional<List<EspaceTontine>> findByJourDelaisAndHeureDelaisAndActived(int jourDelais, int heureDelais,String actived);
    Optional<List<EspaceTontine>> findByJourDelaisAndActived(int jourDelais,String actived);
    Optional<List<EspaceTontine>> findByActived(String actived);


    EspaceTontine findByIdTontine(String id);
    EspaceTontine findByIdTontineAndActived(String id,String actived);

}
