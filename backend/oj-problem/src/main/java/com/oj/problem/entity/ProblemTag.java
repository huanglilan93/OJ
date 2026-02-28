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
 * é¢˜ç›®ä¸Žæ ‡ç­¾æ˜ å°„è¡¨
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("rel_problem_tag")
@ApiModel(value = "ProblemTag对象", description = "é¢˜ç›®ä¸Žæ ‡ç­¾æ˜ å°„è¡¨")
public class ProblemTag implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("é¢˜ç›®ID")
    @TableId("problem_id")
    private Long problemId;

    @ApiModelProperty("æ ‡ç­¾ID")
    @TableField("tag_id")
    private Long tagId;
}
