package com.tontine.EspaceTontineservice.EspaceTontineService;

import com.google.gson.Gson;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoSocketOpenException;
import com.mongodb.MongoTimeoutException;
import com.tontine.EspaceTontineservice.dao.EspaceTontineRepository;
import com.tontine.EspaceTontineservice.dao.ImageDataRepository;
import com.tontine.EspaceTontineservice.entities.EspaceTontine;
import com.tontine.EspaceTontineservice.entities.ImageData;
import com.tontine.EspaceTontineservice.pojo.ReponseHttpError;
import com.tontine.EspaceTontineservice.web.Exception.CustomException.NotFindIdOrAnotherException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class StockageService {

    @Autowired
    private ImageDataRepository imageDataRepository;
    @Autowired
    EspaceTontineRepository espaceTontineRepository;
    private String FOLDER_PATH="/home/blanc/Documents/Images/";
    ReponseHttpError reponseHttpError = new ReponseHttpError();


    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class, MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public String uploadImageToFileSystem(MultipartFile file, String idTontine) throws IOException
    {
        String idImage = "";
        if (file.isEmpty() || idTontine.isEmpty())
        {
            throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"Veillez entrer l'id tontine et l'image\" }");
        }
        else {
            //Optional<EspaceTontine> espaceTontine= espaceTontineRepository.findById(idTontine);
            Optional<EspaceTontine> espaceTontine = espaceTontineRepository.findByIdTontineAndActived(idTontine,"TRUE");

            if (espaceTontine.isEmpty())
            {
                log.error("id tontine incorrect::");

                this.reponseHttpError.setErrorMessageFrench("Tontine indisponible");

                this.reponseHttpError.setErrorMessageEnglish("Tontine indisponible");

                this.reponseHttpError.setInfoDev("id tontine incorrect");

                this.errorHtppResponse(reponseHttpError);            }
            else   {
                String var = UUID.randomUUID().toString();

                String filePath= FOLDER_PATH+var+file.getOriginalFilename();


                ImageData imageData = imageDataRepository.save(ImageData.builder()
                        .name(file.getOriginalFilename())
                        .type(file.getContentType())
                        .filePath(filePath).build());

                file.transferTo(new File(filePath));

                log.info(" id image : " +imageData.getId()+" nom : " +imageData.getName());

                    espaceTontine.get().setImage(imageData.getId());
                    espaceTontineRepository.save(espaceTontine.get());
                    idImage  = imageData.getId();
            }
            }





        return idImage ;
    }

    @Transactional
    @Retryable(value = {OptimisticLockingFailureException.class, DataAccessException.class,
            MongoSocketOpenException.class,MongoSocketException.class, MongoTimeoutException.class,}
            , maxAttempts = 10, backoff = @Backoff(delay = 1000, multiplier = 2))
    public byte[] downloadImageFromFileSystem(String fileId) throws IOException {
        Optional<ImageData> fileData= imageDataRepository.findById(fileId);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] bytes =baos.toByteArray();
        if (fileData.isEmpty())
        {
            log.error("id image incorrect::");

            this.reponseHttpError.setErrorMessageFrench("image indisponible");

            this.reponseHttpError.setErrorMessageEnglish("Image indisponible");

            this.reponseHttpError.setInfoDev("id image incorrect");

            this.errorHtppResponse(reponseHttpError);
        }
        else {

            log.info(" id image : "+fileData.get().getId());
            String filePath = fileData.get().getFilePath();
            byte[] images = Files.readAllBytes(new File(filePath).toPath());

            BufferedImage bi = ImageIO.read(new File(filePath));
            //redimenssioner l'image avec les tailles en pixel
            BufferedImage newImage = resizeImage(bi, 150,140);
            // convert BufferedImage to byte[]
            ImageIO.write(newImage, "png", baos);
            bytes = baos.toByteArray();

        }




        return  bytes;
    }

    //redimenssioner une image
    BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) throws IOException {
        Image resultingImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        BufferedImage outputImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        outputImage.getGraphics().drawImage(resultingImage, 0, 0, null);
        return outputImage;
    }

    public void  errorHtppResponse(ReponseHttpError reponseHttpError)
    {
        String jsonReponse = new Gson().toJson(reponseHttpError); //conversion en data json
        throw new NotFindIdOrAnotherException(jsonReponse);
    }

}
