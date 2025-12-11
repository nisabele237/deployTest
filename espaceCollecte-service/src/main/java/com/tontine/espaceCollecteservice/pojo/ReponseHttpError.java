package com.tontine.espaceCollecteservice.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class ReponseHttpError {


    private String errorMessageFrench;
    private String errorMessageEnglish;
    private String infoDev;

}
