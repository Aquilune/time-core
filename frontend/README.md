# Time Core Frontend

日程管理系统前端，当前包含日程管理、个人主页、社区分享三个页面。项目结构参考 `interview-guide/frontend`，使用 Vite + React + TypeScript 作为基础架构。

## 技术栈

- React 18
- TypeScript
- Vite
- React Router
- Tailwind CSS
- Axios
- React Big Calendar
- Dayjs
- Framer Motion
- Lucide React

## 目录结构

```text
frontend
├── public/                  # 静态资源
├── src/
│   ├── api/                 # 接口请求封装
│   ├── components/          # 业务组件
│   │   ├── community/       # 社区分享组件
│   │   ├── profile/         # 个人主页组件
│   │   └── schedule/        # 日程管理组件
│   ├── constants/           # 路由等常量
│   ├── hooks/               # 自定义 Hooks
│   ├── pages/               # 页面入口
│   ├── types/               # TypeScript 类型定义
│   ├── utils/               # 通用工具函数
│   ├── App.tsx              # 路由配置
│   ├── index.css            # 全局样式
│   └── main.tsx             # 应用入口
├── index.html
├── package.json
├── pnpm-lock.yaml
├── tsconfig.json
└── vite.config.ts
```

## 环境准备

建议使用 Node.js 20 或更高版本。项目声明的包管理器是 pnpm：

```powershell
corepack enable
corepack prepare pnpm@10.26.2 --activate
```

如果本机已经安装 pnpm，可以直接检查版本：

```powershell
pnpm -v
```

## 安装依赖

进入前端目录：

```powershell
cd G:\DesktopG\time-core\frontend
```

安装依赖：

```powershell
pnpm install
```

## 本地开发

启动开发服务器：

```powershell
pnpm dev
```

默认访问地址：

```text
http://localhost:5174
```

Vite 配置中已经把开发服务器监听地址设置为 `0.0.0.0`，同局域网设备也可以通过本机 IP 加端口访问。

## 后端接口代理

前端请求统一从 `/api` 发出，开发环境下会由 Vite 代理到后端服务。

默认代理地址：

```text
http://localhost:8080
```

如果后端端口不同，可以在 `frontend` 目录下创建 `.env.local`：

```env
VITE_API_PROXY_TARGET=http://localhost:8080
```

修改后重新执行：

```powershell
pnpm dev
```

## 构建与预览

生产构建：

```powershell
pnpm build
```

本地预览构建产物：

```powershell
pnpm preview
```

默认构建产物会输出到：

```text
frontend/dist
```

## 当前页面

- `/schedule`：日程管理，包含日程看板、日历视图、列表和表单弹窗。
- `/profile`：个人主页，用于展示个人介绍、经历时间线和技能信息。
- `/community`：社区分享，用于展示分享动态和内容卡片。

访问根路径 `/` 时会自动跳转到 `/schedule`。

## 常见问题

如果 `pnpm install` 失败，先确认 Node.js 和 pnpm 版本：

```powershell
node -v
pnpm -v
```

如果页面能打开但接口失败，优先确认后端服务是否启动，以及 `.env.local` 中的 `VITE_API_PROXY_TARGET` 是否指向正确地址。
