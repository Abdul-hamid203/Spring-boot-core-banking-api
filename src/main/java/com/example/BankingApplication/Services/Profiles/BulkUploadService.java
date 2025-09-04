package com.example.BankingApplication.Services.Profiles;

import com.example.BankingApplication.Dto.Requests.CsvRepresentation;
import com.example.BankingApplication.Entities.Uploads.UploadFile;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BulkUploadService {
    private UploadFile Filebuilder(CsvRepresentation file){
        return UploadFile.builder()
                .cut(file.getCut())
                .color(file.getColor())
                .clarity(file.getClarity())
                .weight(file.getWeight())
                .cutQuality(file.getCutQuality())
                .lab(file.getLab())
                .symmetry(file.getSymmetry())
                .polish(file.getPolish())
                .eyeClean(file.getEyeClean())
                .culetCondition(file.getCuletCondition())
                .culetSize(file.getCuletSize())
                .depthPercent(file.getDepthPercent())
                .tablePercent(file.getTablePercent())
                .measLength(file.getMeasLength())
                .measWidth(file.getMeasWidth())
                .measDepth(file.getMeasDepth())
                .girdleMax(file.getGirdleMax())
                .girdleMin(file.getGirdleMin())
                .flourColor(file.getFlourColor())
                .flourIntensity(file.getFlourIntensity())
                .fancyColorOvertone(file.getFancyColorOvertone())
                .fancyColorPrimary(file.getFancyColorPrimary())
                .fancyColorSecondary(file.getFancyColorSecondary())
                .fancyColorIntensity(file.getFancyColorIntensity())
                .totalSales(file.getTotalSales())
                .price(file.getPrice())
                .build();
    }

    public Set<UploadFile> csvReader(MultipartFile file) throws IOException {

        HeaderColumnNameMappingStrategy<CsvRepresentation> strategy = new HeaderColumnNameMappingStrategy<>();
        strategy.setType(CsvRepresentation.class);

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            CsvToBean<CsvRepresentation> bean = new CsvToBeanBuilder<CsvRepresentation>(reader)
                    .withMappingStrategy(strategy)
                    .withIgnoreEmptyLine(true)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            return  bean.parse()
                    .stream()
                    .map(this::Filebuilder)
                    .collect(Collectors.toSet());
        }
    }
}
