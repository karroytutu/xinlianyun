import { configureStore } from '@reduxjs/toolkit';
import authReducer from './modules/authSlice';

// 配置Redux Store
export const store = configureStore({
  reducer: {
    auth: authReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        // 忽略某些非序列化数据（如果需要）
        ignoredActions: [],
      },
    }),
  devTools: import.meta.env.DEV,
});

// 导出类型
export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;

// 导出dispatch类型兼容的hook类型
export type AppStore = typeof store;
