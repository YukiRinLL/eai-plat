import { createRouter, createWebHashHistory } from "vue-router";
import { useHistoryStore } from "@/stores/modules/history";
import { useCommonStore } from "@/stores/modules/common";
import { useMenuStore } from "@/stores/modules/menu";
import * as utils from "@/utils";
import NProgress from "nprogress";
import "nprogress/nprogress.css";

const ROUTE_TYPES = {
  ROUTE: 'ROUTE',
  EXTERNAL: 'EXTERNAL'
};

const APP_PATHS = {
  LOGIN: "/mobile/login",
  LOGIN_NEW: "/mobile/login",
  MOBILE: "/mobile"
};

let isDynamicRoutesAdded = false;
let routeSetupCount = 0;
const MAX_ROUTE_SETUP_ATTEMPTS = 3;

const loadView = (view) => {
  return () => {
    const modules = import.meta.glob('../views/**/*.vue')
    const componentPath = `../views/${view}.vue`
    if (modules[componentPath]) {
      return modules[componentPath]()
    }
    
    console.warn(`Component not found: ${componentPath}`)
    return import('../views/404.vue')
  }
}

const validateMenuItem = (menu) => {
  if (!menu.menu_code) {
    // TODO: 接上真实菜单数据后，移除这类 mock 菜单（无 menu_code）
    console.warn('Menu item missing menu_code (mock menu can be ignored):', menu);
    return false;
  }
  if (menu.path_type === ROUTE_TYPES.ROUTE && !menu.component) {
    console.error(`No component specified for route ${menu.path_value}`, menu);
    return false;
  }
  return true;
};

