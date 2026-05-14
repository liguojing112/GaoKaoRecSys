export interface UserPreferenceVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 用户ID
   */
  userId?: string | number;

  /**
   * 科类
   */
  category?: string;

  /**
   * 高考分数
   */
  score?: number;

  /**
   * 偏好省份
   */
  preferProvince?: string;

  /**
   * 偏好高校
   */
  preferUniversity?: string;

  /**
   * 偏好专业
   */
  preferMajor?: string;

  /**
   * 偏好985
   */
  prefer985?: boolean;

  /**
   * 偏好211
   */
  prefer211?: boolean;

  /**
   * 偏好双一流
   */
  preferDoubleFirstClass?: boolean;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface UserPreferenceQuery extends PageQuery {
  /**
   * 用户ID
   */
  userId?: string | number;
}

export interface UserPreferenceForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 用户ID
   */
  userId?: string | number;

  /**
   * 科类
   */
  category?: string;

  /**
   * 高考分数
   */
  score?: number;

  /**
   * 偏好省份
   */
  preferProvince?: string;

  /**
   * 偏好高校
   */
  preferUniversity?: string;

  /**
   * 偏好专业
   */
  preferMajor?: string;

  /**
   * 偏好985
   */
  prefer985?: boolean;

  /**
   * 偏好211
   */
  prefer211?: boolean;

  /**
   * 偏好双一流
   */
  preferDoubleFirstClass?: boolean;

  /**
   * 备注
   */
  remark?: string;
}
