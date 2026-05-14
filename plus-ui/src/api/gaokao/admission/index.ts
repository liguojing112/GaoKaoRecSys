import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { AdmissionDataVO, AdmissionDataForm, AdmissionDataQuery } from '@/api/gaokao/admission/types';

/**
 * 查询投档数据列表
 * @param query
 * @returns {*}
 */
export const listAdmission = (query?: AdmissionDataQuery): AxiosPromise<AdmissionDataVO[]> => {
  return request({
    url: '/gaokao/admission/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询投档数据详细
 * @param id
 */
export const getAdmission = (id: string | number): AxiosPromise<AdmissionDataVO> => {
  return request({
    url: '/gaokao/admission/' + id,
    method: 'get'
  });
};

/**
 * 新增投档数据
 * @param data
 */
export const addAdmission = (data: AdmissionDataForm) => {
  return request({
    url: '/gaokao/admission',
    method: 'post',
    data: data
  });
};

/**
 * 修改投档数据
 * @param data
 */
export const updateAdmission = (data: AdmissionDataForm) => {
  return request({
    url: '/gaokao/admission',
    method: 'put',
    data: data
  });
};

/**
 * 删除投档数据
 * @param id
 */
export const delAdmission = (id: string | number | Array<string | number>) => {
  return request({
    url: '/gaokao/admission/' + id,
    method: 'delete'
  });
};