export function generateRoutesFromMenu(menus) {
  const routes = [];
  
  const processMenuItems = (menuItems, parentPath = '') => {
    menuItems.forEach(menu => {
      if (!validateMenuItem(menu)) return;
      try {
        if (menu.menu_type  == 'MENU' || menu.menu_type  == 'PAGE') {
          const routePath =  `/${menu.menu_code}`;
          menu.component = menu.component?menu.component:'mobile'
          const fullPath = parentPath ? `${parentPath}${routePath}` : routePath;
          const route = {
            path: fullPath,
            name: menu.menu_code,
            component: loadView(menu.component),
            meta: {
              title: menu.menu_name,
              icon: menu.menu_icon,
              parentId: menu.parent_id,
              id: menu.id,
              multi_language: menu.multi_language,
              menuCode: menu.menu_code
            }
          };
          route.path = menu.path_value?.replace(/^\//, '');
          const normalizedComponent = menu.component.replace(/^\//, '')
          route.component = loadView(normalizedComponent)
          switch (menu.menu_type ) {
            case 'MENU':
              route.layer = 2
              route.path = menu.path_value?.replace(/^\//, '')+"/"+menu.menu_code;
              break;
            case 'PAGE':
              route.layer = 3
              break;
          }
          routes.push(route);
          
          if (process.env.NODE_ENV === 'development') {
            console.log('Generated route:', route);
          }
        }
        
        if (menu.children?.length > 0) {
          const currentPath = menu.path_type === ROUTE_TYPES.ROUTE 
            ? (menu.path_value ? `/${menu.path_value.replace(/^\//, '')}` : '') 
            : '';
          processMenuItems(menu.children, currentPath);
        }
      } catch (error) {
        console.error('Error processing menu item:', menu, error);
      }
    });
  };

  processMenuItems(menus);
  return routes;
}

const clearAuthData = () => {
  const commonStore = useCommonStore();
  const historyStore = useHistoryStore();
  const menuStore = useMenuStore();
  
  commonStore.setJSESSIONID("");
  
  const storageItems = ['token', 'usrLoginname', 'whseid', 'menu', 'history', 'appVersion'];
  storageItems.forEach(item => localStorage.removeItem(item));
  
  historyStore.closeAllTags();
  isDynamicRoutesAdded = false;
  routeSetupCount = 0;
};

const checkLoginStatus = async () => {
  try {
    const response = await fetch('/health', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      }
    });
    
    // if (!response.ok) throw new Error(`HTTP ${response.status}`);
    // TODO: 接入真实后端后，这里要恢复为严格检查登录状态，而不是忽略 404等错误 --Yuki 20260627
    if (!response.ok) {
      console.warn(`Health check skipped in mock mode: HTTP ${response.status}`);
      return true;
    }
    
    const data = await response.json();
    return data.isLogined === true;
  } catch (error) {
    // console.error('Health check failed:', error);
    // return false;
    console.warn('Health check error ignored in mock mode:', error);
    return true;
  }
};

const checkAppVersion = async () => {
  try {
    const response = await fetch('/version');
    if (!response.ok) return;
    
    const newVersion = await response.text();
    const currentVersion = localStorage.getItem('appVersion');
    
    if (currentVersion && currentVersion !== newVersion) {
      utils.TinyNotify({
        type: 'warning',
        title: '温馨提示',
        message: '检测到新版本，页面即将自动刷新',
        position: 'top-right',
        duration: 3000,
        customClass: 'my-custom-cls',
        onClose: () => {
          localStorage.setItem('appVersion', newVersion);
          window.location.reload();
        },
      });
    } else if (!currentVersion) {
      localStorage.setItem('appVersion', newVersion);
    }
  } catch (error) {
    console.error('Failed to check app version:', error);
  }
};

const loadAndRegisterRoutes = async () => {
  if (isDynamicRoutesAdded || routeSetupCount >= MAX_ROUTE_SETUP_ATTEMPTS) {
    return true;
  }
  
  routeSetupCount++;
  const menuStore = useMenuStore();
  
  try {
    if (menuStore.menus.length === 0) {
      await menuStore.loadMenus();
    }
    
    const routes = generateRoutesFromMenu(menuStore.menus);
    routes.forEach(route => {
      if (!router.hasRoute(route.name)) {
        router.addRoute('mobileLayout', route);
      }
    });
    
    isDynamicRoutesAdded = true;
    return true;
  } catch (error) {
    console.error('Failed to load and register routes:', error);
    isDynamicRoutesAdded = false;
    return false;
  }
};

const baseRoutes = [
  {
    path:"/",
    redirect: '/mobile/mobileMain',
  },
  {
    path: '/mobile/login',
    name: 'loginNew',
    component: () => import('@/views/LoginNew.vue')
  },{
    path: APP_PATHS.MOBILE,
    redirect: '/mobile/mobileMain',
    children: [
      {
        path: 'mobileLayout',
        name: 'mobileLayout',
        component: () => import("@/views/Mobile/Layout/Layout.vue"),
        meta: { title: 'layout' }
      },
      {
        path: 'mobileMain',
        name: 'mobileMain',
        component: () => import("@/views/Mobile/Layout/Main.vue"),
        meta: { title: '用户', layer: 1 },
      }
    ]
  }
];

const router = createRouter({
  history: createWebHashHistory(),
  routes:baseRoutes,
});

router.beforeEach(async (to, from, next) => {
  NProgress.start();
  
  const isMobileRoute = to.path.startsWith(APP_PATHS.MOBILE);
  const commonStore = useCommonStore();
  const historyStore = useHistoryStore();
  
  if (!isMobileRoute) {
    return next();
  }
  
  if (to.path === APP_PATHS.LOGIN || to.path === APP_PATHS.LOGIN_NEW) {
    return next();
  }
  
  if (!commonStore.JSESSIONID) {
    clearAuthData();
    return next({
      path: APP_PATHS.LOGIN,
      query: { redirect: to.fullPath }
    });
  }
  
  const isLoggedIn = await checkLoginStatus();
  if (!isLoggedIn) {
    clearAuthData();
    utils.TinyNotify({
      type: 'warning',
      title: '温馨提示',
      message: '用户登录已过期，请重新登录',
      position: 'top-right',
      duration: 4000,
      customClass: 'my-custom-cls'
    });
    return next({
      path: APP_PATHS.LOGIN,
      query: { redirect: to.fullPath }
    });
  }
  
  if (!isDynamicRoutesAdded) {
    const routesLoaded = await loadAndRegisterRoutes();
    if (!routesLoaded) {
      return next(APP_PATHS.LOGIN_NEW);
    }
    
    return next({ ...to, replace: true });
  }
  
  checkAppVersion().catch(console.error);
  
  if (to.meta?.title && to.name) {
    historyStore.addMenu({
      title: to.meta.title,
      path: to.path,
      icon: to.meta.icon,
      name: to.name,
      query: to.query
    });
  }
  
  next();
});

router.afterEach(() => {
  NProgress.done();
});

router.onError((error) => {
  NProgress.done();
  console.error('Router error:', error);
});

export default router;