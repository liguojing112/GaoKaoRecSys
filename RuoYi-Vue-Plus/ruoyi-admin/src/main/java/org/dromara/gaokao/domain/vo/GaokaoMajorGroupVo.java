package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoMajorGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoMajorGroup.class)
public class GaokaoMajorGroupVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "年份")
    private Integer year;

    @ExcelProperty(value = "科类")
    private String category;

    @ExcelProperty(value = "批次")
    private String batch;

    @ExcelProperty(value = "院校代码")
    private String universityCode;

    @ExcelProperty(value = "院校名称")
    private String universityName;

    @ExcelProperty(value = "专业组代码")
    private String majorGroupCode;

    @ExcelProperty(value = "再选科目要求")
    private String subjectRequirement;

    @ExcelProperty(value = "专业代码")
    private String majorCode;

    @ExcelProperty(value = "专业名称")
    private String majorName;

    @ExcelProperty(value = "计划人数")
    private Integer planCount;

    @ExcelProperty(value = "学费")
    private String tuition;

    @ExcelProperty(value = "学制")
    private Integer duration;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
