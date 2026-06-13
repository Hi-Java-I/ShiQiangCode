package com.drstrong.health.common.response.im;

import lombok.Data;

import java.io.Serializable;


@Data
public class ReadStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer assistant ;

    private Integer doctorAssistant;

    private Integer doctor;

    private Integer patient;

}
