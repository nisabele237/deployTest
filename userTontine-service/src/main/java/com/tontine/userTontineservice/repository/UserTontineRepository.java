package com.tontine.userTontineservice.repository;

import com.tontine.userTontineservice.entities.UserTontine;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface UserTontineRepository extends MongoRepository<UserTontine, String> {

    //a revoir
    @Query(value="SELECT * FROM UserTontine u WHERE u.idUser = :id", fields = "{nom: 1}")
    public UserTontine findListTontineIdByIdUser(@Param("id") String id);

    public UserTontine findByIdUser(String idUser);


}
