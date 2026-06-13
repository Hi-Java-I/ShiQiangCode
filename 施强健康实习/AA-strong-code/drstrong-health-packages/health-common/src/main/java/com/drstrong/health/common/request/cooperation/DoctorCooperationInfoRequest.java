package com.drstrong.health.common.request.cooperation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class DoctorCooperationInfoRequest{

  private List<Long> doctorIds;

  private List<Long> ucDoctorIds;

}
