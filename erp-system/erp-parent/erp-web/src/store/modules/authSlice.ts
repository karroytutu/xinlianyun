import { createSlice, createAsyncThunk, type PayloadAction } from '@reduxjs/toolkit';
import type { AuthState, LoginParams, LoginResult, UserInfo } from '@/types/auth';
import { setToken, removeToken, setUserInfo, removeUserInfo, getToken, getUserInfo } from '@/utils/storage';
import { post } from '@/api/http';

// 初始状态
const initialState: AuthState = {
  token: getToken(),
  userInfo: getUserInfo<UserInfo>(),
  isAuthenticated: !!getToken(),
  loading: false,
};

// 异步登录action
export const login = createAsyncThunk(
  'auth/login',
  async (loginParams: LoginParams, { rejectWithValue }) => {
    try {
      // 调用登录API
      const result = await post<LoginResult>('/auth/login', loginParams);
      
      // 存储token和用户信息
      setToken(result.token);
      setUserInfo(result.userInfo);
      
      return result;
    } catch (error: any) {
      return rejectWithValue(error.message || '登录失败');
    }
  }
);

// 异步获取用户信息
export const fetchUserInfo = createAsyncThunk(
  'auth/fetchUserInfo',
  async (_, { rejectWithValue }) => {
    try {
      const userInfo = await get<UserInfo>('/auth/user-info');
      setUserInfo(userInfo);
      return userInfo;
    } catch (error: any) {
      return rejectWithValue(error.message || '获取用户信息失败');
    }
  }
);

// authSlice
const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    // 登出
    logout: (state) => {
      state.token = null;
      state.userInfo = null;
      state.isAuthenticated = false;
      removeToken();
      removeUserInfo();
    },
    // 更新用户信息
    updateUserInfo: (state, action: PayloadAction<UserInfo>) => {
      state.userInfo = action.payload;
      setUserInfo(action.payload);
    },
    // 初始化认证状态（从localStorage读取）
    initAuth: (state) => {
      const token = getToken();
      const userInfo = getUserInfo<UserInfo>();
      if (token && userInfo) {
        state.token = token;
        state.userInfo = userInfo;
        state.isAuthenticated = true;
      }
    },
  },
  extraReducers: (builder) => {
    // 登录
    builder
      .addCase(login.pending, (state) => {
        state.loading = true;
      })
      .addCase(login.fulfilled, (state, action) => {
        state.loading = false;
        state.token = action.payload.token;
        state.userInfo = action.payload.userInfo;
        state.isAuthenticated = true;
      })
      .addCase(login.rejected, (state) => {
        state.loading = false;
      })
      // 获取用户信息
      .addCase(fetchUserInfo.fulfilled, (state, action) => {
        state.userInfo = action.payload;
      })
      .addCase(fetchUserInfo.rejected, (state) => {
        // 获取用户信息失败，登出
        state.token = null;
        state.userInfo = null;
        state.isAuthenticated = false;
        removeToken();
        removeUserInfo();
      });
  },
});

// 导出actions
export const { logout, updateUserInfo, initAuth } = authSlice.actions;

// 导出reducer
export default authSlice.reducer;

// 导入get方法用于fetchUserInfo
import { get } from '@/api/http';
