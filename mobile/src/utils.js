import axios from 'axios'
import { Modal } from '@opentiny/vue'
import { TinyLoading } from '@opentiny/vue'
import { TinyNotify as originalTinyNotify } from '@opentiny/vue'
import SourceHanSansCN from './assets/fonts/SourceHanSansCN-Regular.ttf'
const axiosInstance =
  axios.create({
    baseURL: '/',
    timeout: 60000,
    proxy: {
      host: '0.0.0.0',
      port: 8090
    }
  })

axiosInstance.interceptors.request.use(
  (config) => {
    if (!config.url.startsWith('/')) {
      config.url = window.location.origin + "/" + config.url
    } else {
      config.url = window.location.origin + config.url
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

axiosInstance.interceptors.response.use(
  (response) => {
    if (response.data.status !== 'success' && !config.data.includes('notFail')) {
      TinyNotify({
        type: 'error',
        title: '',
        message: response.data.message || '请求失败',
        position: 'top-right',
        duration: 2000,
        customClass: 'my-custom-cls'
      })
    }
    return response.data
  },
  (error) => {
    if (error.response) {
      console.error('请求错误:', error.response.status, error.response.data)
    } else if (error.request) {
      console.error('未收到响应:', error.request)
    } else {
      console.error('请求设置错误:', error.message)
    }
    return Promise.reject(error)
  }
)

const buildQueryParams =
  function buildQueryParams(search, page, sort, sortBy, filters) {
    const params = {
      ...search,
      page: page?.currentPage || 1,
      pageSize: page?.pageSize || 60,
      ...(sortBy && {
        sidx: sortBy.field,
        sord: sortBy.order || 'asc'
      })
    }

    if (filters && typeof filters === 'object' && Object.entries(filters).length > 0) {
      const inputFilters = Object.entries(filters).filter(([_, filter]) => filter?.type === 'input')
      if (inputFilters.length > 0) {
        const inputObj = Object.fromEntries(inputFilters)
        const dynamicParam = convertFiltersToDynamicParam(inputObj)
        params.dynamicParam = JSON.stringify(dynamicParam)
      }
      const enumFilters = Object.entries(filters).filter(([_, filter]) => filter?.type === 'enum')
      for (const [field, filter] of enumFilters) {
        const rawValue = filter.value
        const values = Array.isArray(rawValue)
          ? rawValue.filter((v) => v !== '')
          : Object.values(rawValue).filter((v) => v !== '')
        if (values.length > 0) {
          params[field] = values
        }
      }
    }

    const filteredParams = Object.fromEntries(
      Object.entries(params).filter(([_, value]) => {
        if (value == null || value === '') return false
        if (Array.isArray(value) && value.length === 0) return false
        return true
      })
    )

    const formData = new URLSearchParams()

    Object.entries(filteredParams).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((v) => formData.append(`${key}[]`, v))
      }
      else {
        formData.append(key, value)
      }
    })

    return formData
  }
const convertFilterSort =
  function convertFilterSort(sortBy, filters) {
    let obj = {}
    if (sortBy.field) {
      obj.sidx = sortBy.field
      obj.sord = sortBy.order
    }
    let dynamicParam = {
      operator: [],
      name: [],
      dataType: [],
      value: []
    }
    Object.entries(filters).map((item) => {
      if (item[1].type == 'input') {
        let operator = item[1].value.relation == 'equals' ? '=' : 'like'
        dynamicParam.operator.push(operator)
        dynamicParam.name.push(item[0])
        dynamicParam.dataType.push('STRING')
        dynamicParam.value.push(item[1].value.text)
      } else if (item[1].type == 'enum') {
        obj[item[0]] = Object.values(item[1].value)
      }
    })
    if (dynamicParam.operator.length > 0) {
      obj.dynamicParam = JSON.stringify(dynamicParam)
    }
    return obj
  }
