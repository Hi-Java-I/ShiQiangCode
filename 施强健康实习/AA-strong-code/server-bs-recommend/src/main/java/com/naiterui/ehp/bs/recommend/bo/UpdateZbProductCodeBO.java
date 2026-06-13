package com.naiterui.ehp.bs.recommend.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateZbProductCodeBO {
    private Long id;
    private String name;
    private String code;
}
