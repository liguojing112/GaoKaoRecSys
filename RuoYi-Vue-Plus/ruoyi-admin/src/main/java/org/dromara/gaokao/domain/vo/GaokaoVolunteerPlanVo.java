package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoVolunteerPlan;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoVolunteerPlan.class)
public class GaokaoVolunteerPlanVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "用户ID")
    private Long userId;

    @ExcelProperty(value = "方案名称")
    private String planName;

    @ExcelProperty(value = "批次")
    private String batch;

    @ExcelProperty(value = "科类")
    private String category;

    @ExcelProperty(value = "高考分数")
    private Integer score;

    @ExcelProperty(value = "志愿数量")
    private Integer volunteerCount;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
