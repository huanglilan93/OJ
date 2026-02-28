package com.oj.problem.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * AIé’ˆå¯¹æ€§é¢˜ç›®æŽ¨æµæ˜ å°„è¡¨
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("rel_report_recommendation")
@ApiModel(value = "ReportRecommendation对象", description = "AIé’ˆå¯¹æ€§é¢˜ç›®æŽ¨æµæ˜ å°„è¡¨")
public class ReportRecommendation implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("å…³è”çš„åˆ†æžæŠ¥å‘ŠID")
    @TableId("report_id")
    private Long reportId;

    @ApiModelProperty("æŽ¨èçš„é¶å‘å·©å›ºé¢˜ç›®ID")
    @TableField("problem_id")
    private Long problemId;

    @ApiModelProperty("AIæå‡ºçš„æŽ¨èä¸“å±žç†ç”±")
    @TableField("recommend_reason")
    private String recommendReason;
}