const convertFiltersToDynamicParam =
  function convertFiltersToDynamicParam(filters) {
    const result = {
      operator: [],
      name: [],
      dataType: [],
      value: []
    }

    for (const [fieldName, fieldValue] of Object.entries(filters)) {
      const operatorMap = {
        startwith: 'startwith',
        contains: 'like',
        equals: '='
      }
      const relation = fieldValue.value.relation
      const textValue = fieldValue.value.text
      const operator = operatorMap[relation.toLowerCase()] || 'like'

      result.operator.push(operator)
      result.name.push(fieldName)
      result.dataType.push('STRING')
      result.value.push(textValue)
    }

    return result
  }
const formatNumber =
  function formatNumber(num, length = 5) {
    let str = num.toString()
    const zerosNeeded = length - str.length
    if (zerosNeeded > 0) {
      str = '0'.repeat(zerosNeeded) + str
    }
    return str
  }
const isJSON = function isJSON(response) {
  const contentType = response.headers && response.headers['content-type']
  if (contentType && contentType.includes('application/json')) return true
  if (typeof response.data === 'object') return true
  return false
}
const objectToFormData = function objectToFormData(obj) {
  const formData = new FormData()
  Object.entries(obj).forEach(([key, value]) => {
    if (Array.isArray(value)) {
      value.forEach((item, index) => {
        formData.append(`${key}[]`, item)
      })
    } else {
      formData.append(key, value)
    }
  })
  return formData
}
const objectToURLParams = function objectToURLParams(obj,epp) {
  const params = new URLSearchParams()
  if (Array.isArray(obj)) {
    obj.forEach((item) => {
      if (item != null && item !== '' && item !== ' ' ) {
        if (typeof item === 'object') {
          const nestedParams = objectToURLParams(item)
          nestedParams.forEach((value, key) => {
            params.append(`${key}[]`, value)
          })
        } else {
          params.append('id[]', String(item))
        }
      }
    })
    return params
  }

  for (const [key, value] of Object.entries(obj)) {
    if ((value == null || value === '' || value === ' ') && epp) {
      params.set(key, ' ')
    }else if(!(value == null || value === '' || value === ' ')){
      if (Array.isArray(value)) {
            value.forEach((item) => {
              if ((item != null && item !== '' ) || epp ) {
                if (typeof item === 'object') {
                  const nestedParams = objectToURLParams(item)
                  nestedParams.forEach((nestedValue, nestedKey) => {
                    params.append(`${key}[${nestedKey}]`, nestedValue)
                  })
                } else {
                  params.append(`${key}[]`, String(item))
                }
              }
            })
          } else if (typeof value === 'object') {
            const nestedParams = objectToURLParams(value)
            nestedParams.forEach((nestedValue, nestedKey) => {
              params.append(`${key}.${nestedKey}`, nestedValue)
            })
          } else {
            params.append(key, String(value))
          }
    }
  }
  return params
}

