import request from '@/utils/request';
import { AxiosPromise } from 'axios';

interface R<T> {
  code: number;
  msg: string;
  data: T;
}

interface TypeDistributionItem {
  name: string;
  value: number;
}

export const getTypeDistribution = (): AxiosPromise<R<TypeDistributionItem[]>> => {
  return request({
    url: '/gaokao/dashboard/typeDistribution',
    method: 'get'
  });
};
