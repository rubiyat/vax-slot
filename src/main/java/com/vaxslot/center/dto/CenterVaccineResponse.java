package com.vaxslot.center.dto;

import com.vaxslot.center.CenterVaccine;
import com.vaxslot.vaccine.dto.VaccineResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CenterVaccineResponse {
    private Long id;
    private Long centerId;
    private VaccineResponse vaccine;
    private int stockQuantity;

    public static CenterVaccineResponse from(CenterVaccine cv) {
        return CenterVaccineResponse.builder()
                .id(cv.getId())
                .centerId(cv.getCenter().getId())
                .vaccine(VaccineResponse.from(cv.getVaccine()))
                .stockQuantity(cv.getStockQuantity())
                .build();
    }
}
