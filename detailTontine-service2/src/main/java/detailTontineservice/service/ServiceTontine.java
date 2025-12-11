/*
package detailTontineservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import detailTontineservice.model.TransfertData;
import detailTontineservice.repository.TransfertDataRepository;


import java.util.List;
import java.util.Optional;
@Service
public class ServiceTontine {
    @Autowired
    private TransfertDataRepository repo;
    
*/
/*
 * recuperation des informations sur le rapport avec tous les details 
 * dates, noms,montants, etc
 *//*

    public List viewlist(String idTontine) {

        Optional<List<TransfertData>> list = repo.findByIdTontine(idTontine);

        if (list==null||list.isEmpty()){

            throw new EmptyResultDataAccessException("Tontine non disponible",1);
        }
            return list.get();
       
}
   
}
*/
