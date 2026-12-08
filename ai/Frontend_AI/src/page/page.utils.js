import { useMemo } from 'react'
import { request } from 'src/apis'
import { formatFileSize, getFileSvg, getFormData, requestDataFromPlugin2, requestPlugin2Data } from 'src/utils'
import { CREATOR_ID, MORE_OPTION, OPERATE_LOCATION, PAGE_MODE, UPLOAD_TYPE } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import { previewFile, downloadFile } from '@livebos/core/actions'

let isDragging = false
let timer = null
/**
 * usePageUtils hook
 * @param {any} props
 * @returns {any}
 */

export function usePageUtils(props) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    // 是否在炫彩的默认进入页面
    isDefaultColorPage:   true,
    colorPageHead:        null,
    // 页面模式 
    mode:                 props?.mode ?? PAGE_MODE.DEFAULT,
    // 历史会话和新建会话显示位子
    operateLocation:      OPERATE_LOCATION.BOTTOM,
    // 拖拽宽度
    width:                props?.initWidth ?? '57.875rem',
    // 国际化
    i18ns:                null,
    // 是否允许显示ai
    enabled:              false,
    // 用户信息
    userInfo:             null,
    // 标题
    title:                '',
    // 是否打开AI悬浮框
    openDraw:             props?.isOpen ?? false,
    // 当前角色
    currentRole:          null,
    // 当前聊天模型
    currentModel:         null,
    // 聊天模型列表
    modelArr:             [],
    // 聊天数据
    talkData:             [],
    // 当前聊天进度提示
    currentTalkProgress:  null,
    // 聊天模型按钮
    anchorElModel:        null,
    // 历史记录
    historyData:          [],
    // 角色列表
    userArr:              [],
    // 更多按钮
    anchorElMore:         null,
    // 打开底部弹窗
    openBottom:           false,
    // 底部弹窗渲染界面类型
    bottomType:           null,
    // 会话id
    messageId:            null,
    // 加载
    loading:              false,
    // 新增中断
    stop:                 false,
    thinkLoading:         false,
    // 全屏
    fullScreen:           false,
    // 显示更多思考
    showMoreThink:        false,
    // 新建对话和历史对话按钮
    textareaList:         [],
    // 助理详情和创建助理按钮
    textareaTopRightList: [],
    // 语音输入
    isRecording:          false,
    // 跳转链接
    jumpUrl:              null,
    // 是否隐藏助手
    hideAssistant:        props?.hideAssistant ?? false,
    // 是否隐藏模型
    hideModel:            props?.hideModel ?? false,
    // 发起会话需要的参数
    action:               null,
    // 发起会话需要的参数
    event:                null,
    // 插件pluginId集
    plugins:              [],
    // 上传文件列表
    uploadFileList:       [],
    // step会话步骤
    steps:                null,
    // 打开菜单
    openMenu:             true,
    // 菜单宽度
    drawerWidth:          16,
    // 标签列表
    tags:                 null,
    // 预览代码
    previewCode:          null,
    // 工具栏
    toolBarOpen:          false,
    // 是否隐藏消息
    hideMsg:              false,
    // 当前选中的消息项索引 （toolBar)
    currentTargetIndex:   -1
  })
  const { REQUEST_ERROR } = livecloud
  const actions = useMemo(() => new class {
    // 声明控制器属性
    currentController = null
    
    // 初始化
    init = async () => {
      const { openDraw } = getNewState()
      const dragElement = document.getElementById('aiDrag')
      dragElement.style.bottom = '50%'
      dragElement.style.right = 0
      // 判断当打开左侧面板的时候隐藏机器人
      if (props?.isOpen) {
        dragElement.style.display = 'none'
      }
      // 判断当没有在导航栏上加载ai-toolBar插件的时候也希望能调用window.livecloud.closeAI()关闭
      if (!window.livecloud.closeAI) {
        window.livecloud.closeAI = () => {
          this.handleOpenDraw(true)
        }
      }
      this.createChat()
    }

    /** choseModel 选择模型  */
    closeDraw = () => {
      setState('openDraw', false)
    }

    /** 创建会话接口*/
    createChat = async (params, alreadyUpdateUserArr = false, alreadyUpdateRoleArr = false) => {

      this.handleStopGeneration()
      const { currentRole, hideModel: paramHideModel, hideAssistant: paramHideAssistant, userArr } = getNewState()
      const propsKeys = Object.keys(props)
      // 订阅这里的messageId 如果有订阅key，就用传入的messageId，没有就用旧的messageId
      const pubMessageId = props?.subscribeKey ? (props?.messageId ?? '') : (window.livecloud.oldAIMessageId ?? '')
      const url = [ 'agent', 'hideModel', 'hideAssistant', 'mode' ].some(key => propsKeys?.includes(key)) && props?.isOpen === undefined && props.subscribeKey?.length > 0 ?
        `/livecloud/ai/config.pagex?toolbar=${props?.isOpen ? (props?.toolbar ?? 'toolbar') : (props?.toolbar ?? '')}&token=${props?.token ?? ''}&messageId=${pubMessageId}&hideModel=${props?.hideModel ?? false}&hideAssistant=${props?.hideAssistant ?? false}&agent=${props?.agent ?? ''}&mode=${props?.mode ?? ''} `
        :
        `/livecloud/ai/config.pagex?toolbar=${props?.isOpen ? (props?.toolbar ?? 'toolbar') : (props?.toolbar ?? '')}&token=${props?.token ?? ''}&messageId=${window.livecloud.oldAIMessageId ?? ''} `

      const res = await request(url, params)
      if (res === REQUEST_ERROR) return
      const { aipicture, welcomeMessage, operateLocation, mode, uiPageModels, i18n, messageId, title, data, records, roleModel, aiModel, userInfo, enabled, indexUrl, hideAssistant, hideModel } = res
      if (!props?.subscribeKey) {
        window.livecloud.oldAIMessageId = messageId
      }
      if (i18n) {
        I18NS.i18ns = i18n
        const temp = roleModel?.roleModels
        const newUserArr = temp?.some(t => t.id === roleModel?.role.id) ? temp : [ ...temp, roleModel?.role ]
        window.aiCurrentRoleCurrent = roleModel?.role
        setState({
          plugins:      uiPageModels,
          enabled,
          jumpUrl:      `${indexUrl}&messageId=${messageId}`,
          i18ns:        i18n,
          title:        title,
          action:       res?.action,
          hideMsg:      false,
          event:        res?.event,
          textareaList: [
            { name: I18NS.NEW_SESSION, icon: '#LiveCloud-znzs-xinjianduihua', type: MORE_OPTION.ADD },
            { name: I18NS.HISTORICAL_DIALOGUE, icon: '#LiveCloud-znzs-lishiduihua', type: MORE_OPTION.HISTORY }
          ],
          textareaTopRightList: [
            // { name: I18NS.ASSISTANT_DETAILS, icon: '#LiveCloud-znzs-aikuozhan-zhulixiangqing', type: MORE_OPTION.DETAIL }
            // { name: I18NS.CREATION_ASSISTANT, icon: '#LiveCloud-znzs-aikuozhan-chuangjianzhuli', type: MORE_OPTION.CREATOR }
          ],
          // talkData:      data,
          // 为每个数据添加end属性防止初始加载时插件不显示
          talkData:      data?.map(l => ({ ...l, end: true, sessionId: l?.sessionId || (Date.now() + '_' + Math.random().toString(36).substr(2, 9)) })),
          historyData:   records,
          currentRole:   alreadyUpdateRoleArr ? roleModel?.role : (currentRole ?? roleModel?.role),
          userArr:       alreadyUpdateRoleArr ? temp : (alreadyUpdateUserArr ? userArr : newUserArr),
          hideModel,
          hideAssistant,
          messageId:     messageId,
          currentModel:  aiModel?.name,
          modelArr:      aiModel?.aiModels,
          userInfo,
          operateLocation,
          colorPageHead: {
            aipicture,
            welcomeMessage
          },
          mode,
          tags: roleModel?.tags
        })
      }
      // 当props?.toolbar === 'window'打开ai界面 需要发起会话
      if (props?.toolbar === 'window') {
        this.sendChat(true)
      }
    }

    /** 在历史页签中打开ai */
    handleJump = () => {
      const { jumpUrl } = getNewState()
      this.closeDraw()
      livecloud.open(jumpUrl, 0, { title: 'AI助手' })
    }

    /** 停止生成 */
    handleStopGeneration = () => {
      const { loading, talkData, currentRole } = getNewState()
      if (!currentRole) return
      const temp = [ ...talkData, { picture: currentRole?.picture, message: '', tip: true, type: 1 } ]
      // 主动 abort 当前进行中的 fetch（浏览器会发 TCP RST），让服务端立即感知客户端断开
      if (this.currentController) {
        try {
          this.currentController.abort()
        } catch (e) {
          // ignore
        }
        this.currentController = null
      }
      setState({
        stop:         true,
        thinkLoading: false,
        loading:      false,
        talkData:     loading ? temp : talkData
      })
    }

    /** 发起会话 templateStr：行模版或是html点击按钮传入进行会话字符串*/
    sendChat = async (msg = false, templateStr = null) => {
      const { isDefaultColorPage, currentRole, uploadFileList } = getNewState()
      let bonusData = null
      if (!currentRole) return
      if (props?.subscribeKey) {
        // 1. 先请求插件2的数据
        try {
          const plugin2Data = await requestPlugin2Data(props?.subscribeKey)
          if (plugin2Data) {
            const obj = plugin2Data?.data
            Object.assign(obj, {
              subscribeKey: props?.subscribeKey
            })
            bonusData = obj
          } else {
            console.log('插件2无数据返回或请求超时')
          }
        } catch (error) {
          console.error('请求插件2数据失败:', error)
        }
      }

      this.handleStopGeneration() // 先停止已有请求
      // 只要有上传文件，就不显示警告
      const hasUploadFiles = uploadFileList && uploadFileList.length > 0
      if (!msg && props.inputValueRef.current === '' && !hasUploadFiles) return livecloud.tip.warn(I18NS.ENTER_CONTENT)
      // 构建新的用户消息并添加到聊天数据中
      const newUserMessage = {
        type:    0,
        message: templateStr ?? props.inputValueRef.current,
        picture: currentRole?.picture,
        uploadFileList
      }
      setState(prevState => ({
        talkData:           !msg ? [ ...prevState.talkData, newUserMessage ] : prevState.talkData,
        loading:            true,
        thinkLoading:       true,
        isDefaultColorPage: false,
        hideMsg:            false
      }))
      this.getChunk(bonusData)
      // 清空输入框
      props.inputValueRef.current = ''
      props.textareaRef.current.value = ''
    }

    /** 发起流式请求*/
    getChunk = async (bonusData = null) => {
      const { uploadFileList, steps } = getNewState()
      setState({
        stop:           false,
        uploadFileList: []
      })

      if (window.aiChangesAIUploadList) {
        window.aiChangesAIUploadList({ uploadFileList: [] })
        window.isClearAIUploadList = true
      }

      const { action, event, stop, messageId, currentModel, currentRole } = getNewState()
      const commonParam = {
        messageId: messageId,
        action,
        event,
        message:   props.inputValueRef.current,
        roleId:    currentRole?.id ?? '',
        model:     currentModel
      }
      const param = uploadFileList?.length > 0 ? { ...commonParam, fileList: uploadFileList?.map(t => t.id) } : commonParam
      const bonusDataParam = bonusData ? JSON.stringify({ ...param, bonusData }) : JSON.stringify(param)

      try {
        if (stop) return
        // 创建 AbortController 供"停止生成"时主动断开连接（发 TCP RST 让服务端立即感知）
        this.currentController = new AbortController()
        const response = await fetch(`${livecloud.basename}/livecloud/ai/message.ai`, {
          method:  'POST',
          body:    bonusDataParam,
          signal:  this.currentController.signal,
          headers: {
            'Content-Type':  'application/json; charset=utf-8',
            'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
          }
        })
        if (!response.ok) throw new Error(I18NS.REQUEST_FAILED)

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        let buffer = ''

        // 生成唯一的会话ID
        const sessionId = Date.now() + '_' + Math.random().toString(36).substr(2, 9)
        // 创建AI消息容器
        let aiMessageIndex = -1
        setState(prev => {
          const newTalkData = [ ...prev.talkData ]
          const newMessage = {
            type:          1,
            message:       '',
            think:         '',
            other:         '',
            sessionId:     sessionId,
            end:           false,
            contentChunks: []
          }
          newTalkData.push(newMessage)
          aiMessageIndex = newTalkData.length - 1
          return { talkData: newTalkData }
        })

        // 使用 requestAnimationFrame 进行批量更新
        let updateTimer = null
        let lastUpdateTime = Date.now()

        // 累积完整的原始内容
        let rawFullContent = ''
        let rawThinkContent = ''
        let rawOtherContent = ''

        // 用于拼接被拆分的标记
        let markerBuffer = ''
        let currentProgressText = ''

        // 步骤树相关变量
        let stepMap = {} // 存储所有步骤节点的映射表

        // 构建步骤树的函数
        const buildStepTree = () => {
          const roots = []
          const nodes = Object.values(stepMap)

          // 先重置所有节点的 children
          nodes.forEach(node => {
            node.children = []
          })

          // 建立父子关系
          nodes.forEach(node => {
            const parentId = node.step.parentId
            if (parentId === null || parentId === undefined || parentId === 'null') {
              // 根节点
              if (!roots.find(r => r.step.id === node.step.id)) {
                roots.push(node)
              }
            } else {
              // 子节点
              const parent = stepMap[parentId]
              if (parent) {
                if (!parent.children) {
                  parent.children = []
                }
                // 避免重复添加
                if (!parent.children.find(child => child.step.id === node.step.id)) {
                  parent.children.push(node)
                }
              } else {
                // 父节点不存在，作为根节点
                if (!roots.find(r => r.step.id === node.step.id)) {
                  roots.push(node)
                }
              }
            }
          })

          // 对每个节点的 children 排序
          const sortNodes = (nodes) => {
            // 按输出顺序排序（使用 _order 字段）
            nodes.sort((a, b) => {
              const orderA = a._order !== undefined ? a._order : 0
              const orderB = b._order !== undefined ? b._order : 0
              return orderA - orderB
            })
            nodes.forEach(node => {
              if (node.children && node.children.length > 0) {
                sortNodes(node.children)
              }
            })
          }
          sortNodes(roots)

          return roots
        }

        // 更新步骤的辅助函数
        const updateSteps = (stepData) => {
          const stepId = stepData.step.id

          // 如果节点已存在，更新它（保留children，但更新step数据）
          if (stepMap[stepId]) {
            const existingChildren = stepMap[stepId].children || []
            stepMap[stepId] = {
              ...stepData,
              children: existingChildren
            }
          } else {
            // 新节点
            stepMap[stepId] = {
              ...stepData,
              children: []
            }
          }

          // 重新构建树
          const tree = buildStepTree()

          // 更新状态
          setState(prev => {
            const newTalkData = [ ...prev.talkData ]
            if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
              newTalkData[aiMessageIndex] = {
                ...newTalkData[aiMessageIndex],
                stepTree: tree
              }
            }
            return {
              talkData: newTalkData,
              steps:    {
                ...prev.steps,
                [sessionId]: tree
              }
            }
          })
        }

        // 标记检测和拼接函数
        const processMarkerBuffer = () => {
          if (!markerBuffer) return ''

          if (markerBuffer.includes('===FUNCTION_START===')) {
            const result = markerBuffer
            markerBuffer = ''
            return result
          }
          if (markerBuffer.includes('===FUNCTION_END===')) {
            const result = markerBuffer
            markerBuffer = ''
            return result
          }

          const targetMarkers = [ '===FUNCTION_START===', '===FUNCTION_END===' ]
          for (const marker of targetMarkers) {
            for (let i = 1; i <= marker.length; i++) {
              const prefix = marker.substring(0, i)
              if (markerBuffer.endsWith(prefix)) {
                return ''
              }
            }
          }

          const result = markerBuffer
          markerBuffer = ''
          return result
        }

        const isPotentialMarker = (text) => {
          if (!text) return false
          const markerPatterns = [ '=', 'FUNCTION', 'START', 'END', '_' ]
          return markerPatterns.some(pattern => text.includes(pattern)) ||
            text === '===' ||
            text === 'FUNCTION' ||
            text === '_START===' ||
            text === '_END==='
        }

        const throttledUpdate = () => {
          if (updateTimer) return

          updateTimer = requestAnimationFrame(() => {
            setState(prev => {
              const newTalkData = [ ...prev.talkData ]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message: rawFullContent,
                  think:   rawThinkContent,
                  other:   rawOtherContent,
                  end:     false
                }
              }
              return {
                talkData:            newTalkData,
                currentTalkProgress: currentProgressText || null
              }
            })
            updateTimer = null
            lastUpdateTime = Date.now()
          })
        }

        const mergeThinkContent = (thinkContent1, thinkContent2) => {
          if (thinkContent1 && thinkContent2) {
            return thinkContent1 + '\n' + thinkContent2
          } else if (thinkContent1) {
            return thinkContent1
          } else if (thinkContent2) {
            return thinkContent2
          }
          return ''
        }

        while (true) {
          if (getNewState().stop) {
            if (updateTimer) {
              cancelAnimationFrame(updateTimer)
              updateTimer = null
            }

            if (markerBuffer) {
              const processed = processMarkerBuffer()
              if (processed) rawFullContent += processed
            }

            const thinkMatches = rawFullContent.match(/<think>(.*?)<\/think>/s)
            const thinkFromTag = thinkMatches ? thinkMatches[1] : ''
            const finalThinkContent = mergeThinkContent(rawThinkContent, thinkFromTag)
            const finalOtherContent = rawFullContent.replace(/<think>.*?<\/think>/s, '')

            const finalTree = buildStepTree()

            setState(prev => {
              const newTalkData = [ ...prev.talkData ]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message:  rawFullContent,
                  think:    finalThinkContent,
                  other:    finalOtherContent,
                  end:      true,
                  stepTree: finalTree
                }
              }
              return {
                talkData:            newTalkData,
                thinkLoading:        false,
                currentTalkProgress: null,
                steps:               {
                  ...prev.steps,
                  [sessionId]: finalTree
                }
              }
            })
            break
          }

          setState({ loading: false })
          const { done, value } = await reader.read()

          if (done) {
            if (markerBuffer) {
              const processed = processMarkerBuffer()
              if (processed) rawFullContent += processed
            }

            if (updateTimer) {
              cancelAnimationFrame(updateTimer)
              updateTimer = null
            }

            const thinkMatches = rawFullContent.match(/<think>(.*?)<\/think>/s)
            const thinkFromTag = thinkMatches ? thinkMatches[1] : ''
            const finalThinkContent = mergeThinkContent(rawThinkContent, thinkFromTag)
            const finalOtherContent = rawFullContent.replace(/<think>.*?<\/think>/s, '')

            const finalTree = buildStepTree()

            setState(prev => {
              const newTalkData = [ ...prev.talkData ]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message:  rawFullContent,
                  think:    finalThinkContent,
                  other:    finalOtherContent,
                  end:      true,
                  stepTree: finalTree
                }
              }
              return {
                talkData:            newTalkData,
                thinkLoading:        false,
                currentTalkProgress: null,
                steps:               {
                  ...prev.steps,
                  [sessionId]: finalTree
                }
              }
            })
            break
          }

          buffer += decoder.decode(value)
          const events = buffer.split('\n\n')
          buffer = events.pop() || ''

          for (const event of events) {
            const match = event.match(/data:\s*({.+})/)
            if (match) {
              try {
                const { text, type, step = null } = JSON.parse(match[1])
                if (type === 2) {
                  currentProgressText = text
                  setState({ currentTalkProgress: text })
                } else if (type === 3) {
                  if (step) {
                    updateSteps({ text, step })
                  }
                } else if (type === 4) {
                  if (text) {
                    rawThinkContent += text
                    throttledUpdate()
                  }
                } else if (text) {
                  if (isPotentialMarker(text) || markerBuffer) {
                    markerBuffer += text
                    const processed = processMarkerBuffer()
                    if (processed) {
                      rawFullContent += processed
                    }
                  } else {
                    rawFullContent += text
                  }

                  const thinkMatches = rawFullContent.match(/<think>(.*?)<\/think>/s)
                  const thinkFromTag = thinkMatches ? thinkMatches[1] : ''
                  rawThinkContent = mergeThinkContent(rawThinkContent, thinkFromTag)
                  rawOtherContent = rawFullContent.replace(/<think>.*?<\/think>/s, '')

                  throttledUpdate()
                }
              } catch (e) {
                console.error(`${I18NS.REQUEST_ERROR}`, e)
              }
            }
          }
        }

        if (updateTimer) {
          cancelAnimationFrame(updateTimer)
        }

      } catch (error) {
        // 用户主动 abort 触发的 AbortError 属于预期行为，静默处理，不打错误日志
        if (error?.name === 'AbortError') {
          this.currentController = null
          return
        }
        console.error(`${I18NS.REQUEST_ERROR}`, error)
        setState(prev => {
          const newTalkData = [ ...prev.talkData ]
          if (newTalkData.length > 0 && newTalkData[newTalkData.length - 1].type === 1) {
            const lastMessage = newTalkData[newTalkData.length - 1]
            if (!lastMessage.message) {
              newTalkData.pop()
            } else {
              lastMessage.end = true
            }
          }
          return { talkData: newTalkData, thinkLoading: false, currentTalkProgress: null }
        })
      } finally {
        // 清理 controller 引用，避免悬挂
        this.currentController = null
      }
    }

    // 添加文字完成检测方法
    checkTextCompletion = (currentContent, newText) => {
      // 检测是否包含结束标记
      if (currentContent.includes('</think>') || currentContent.includes('```')) {
        return true
      }

      // 检测是否在短时间内没有新内容（表示输出完成）
      const lastChar = newText.trim()
      if (lastChar === '' || lastChar === '.' || lastChar === '。' || lastChar === '!' || lastChar === '！') {
        return true
      }

      return false
    }

    /** 选中的历史聊天记录 */
    handleClickHistory = async (item) => {
      const { userArr, isDefaultColorPage } = getNewState()
      const res = await request('/livecloud/ai/record/operate.pagex', getFormData(
        {
          id:      item.id,
          title:   item.title,
          operate: 'confirm'
        }
      ))
      if (res === REQUEST_ERROR) return
      this.handleStopGeneration()
      this.handleCloseBottom()
      const { data, messageId, title, agent } = res

      // ✅ 构建 talkData 和 steps
      const temp = []
      const allSteps = {}

      // 构建步骤树的函数
      const buildStepTree = (stepList) => {
        if (!stepList || !Array.isArray(stepList) || stepList.length === 0) {
          return []
        }

        const stepMap = {}
        const roots = []

        // 第一步：创建所有节点的映射
        stepList.forEach(stepItem => {
          const node = {
            text: stepItem.text || stepItem.message || '',
            step: {
              id:       stepItem.id,
              status:   stepItem.status,
              message:  stepItem.message,
              time:     stepItem.time,
              parentId: stepItem.parentId || null
            },
            children: []
          }
          stepMap[stepItem.id] = node
        })

        // 第二步：建立父子关系
        Object.values(stepMap).forEach(node => {
          const parentId = node.step.parentId
          if (parentId === null || parentId === undefined) {
            // 根节点
            roots.push(node)
          } else {
            // 子节点，找到父节点并添加
            const parent = stepMap[parentId]
            if (parent) {
              parent.children.push(node)
            } else {
              // 如果父节点不存在（可能是数据问题），作为根节点
              roots.push(node)
            }
          }
        })

        // 第三步：对每层的 children 排序（按 id 或时间）
        const sortNodes = (nodes) => {
          // 使用 _order 字段排序，如果没有则使用数组索引
          nodes.sort((a, b) => {
            const orderA = a._order !== undefined ? a._order : 0
            const orderB = b._order !== undefined ? b._order : 0
            return orderA - orderB
          })
          nodes.forEach(node => {
            if (node.children && node.children.length > 0) {
              sortNodes(node.children)
            }
          })
        }
        sortNodes(roots)

        return roots
      }

      data?.forEach(t => {
        // 使用正则表达式提取think内容
        const thinkMatches = t.message && t.message.match(/<think>(.*?)<\/think>/s)
        const thinkContent = thinkMatches ? thinkMatches[1] : ''
        const otherContent = t.message && t.message.replace(/<think>.*?<\/think>/s, '') || ''

        // ✅ 生成或获取 sessionId
        const sessionId = t.sessionId || (Date.now() + '_' + Math.random().toString(36).substr(2, 9))

        // ✅ 处理 step 数据：转换为树形结构
        if (t.step && Array.isArray(t.step) && t.step.length > 0) {
          // 将步骤数据转换为树形结构
          allSteps[sessionId] = buildStepTree(t.step)
        }

        // 构建消息对象
        const messageObj = {
          ...t,
          sessionId:      sessionId, // ✅ 确保每个消息都有 sessionId
          uploadFileList: t?.attachments?.length > 0 ? t.attachments?.map(j => ({
            fileName:  j.name,
            id:        j.id,
            size:      formatFileSize(j?.size || 0),
            type:      j.type,
            extension: j.name.split('.').pop().toLowerCase(),
            svg:       getFileSvg(j.name.split('.').pop().toLowerCase()),
            url:       j.url
          })) : [],
          think:   thinkContent,
          other:   otherContent,
          end:     true,
          message: otherContent // 使用去掉 think 标签后的内容
        }

        temp.push(messageObj)
      })

      window.livecloud.oldAIMessageId = messageId

      // 切换角色
      const choseRole = userArr.filter(t => t.id === agent)?.[0]

      setState({
        isDefaultColorPage: false,
        talkData:           temp,
        hideMsg:            false,
        title,
        messageId,
        currentRole:        choseRole,
        steps:              allSteps // ✅ 设置 steps 状态为树形结构
      })
    }

    // 文件类型验证函数
    validateFileType = (file) => {
      const { type, name } = file
      const { ability } = window.aiCurrentRoleCurrent
      const extension = name.split('.').pop().toLowerCase()
      // 图片类型
      const imageTypes = [ 'image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp', 'image/bmp' ]
      // 视频类型
      const videoTypes = [ 'video/mp4', 'video/mpeg', 'video/quicktime', 'video/x-msvideo', 'video/webm' ]
      // 音频类型
      const audioTypes = [ 'audio/mpeg', 'audio/wav', 'audio/ogg', 'audio/mp3', 'audio/x-m4a' ]
      // 文档类型扩展名
      const documentExtensions = [ 'pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'zip', 'rar', '7z' ]

      // 判断文件类型
      const isImage = imageTypes.includes(type) || [ 'jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp' ].includes(extension)
      const isVideo = videoTypes.includes(type) || [ 'mp4', 'mpeg', 'avi', 'mov', 'wmv', 'flv', 'webm' ].includes(extension)
      const isAudio = audioTypes.includes(type) || [ 'mp3', 'wav', 'ogg', 'm4a', 'flac' ].includes(extension)
      const isDocument = documentExtensions.includes(extension) ||
        (!isImage && !isVideo && !isAudio && type !== '') // 其他文件类型作为文档处理

      // 根据 ability 进行验证
      if (isImage && !ability.uploadImage) {
        return { valid: false }
      }
      if (isVideo && !ability.uploadVideo) {
        return { valid: false }
      }
      if (isAudio && !ability.uploadVoice) {
        return { valid: false }
      }
      if (isDocument && !ability.uploadDocument) {
        return { valid: false }
      }

      // 检查是否至少允许一种类型
      const hasAnyPermission = ability.uploadImage || ability.uploadVideo || ability.uploadVoice || ability.uploadDocument
      if (!hasAnyPermission) {
        return { valid: false }
      }

      return { valid: true, message: '' }
    }

    /** 上传 */
    handleUpload = async (e) => {
      const { uploadFileList, currentRole, talkData } = getNewState()
      const files = Array.from(e.target.files)

      if (!files || files.length === 0) return

      const invalidFiles = []
      const validFiles = []
      // 第一步：验证文件类型
      for (const file of files) {
        const validation = this.validateFileType(file)
        if (!validation.valid) {
          invalidFiles.push({ name: file.name })
        } else {
          validFiles.push(file)
        }
      }

      // 显示错误提示
      if (invalidFiles.length > 0) {
        // const errorMsg = invalidFiles.map(f => `${f.name}`).join('\n')
        livecloud.tip.error(I18NS.FILE_TYPE_NOT_UPLOAD)
        e.target.value = '' // 清空选择
        return
      }

      const processedFiles = await Promise.all(
        validFiles.map(async (item) => {
          const extension = item.name.split('.').pop().toLowerCase()

          const res = await request('/livecloud/ai/upload.pagex', getFormData({ file: item }), false)
          // 请求接口返回数据更新 
          return {
            fileName: res.name,
            id:       res.id,
            size:     formatFileSize(item.size),
            type:     res.type,
            extension,
            svg:      getFileSvg(extension),
            url:      res.url
          }
        })
      )
      const allFiles = window.isClearAIUploadList ? processedFiles : (window.AIUploadList ? [ ...window.AIUploadList, ...processedFiles ] : [ ...uploadFileList, ...processedFiles ])
      // 使用Map基于fileName去重
      const fileMap = new Map()
      allFiles.forEach(file => {
        fileMap.set(file.fileName, file)
      })
      setState(prev => ({
        ...prev,
        uploadFileList: Array.from(fileMap.values())
      }))
      if (window?.aiChangesAIUploadList) {
        window.aiChangesAIUploadList({ uploadFileList: Array.from(fileMap.values()) })
      }
      // 判断是否执行了会话进行清空上传文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
      window.isClearAIUploadList = false
      // 判断是否删除单个文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
      window.AIUploadList = null
      e.target.value = ''
    };

    /** 删除文件 */
    handleDeleteFile = (index) => {
      const { uploadFileList } = getNewState()
      setState(prev => ({
        ...prev,
        uploadFileList: prev.uploadFileList.filter((_, i) => i !== index)
      }))
      if (window?.aiChangesAIUploadList) {
        window?.aiChangesAIUploadList({ uploadFileList: uploadFileList.filter((_, i) => i !== index) })
      }
      // 判断是否执行了会话进行清空上传文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
      window.isClearAIUploadList = false
      // 判断是否删除单个文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
      window.AIUploadList = uploadFileList.filter((_, i) => i !== index)
    }

    /** 点击预览链接 */
    handleOpen = ({ url, fileName, extension }) => {
      livecloud.phoenixReduxStore.dispatch(previewFile({
        url,
        filename: fileName,
        docType:  extension
        // downloadUrl: url
      }))
    }

    /** 语音输入 */
    handleVoiceInput = (recognitionRef) => {
      const { currentRole } = getNewState()
      if (!('SpeechRecognition' in window) && !('webkitSpeechRecognition' in window)) {
        livecloud.tip.error('当前浏览器不支持语音输入')
        return
      }
      const { isRecording } = getNewState()
      if (isRecording) {
        if (recognitionRef.current) {
          recognitionRef.current.stop()
        }
        setState({ isRecording: false })
      } else {
        recognitionRef.current = new (window.SpeechRecognition || window.webkitSpeechRecognition)()
        const recognition = recognitionRef.current

        recognition.continuous = true
        recognition.interimResults = true
        recognition.lang = 'zh-CN'

        recognition.onstart = () => {
          setState({ isRecording: true })
        }

        recognition.onresult = (event) => {
          const transcript = Array.from(event.results)
            .map(result => result.isFinal && result[0] ? result[0].transcript : '')
            .join('')
          if (transcript?.length > 0) {
            props.inputValueRef.current = transcript
          }
        }

        recognition.onerror = (event) => {
          let errorMsg = '语音识别错误'
          if (event.error === 'not-allowed') errorMsg = '请允许麦克风访问权限'
          else if (event.error === 'no-speech') errorMsg = '未检测到语音输入'
          livecloud.tip.error(errorMsg)
          setState({ isRecording: false })
        }

        recognition.onend = () => {
          setState({ isRecording: false })
        }

        recognition.start()
      }
    }

    /** 底部弹窗*/
    handleOpenBottom = (type, e = null) => {
      const { openBottom } = getNewState()
      setState({
        openBottom: !openBottom,
        bottomType: type
      })
    }

    /** 选择用户*/
    handleCloseActor = async (val) => {
      if (val?.id === CREATOR_ID) {
        setState('bottomType', MORE_OPTION.CREATOR)
      } else if (val?.id) {
        const param = getFormData({
          id:      val.id,
          operate: 'confirm'
        })
        const res = await request('/livecloud/ai/role/operate.pagex', param)
        if (res === REQUEST_ERROR) return
        // const { roleModels, role } = res
        // const temp = [ { id: CREATOR_ID, icon: '#LiveCloud-znzs-chuangjianzhuli', name: I18NS.CREATION_ASSISTANT, description: '' }, ...roleModels ]
        // setState({
        //   currentRole: role,
        //   userArr:     temp
        // })
        window.livecloud.oldAIMessageId = ''
        this.createChat(null, true, true)
        // 暂停渲染
        this.handleStopGeneration()
        this.handleCloseBottom()
      } else {
        setState('currentRole', null)
      }
    }

    /** --start  用户详情界面 ---*/
    // 修改删除角色后的currentRole
    handleDeleteRole = (val) => {
      setState({
        currentRole: val
      })
    }

    // 修改角色列表
    handleChangeUserList = (val) => {
      setState({
        userArr: val
      })
    }

    /** --end---*/
    /** --start 历史记录点击事件---*/
    // 修改历史列表
    handleChangeHistory = (val) => {
      setState({
        historyData: val
      })
    }

    /** --end---*/

    /** 全屏 */
    handleFullDraw = () => {
      const { fullScreen } = getNewState()
      setState({
        fullScreen: !fullScreen
      })
    }

    /** 关闭底部弹窗 和炫彩模式的更多*/
    handleCloseBottom = () => {
      setState({
        openBottom: false,
        bottomType: null
      })
    }

    /** 打开关闭悬浮框 */
    handleOpenDraw = (isWindowClose = null) => {
      const { openDraw, mode } = getNewState()
      if (!isDragging) {
        // 判断当关闭打左侧面板的时候隐藏机器人
        const dragElement = document.getElementById('aiDrag')
        if (dragElement?.style?.display && dragElement.style.display === 'none') {
          dragElement.style.display = 'flex'
        }
        if (props?.callback) {
          props.callback(isWindowClose ? false : !openDraw)
        }
        if (props?.subscribeKey) {
          // 清空当前window.aiCurrentRoleCurrent
          window.aiCurrentRoleCurrent = null
        }
        if (window.aiChangesAIUploadList) {
          window.aiChangesAIUploadList({ uploadFileList: [] })
          // 判断是否执行了会话进行清空上传文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
          window.isClearAIUploadList = true
          // 判断是否删除单个文件列表更新数据 防止toolBar和历史页签等其他方式打开不刷新上传列表问题
          window.AIUploadList = null
        }
        if (!openDraw === false) {
          window.livecloud.aiOpenDraw = false
        }
        if (mode === PAGE_MODE.COLOR) {
          // 炫彩模式下 关闭悬浮框 清空会话id 
          window.livecloud.oldAIMessageId = ''
          // 清空当前window.aiCurrentRoleCurrent
          window.aiCurrentRoleCurrent = null
        }

        setState({
          openDraw:       isWindowClose ? false : !openDraw,
          uploadFileList: []
        })
      }
    }

    /** 输入框的值*/
    handleChangeValue = (val) => {
      const newValue = livecloud.isString(val) ? val : val.target.value
      props.inputValueRef.current = newValue

      // 直接更新textarea的值，不触发状态更新
      if (props.textareaRef.current) {
        props.textareaRef.current.value = newValue
      }
    }

    /** 回车发送*/
    handleSearch = (newValue, status) => {
      if (status === 'keydown') {
        props.inputValueRef.current = newValue
        // 请求接口发起会话
        this.sendChat()
      }
    }

    /** 点击更多 */
    handleClickMore = (event) => {
      setState({
        anchorElMore: event.currentTarget
      })
    }

    /** 点击模型按钮 */
    handleClickModel = (event, status) => {
      setState({
        anchorElModel: status ? event.currentTarget : null
      })
    }

    /** 关闭更多*/
    handleCloseMore = () => {
      setState({
        anchorElMore: null
      })
    }

    /** 更多弹窗里的点击事件 */
    handleChoseType = async (type) => {
      const { currentRole, messageId } = getNewState()
      switch (type) {
        // 新建对话
        case MORE_OPTION.ADD:
          window.livecloud.oldAIMessageId = ''
          this.createChat({ roleId: currentRole?.id ?? '' })
          break
        // 助理详情
        case MORE_OPTION.DETAIL:
          setState({
            openBottom: true,
            bottomType: MORE_OPTION.DETAIL
          })
          break
        case MORE_OPTION.HISTORY:
          const res = await request('/livecloud/ai/record/operate.pagex', getFormData({
            operate: 'list',
            id:      messageId
          }))
          if (res === REQUEST_ERROR) return
          const { sessionRecordList } = res
          const temp = sessionRecordList?.map(t => ({ ...t, check: t.messageId === messageId }))
          // 历史对话
          setState({
            historyData: temp,
            openBottom:  true,
            bottomType:  MORE_OPTION.HISTORY
          })
          break
        // 创建助理
        case MORE_OPTION.CREATOR:
          setState({
            openBottom: true,
            bottomType: MORE_OPTION.CREATOR
          })
          break
        default:
          console.error(I18NS.NOT_FOUND)
          break
      }
      this.handleCloseMore()
    }

    /** 选择模型 */
    handleChangeModel = (val) => {
      setState({
        currentModel:  val,
        anchorElModel: null
      })
    }

    /** 显示更多*/
    handleShowMoreThink = () => {
      setState({
        showMoreThink: !getNewState().showMoreThink
      })
    }

    /** 修改拖拽面板宽度 */
    handleWidth = (val) => {
      if (props?.changeWidth) {
        props.changeWidth(val)
      }
      setState({
        width: val
      })
    }

    /** 拖拽事件 */
    bindDrag = (e) => {
      e.preventDefault()
      e.stopPropagation()
      const aiLogo = document.getElementById('aiLogo')
      const dragElement = document.getElementById('aiDrag')

      const rect = dragElement.getBoundingClientRect()
      const disY = e.clientY - rect.top
      const disX = e.clientX - rect.left

      timer = setTimeout(() => {
        isDragging = true // 拖拽中
        dragElement.style.opacity = .4
        aiLogo.style.cursor = 'grabbing'
      }, 380)

      const onMouseMove = (e) => {
        if (!isDragging) return
        let moveY = e.clientY - disY
        let moveX = e.clientX - disX
        // 可以根据需要添加边界检查，以防止元素被拖出视口
        // 例如，限制元素不被拖出屏幕边界
        const viewportRect = document.documentElement.getBoundingClientRect()
        moveY = Math.max(0, Math.min(viewportRect.height - rect.height, moveY))
        moveX = Math.max(0, Math.min(viewportRect.width - rect.width, moveX))
        this.changeMoveX = moveX
        // 修改为使用 bottom 属性
        dragElement.style.bottom = `${viewportRect.height - moveY - rect.height}px`
        dragElement.style.left = `${moveX}px`
      }

      const onMouseUp = (e) => {
        this.clearTimer() // 假设这个函数用于清除this.timer
        setTimeout(() => {
          isDragging = false
          dragElement.style.opacity = 1
          aiLogo.style.cursor = 'move'
          // 例如，限制元素不被拖出屏幕边界
          const viewportRect = document.documentElement.getBoundingClientRect()
          // 这里可以添加代码来处理拖拽结束后的元素位置，如果需要的话
          const judgment = this.extractNumberBeforePx(dragElement.style.left) ?
            (this.extractNumberBeforePx(dragElement.style.left) >= viewportRect.width / 2)
            :
            this.extractNumberBeforePercent(dragElement.style.left) >= 50
          /** 悬浮框下的每一项 */
          if (judgment || !dragElement.style.left) {
            dragElement.style.right = '0px'
            dragElement.style.left = null
          } else {
            dragElement.style.right = null
            dragElement.style.left = '0px'
          }
          // 修改为使用 bottom 属性
          const rect = dragElement.getBoundingClientRect()
          dragElement.style.bottom = `${viewportRect.height - rect.bottom}px`
          dragElement.style.top = 'auto' // 清除 top 属性
        }, 200)
        window.removeEventListener('mousemove', onMouseMove)
        window.removeEventListener('mouseup', onMouseUp)
      }

      window.addEventListener('mousemove', onMouseMove)
      window.addEventListener('mouseup', onMouseUp)
    }

    /** 清除定时器*/
    clearTimer = () => {
      if (timer) {
        clearTimeout(timer)
        timer = null
      }
    }

    /** 从字符串中提取百分号前的数字，支持小数点*/
    extractNumberBeforePercent(text) {
      // 使用正则表达式匹配百分号前的数字，支持小数点
      const match = text.match(/(\d+(\.\d+)?)%/)
      if (match) {
        // 如果找到了匹配项，返回匹配的数字
        return match[1]
      } else {
        // 如果没有找到匹配项，返回null
        return null
      }
    }

    /** 从字符串中提取px前的数字，支持小数点*/
    extractNumberBeforePx(text) {
      // 使用正则表达式匹配px前的数字，支持小数点
      const match = text.match(/(\d+(\.\d+)?)px/)
      if (match) {
        // 如果找到了匹配项，返回匹配的数字
        return parseFloat(match[1])
      } else {
        // 如果没有找到匹配项，返回null
        return null
      }
    }

    /** 跳转炫彩首页页面*/
    handleGotoColorPage = () => {
      this.handleStopGeneration()
      setState({
        isDefaultColorPage: true,
        value:              '',
        openMenu:           false
      })
      this.handleChoseType(MORE_OPTION.ADD)
    }

    /** 打开炫彩模式左侧菜单 */
    handleOpenMenu = () => {
      const { openMenu } = getNewState()
      setState({
        openMenu: !openMenu
      })
    }

    /** 预览代码 */
    handlePreview = (code) => {
      setState({
        previewCode: code?.[0] || ''
      })
    }

    /** 打开工具栏 */
    handleOpenToolBar = () => {
      const { toolBarOpen } = getNewState()
      setState({
        toolBarOpen: !toolBarOpen
      })
    }

    /** 滚动到指定位置 */
    handleScrollMsg = (direction, targetType = null) => {
      const { talkData, currentTargetIndex } = getNewState()
      if (!talkData?.length) return

      let targetIndex = -1

      if (targetType !== null) {
        // 获取所有目标类型的消息索引
        const targetIndices = talkData
          .map((item, index) => item.type === targetType ? index : -1)
          .filter(index => index !== -1)

        if (targetIndices.length === 0) {
          livecloud.tip.info('没有找到消息')
          return
        }

        // console.log('目标索引列表:', targetIndices)
        // console.log('当前保存的索引:', currentTargetIndex)

        switch (direction) {
          case 'first':
            targetIndex = targetIndices[0]
            break
          case 'last':
            targetIndex = targetIndices[targetIndices.length - 1]
            break
          case 'next':
            // 从 targetIndices 中找到第一个大于当前可见索引的目标
            // 如果 currentTargetIndex === -1，从 0 开始找
            const startIdx = currentTargetIndex === -1 ? 0 : currentTargetIndex
            for (const idx of targetIndices) {
              if (idx > startIdx) {
                targetIndex = idx
                break
              }
            }
            // 如果没有找到，回到第一个
            if (targetIndex === -1 && targetIndices.length > 0) {
              targetIndex = targetIndices[0]
            }
            break
          case 'prev':
            // 从 targetIndices 中找到最后一个小于当前可见索引的目标
            const startIdx2 = currentTargetIndex === -1 ? talkData.length : currentTargetIndex
            for (let i = targetIndices.length - 1; i >= 0; i--) {
              if (targetIndices[i] < startIdx2) {
                targetIndex = targetIndices[i]
                break
              }
            }
            // 如果没有找到，回到最后一个
            if (targetIndex === -1 && targetIndices.length > 0) {
              targetIndex = targetIndices[targetIndices.length - 1]
            }
            break
          default:
            break
        }
      }
      // console.log('最终目标索引:', targetIndex)

      // 滚动到目标
      if (targetIndex !== -1) {
        // 保存当前索引到 state
        setState('currentTargetIndex', targetIndex)

        const targetMsg = talkData[targetIndex]
        const msgId = targetMsg?.sessionId || targetMsg?.id || targetIndex

        // 查找元素
        let msgElement = document.querySelector(`[data-msg-id="${msgId}"]`)
        if (!msgElement) {
          msgElement = document.querySelector(`[data-msg-id="${String(msgId)}"]`)
        }
        if (!msgElement) {
          // 通过类名查找
          const items = document.querySelectorAll('[class*="talkItem"]')
          msgElement = items[targetIndex]
        }

        if (msgElement) {
          msgElement.scrollIntoView({
            behavior: 'smooth',
            block:    'center'
          })
        }
      }
    }

    /** 隐藏消息 */
    handleHideMsg = () => {
      setState({
        hideMsg: true
      })
    }
  }, [])

  livecloud.useCreate(() => actions.init())

  return {
    state,
    actions,
    getNewState,
    setState
  }
}