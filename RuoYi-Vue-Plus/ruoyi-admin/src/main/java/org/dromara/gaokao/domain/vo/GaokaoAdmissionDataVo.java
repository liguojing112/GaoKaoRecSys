package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoAdmissionData;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoAdmissionData.class)
public class GaokaoAdmissionDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "年份")
    private Integer year;

    @ExcelProperty(value = "批次")
    private String batch;

    @ExcelProperty(value = "科类")
    private String category;

    @ExcelProperty(value = "院校代码")
    private String universityCode;

    @ExcelProperty(value = "院校名称")
    private String universityName;

    @ExcelProperty(value = "专业组代码")
    private String majorGroupCode;

    @ExcelProperty(value = "专业代码")
    private String majorCode;

    @ExcelProperty(value = "专业名称")
    private String majorName;

    @ExcelProperty(value = "计划数")
    private Integer planCount;

    @ExcelProperty(value = "最低分")
    private Integer minScore;

    @ExcelProperty(value = "最高分")
    private Integer maxScore;

    @ExcelProperty(value = "平均分")
    private BigDecimal avgScore;

    @ExcelProperty(value = "最低排名")
    private Integer minRanking;

    @ExcelProperty(value = "最高排名")
    private Integer maxRanking;

    @ExcelProperty(value = "备注")
    private String remark;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    private List<GaokaoMajorGroupVo> majorList;
}
