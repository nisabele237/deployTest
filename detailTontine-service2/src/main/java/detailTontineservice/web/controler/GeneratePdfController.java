package detailTontineservice.web.controler;
import detailTontineservice.service.ServiceTontineDataImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletResponse;
@Controller
public class GeneratePdfController {

    @Autowired
    private ServiceTontineDataImpl service;
/*
 * téléchargement du rapport
 */
/*@GetMapping("/api/pdf/{idTontine}/{jourDateFin}/{mois}/{annee}")
    public void getList(@PathVariable int jourDateFin,@PathVariable String idTontine,Model model,@PathVariable int mois, @PathVariable int annee,HttpServletResponse response)throws Exception {
        this.service.Download( model,idTontine,jourDateFin,mois,annee, response);
}*/

    @GetMapping("/api/pdf/{idTontine}/{jourDateFin}/{mois}/{annee}")
    public String getList(@PathVariable int jourDateFin,@PathVariable String idTontine,Model model,@PathVariable int mois, @PathVariable int annee,HttpServletResponse response)throws Exception {
        this.service.getList(idTontine,jourDateFin,mois,annee,model);
        return "rapport";    }

/*
 * affichage du rapport 
 */
@GetMapping("/api/print/tontine/{idTontine}/{jourDateFin}/{mois}/{annee}")
    public String getList(@PathVariable int jourDateFin,@PathVariable String idTontine,Model model,@PathVariable int mois, @PathVariable int annee){
        this.service.getList(idTontine,jourDateFin,mois,annee,model);
    return "rapport";
}

    @GetMapping("/greeting")
    public String greeting(Model model) {

        return service.pageStatistic(model); // Thymeleaf template name (greeting.html)
    }

}
