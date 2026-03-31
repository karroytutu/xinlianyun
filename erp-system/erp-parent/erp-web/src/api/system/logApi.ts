import { get } from '@/api/http';
import type { PageResult } from '@/types/api';
import type { SysLog, SysLogQuery } from '@/types/system';

/** 分页查询操作日志列表 */
export const pageLogs = (params: SysLogQuery) =>
  get<PageResult<SysLog>>('/system/logs', { params });

/** 获取日志详情 */
export const getLog = (id: string | number) =>
  get<SysLog>(`/system/logs/${id}`);
