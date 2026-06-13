package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description YtSourceSerialNumber
 * @since 2023/9/12
 */
@Data
@AllArgsConstructor
public class YtSourceSerialNumber implements Serializable {

    private static final long serialVersionUID = 9107675494384986157L;

    private String sourceSerialNumber;
}
