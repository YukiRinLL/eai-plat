import { defineConfig, loadEnv } from "vite";
import path from "path";
import vue from "@vitejs/plugin-vue";
import vueJsx from "@vitejs/plugin-vue-jsx";
import legacy from "@vitejs/plugin-legacy";
import { writeFileSync } from 'fs'
import { join } from 'path'

const version = new Date().toISOString().replace(/[-:T]/g, '').slice(0, 14)
writeFileSync(join(process.cwd(), 'public/version'), version)

export default defineConfig(({ mode }) => {
  const root = process.cwd();
  const env = loadEnv(mode, root);
  
  return {
    publicDir: 'public',
    resolve: {
      alias: {
        "@": path.resolve(__dirname, "src"),
      },
    },
    plugins: [vue(), vueJsx(), legacy({
      targets: ['> 1%', 'last 2 versions', 'not dead'],
      modernPolyfills: true
    })],
    define: {
      "process.env": { ...process.env },
    },
    build: {
      target: 'es2015',
      outDir: 'mobile', 
      minify: true,
      commonjsOptions: {
        transformMixedEsModules: true,
      },
      cssCodeSplit: true,
      css: {
        target: 'ie 11',
      },
    },
    base: "./",
    server: {
      host: "0.0.0.0",
      port: env.VITE_PORT || 8087,
      open: false,
      cors: true,
    },
    browserslist: [
      "last 2 versions",
      "not dead",
      "ie >= 11",
      "android >= 9",
      "ios >= 12",
      '> 0.5% in CN'
    ],
  };
});