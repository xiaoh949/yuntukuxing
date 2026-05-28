package cn.cloudtuku.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@TableName("t_itinerary")
public class Itinerary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long preferenceId;
    private String title;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal budgetEstimate;

    @TableField(typeHandler = JacksonTypeHandler.class, jdbcType = org.apache.ibatis.type.JdbcType.OTHER)
    private Object weatherSummary;

    @TableField(typeHandler = JacksonTypeHandler.class, jdbcType = org.apache.ibatis.type.JdbcType.OTHER)
    private Object planJson;

    private String htmlUrl;
    private String pdfUrl;
    private String coverImageUrl;
    private String aiModelUsed;
    private Integer aiTokensUsed;
    private Integer generationTimeMs;
    private Integer rating;
    private Boolean isPublic;
    private Long viewCount;
    private String status;
    private String errorMessage;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
