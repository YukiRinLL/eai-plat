import { createI18n } from 'vue-i18n'
import locale from './locale.js'

const i18n = createI18n({
  legacy: false,
  locale: 'zh_CN',
  fallbackLocale: 'zh_CN',
  messages: {
    en_US: locale.en_US,
    zh_CN: locale.zh_CN,
    es_ES: locale.es_ES,
    ru_RU: locale.ru_RU
  }
})

export default i18n