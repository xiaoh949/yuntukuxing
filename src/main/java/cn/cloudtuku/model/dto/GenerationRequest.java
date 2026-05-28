package cn.cloudtuku.model.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class GenerationRequest {

    @NotBlank(message = "目的地不能为空")
    private String destination;

    private String cityCode;

    @NotNull(message = "开始日期不能为空")
    @FutureOrPresent(message = "开始日期不能是过去的日期")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    @FutureOrPresent(message = "结束日期不能是过去的日期")
    private LocalDate endDate;

    private String budgetLevel = "STANDARD";   // ECONOMY, STANDARD, LUXURY
    private String pace = "MODERATE";           // RELAXED, MODERATE, INTENSIVE
    private List<String> interests;
    private List<String> avoid;
    private List<String> mustSee;
    private String companions = "SOLO";         // SOLO, COUPLE, FAMILY_KIDS, FAMILY_ELDERS
    private String transport = "MIXED";         // CAR, PUBLIC, MIXED
    private String specialReqs;

    public int getDays() {
        if (startDate == null || endDate == null) return 3;
        return (int) (endDate.toEpochDay() - startDate.toEpochDay());
    }
}
