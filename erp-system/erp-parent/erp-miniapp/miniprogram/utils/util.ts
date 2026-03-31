/**
 * 通用工具函数
 */

/**
 * 格式化价格
 * @param price 价格数值
 * @param prefix 前缀，默认 '¥'
 * @returns 格式化后的价格字符串，如 '¥3.50'
 */
export function formatPrice(price: number, prefix = '¥'): string {
  if (typeof price !== 'number' || isNaN(price)) return `${prefix}0.00`;
  return `${prefix}${price.toFixed(2)}`;
}

/**
 * 格式化日期
 * @param date 日期（时间戳或字符串）
 * @param format 格式模板，默认 'YYYY-MM-DD HH:mm'
 * @returns 格式化后的日期字符串
 */
export function formatDate(
  date: string | number | Date,
  format = 'YYYY-MM-DD HH:mm'
): string {
  if (!date) return '';

  const d = typeof date === 'object' ? date : new Date(date);
  if (isNaN(d.getTime())) return String(date);

  const pad = (n: number): string => String(n).padStart(2, '0');

  const year = d.getFullYear();
  const month = pad(d.getMonth() + 1);
  const day = pad(d.getDate());
  const hours = pad(d.getHours());
  const minutes = pad(d.getMinutes());
  const seconds = pad(d.getSeconds());

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds);
}

/**
 * 格式化手机号（隐藏中间四位）
 * @param phone 手机号
 * @returns 如 '138****0138'
 */
export function maskPhone(phone: string): string {
  if (!phone || phone.length < 7) return phone;
  return `${phone.slice(0, 3)}****${phone.slice(-4)}`;
}

/**
 * 计算订单状态文本
 * @param status 订单状态码
 */
export function getOrderStatusText(status: number): string {
  const statusMap: Record<number, string> = {
    1: '待确认',
    2: '已确认',
    3: '待配送',
    4: '配送中',
    5: '已完成',
    6: '已取消',
    7: '已退货',
  };
  return statusMap[status] || '未知';
}

/**
 * 防抖函数
 * @param fn 被防抖的函数
 * @param delay 延迟时间（毫秒）
 */
export function debounce<T extends (...args: any[]) => void>(
  fn: T,
  delay = 300
): (...args: Parameters<T>) => void {
  let timer: ReturnType<typeof setTimeout> | null = null;
  return function (...args: Parameters<T>) {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      fn(...args);
      timer = null;
    }, delay);
  };
}

/**
 * 节流函数
 * @param fn 被节流的函数
 * @param interval 间隔时间（毫秒）
 */
export function throttle<T extends (...args: any[]) => void>(
  fn: T,
  interval = 300
): (...args: Parameters<T>) => void {
  let lastTime = 0;
  return function (...args: Parameters<T>) {
    const now = Date.now();
    if (now - lastTime >= interval) {
      lastTime = now;
      fn(...args);
    }
  };
}

/**
 * 生成唯一 ID（简单版）
 */
export function generateId(): string {
  return `${Date.now()}_${Math.random().toString(36).slice(2)}`;
}

/**
 * 深拷贝（简单版，不支持 Map/Set/循环引用）
 */
export function deepClone<T>(obj: T): T {
  return JSON.parse(JSON.stringify(obj));
}
