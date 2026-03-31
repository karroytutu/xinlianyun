import { useEffect } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { getToken } from '@/utils/storage';
import type { RootState, AppDispatch } from '@/store';
import { fetchUserMenus } from '@/store/modules/authSlice';

/**
 * 认证守卫组件
 * 检查localStorage中是否有token
 * - 无token重定向到/login
 * - 有token正常渲染子组件（Outlet）
 * - 已认证但没有菜单数据时，自动获取菜单
 */
const AuthGuard: React.FC = () => {
  const location = useLocation();
  const dispatch = useDispatch<AppDispatch>();
  const token = getToken();
  const { isAuthenticated, menus } = useSelector((state: RootState) => state.auth);

  // 如果没有token，重定向到登录页
  if (!token) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  // 已认证但没有菜单数据时，自动获取菜单
  useEffect(() => {
    if (isAuthenticated && menus.length === 0) {
      dispatch(fetchUserMenus());
    }
  }, [isAuthenticated, menus.length, dispatch]);

  // 有token，渲染子路由
  return <Outlet />;
};

export default AuthGuard;