const printLabelUtilsNew = async function printLabelUtilsNew(
    printer,
    redisCache,
    callback,
    maxChunkBytes = 2000
) {
    const paramsBase = {
        printIp: printer.ip || printer.host_ip,
        printPort: printer.printer_port || printer.host_port
    };

    const pageSize = 5;
    const totalSize = redisCache.size;
    const pages = Math.ceil(totalSize / pageSize);

    const contentList = [];

    for (let page = 0; page < pages; page++) {
        const res = await request("plat_print_get_data", {
            key: redisCache.key,
            start: page * pageSize,
            size: pageSize
        });
        console.log("返回结果:", res)
        if (!res || res.status != "success") {
            throw new Error(`第 ${page} 页获取失败`);
        }
        contentList.push(...res.result);
    }

    if (contentList.length === 0) {
        throw new Error("未获取到任何打印数据");
    }

    const defaultCallback = (success, message) => {
        if (success) console.log('打印成功:', message);
        else console.error('打印失败:', message);
    };

    const resultCallback = callback || defaultCallback;

    const showNotification = (type, message) => {
        if (typeof Tnotify === 'function') {
            Tnotify(type, message);
        }
    };

    const splitIntoChunks = (list, maxBytes) => {
        const chunks = [];
        let currentChunk = [];
        let currentSize = 0;

        list.forEach(cmd => {
            const cmdStr = typeof cmd === 'string' ? cmd : JSON.stringify(cmd);
            const cmdBytes = new TextEncoder().encode(cmdStr).length;

            if (currentSize + cmdBytes > maxBytes) {
                chunks.push([...currentChunk]);
                currentChunk = [];
                currentSize = 0;
            }

            currentChunk.push(cmd);
            currentSize += cmdBytes;
        });

        if (currentChunk.length > 0) {
            chunks.push([...currentChunk]);
        }

        return chunks;
    };

    try {
        let hostIp = printer.host_ip || 'localhost';
        let hostPort = printer.host_port || '7788';
        let hostUrl = 'ws://' + hostIp + ':' + hostPort + '/ws/print';
        const ws = new WebSocket(hostUrl);
        let timeoutId;
        let isCompleted = false;

        const cleanup = () => {
            if (timeoutId) {
                clearTimeout(timeoutId);
                timeoutId = null;
            }
            isCompleted = true;
        };

        ws.onopen = function () {
            showNotification('info', '正在连接打印机...');

            const chunks = splitIntoChunks(contentList, maxChunkBytes);
            let currentChunk = 0;

            const sendNextChunk = () => {
                if (currentChunk >= chunks.length) {
                    cleanup();
                    resultCallback(true, '所有打印片段发送成功');
                    showNotification('success', '所有打印片段发送成功');
                    ws.close(1000);
                    return;
                }

                ws.send(JSON.stringify({
                    ...paramsBase,
                    printCmd: chunks[currentChunk]
                }));
            };

            sendNextChunk();

            timeoutId = setTimeout(() => {
                if (!isCompleted) {
                    cleanup();
                    resultCallback(false, '打印响应超时');
                    showNotification('error', '打印响应超时');
                    ws.close();
                }
            }, 10000);

            ws.onmessage = function (event) {
                const result = JSON.parse(event.data);

                if (result.success) {
                    currentChunk++;
                    sendNextChunk();
                } else {
                    cleanup();
                    resultCallback(false, result.msg || '打印失败');
                    ws.close();
                }
            };
        };

        ws.onerror = function () {
            cleanup();
            resultCallback(false, 'WebSocket 连接失败');
            showNotification('error', 'WebSocket 连接失败');
        };

        ws.onclose = function () {
            if (!isCompleted) cleanup();
        };

    } catch (e) {
        resultCallback(false, e.message);
        showNotification('error', e.message);
    }
}

