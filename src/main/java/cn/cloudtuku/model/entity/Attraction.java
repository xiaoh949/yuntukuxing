package cn.cloudtuku.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@TableName("t_attraction")
public class Attraction {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String amapPoiId;
    private String name;
    private String nameEn;
    private String category;          // SCENIC_SPOT, MUSEUM, PARK, TEMPLE, SHOPPING
    private String level;              // 5A, 4A, 3A
    private String province;
    private String city;
    private String district;
    private Double latitude;
    private Double longitude;          // GCJ-02
    private String address;
    private String phone;
    private String website;
    private String ticketUrl;
    private BigDecimal ticketPrice;
    private String openingHours;
    private Integer suggestedDuration; // minutes
    private String description;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String[] highlights;

    private String tips;
    private String bestSeason;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String[] tags;

    private String dataSource;        // AMAP, GOV_OPEN_DATA, MANUAL

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String[] imageUrls;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object metadata;

    @TableField(fill = FieldFill.INSERT)
    private OffsetDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private OffsetDateTime updatedAt;

    @TableLogic
    private Boolean deleted;
}
