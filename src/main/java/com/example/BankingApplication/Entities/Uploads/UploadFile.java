package com.example.BankingApplication.Entities.Uploads;

import com.example.BankingApplication.Entities.UsersDetails;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Entity
@Data
@Builder
public class UploadFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cut;
    private String color;
    private String clarity;
    private double weight;
    private String cutQuality;
    private String lab;
    private String symmetry;
    private String polish;
    private String eyeClean;
    private String culetSize;
    private String culetCondition;
    private double depthPercent;
    private double tablePercent;
    private double measLength;
    private double measWidth;
    private double measDepth;
    private String girdleMin;
    private String girdleMax;
    private String flourColor;
    private String flourIntensity;
    private String fancyColorPrimary;
    private String fancyColorSecondary;
    private String fancyColorOvertone;
    private String fancyColorIntensity;
    private Integer totalSales;
    private Integer price = 0;

    @ManyToOne(optional = false)
    private UsersDetails usersDetails;
}
