export interface AdmissionDataVO {
  id: string | number;
  year: number;
  batch: string;
  category: string;
  universityCode: string;
  universityName: string;
  majorCode: string;
  majorName: string;
  planCount: number;
  minScore: number;
  maxScore: number;
  avgScore: number;
  minRanking: number;
  maxRanking: number;
  createTime: string;
  updateTime: string;
  remark: string;
}

export interface AdmissionDataForm {
  id: string | number | undefined;
  year: number | undefined;
  batch: string | undefined;
  category: string | undefined;
  universityCode: string | undefined;
  universityName: string | undefined;
  majorCode: string | undefined;
  majorName: string | undefined;
  planCount: number | undefined;
  minScore: number | undefined;
  maxScore: number | undefined;
  avgScore: number | undefined;
  minRanking: number | undefined;
  maxRanking: number | undefined;
  remark: string | undefined;
}

export interface AdmissionDataQuery {
  pageNum: number;
  pageSize: number;
  year: number | undefined;
  batch: string | undefined;
  category: string | undefined;
  universityCode: string | undefined;
  universityName: string | undefined;
  majorCode: string | undefined;
  majorName: string | undefined;
}
