export interface VolunteerRecommendVo {
  recommendType: string;
  universityCode: string;
  universityName: string;
  majorGroupCode: string;
  majorName: string;
  admissionScore: number;
  admissionRank: number;
  scoreDiff: number;
  rankDiff: number;
  admissionProbability: number;
  weightedScore: number;
  scoreBreakdown: Record<string, number>;
  year: number;
  level: string;
  type: string;
  province: string;
  city: string;
  is985: boolean;
  is211: boolean;
  isDoubleFirstClass: boolean;
  isNationalFeature: boolean;
  subjectRequirement: string;
}

export interface AdmissionTrendVo {
  universityCode: string;
  universityName: string;
  majorGroupCode: string;
  year: number;
  admissionScore: string | number;
  admissionRank: number;
  avg3YearScore: string | number | null;
  avg2YearScore: string | number | null;
  scoreChange: string | number | null;
  rankChange: number | null;
}

export interface VolunteerRecommendBo {
  score: number;
  rank?: number;
  category: string;
  batch?: string;
  province?: string;
  city?: string;
  preferredMajors?: string[];
  preferredUniversities?: string[];
  prefer985?: boolean;
  prefer211?: boolean;
  preferDoubleFirstClass?: boolean;
  scoreRangeMin?: number;
  scoreRangeMax?: number;
}
