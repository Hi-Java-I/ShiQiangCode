package com.drstrong.health.imapi.domain.vo;

import lombok.Data;

import java.io.Serializable;


@Data
public class ReadStatusVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer assistant ;

    private Integer doctorAssistant;

    private Integer doctor;

    private Integer patient;

}
