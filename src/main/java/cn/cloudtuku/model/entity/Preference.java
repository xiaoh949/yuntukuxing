package cn.cloudtuku.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@TableName("t_preference")
public class Preference {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String destination;
    private String cityCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private String budgetLevel;   // ECONOMY, STANDARD, LUXURY
    private String pace;           // RELAXED, MODERATE, INTENSIVE

    @TableField(jdbcType = org.apache.ibatis.type.JdbcType.OTHER)
    private String travelStyle;    // JSON string -> jsonb column

    private String companions;     // SOLO, COUPLE, FAMILY_KIDS, FAMILY_ELDERS
    private String transport;      // CAR, PUBLIC, MIXED
    private String specialReqs;
    private String status;         // DRAFT, SUBMITTED, PROCESSING, COMPLETED, FAILED

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableLogic
    private Boolean deleted;
}
