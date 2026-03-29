import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { getToken } from '@/utils/storage';

/**
 * 认证守卫组件
 * 检查localStorage中是否有token
 * - 无token重定向到/login
 * - 有token正常渲染子组件（Outlet）
 */
const AuthGuard: React.FC = () => {
  const location = useLocation();
  const token = getToken();

  // 如果没有token，重定向到登录页
  if (!token) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  // 有token，渲染子路由
  return <Outlet />;
};

export default AuthGuard;