const printLabelUtils = function printLabelUtils(printer, contentList, callback, maxChunkBytes = 2000) {
    const paramsBase = {
        printIp: printer.ip || printer.host_ip,
        printPort: printer.printer_port || printer.host_port
    };

    console.log('准备打印，参数:', paramsBase);

    const defaultCallback = (success, message) => {
        if (success) console.log('打印成功:', message);
        else console.error('打印失败:', message);
    };

    const resultCallback = callback || defaultCallback;

    const showNotification = (type, message) => {
        if (typeof Tnotify === 'function') Tnotify(type, message);
    };

    const splitIntoChunks = (list, maxBytes) => {
        const chunks = [];
        let currentChunk = [];
        let currentSize = 0;

        list.forEach(cmd => {
            const cmdStr = typeof cmd === 'string' ? cmd : JSON.stringify(cmd);
            const cmdBytes = new TextEncoder().encode(cmdStr).length;

            if (currentSize + cmdBytes > maxBytes) {
                chunks.push([...currentChunk]);
                currentChunk = [];
                currentSize = 0;
            }

            currentChunk.push(cmd);
            currentSize += cmdBytes;
        });

        if (currentChunk.length > 0) chunks.push(currentChunk);
        return chunks;
    };

    try {
        let hostIp = printer.host_ip || 'localhost';
        let hostPort = printer.host_port || '7788';
        let hostUrl = 'ws://' + hostIp + ':' + hostPort + '/ws/print';
        const ws = new WebSocket(hostUrl);
        let timeoutId;
        let isCompleted = false;

        const cleanup = () => {
            if (timeoutId) {
                clearTimeout(timeoutId);
                timeoutId = null;
            }
            isCompleted = true;
        };

        ws.onopen = function () {
            console.log('WebSocket连接已建立，开始分片发送打印命令');
            showNotification('info', '正在连接打印机...');

            const chunks = splitIntoChunks(contentList, maxChunkBytes);
            let currentChunk = 0;

            const sendNextChunk = () => {
                if (currentChunk >= chunks.length) {
                    cleanup();
                    resultCallback(true, '所有打印片段发送成功');
                    showNotification('success', '所有打印片段发送成功');
                    ws.close();
                    return;
                }

                const chunkData = {
                    ...paramsBase,
                    printCmd: chunks[currentChunk]
                };

                console.log(`准备发送片段 ${currentChunk + 1}/${chunks.length}`);
                ws.send(JSON.stringify(chunkData));
                console.log(`已发送片段 ${currentChunk + 1}/${chunks.length}`);
            };

            sendNextChunk();

            timeoutId = setTimeout(() => {
                if (!isCompleted) {
                    cleanup();
                    console.error('打印响应超时');
                    resultCallback(false, '打印响应超时');
                    showNotification('error', '打印响应超时，请检查打印机服务');
                    ws.close();
                }
            }, 10000);

            ws.onmessage = function (event) {
                console.log('收到WebSocket响应:', event.data);

                try {
                    const result = JSON.parse(event.data);

                    if (result.success) {
                        showNotification('success', result.msg || '片段发送成功');

                        currentChunk++;
                        sendNextChunk();
                    } else {
                        cleanup();
                        resultCallback(false, result.msg || '打印片段处理失败');
                        showNotification('warning', result.msg || '打印片段处理失败');
                        ws.close();
                    }
                } catch (e) {
                    cleanup();
                    resultCallback(false, '打印机返回无法解析的响应');
                    showNotification('error', '打印机返回无法解析的响应');
                    ws.close();
                }
            };
        };

        ws.onerror = function (error) {
            console.error('WebSocket连接错误:', error);
            cleanup();
            resultCallback(false, '打印机连接失败');
            showNotification('error', '打印机连接失败，请检查WebSocket服务是否启动');
        };

        ws.onclose = function (event) {
            if (isCompleted) return;
            console.log('WebSocket连接已关闭', event.code, event.reason);
            cleanup();

            if (event.code === 1000) {
                resultCallback(true, '打印任务已发送');
                showNotification('success', '打印任务已发送');
            } else {
                resultCallback(false, `连接异常关闭: ${event.code} ${event.reason || '未知原因'}`);
                showNotification('error', `连接异常关闭: ${event.code} ${event.reason || '未知原因'}`);
            }
        };

        return function cancel() {
            cleanup();
            if (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING) {
                ws.close(1000, '用户取消');
            }
            resultCallback(false, '打印任务已取消');
            showNotification('info', '打印任务已取消');
        };

    } catch (e) {
        const errorMsg = '打印机服务初始化失败: ' + e.message;
        console.error(errorMsg);
        resultCallback(false, errorMsg);
        showNotification('error', errorMsg);
        return function () {};
    }
}

