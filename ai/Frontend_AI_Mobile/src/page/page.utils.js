/*eslint-disable*/
import { useMemo } from 'react'
import { request } from 'src/apis'
import { formatFileSize, getFileSvg, getFormData } from 'src/utils'
import { CREATOR_ID, MORE_OPTION, UPLOAD_TYPE } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'

let isDragging = false
let timer = null
export function usePageUtils(props) {

  const [state, setState, getNewState] = livecloud.useStates({
    //国际化
    i18ns: null,
    //是否允许显示ai
    enabled: false,
    //用户信息
    userInfo: null,
    // 标题
    title: '',
    // 是否打开AI悬浮框
    openDraw: props?.isOpen ?? true,
    // 当前角色
    currentRole: null,
    // 当前聊天模型
    currentModel: null,
    // 聊天模型列表
    modelArr: [],
    // 聊天数据
    talkData: [],
    // 聊天模型按钮
    anchorElModel: null,
    // 历史记录
    historyData: [],
    // 角色列表
    userArr: [],
    // 更多按钮
    anchorElMore: null,
    // 打开底部弹窗
    openBottom: false,
    // 底部弹窗渲染界面类型
    bottomType: null,
    // 会话id
    messageId: null,
    // 加载
    loading: false,
    // 新增中断
    stop: false,
    thinkLoading: false,
    // 显示更多思考
    showMoreThink: false,
    // 新建对话和历史对话按钮
    textareaList: [],
    //助理详情和创建助理按钮
    textareaTopRightList: [],
    // 发送文件和图片的弹窗
    openFile: null,
    // 语音输入
    isRecording: false,
    // 是否隐藏助手
    hideAssistant: true,
    // 是否隐藏模型
    hideModel: true,
    // 插件pluginId集
    plugins: [],
    // 上传文件列表
    uploadFileList: [],
    // 发起会话需要的参数
    action: null,
    // 发起会话需要的参数
    event: null,
  })
  const { REQUEST_ERROR } = livecloud
  const actions = useMemo(() => new class {

    // 初始化
    init = async () => {
      this.createChat()
    }

    /**创建会话接口*/
    createChat = async (params, alreadyUpdateUserArr = false, alreadyUpdateRoleArr = false) => {

      this.handleStopGeneration()
      const { currentRole, userArr } = getNewState()
      const res = await request(`/livecloud/ai/config.pagex?toolbar=${props?.isOpen ? 'toolbar' : ''}`, params)
      if (res === REQUEST_ERROR) return
      const { uiPageModels, hideAssistant, hideModel, i18n, messageId, title, data, records, roleModel, aiModel, userInfo, enabled } = res
      if (i18n) {
        I18NS.i18ns = i18n
        const temp = [{ id: CREATOR_ID, icon: '#LiveCloud-znzs-zhinengzhuli-tianjia', name: I18NS.CREATION_ASSISTANT, description: '' }, ...roleModel?.roleModels]
        const newUserArr = temp?.some(t => t.id === roleModel?.role.id) ? temp : [...temp, roleModel?.role]

        setState({
          plugins: uiPageModels,
          enabled,
          i18ns: i18n,
          title: title,
          action: res?.action,
          event: res?.event,
          textareaList: [
            { name: I18NS.NEW_SESSION, icon: '#LiveCloud-znzs-xinjianduihua', type: MORE_OPTION.ADD },
            { name: I18NS.HISTORICAL_DIALOGUE, icon: '#LiveCloud-znzs-lishiduihua', type: MORE_OPTION.HISTORY }
          ],
          textareaTopRightList: [
            // { name: I18NS.ASSISTANT_DETAILS, icon: '#LiveCloud-znzs-aikuozhan-zhulixiangqing', type: MORE_OPTION.DETAIL },
            // { name: I18NS.CREATION_ASSISTANT, icon: '#LiveCloud-znzs-aikuozhan-chuangjianzhuli', type: MORE_OPTION.CREATOR }
          ],
          talkData: data,
          historyData: records,
          currentRole: alreadyUpdateRoleArr ? roleModel?.role : (currentRole ?? roleModel?.role),
          userArr: alreadyUpdateRoleArr ? temp : (alreadyUpdateUserArr ? userArr : newUserArr),
          messageId: messageId,
          currentModel: aiModel?.name,
          modelArr: aiModel?.aiModels,
          userInfo,
          hideAssistant,
          hideModel
        })
      }
    }
    /** 停止生成 */
    handleStopGeneration = () => {
      const { loading, talkData, currentRole } = getNewState()
      const temp = [...talkData, { picture: currentRole?.picture, message: '', tip: true, type: 1 }]
      setState({
        stop: true,
        thinkLoading: false,
        loading: false,
        talkData: loading ? temp : talkData
      })
    }
    /** 发起会话*/
    sendChat = async (msg = false, templateStr = null) => {
      const { uploadFileList } = getNewState()
      this.handleStopGeneration() // 先停止已有请求
      const { currentRole, messageId, value, loading, title } = getNewState()
      // 只要有上传文件，就不显示警告
      const hasUploadFiles = uploadFileList && uploadFileList.length > 0
      if (!msg && props.inputValueRef.current === '' && !hasUploadFiles) return livecloud.tip.warn(I18NS.ENTER_CONTENT)
      // 构建新的用户消息并添加到聊天数据中
      const newUserMessage = {
        type: 0,
        message: templateStr ?? props.inputValueRef.current,
        picture: currentRole?.picture,
        uploadFileList
      }
      setState(prevState => ({
        talkData: !msg ? [...prevState.talkData, newUserMessage] : prevState.talkData,
        loading: true,
        thinkLoading: true,
      }))
      this.getChunk()
      // 清空输入框
      props.inputValueRef.current = ''
      props.textareaRef.current.value = ''
    }
    /** 发起流式请求*/
    getChunk = async () => {
      const { uploadFileList } = getNewState()
      setState({
        stop: false,
        uploadFileList: []
      })
      const { action, event, stop, messageId, currentModel, currentRole } = getNewState()

      const commonParam = {
        messageId: messageId,
        action,
        event,
        message: props.inputValueRef.current,
        roleId: currentRole?.id ?? '',
        model: currentModel
      }
      setState({ uploadFileList: [] })
      const param = uploadFileList?.length > 0 ? JSON.stringify({ ...commonParam, fileList: uploadFileList?.map(t => t.id) }) : JSON.stringify(commonParam)
      try {
        if (stop) return
        const response = await fetch(`${livecloud.basename}/livecloud/ai/message.ai`, {
          method: 'POST',
          body: param,
          headers: {
            'Content-Type': 'application/json; charset=utf-8',
            'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
          },
        })
        if (!response.ok) throw new Error(I18NS.REQUEST_FAILED);
        // 处理响应流数据
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        // 生成唯一的会话ID
        const sessionId = Date.now() + '_' + Math.random().toString(36).substr(2, 9)
        // 创建AI消息容器
        let aiMessageIndex = -1;
        setState(prev => {
          const newTalkData = [...prev.talkData]
          const newMessage = {
            type: 1,
            message: '',
            think: '',
            other: '',
            sessionId: sessionId,
            end: false,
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
        // 标记检测和拼接函数
        const processMarkerBuffer = () => {
          if (!markerBuffer) return ''

          // 检查是否拼接成完整标记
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

          // 检查是否可能是不完整的标记（尾部匹配）
          const targetMarkers = ['===FUNCTION_START===', '===FUNCTION_END===']
          for (const marker of targetMarkers) {
            for (let i = 1; i <= marker.length; i++) {
              const prefix = marker.substring(0, i)
              if (markerBuffer.endsWith(prefix)) {
                // 可能是不完整的标记，保留在缓冲区
                return ''
              }
            }
          }

          // 不是标记，清空缓冲区并返回
          const result = markerBuffer
          markerBuffer = ''
          return result
        }

        // 检查文本是否可能是标记的一部分
        const isPotentialMarker = (text) => {
          if (!text) return false
          const markerPatterns = ['=', 'FUNCTION', 'START', 'END', '_']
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
              const newTalkData = [...prev.talkData]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message: rawFullContent,
                  think: rawThinkContent,
                  other: rawOtherContent,
                  end: false
                }
              }
              return {
                talkData: newTalkData,
                currentTalkProgress: currentProgressText || null
              }
            })
            updateTimer = null
            lastUpdateTime = Date.now()
          })
        }

        while (true) {
          if (getNewState().stop) {
            if (updateTimer) {
              cancelAnimationFrame(updateTimer)
              updateTimer = null
            }

            // 处理剩余的缓冲区
            if (markerBuffer) {
              const processed = processMarkerBuffer()
              if (processed) rawFullContent += processed
            }

            setState(prev => {
              const newTalkData = [...prev.talkData]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message: rawFullContent,
                  think: rawThinkContent,
                  other: rawOtherContent,
                  end: true
                }
              }
              return { talkData: newTalkData, thinkLoading: false, currentTalkProgress: null }
            })
            break
          }

          setState({ loading: false })
          const { done, value } = await reader.read();
          if (done) {
            // 流式输出完成
            if (markerBuffer) {
              const processed = processMarkerBuffer()
              if (processed) rawFullContent += processed
            }

            if (updateTimer) {
              cancelAnimationFrame(updateTimer)
              updateTimer = null
            }

            // 最终解析 think 内容
            const finalThinkMatches = rawFullContent.match(/<think>(.*?)<\/think>/s)
            const finalThinkContent = finalThinkMatches ? finalThinkMatches[1] : ''
            const finalOtherContent = rawFullContent.replace(/<think>.*?<\/think>/s, '')

            setState(prev => {
              const newTalkData = [...prev.talkData]
              if (newTalkData[aiMessageIndex] && newTalkData[aiMessageIndex].sessionId === sessionId) {
                newTalkData[aiMessageIndex] = {
                  ...newTalkData[aiMessageIndex],
                  message: rawFullContent,
                  think: finalThinkContent,
                  other: finalOtherContent,
                  end: true
                }
              }
              return { talkData: newTalkData, thinkLoading: false, currentTalkProgress: null }
            })
            break
          }

          buffer += decoder.decode(value);
          // 处理完整的SSE事件
          const events = buffer.split('\n\n');
          buffer = events.pop() || '';

          for (const event of events) {
            const match = event.match(/data:\s*({.+})/);
            if (match) {
              try {
                const { text, type } = JSON.parse(match[1])
                if (type === 2) {
                  currentProgressText = text
                  setState({ currentTalkProgress: text })
                } else if (type === 3) {
                  // ✅ 保存当前会话的 sessionId 到局部变量
                  const currentSessionId = sessionId

                  setState(prev => {
                    const sessionSteps = prev.steps?.[currentSessionId] || []
                    const existingStepIndex = sessionSteps.findIndex(
                      item => item.step?.id === step.id
                    )

                    let newSessionSteps
                    if (existingStepIndex !== -1) {
                      newSessionSteps = [...sessionSteps]
                      newSessionSteps[existingStepIndex] = { text, step }
                    } else {
                      newSessionSteps = [...sessionSteps, { text, step }]
                    }

                    return {
                      steps: {
                        ...prev.steps,
                        [currentSessionId]: newSessionSteps
                      }
                    }
                  })
                } else if (text) {
                  // 关键改进：处理被拆分的标记

                  // 如果当前文本看起来像是标记的一部分，或者缓冲区非空
                  if (isPotentialMarker(text) || markerBuffer) {
                    markerBuffer += text

                    // 尝试提取完整标记
                    const processed = processMarkerBuffer()
                    if (processed) {
                      // 找到完整标记，添加到内容
                      rawFullContent += processed
                    }
                    // 否则继续等待更多片段
                  } else {
                    // 普通文本，直接添加
                    rawFullContent += text
                  }
                  
                  // 实时提取 think 内容用于显示
                  const thinkMatches = rawFullContent.match(/<think>(.*?)<\/think>/s)
                  rawThinkContent = thinkMatches ? thinkMatches[1] : ''
                  rawOtherContent = rawFullContent.replace(/<think>.*?<\/think>/s, '')

                  // 节流更新UI
                  throttledUpdate()
                }
              } catch (e) {
                console.error(`${I18NS.REQUEST_ERROR}`, error)
              }
            }
          }
        }

        if (updateTimer) {
          cancelAnimationFrame(updateTimer)
        }

      } catch (error) {
        console.error(`${I18NS.REQUEST_ERROR}`, error)
        setState(prev => {
          const newTalkData = [...prev.talkData]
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
      }
    }

    // 添加文字完成检测方法
    checkTextCompletion = (currentContent, newText) => {
      // 检测是否包含结束标记
      if (currentContent.includes('</think>') || currentContent.includes('```')) {
        return true;
      }

      // 检测是否在短时间内没有新内容（表示输出完成）
      const lastChar = newText.trim();
      if (lastChar === '' || lastChar === '.' || lastChar === '。' || lastChar === '!' || lastChar === '！') {
        return true;
      }

      return false;
    }

    /** 选中的历史聊天记录 */
    handleClickHistory = async (item) => {
      const { userArr } = getNewState()
      const res = await request('/livecloud/ai/record/operate.pagex', getFormData(
        {
          id: item.id,
          title: item.title,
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

      data?.forEach(t => {
        // 使用正则表达式提取think内容
        const thinkMatches = t.message && t.message.match(/<think>(.*?)<\/think>/s)
        const thinkContent = thinkMatches ? thinkMatches[1] : ''
        const otherContent = t.message && t.message.replace(/<think>.*?<\/think>/s, '') || ''

        // ✅ 生成或获取 sessionId
        const sessionId = t.sessionId || (Date.now() + '_' + Math.random().toString(36).substr(2, 9))

        // ✅ 处理 step 数据：统一转换为 { [sessionId]: stepArray[] } 格式
        if (t.step && Array.isArray(t.step) && t.step.length > 0) {
          allSteps[sessionId] = t.step.map(stepItem => ({
            text: stepItem.text || stepItem.message,
            step: {
              id: stepItem.id,
              status: stepItem.status,
              message: stepItem.message,
              time: stepItem.time
            }
          }))
        }

        // 构建消息对象
        const messageObj = {
          ...t,
          sessionId: sessionId, // ✅ 确保每个消息都有 sessionId
          uploadFileList: t?.attachments?.length > 0 ? t.attachments?.map(j => ({
            fileName: j.name,
            id: j.id,
            size: formatFileSize(j?.size || 0),
            type: j.type,
            extension: j.name.split('.').pop().toLowerCase(),
            svg: getFileSvg(j.name.split('.').pop().toLowerCase()),
            url: j.url
          })) : [],
          think: thinkContent,
          other: otherContent,
          end: true,
          message: otherContent // 使用去掉 think 标签后的内容
        }

        temp.push(messageObj)
      })

      window.livecloud.oldAIMessageId = messageId

      // 切换角色
      const choseRole = userArr.filter(t => t.id === agent)?.[0]

      setState({
        talkData: temp,
        title,
        messageId,
        currentRole: choseRole,
        steps: allSteps // ✅ 设置 steps 状态
      })
    }

    // 文件类型验证函数
    validateFileType = (file, ability) => {
      const { type, name } = file
      const extension = name.split('.').pop().toLowerCase()

      // 图片类型
      const imageTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp', 'image/bmp']
      // 视频类型
      const videoTypes = ['video/mp4', 'video/mpeg', 'video/quicktime', 'video/x-msvideo', 'video/webm']
      // 音频类型
      const audioTypes = ['audio/mpeg', 'audio/wav', 'audio/ogg', 'audio/mp3', 'audio/x-m4a']
      // 文档类型扩展名
      const documentExtensions = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'zip', 'rar', '7z']

      // 判断文件类型
      const isImage = imageTypes.includes(type) || ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp'].includes(extension)
      const isVideo = videoTypes.includes(type) || ['mp4', 'mpeg', 'avi', 'mov', 'wmv', 'flv', 'webm'].includes(extension)
      const isAudio = audioTypes.includes(type) || ['mp3', 'wav', 'ogg', 'm4a', 'flac'].includes(extension)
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
        const validation = this.validateFileType(file, currentRole?.ability)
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
            id: res.id,
            size: formatFileSize(item.size),
            type: res.type,
            extension,
            svg: getFileSvg(extension),
            url: res.url
          }
        })
      )

      setState(prev => ({
        ...prev,
        uploadFileList: (() => {
          const allFiles = [...prev.uploadFileList, ...processedFiles]
          // 使用Map基于fileName去重
          const fileMap = new Map()
          allFiles.forEach(file => {
            fileMap.set(file.fileName, file)
          })
          return Array.from(fileMap.values())
        })()
      }))
      e.target.value = ''
    };
    /** 删除文件 */
    handleDeleteFile = (index) => {
      setState(prev => ({
        ...prev,
        uploadFileList: prev.uploadFileList.filter((_, i) => i !== index)
      }))
    }
    /** 点击预览链接 */
    handleOpen = ({ url, fileName, extension }) => {
      livecloud.doc.preview({ url, name: fileName })
    }
    /** 语音输入 */
    handleVoiceInput = (recognitionRef) => {
      if (!('SpeechRecognition' in window) && !('webkitSpeechRecognition' in window)) {
        livecloud.tip.error('当前浏览器不支持语音输入')
        return
      }
      const { isRecording } = getNewState()
      if (isRecording) {
        if (recognitionRef.current) {
          recognitionRef.current.stop();
        }
        setState({ isRecording: false });
      } else {
        recognitionRef.current = new (window.SpeechRecognition || window.webkitSpeechRecognition)();
        const recognition = recognitionRef.current;

        recognition.continuous = true;
        recognition.interimResults = true;
        recognition.lang = 'zh-CN';

        recognition.onstart = () => {
          setState({ isRecording: true });
        };

        recognition.onresult = (event) => {
          const transcript = Array.from(event.results)
            .map(result => result.isFinal && result[0] ? result[0].transcript : '')
            .join('');
          if (transcript?.length > 0) {
            props.inputValueRef.current = transcript
          }
        };

        recognition.onerror = (event) => {
          let errorMsg = '语音识别错误';
          if (event.error === 'not-allowed') errorMsg = '请允许麦克风访问权限';
          else if (event.error === 'no-speech') errorMsg = '未检测到语音输入';
          livecloud.tip.error(errorMsg);
          setState({ isRecording: false });
        };

        recognition.onend = () => {
          setState({ isRecording: false });
        };

        recognition.start();
      }
    }

    /** 底部弹窗*/
    handleOpenBottom = (type) => {
      setState({
        openBottom: true,
        bottomType: type
      })
    }
    /** 选择用户*/
    handleCloseActor = async (val) => {
      if (val?.id === CREATOR_ID) {
        setState('bottomType', MORE_OPTION.CREATOR)
      } else {
        const param = getFormData({
          id: val.id,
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
        this.createChat(null, true, true)
        // 暂停渲染
        this.handleStopGeneration()
        this.handleCloseBottom()
      }
    }

    /**--start  用户详情界面 ---*/
    //修改删除角色后的currentRole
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
    /**--end---*/
    /**--start 历史记录点击事件---*/
    // 修改历史列表
    handleChangeHistory = (val) => {
      setState({
        historyData: val
      })
    }

    /**--end---*/

    /**关闭底部弹窗 */
    handleCloseBottom = (type) => {
      setState({
        openBottom: false,
        bottomType: null
      })
    }

    /**打开关闭悬浮框 */
    handleOpenDraw = () => {
      const { openDraw } = getNewState()
      if (!isDragging) {
        // 判断当关闭打左侧面板的时候隐藏机器人
        const dragElement = document.getElementById('aiDrag')
        if (dragElement.style.display === 'none') {
          dragElement.style.display = 'flex'
        }
        if (props?.callback) {
          props.callback(!openDraw)
        }
        setState({
          openDraw: !openDraw
        })
      }
    }

    /** 输入框的值*/
    handleChangeValue = (val) => {
      const newValue = livecloud.isString(val) ? val : val.target.value;
      props.inputValueRef.current = newValue;

      // 直接更新textarea的值，不触发状态更新
      if (props.textareaRef.current) {
        props.textareaRef.current.value = newValue;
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
    /** 点击展开显示文件和图片上次 */
    handleOpenFile = (event, status) => {
      if (status === 'close') {
        setState({
          openFile: null
        })
      } else {
        setState({
          openFile: event.currentTarget
        })
      }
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

    /**更多弹窗里的点击事件 */
    handleChoseType = async (type) => {
      const { currentRole, messageId } = getNewState()
      switch (type) {
        // 新建对话
        case MORE_OPTION.ADD:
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
          const res = await request(`/livecloud/ai/record/operate.pagex`, getFormData({
            operate: 'list',
            id: messageId
          }))
          if (res === REQUEST_ERROR) return
          const { sessionRecordList } = res
          const temp = sessionRecordList?.map(t => ({ ...t, check: t.messageId === messageId }))
          // 历史对话
          setState({
            historyData: temp,
            openBottom: true,
            bottomType: MORE_OPTION.HISTORY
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
        currentModel: val,
        anchorElModel: null
      })
    }
    /** 显示更多*/
    handleShowMoreThink = () => {
      setState({
        showMoreThink: !getNewState().showMoreThink
      })
    }

    /**拖拽事件 */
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



  }, [])

  livecloud.useCreate(() => actions.init())

  return {
    state,
    actions
  }
}