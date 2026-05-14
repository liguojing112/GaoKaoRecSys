package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoVolunteerDetail;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoVolunteerDetail.class)
public class GaokaoVolunteerDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "方案ID")
    private Long planId;

    @ExcelProperty(value = "志愿顺序")
    private Integer volunteerOrder;

    @ExcelProperty(value = "策略类型")
    private String strategyType;

    @ExcelProperty(value = "院校代码")
    private String universityCode;

    @ExcelProperty(value = "院校名称")
    private String universityName;

    @ExcelProperty(value = "专业组代码")
    private String majorGroupCode;

    @ExcelProperty(value = "专业名称")
    private String majorName;

    @ExcelProperty(value = "往年分数")
    private Integer lastYearScore;

    @ExcelProperty(value = "往年排名")
    private Integer lastYearRank;

    @ExcelProperty(value = "录取概率")
    private BigDecimal admissionProbability;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
