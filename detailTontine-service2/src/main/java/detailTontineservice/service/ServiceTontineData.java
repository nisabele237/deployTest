package detailTontineservice.service;

import java.util.List;
import java.util.Map;

import detailTontineservice.pojo.InfoTontinePublish;
import detailTontineservice.pojo.SendDataRapport;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;

public interface ServiceTontineData {
    
  public Map<String, List<SendDataRapport>>  searchRapportTontines(String idTontine);

    public void saveRapportTontine(InfoTontinePublish infoTontinePublish);
  public void getList(String idTontine, int jourDateFin, int mois , int annee, Model model);
  public void Download(Model model, String idTontine, int jourDateFin, int mois , int annee, HttpServletResponse response)throws Exception;
  public String pageStatistic(Model model);
  }