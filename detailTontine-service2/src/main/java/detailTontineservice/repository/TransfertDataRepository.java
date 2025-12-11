package detailTontineservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import detailTontineservice.model.TransfertData;
@Repository
//@RepositoryRestResource
public interface TransfertDataRepository  extends MongoRepository<TransfertData,String> {

    //List<TranfertData> findByIdTontine(String idTontine);
    List <TransfertData> findAll();
    TransfertData findByIdTontineAndJourDateFin(String idTontine,int jourDateFin);
    Optional<List<TransfertData>> findByIdTontine(String idTontine);
    
} 
