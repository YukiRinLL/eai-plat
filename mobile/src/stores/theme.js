/* jshint esversion: 6 */
import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

const THEMES = ['light', 'dark', 'ford'];

export const useThemeStore = defineStore('theme', () => {
    const theme = ref(localStorage.getItem('theme') || 'ford');
    
    watch(theme, (newTheme) => {
        document.documentElement.setAttribute('data-theme', newTheme);
        localStorage.setItem('theme', newTheme);
    });

    const setTheme = (newTheme) => {
        if (THEMES.includes(newTheme)) {
            theme.value = newTheme;
            document.documentElement.setAttribute('data-theme', newTheme);
        }
    };

    const getThemes = () => THEMES;

    return { theme, setTheme, getThemes };
});