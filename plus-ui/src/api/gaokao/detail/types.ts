export interface VolunteerDetailVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 方案ID
   */
  planId?: string | number;

  /**
   * 志愿序号
   */
  volunteerOrder?: number;

  /**
   * 策略类型（冲/稳/保）
   */
  strategyType?: string;

  /**
   * 院校代码
   */
  universityCode?: string;

  /**
   * 院校名称
   */
  universityName?: string;

  /**
   * 专业组代码
   */
  majorGroupCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 往年分数
   */
  lastYearScore?: number;

  /**
   * 往年排名
   */
  lastYearRank?: number;

  /**
   * 录取概率
   */
  admissionProbability?: number;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface VolunteerDetailQuery extends PageQuery {
  /**
   * 方案ID
   */
  planId?: string | number;

  /**
   * 志愿序号
   */
  volunteerOrder?: number;
}

export interface VolunteerDetailForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 方案ID
   */
  planId?: string | number;

  /**
   * 志愿序号
   */
  volunteerOrder?: number;

  /**
   * 策略类型
   */
  strategyType?: string;

  /**
   * 院校代码
   */
  universityCode?: string;

  /**
   * 院校名称
   */
  universityName?: string;

  /**
   * 专业组代码
   */
  majorGroupCode?: string;

  /**
   * 专业名称
   */
  majorName?: string;

  /**
   * 往年分数
   */
  lastYearScore?: number;

  /**
   * 往年排名
   */
  lastYearRank?: number;

  /**
   * 录取概率
   */
  admissionProbability?: number;

  /**
   * 备注
   */
  remark?: string;
}