const printSreport =
  function printSreport(code, paramData = {}, datasource = 'N', csrfToken) {
    const params = {
      _PREVENT_CSRF_TOKEN: csrfToken,
      configCode: 'JASPERREPORTURI',
      parurl: 'JASPERREPORTINPUTPAEAMETERURI',
      code: code
    }
    const normalizedParams = Array.isArray(paramData) ? { data: JSON.stringify(paramData) } : { ...paramData }
    this.request('s_report_par_sel', params)
      .then((ret) => {
        if (ret?.status !== 'success') return

        const config = ret.result[0]
        const windowFeatures = getWindowFeatures(1000, 500)
        const resolvedDS = resolveDataSource(datasource, config)
        normalizedParams.vx = Date.now()
        normalizedParams._PREVENT_CSRF_TOKEN = params._PREVENT_CSRF_TOKEN
        handleReportAction(config.susr1, {
          config,
          params: normalizedParams,
          datasource: resolvedDS,
          windowFeatures
        })
      })
      .catch((err) => {
        console.error('报表加载失败:', err)
        alert('报表加载失败，请检查网络或参数配置')
      })

    function resolveDataSource(ds, config) {
      if (ds === 'N') return config.currentdatasource
      if (ds === 'JNDI') return config.jndi
      return config.susr1 === '02' ? config.jndi : config.currentdatasource
    }

    function getWindowFeatures(w, h) {
      const top = (screen.height - h) / 2
      const left = (screen.width - w) / 2
      return `width=${w},height=${h},top=${top},left=${left},toolbar=no,menubar=no`
    }
    function objectToUrlParams(obj) {
      const params = []
      for (const key in obj) {
        if (Array.isArray(obj[key])) {
          obj[key].forEach((item) => {
            params.push(`${encodeURIComponent(key)}=${encodeURIComponent(item)}`)
          })
        } else {
          params.push(`${encodeURIComponent(key)}=${encodeURIComponent(obj[key])}`)
        }
      }
      return params.join('&')
    }
    function handleReportAction(type, { config, params, datasource, windowFeatures }) {
      const actions = {
        '01': () => window.open(config.template_file_name),
        '02': () =>
          window.open(
            params.data
              ? `${config.url}?data=${escape(
                  JSON.stringify({
                    reportPath: config.template_file_name,
                    operationType: 'preview',
                    jndi: datasource,
                    previewType: 'PDF',
                    data: [params]
                  })
                )}`
              : `${config.parurl}${config.template_file_name}&jndi=${datasource}&previewType=${config.type}`,
            '',
            windowFeatures
          ),
        '03': () =>
          window.open(
            `${window.location.origin}/portal.do?componentCode=reportPreview.do&${objectToUrlParams(
              params
            )}&report_template_code=${config.code}&report_datasource_id=${config.currentdatasource}&_REQUEST_TYPE_=a`,
            '',
            windowFeatures
          )
      }
      actions[type]?.()
    }
  }
const request = async function request(serviceCode, param,epp) {
  try {
    const response = await axiosInstance.post(`/service?serviceCode=${serviceCode}`, objectToURLParams(param,epp), {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
    if (response.status == 'success') {
      return {
        ...response,
        status: 'success',
        result: response.data,
        page: { total: response.totalRecords },
        message: response.message
      }
    } else {
      return {
        status: response.status,
        result: response.data,
        message: response.message,
        arrData:{...response}
      }
    }
  } catch (error) {
    throw error
  }
}
const requestCommon = async function requestCommon(serviceCode, param) {
  param = Object.assign(
    {
      whkey: 1
    },
    param
  )
  try {
    const response = await axiosInstance.post(`/service?serviceCode=${serviceCode}`, objectToURLParams(param), {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
    return response
  } catch (error) {
    throw error
  }
}
const routeto = function toPage(name, param) {}
const Tnotify = function Tnotify(type, msg, time) {
  TinyNotify({
    type: type || 'success',
    message: msg || '保存成功',
    position: 'top-right',
    duration: time || 2000,
    customClass: 'my-custom-cls'
  })
}
const debounce = function(func, wait = 500, immediate = false) {
  let timer = null;
  let result = null;

  const debounced = function (...args) {
    const context = this;

    if (timer) clearTimeout(timer);

    if (immediate) {
      const callNow = !timer;
      timer = setTimeout(() => {
        timer = null;
      }, wait);
      if (callNow) result = func.apply(context, args);
    } else {
      timer = setTimeout(() => {
        result = func.apply(context, args);
      }, wait);
    }

    return result;
  };

  debounced.cancel = function () {
    clearTimeout(timer);
    timer = null;
  };

  return debounced;
}

class UUIDGenerator {
  constructor() {
      this.hasCrypto = typeof crypto !== 'undefined';
  }
  
  static v4() {
      if (typeof crypto !== 'undefined' && crypto.randomUUID) {
          return crypto.randomUUID();
      }
      
      if (typeof crypto !== 'undefined' && crypto.getRandomValues) {
          return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
              const r = crypto.getRandomValues(new Uint8Array(1))[0] & 0xf;
              const v = c === 'x' ? r : (r & 0x3 | 0x8);
              return v.toString(16);
          });
      }
      
      return this._fallbackV4();
  }
  
  static _fallbackV4() {
      return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
          const r = Math.random() * 16 | 0;
          const v = c === 'x' ? r : (r & 0x3 | 0x8);
          return v.toString(16);
      });
  }
  
  static v1() {
      const timestamp = Date.now();
      const random = Math.random().toString(16).substring(2);
      
      return [
          this._hex(timestamp & 0xffffffff, 8),
          this._hex(timestamp >> 32 & 0xffff, 4),
          '4' + this._hex(timestamp >> 48 & 0x0fff, 3),
          (8 + Math.random() * 4 | 0).toString(16) + this._hex(Math.random() * 0x3fff | 0, 3),
          this._hex(Math.random() * 0x3fffffff | 0, 8)
      ].join('-');
  }
  
  static short() {
      return Math.random().toString(36).substring(2, 10);
  }
  
  static numeric(length = 8) {
      const min = Math.pow(10, length - 1);
      const max = Math.pow(10, length) - 1;
      return Math.floor(min + Math.random() * (max - min + 1)).toString();
  }
  
  static batch(count, version = 'v4') {
      const uuids = [];
      for (let i = 0; i < count; i++) {
          uuids.push(this[version]());
      }
      return uuids;
  }
  
  static validate(uuid) {
      const pattern = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
      return pattern.test(uuid);
  }
  
  static compact(uuid) {
      return uuid.replace(/-/g, '');
  }
  
  static expand(compactUuid) {
      const pattern = /([0-9a-f]{8})([0-9a-f]{4})([0-9a-f]{4})([0-9a-f]{4})([0-9a-f]{12})/i;
      return compactUuid.replace(pattern, '$1-$2-$3-$4-$5');
  }
  
  static getTimestamp(uuid) {
      if (!this.validate(uuid)) return null;
      
      const parts = uuid.split('-');
      if (parts[2].charAt(0) !== '1') return null;
      
      const timeLow = parseInt(parts[0], 16);
      const timeMid = parseInt(parts[1], 16);
      const timeHigh = parseInt(parts[2].substring(1), 16);
      
      const timestamp = (timeHigh << 48) | (timeMid << 32) | timeLow;
      return new Date(timestamp / 10000 - 12219292800000);
  }
  
  static _hex(value, length) {
      return value.toString(16).padStart(length, '0');
  }
}

