package com.example.BankingApplication.Dto.Requests;

import com.example.BankingApplication.Entities.UsersDetails;
import com.opencsv.bean.CsvBindByName;
import jakarta.annotation.Nullable;
import lombok.Data;

@Data
public class CsvRepresentation {
    @CsvBindByName(required = true,column = "cut")
    private String cut;
    @CsvBindByName(required = true,column = "color")
    private String color;
    @CsvBindByName(required = true,column = "clarity")
    private String clarity;
    @CsvBindByName(required = true,column = "carat_weight")
    private double weight;
    @CsvBindByName(required = true,column = "cut_quality")
    private String cutQuality;
    @CsvBindByName(required = true,column = "lab")
    private String lab;
    @CsvBindByName(required = true,column = "symmetry")
    private String symmetry;
    @CsvBindByName(required = true,column = "polish")
    private String polish;
    @CsvBindByName(required = true,column = "eye_clean")
    private String eyeClean;
    @CsvBindByName(required = true,column = "culet_size")
    private String culetSize;
    @CsvBindByName(required = true,column = "culet_condition")
    private String culetCondition;
    @CsvBindByName(required = true,column = "depth_percent")
    private double depthPercent;
    @CsvBindByName(required = true,column = "table_percent")
    private double tablePercent;
    @CsvBindByName(required = true,column = "meas_length")
    private double measLength;
    @CsvBindByName(required = true,column = "meas_width")
    private double measWidth;
    @CsvBindByName(required = true,column = "meas_depth")
    private double measDepth;
    @CsvBindByName(required = true,column = "girdle_min")
    private String girdleMin;
    @CsvBindByName(required = true,column = "girdle_max")
    private String girdleMax;
    @CsvBindByName(required = true,column = "four_color")
    private String flourColor;
    @CsvBindByName(required = true,column = "flour_intensity")
    private String flourIntensity;
    @CsvBindByName(required = true,column = "fancy_color_dominant_color")
    private String fancyColorPrimary;
    @CsvBindByName(required = true,column = "fancy_color_secondary_color")
    private String fancyColorSecondary;
    @CsvBindByName(required = true,column = "fancy_color_overtone")
    private String fancyColorOvertone;
    @CsvBindByName(required = true,column = "fancy_color_intensity")
    private String fancyColorIntensity;
    @CsvBindByName(required = true,column = "total_sales_price")
    private Integer totalSales;
    @CsvBindByName(required = false,column = "price")
    private Integer price;

    @Nullable
    private UsersDetails usersDetails;
}
