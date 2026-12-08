export * from './context'

/** 获取对应上传文件图片 */
export const getFileSvg = (type) => {
  switch (type) {
    case 'doc':
    case 'docx':
      return '#LiveCloud-common-word'
    case 'pdf':
      return '#LiveCloud-common-pdf'
    case 'ppt':
    case 'pptx':
      return '#LiveCloud-common-ppt'
    case 'png':
    case 'jpg':
    case 'jpeg':
    case 'gif':
    case 'bmp':
    case 'webp':
    case 'svg':
      return '#LiveCloud-common-image-files'
    case 'md':
    case 'markdown':
      return '#LiveCloud-common-md'
    case 'txt':
      return '#LiveCloud-common-txt'
    case 'video':
    case 'mp4':
    case 'avi':
    case 'mov':
    case 'wmv':
    case 'flv':
    case 'mkv':
    case 'webm':
    case 'ogv':
    case 'ogx':
      return '#LiveCloud-common-video-files'
    case 'css':
      return '#LiveCloud-common-css'
    case 'js':
      return '#LiveCloud-common-js'
    case 'html':
      return '#LiveCloud-common-html'
    case 'xlsx':
    case 'xls':
      return '#LiveCloud-common-xsl'
    case 'xml':
      return '#LiveCloud-common-xmlwenjian'
    default:
      return '#LiveCloud-common-common-files'
  }
}

/**
   * 将字节转换为带单位的可读格式
   * @param {number} bytes - 字节数
   * @param {number} decimals - 保留小数位数
   * @returns {string} 格式化后的文件大小
   */
export const formatFileSize = (bytes, decimals = 2) => {
  if (bytes === 0) return '0 Bytes'

  const k = 1024
  const sizes = [ 'Bytes', 'KB', 'MB', 'GB', 'TB', 'PB' ]
  const i = Math.floor(Math.log(bytes) / Math.log(k))

  return parseFloat((bytes / Math.pow(k, i)).toFixed(decimals)) + ' ' + sizes[i]
}

/**
 * 请求插件2的数据
 * @param {string} toolId 工具ID
 * @returns {Promise} 返回插件2的数据
 */
export const requestPlugin2Data = (toolId) => {
  return new Promise((resolve) => {
    if (!window.globalEventBus) {
      console.error('全局事件总线未初始化')
      resolve(null)
      return
    }

    const requestId = Date.now().toString()
    const requestData = {
      type:      'get_Data',
      action:    'request', // 标记为请求
      requestId: requestId,
      timestamp: new Date().toISOString(),
      source:    'AI' // 标记来源
    }

    // 设置一次性响应监听器
    const responseHandler = (responseData) => {
      // 验证响应数据：匹配请求ID且是响应类型
      if (responseData.requestId === requestId && responseData.action === 'response') {
        // 取消监听
        window.globalEventBus.unsubscribe(`${toolId}-response`, responseHandler)
        resolve(responseData)
      }
    }

    // 先订阅响应事件
    window.globalEventBus.subscribe(`${toolId}-response`, responseHandler)

    // 发布请求事件
    window.globalEventBus.publish(`${toolId}-request`, requestData)
    // 发布处理结果事件 获取toolId
    window.globalEventBus.publish('AI-result-toolId', toolId)
    
    // 设置超时处理
    setTimeout(() => {
      window.globalEventBus.unsubscribe(`${toolId}-response`, responseHandler)
      resolve(null)
    }, 10000) // 10秒超时
  })
}
/**
 * 请求插件2数据并将处理结果发回（双向通信）
 * @param {string} toolId 工具ID
 * @param {Function} dataProcessor 数据处理函数，接收插件2数据并返回处理结果
 * @param {Object} options 配置选项
 * @returns {Promise} 返回完整的通信结果
 */

/**
 * 将AI处理后的结果发回给插件2
 */
export const sendProcessedResultToPlugin2 = (toolId, processedResult) => {
  // const resultPackage = {
  //   type:        'AI_PROCESSED_RESULT',
  //   action:      'processed_result',
  //   timestamp:   new Date().toISOString(),
  //   source:      'AI',
  //   destination: 'Plugin2',
  //   // 处理结果数据
  //   data:        processedResult
  // }

  try {
    // 发送处理结果
    window.globalEventBus.publish(`${toolId}-processed-result`, toolId)
  } catch (error) {
    console.error('❌ 发送处理结果失败:', error)
  }
}

/** 接口参数转formData */
export const getFormData = (param) => {
  const formData = new FormData()
  Object.keys(param).forEach(key => {
    if (livecloud.isArray(param[key])) {
      param[key]?.forEach(t => {
        formData.append(key, t)
      })
    } else {
      formData.append(key, param[key])
    }
  })
  return formData
}

/** 行模板解析 */
export const getTemplate = (content, searchContent) => {
  const { records, templates, i18ns, layouts } = content ?? {}
  const temp = []
  if (records?.length > 0) {
    records?.map((item) => {
      // 判断item里是否存在record字段 
      if (item && Object?.keys(item)?.includes('records')) {
        /** 综合页签数据 被渲染的富文本 */
        const listStr = item?.['records']?.map((t) => {
          if (!templates?.[`${t?.['livecloud_row_template']}`]?.['data']) return
          return livecloud.replacePlaceholder(
            templates?.[`${t?.['livecloud_row_template']}`]?.['data'],
            t,
            i18ns,
            (value) =>
              String(value)
          )
        }).join('')
        // 找到对应模块布局样式
        if (layouts) {
          const typeName = Object?.keys(layouts)?.find(key => key === item?.['name']) ?? ''
          // 替换国际化字符串
          const obj = {
            name:      item?.['name'] ?? '',
            type:      layouts?.[`${typeName}`]?.type,
            templates: listStr,
            column:    layouts?.[`${typeName}`]?.column
          }
          return temp.push(obj)
        }
      } else {
        /** 除单标签的被渲染的富文本 */
        if (!Object?.values(templates ?? '')?.[0]?.['data']) return
        const obj = livecloud.replacePlaceholder(Object.values(templates ?? '')?.[0]?.['data'], item, i18ns,
          (value) =>
            String(value)
        )
        temp.push(obj)
      }
    })
  }
  return temp
}

