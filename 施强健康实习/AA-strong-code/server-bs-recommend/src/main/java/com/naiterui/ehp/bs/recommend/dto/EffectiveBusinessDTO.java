package com.naiterui.ehp.bs.recommend.dto;

import lombok.Data;

import java.util.List;

@Data
public class EffectiveBusinessDTO {

    private List<Integer> businessTypes;

    private List<String> businessCodes;
}