const audioCache = {};
const audioMap = {
  success: `${import.meta.env.BASE_URL}audio/success.wav`,
  warning: `${import.meta.env.BASE_URL}audio/warning.wav`,
  error: `${import.meta.env.BASE_URL}audio/error.wav`
};

let isUnlocked = false;
const unlockHandler = async () => {
  if (isUnlocked) return;
  isUnlocked = true;
  await preloadAllAudios();
  document.removeEventListener('click', unlockHandler);
};
document.addEventListener('click', unlockHandler);

async function preloadAllAudios() {
  for (const type in audioMap) {
    try {
      const url = audioMap[type];
      const res = await fetch(url, { method: 'GET', cache: 'no-cache' });
      if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
      
      const blob = await res.blob();
      const blobUrl = URL.createObjectURL(blob);

      const audio = new Audio(blobUrl);
      audio.preload = 'auto';
      
      await new Promise((resolve, reject) => {
        audio.oncanplaythrough = resolve;
        audio.onerror = reject;
      });
      
      audioCache[type] = audio;
    } catch (e) {
      console.log('预加载音频失败:', type, e);
    }
  }
}

function playSound(type) {
  if (!isUnlocked || !audioCache[type]) return;

  try {
    const audio = audioCache[type];
    audio.currentTime = 0;
    audio.play().catch(err => console.log('播放忽略:', err));
  } catch (err) {
    console.log('播放忽略:', err);
  }
}

const TinyNotify = (options) => {
  playSound(options.type);
  originalTinyNotify(options);
};
export {
  axios,
  axiosInstance,
  buildQueryParams,
  convertFilterSort,
  convertFiltersToDynamicParam,
  formatNumber,
  isJSON,
  Modal,
  objectToFormData,
  objectToURLParams,
  printLabelUtils,
  printLabelUtilsNew,
  printSreport,
  request,
  requestCommon,
  routeto,
  TinyLoading,
  TinyNotify,
  Tnotify,
  UUIDGenerator,
  debounce
}