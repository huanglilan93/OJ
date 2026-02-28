package com.oj.problem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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
 * æµ‹è¯•ç”¨ä¾‹è¡¨
 * </p>
 *
 * @author DrLan
 * @since 2026-02-28
 */
@Getter
@Setter
@TableName("biz_testcase")
@ApiModel(value = "Testcase对象", description = "æµ‹è¯•ç”¨ä¾‹è¡¨")
public class Testcase implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("æµ‹è¯•ç‚¹ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("æ‰€å±žçš„å­ä»»åŠ¡")
    @TableField("subtask_id")
    private Long subtaskId;

    @ApiModelProperty("OSSå†…çš„è¾“å…¥æ–‡ä»¶å¯¹è±¡Key")
    @TableField("input_file")
    private String inputFile;

    @ApiModelProperty("OSSå†…çš„æ ‡å‡†è¾“å‡ºæ–‡ä»¶å¯¹è±¡Key")
    @TableField("output_file")
    private String outputFile;

    @ApiModelProperty("é˜²ç¯¡æ”¹SHAæ ¡éªŒ")
    @TableField("input_hash")
    private String inputHash;
}
