package com.naiterui.ehp.bs.recommend.controller.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckPlanEndTimeForRecommendResponse {
    private Boolean success;
    private String message;
}
