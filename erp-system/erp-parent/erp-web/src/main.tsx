import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';

// 引入Ant Design样式
import 'antd/dist/reset.css';

// 应用入口
const root = createRoot(document.getElementById('root')!);
root.render(
  <StrictMode>
    <App />
  </StrictMode>
);