// 编码修复函数
/**
 * 鲁棒性编码修复 - 完整版
 * 处理各种乱码场景：GBK误读、UTF-8损坏、Emoji丢失等
 */
export const robustFixEncoding = (text) => {
  if (!text) return text

  let fixed = text

  // ========== 新增：检测是否包含 HTML 标签 ==========
  const hasHtmlTags = (str) => {
    // 检测常见的 HTML 标签
    const htmlTagRegex = /<(\w+)(\s+[^>]*)?>[\s\S]*?<\/\1>|<(\w+)(\s+[^>]*)?\/?>/
    return htmlTagRegex.test(str)
  }

  // 如果包含 HTML 标签，跳过编码修复，只做基本清理
  if (hasHtmlTags(fixed)) {
    // 只移除控制字符，保留 HTML 结构
    fixed = fixed
      .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, '')
      .replace(/[\u200B-\u200F\u2028-\u202F\uFEFF]/g, '')
      .replace(/�/g, '')
    return fixed
  }

  // ========== 第一步：智能预修复 ==========
  fixed = smartFixEncoding(fixed)

  // ========== 第二步：检测乱码 ==========
  const isGarbled = (str) => {
    if (!str || str.length === 0) return false
    
    // 统计有效字符
    const chineseCount = (str.match(/[\u4E00-\u9FFF]/g) || []).length
    const asciiCount = (str.match(/[\x20-\x7E]/g) || []).length
    const emojiCount = (str.match(/[\u{1F000}-\u{1FFFF}]/gu) || []).length
    const totalCount = str.length
    
    // 如果中文+ASCII+Emoji占比低于60%，判定为乱码
    const validRatio = (chineseCount + asciiCount + emojiCount) / totalCount
    return validRatio < 0.6
  }

  // ========== 第三步：多策略修复 ==========
  if (isGarbled(fixed)) {
    const strategies = [
      // 策略1：尝试 UTF-8 重新解码
      () => {
        try {
          const bytes = new TextEncoder().encode(fixed)
          return new TextDecoder('utf-8', { fatal: false }).decode(bytes)
        } catch { return null }
      },
      // 策略2：尝试 GBK 解码（中文乱码常见）
      () => {
        try {
          const bytes = new Uint8Array(fixed.length)
          for (let i = 0; i < fixed.length; i++) {
            bytes[i] = fixed.charCodeAt(i) & 0xFF
          }
          return new TextDecoder('gbk', { fatal: false }).decode(bytes)
        } catch { return null }
      },
      // 策略3：尝试 Latin-1 → UTF-8 转码
      () => {
        try {
          const bytes = new Uint8Array([ ...fixed ].map(c => c.charCodeAt(0) & 0xFF))
          return new TextDecoder('utf-8', { fatal: false }).decode(bytes)
        } catch { return null }
      },
      // 策略4：URI 解码
      () => {
        try {
          return decodeURIComponent(fixed)
        } catch { return null }
      }
    ]

    for (const strategy of strategies) {
      const result = strategy()
      if (result && !isGarbled(result) && result.length > 0) {
        fixed = result
        break
      }
    }
  }

  // ========== 第四步：清理不可见字符，保留 Emoji ==========
  fixed = fixed
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, '') // 移除控制字符
    .replace(/[\u200B-\u200F\u2028-\u202F\uFEFF]/g, '') // 移除零宽字符
    .replace(/�/g, '') // 移除替换字符

  // ========== 第五步：如果修复后还是乱码，尝试暴力提取中文 ==========
  if (isGarbled(fixed)) {
    const chineseMatch = fixed.match(/[\u4E00-\u9FFF\u3000-\u303F\x20-\x7E\n\r\t]+/g)
    if (chineseMatch) {
      fixed = chineseMatch.join('')
    }
  }

  return fixed
}

/**
 * 智能预修复
 */
export const smartFixEncoding = (text) => {
  if (!text) return text
  
  let result = text
  
  // 修复 %XX 格式的 URL 编码
  result = result.replace(/%([0-9A-F]{2})/gi, (_, hex) => {
    try {
      return decodeURIComponent(`%${hex}`)
    } catch { return `%${hex}` }
  })
  
  // 修复连续问号（可能是编码损坏的标志）
  result = result.replace(/\?{4,}/g, ' ')
  
  // 移除空字符
  result = result.replace(/\x00/g, '')
  
  // 修复常见的 GBK 乱码特征（锟拷 -> 空）
  result = result.replace(/[锟拷]/g, '')
  
  return result
}

/** 文件上传权限 */

// 根据 ability 生成 accept 属性和验证规则
export const getAcceptTypes = (ability) => {
  const types = []

  if (ability?.uploadImage) {
    types.push('image/*')
  }
  if (ability?.uploadVideo) {
    types.push('video/*')
  }
  if (ability?.uploadVoice) {
    types.push('audio/*')
  }
  if (ability?.uploadDocument) {
    types.push(
      '.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.zip,.rar,.7z',
      'application/msword',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      'application/vnd.ms-excel',
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      'application/vnd.ms-powerpoint',
      'application/vnd.openxmlformats-officedocument.presentationml.presentation',
      'application/pdf',
      'text/plain',
      'application/zip',
      'application/x-rar-compressed',
      'application/x-7z-compressed'
    )
  }

  return types.join(',')
}