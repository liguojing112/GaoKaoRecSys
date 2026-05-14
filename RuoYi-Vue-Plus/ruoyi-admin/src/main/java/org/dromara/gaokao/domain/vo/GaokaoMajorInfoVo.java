package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoMajorInfo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoMajorInfo.class)
public class GaokaoMajorInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "专业代码")
    private String majorCode;

    @ExcelProperty(value = "专业名称")
    private String majorName;

    @ExcelProperty(value = "学科门类")
    private String category;

    @ExcelProperty(value = "专业类")
    private String majorClass;

    @ExcelProperty(value = "学位类型")
    private String degreeType;

    @ExcelProperty(value = "学制")
    private Integer duration;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
