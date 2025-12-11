package detailTontineservice.web.controler;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import detailTontineservice.pojo.SendDataRapport;
import detailTontineservice.service.ServiceTontineDataImpl;

@RestController
public class TontineControllerRest {

    @Autowired
    private ServiceTontineDataImpl dataServiceImp;


    @GetMapping("/api/listRapport/{idTontine}")
    public Map<String,List<SendDataRapport>> getRapportTontine(@PathVariable String idTontine)
    {   
        return dataServiceImp.searchRapportTontines(idTontine);
    }

}
