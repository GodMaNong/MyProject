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
export const robustFixEncoding = (text) => {
  if (!text) return text

  // 先尝试智能修复
  let fixed = smartFixEncoding(text)

  // 如果还有问号方块字符，尝试更激进的方法
  if (/��/.test(fixed)) {
    // 移除所有无法识别的字符序列，但保留换行符
    fixed = fixed.replace(/�{1,3}/g, '')
      .replace(/[^\u0000-\u007E\u4E00-\u9FFF\u3000-\u303F\uFF00-\uFFEF\u2000-\u206F\n\r\t]/g, '')

    // 尝试重新编码
    try {
      const encoder = new TextEncoder()
      const decoder = new TextDecoder('utf-8', { fatal: false })
      const bytes = encoder.encode(fixed)
      fixed = decoder.decode(bytes)
    } catch (e) {
      // 忽略错误
    }
  }

  return fixed
}

export const smartFixEncoding = (text) => {
  if (!text) return text

  // 先保存原始的换行结构
  const originalNewlines = text.match(/\r?\n|\r/g) || []

  // 检测是否是常见的 UTF-8 被误读为 Latin-1 的情况
  const isLikelyMojibake = (str) => {
    const mojibakePatterns = [
      /Ã[^]*/g,
      /â[^]*/g,
      /é[^]*/g,
      /ä[^]*/g,
      /å[^]*/g,
      /æ[^]*/g,
      /œ[^]*/g
    ]
    return mojibakePatterns.some(pattern => pattern.test(str))
  }

  // 修复 UTF-8 Mojibake
  const fixUtf8Mojibake = (str) => {
    // 将字符串分割成行，分别处理每行以保留换行结构
    const lines = str.split(/\r?\n|\r/)
    const processedLines = lines.map(line => {
      // 创建字节数组
      const bytes = new Uint8Array(line.length)
      for (let i = 0; i < line.length; i++) {
        bytes[i] = line.charCodeAt(i)
      }

      // 尝试修复编码
      let result = ''
      let i = 0
      while (i < bytes.length) {
        if (bytes[i] < 128) {
          // ASCII 字符直接保留
          result += String.fromCharCode(bytes[i])
          i++
        } else {
          // 尝试解码可能的双字节 UTF-8
          if (i + 1 < bytes.length && (bytes[i] & 0xE0) === 0xC0) {
            const codePoint = ((bytes[i] & 0x1F) << 6) | (bytes[i + 1] & 0x3F)
            if (codePoint >= 0x80) {
              result += String.fromCharCode(codePoint)
              i += 2
              continue
            }
          }
          // 尝试解码三字节 UTF-8
          if (i + 2 < bytes.length && (bytes[i] & 0xF0) === 0xE0) {
            const codePoint = ((bytes[i] & 0x0F) << 12) |
              ((bytes[i + 1] & 0x3F) << 6) |
              (bytes[i + 2] & 0x3F)
            if (codePoint >= 0x800 && !(codePoint >= 0xD800 && codePoint <= 0xDFFF)) {
              result += String.fromCharCode(codePoint)
              i += 3
              continue
            }
          }
          // 如果无法解码，尝试作为 Latin-1 处理
          try {
            const decoder = new TextDecoder('latin1')
            const byteArray = new Uint8Array([ bytes[i] ])
            result += decoder.decode(byteArray)
          } catch (e) {
            result += '�'
          }
          i++
        }
      }
      return result
    })

    // 用原来的换行符重新组合
    return processedLines.join('\n')
  }

  // 更智能的乱码检测
  const hasChineseChars = /[\u4e00-\u9fff]/.test(text)
  const hasMojibake = isLikelyMojibake(text)

  // 如果有乱码特征，尝试修复
  if (hasMojibake || (!hasChineseChars && /[^\x00-\x7F]/.test(text))) {
    const fixed = fixUtf8Mojibake(text)
    // 检查修复效果
    if (/[\u4e00-\u9fff]/.test(fixed) || fixed.length > text.length * 0.8) {
      return fixed
    }
  }

  // 最终清理：保留换行符和常用字符
  return text
    .replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F-\u009F\uFFFD\uFFFE\uFFFF]/g, '')
    .replace(/\r\n|\r/g, '\n') // 统一换行符
    .replace(/[^\S\n\r\t]+/g, ' ') // 合并多个空白字符（保留换行）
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