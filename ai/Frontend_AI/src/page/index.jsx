import { memo, useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { ClickAwayListener, Popover, Stepper, Step, StepContent, StepLabel, Accordion, AccordionSummary, AccordionDetails, ButtonBase, Drawer, Tabs, Tooltip } from '@livebos/ui'
import Markdown from 'react-markdown'
import SyntaxHighlighter from 'react-syntax-highlighter'
// 代码高亮主题风格
import { darcula, oneDark, prism, vs } from 'react-syntax-highlighter/dist/esm/styles/prism'
import remarkGfm from 'remark-gfm'
import { usePageUtils } from './page.utils'
import { ModelPopper } from './modelPopper'
import { BottomDrawer } from './bottomDrawer'
import { CREATOR_ID, INDEPENDENT, OPERATE_LOCATION, PAGE_MODE, ROLE_LIST, UPLOAD_TYPE } from 'src/utils/contants'
import { getAcceptTypes, getTemplate, parseChartConfig, robustFixEncoding, sendProcessedResultToPlugin2, smartFixEncoding } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import BG__PNG from 'src/static/image/bg.jpg'
import COLOR_BG from 'src/static/image/colorBg.png'
import { PluginRenderer } from './pluginsRender'
import EventBus from 'src/utils/eventBus'
import { View } from './view'
import { MenuDrawer } from './menuDrawer'
import { RolesList } from './rolesList'
import { PreviewCodeDialog } from './previewCode'
import s from './page.module.scss'

const { LazyPlugin, icons: { Icon, SvgIcon } } = livecloud

// 创建全局实例（确保在两个插件中访问同一个实例）
window.globalEventBus = window.globalEventBus || new EventBus()
// 修改渲染部分，使用 React.memo 优化子组件
// 在 Page 组件外部定义 MessageItem
const MessageItem = memo(({
  item,
  index,
  thinkIndex,
  currentRole,
  userInfo,
  thinkLoading,
  loading,
  showMoreThink,
  currentTalkProgress,
  isBigScreen,
  i18ns,
  handleShowMoreThink,
  actions,
  state,
  step,
  MarkdownStream,
  renderData,
  mode,
  isModal
}) => {
  //  优先从全局 steps 中获取，如果没有则从 item.step 获取（兼容历史数据）
  const currentSteps = step?.[item.sessionId] || item?.step || []
  //  状态提升到组件顶层
  const [ expandedStep, setExpandedStep ] = useState(true)
  const [ openSteps, setOpenSteps ] = useState({}) // 管理每个步骤的展开状态
  const [ isStepInserting, setIsStepInserting ] = useState(false)
  const prevStepLengthRef = useRef(0)

  // 监听步骤变化，自动控制展开/收起
  useEffect(() => {
    const currentLength = currentSteps?.length || 0

    // 如果步骤长度在增加，说明正在插入
    if (currentLength > prevStepLengthRef.current) {
      setIsStepInserting(true)
      setExpandedStep(true)
      prevStepLengthRef.current = currentLength
    }
    // 如果步骤长度没有变化，但之前有步骤且当前没有步骤在插入
    else if (currentLength > 0 && isStepInserting) {
      // 使用一个延迟来判断是否真的停止插入了
      const timer = setTimeout(() => {
        // 再次检查长度是否变化
        if (currentLength === prevStepLengthRef.current) {
          setIsStepInserting(false)
          setExpandedStep(false) // 自动收起
        }
      }, 2000) // 2秒没有新步骤就认为完成了

      return () => clearTimeout(timer)
    }

    // 如果没有步骤了，重置状态
    if (currentLength === 0) {
      setIsStepInserting(false)
    }
  }, [ currentSteps ])
  // 自定义 StepIcon 组件
  const CustomStepIcon = ({ status }) => {
    // status 1: 进行中, 2: 完成, 3: 失败
    if (status === 1) {
      return <div className={s.spinLoadingIcon}>
        {/* <livecloud.icons.Spin /> */}
        <SvgIcon
          href='#LiveCloud-common-jiazaizhong2'
          fill='var(--svg-fill,var(--primary-main))'
          size={12}
        />
      </div>
    }
    if (status === 2) {
      return <div className={s.spinSuccessIcon}><SvgIcon href='#LiveCloud-common-liuchengyiyue' size={12} fill='#5ABF9D' /></div>
    }
    if (status === 3) {
      return <div className={s.spinErrorIcon}><SvgIcon href='#LiveCloud-common-liuchengyiyue' size={12} fill='#FD0B07' /></div>
    }
    return null
  }

  // 在 MessageItem 组件内部添加递归渲染树形步骤的函数
  const renderStepTree = (steps, level = 0) => {
    if (!steps || steps.length === 0) return null

    return (
      <Stepper orientation='vertical' activeStep={-1} className={s.stepper}>
        {steps.map((stepNode, index) => {
          const status = stepNode.step?.status
          const isOpen = openSteps[`${level}-${index}`] || false
          const stepKey = `${level}-${index}`
          const hasChildren = stepNode.children && stepNode.children.length > 0
          return (
            <Step
              key={stepNode.step.id || stepKey}
              expanded={isOpen}
            >
              <StepLabel
                StepIconComponent={() => <CustomStepIcon status={status} />}
              >
                <div className={`b-fx ${s.stepLabelContent}`}>
                  <span className={s.stepText}>
                    {stepNode.text || stepNode.step?.message}
                  </span>
                  <div className={`b-fx ${s.stepTimeContainer}`} style={{ paddingLeft: level * 10 + 5 }}>
                    <span className={s.stepTime}>{stepNode.step?.time}</span>
                    {hasChildren && (
                      <SvgIcon
                        className={s.stepIcon}
                        href={isOpen ? '#LiveCloud-common-xiangshangjiantou' : '#LiveCloud-common-xiangxiajiantou'}
                        size='0.875rem'
                        fill='#999'
                        onClick={(e) => {
                          e.stopPropagation()
                          setOpenSteps(prev => ({
                            ...prev,
                            [stepKey]: !prev[stepKey]
                          }))
                        }}
                      />
                    )}
                  </div>
                </div>
              </StepLabel>
              {hasChildren && (
                <StepContent>
                  {renderStepTree(stepNode.children, level + 1)}
                </StepContent>
              )}
            </Step>
          )
        })}
      </Stepper>
    )
  }

  // 消息项组件
  return (
    <div className={`b-fx b-fx-col ${s.talkItem}`} id={item?.type !== 0 && 'talkItem'} style={{ minWidth: mode === PAGE_MODE.COLOR && (isModal ? '50%' : '900px') }}>
      <div className={item?.type === 0 ? s.userLogoRight : s.userLogoLeft} data-msg-id={item?.sessionId || item?.id || String(index)} >
        <img style={{ boxShadow: mode === PAGE_MODE.COLOR ? '0 0 10px #B8D2F7' : 'none' }} src={(item?.type === 1 ? (item?.picture ?? (currentRole?.picture)) : (userInfo?.photoUrl ?? ''))} />
        {
          item?.think?.length > 0 && <div onClick={handleShowMoreThink}>
            {item?.type === 1 && index !== 0 && <div className={`b-fx ${s.thinkHead}`}>
              <SvgIcon
                href='#LiveCloud-znzs-aikuozhan-shendusikao'
                size='.875rem'
              />
              <div className={s.thinkTitle}>
                {
                  loading && item?.type === 1 && item?.tip ?
                    <div className={s.loading}>
                      {i18ns ? I18NS.AI_THINKING : '已深度思考'}
                    </div>
                    :
                    <div>{i18ns ? I18NS.AI_THINKING : '已深度思考'}</div>
                }
              </div>
              <div className={`b-fx ${s.showMore}`}>
                <SvgIcon
                  href={showMoreThink ? '#LiveCloud-common-xiangshangjiantou2' : '#LiveCloud-common-xiangxiajiantou2'}
                  size='0.875rem'
                  fill='#C7D7E8'
                />
              </div>
            </div>
            }
          </div>
        }
        {
          (!item?.think || item?.think === '') && thinkLoading && item?.type !== 0 && index === renderData?.length - 1 &&
          <div className={`${s.spinLoadingIcon} ${s.spinLoading}`}>
            {/* <livecloud.icons.Spin /> */}
            <SvgIcon
              href='#LiveCloud-common-jiazaizhong2'
              fill='var(--svg-fill,var(--primary-main))'
              size={20}
            />
          </div>
        }
      </div>
      <div className={item?.type === 0 ? s.infoBoxRight : s.infoBoxLeft} >
        <div
          className={item?.type === 0 ? s.talkItemRight : s.talkItemLeft}
          style={{
            padding:    item?.message?.length > 0 && '1rem',
            background: item?.type === 0 && isBigScreen && 'linear-gradient(270deg,  rgb(14, 186, 231) 0%, rgb(24, 115, 218) 100%)'
          }}
        >
          <div
            className={s.think}
            style={{
              overflow: !item?.think?.length > 0 && 'auto',
              color:    isBigScreen && 'var(--dark-screen-hover-text)'
            }}
          >
            {
              item?.think?.length > 0 &&
              <div
                className={!showMoreThink ? s.thinkInfoHidden : s.thinkInfo}
                dangerouslySetInnerHTML={{ __html: `<div>${item.think}</div>` }}
              />
            }
            {
              thinkIndex?.[thinkIndex?.length - 1] === index && currentTalkProgress && item?.type === 1 && <div className={s.currentTalkProgress}>{currentTalkProgress}</div>
            }
            {/* 渲染步骤区域 */}
            {
              currentSteps?.length > 0 && item?.type === 1 && (
                <div className={s.stepArea} style={{ marginTop: currentTalkProgress ? '0.5rem ' : '0rem' }}>
                  <Accordion expanded={expandedStep} onChange={() => setExpandedStep(!expandedStep)}>
                    <AccordionSummary expandIcon={<SvgIcon href='#LiveCloud-common-xiangxiajiantou' size='0.875rem' fill='#999' />}>
                      <div className={`b-fx ${s.stepsSummary}`}>
                        <span>{I18NS.EXECUTION_STEPS} ({currentSteps.length})</span>
                      </div>
                    </AccordionSummary>
                    <AccordionDetails className={s.stepsDetails}>
                      <div className={s.stepsList}>
                        {renderStepTree(currentSteps)}
                      </div>
                    </AccordionDetails>
                  </Accordion>
                </div>
              )
            }
            {
              item?.uploadFileList?.length > 0 ?
                <>
                  <div className={`b-fx ${s.fileList}`}>
                    {
                      item?.uploadFileList?.map((j, idx) => (
                        <View
                          key={idx}
                          index={idx}
                          {...j}
                          {...actions}
                          {...state}
                        />
                      ))
                    }
                  </div>
                  {item?.message?.length > 0 && <div className={s.message}>{item.message}</div>}
                </>
                :
                MarkdownStream(item)
            }
          </div>
        </div>
      </div>
    </div >
  )
}, (prevProps, nextProps) => {
  // 自定义比较函数，只有消息内容变化时才重新渲染
  return prevProps.item.message === nextProps.item.message &&
    prevProps.item.think === nextProps.item.think &&
    prevProps.item.other === nextProps.item.other &&
    prevProps.thinkLoading === nextProps.thinkLoading &&
    prevProps.showMoreThink === nextProps.showMoreThink &&
    JSON.stringify(prevProps.step?.[prevProps.item.sessionId]) === JSON.stringify(nextProps.step?.[nextProps.item.sessionId])
})
/** 首页 */
export function Page(props) {
  // 判断是否是独立界面
  const type = props?.subscribeKey?.length > 0 ? INDEPENDENT : props?.type
  // 判断是否是弹窗
  const isModal = props?.toolbar == 'window'

  const templateMessageIds = useRef(new Set())

  // 新增拖拽相关状态
  const isResizing = useRef(false)
  const startX = useRef(0)
  const startWidth = useRef(400) // 默认宽度

  const contentRef = useRef(null)
  const textareaRef = useRef(null)
  const thinkAreaRef = useRef(null)
  // 语音识别
  const recognitionRef = useRef(null)
  // 添加ref管理滚动状态，避免触发重新渲染
  const autoScrollRef = useRef(true)
  // 使用ref管理输入状态，完全避免状态更新
  const inputValueRef = useRef('')
  // 添加 ref 用于获取 bottomLeft 和 bottomRight 的宽度
  const bottomLeftRef = useRef(null)
  const bottomRightRef = useRef(null)
  // 存储每个 item 的实际宽度
  const itemWidthsRef = useRef({})

  const isBigScreen = livecloud.phoenixReduxStore.getState().themes.theme.name === 'livecloud.server.plugins.product.uischeme.theme.dataBigScreen'
  // 初始化获取头部导航的高度
  const navHeaderHeight = document.getElementsByClassName('lb-LBAppHeader-root')
  // 获取所有状态和操作函数
  const {
    state,
    actions,
    setState
  } = usePageUtils({ ...props, textareaRef, inputValueRef })

  const { hideMsg, toolBarOpen, previewCode, drawerWidth, openMenu, colorPageHead, openBottom, isDefaultColorPage, operateLocation, mode, steps, currentTalkProgress, uploadFileList, isRecording, hideAssistant, hideModel, width, userArr, textareaTopRightList, textareaList, showMoreThink, i18ns, fullScreen, enabled, userInfo, thinkLoading, anchorElModel, openDraw, autoScroll, loading, currentModel, value, talkData, currentRole } = state
  const { handleScrollMsg, handleHideMsg, handleOpenToolBar, handlePreview, handleCloseBottom, handleOpenMenu, handleGotoColorPage, createChat, handleDeleteFile, handleUpload, closeDraw, handleWidth, handleVoiceInput, handleJump, handleCloseActor, handleChoseType, handleShowMoreThink, handleFullDraw, handleClickModel, handleStopGeneration, handleAutoScroll, sendChat, bindDrag, handleOpenBottom, handleOpenDraw, handleChangeValue } = actions
  const domRoot = document.getElementById('root')

  // 计算 bottomLeft 中可显示的 item 数量
  const [ visibleItemCount, setVisibleItemCount ] = useState(() => {
    // 初始值：如果模式是 COLOR，显示全部或 7 个，否则显示 6 个
    return mode === PAGE_MODE.COLOR ? 7 : 6
  })

  // 计算每个 item 实际宽度的函数
  const calculateItemWidths = useCallback((items) => {
    if (!items || items.length === 0) return {}
    // 创建一个临时容器来测量每个 item 的宽度
    const tempContainer = document.createElement('div')
    tempContainer.style.position = 'absolute'
    tempContainer.style.visibility = 'hidden'
    tempContainer.style.display = 'flex'
    tempContainer.style.whiteSpace = 'nowrap'
    document.body.appendChild(tempContainer)

    const widths = {}
    items.forEach((item, index) => {
      const tempItem = document.createElement('div')
      tempItem.className = `b-fx ${s.item}`
      tempItem.style.cssText = `
        display: flex;
        align-items: center;
        padding: 0 0.75rem;
        height: 2.4rem;
        border-radius: 1.25rem;
        border: 1px solid #E8EDF4;
        font-size: 0.875rem;
        cursor: pointer;
        transition: all 0.3s;
        background: #fff;
        margin-right: 0.5rem;
        flex-shrink: 0;
      `
      // 创建图片元素
      const img = document.createElement('div')
      img.className = s.picture
      img.innerHTML = `<img src="${item.picture}" style="width: 1.5rem; height: 1.5rem; border-radius: 50%;" />`
      // 创建名称元素
      const name = document.createElement('div')
      name.className = `b-ellipsis ${s.itemName}`
      name.textContent = item.name
      name.style.maxWidth = '120px' // 限制最大宽度

      tempItem.appendChild(img)
      tempItem.appendChild(name)
      tempContainer.appendChild(tempItem)

      // 获取实际宽度
      widths[index] = tempItem.offsetWidth + 8 // 加上 margin-right
      tempContainer.innerHTML = ''
    })

    document.body.removeChild(tempContainer)
    return widths
  }, [])

  // 计算可见数量的函数
  const calculateVisibleCount = useCallback((items, totalWidth, rightWidth = 0) => {
    if (!items || items.length === 0) return 0

    const itemWidths = calculateItemWidths(items)
    itemWidthsRef.current = itemWidths

    const availableWidth = totalWidth - rightWidth - 24
    const widthsArray = items.map((_, i) => itemWidths[i] || 80)

    // 先尝试全部显示
    const totalWidthAll = widthsArray.reduce((a, b) => a + b, 0)
    if (totalWidthAll <= availableWidth) {
      return items.length // 全部都能显示
    }

    // 需要显示"更多"按钮，留出空间
    const moreBtnWidth = 65
    let count = 0
    let usedWidth = 0

    for (let i = 0; i < items.length; i++) {
      // 如果这是最后一个能显示的位置，需要为"更多"按钮预留空间
      const needMoreSpace = (i < items.length - 1)
      const extra = needMoreSpace ? moreBtnWidth : 0

      if (usedWidth + widthsArray[i] + extra <= availableWidth) {
        usedWidth += widthsArray[i]
        count++
      } else {
        break
      }
    }

    return Math.max(1, count)
  }, [ calculateItemWidths ])

  // 使用 useMemo 计算可见的 userArr
  const visibleUserArr = useMemo(() => {
    if (!userArr || userArr.length === 0) return []

    // 在 COLOR 模式下，如果 openBottom 为 true，显示所有
    if (mode === PAGE_MODE.COLOR && openBottom) {
      return userArr
    }

    return userArr.slice(0, visibleItemCount)
  }, [ userArr, visibleItemCount, mode, openBottom ])

  // 判断是否显示更多按钮
  const showMoreBtn = useMemo(() => {
    if (!userArr || userArr.length === 0) return false
    if (mode === PAGE_MODE.COLOR && openBottom) return false
    return userArr.length > visibleItemCount
  }, [ userArr, visibleItemCount, mode, openBottom ])

  // 监听布局变化，重新计算可见数量
  useEffect(() => {
    // if (mode === PAGE_MODE.COLOR) return
    const calculateLayout = () => {
      if (!bottomLeftRef.current) return

      const bottomLeft = bottomLeftRef.current
      const bottomLeftRect = bottomLeft.getBoundingClientRect()
      const totalWidth = bottomLeftRect.width

      // 计算 bottomRight 的宽度
      let rightWidth = 0
      if (bottomRightRef.current) {
        const rightRect = bottomRightRef.current.getBoundingClientRect()
        rightWidth = rightRect.width
      }

      // 在 COLOR 模式下，如果 bottomRight 隐藏，宽度为 0
      if (mode === PAGE_MODE.COLOR) {
        // COLOR 模式下 bottomRight 隐藏
        rightWidth = 0
      }

      if (totalWidth > 0 && userArr && userArr.length > 0) {
        const newCount = calculateVisibleCount(userArr, totalWidth, rightWidth)
        if (newCount !== visibleItemCount) {
          setVisibleItemCount(newCount)
        }
      }
    }

    // 初始计算
    const timer = setTimeout(calculateLayout, 100)

    // 使用 ResizeObserver 监听容器大小变化
    let resizeObserver = null
    if (bottomLeftRef.current) {
      resizeObserver = new ResizeObserver(() => {
        requestAnimationFrame(calculateLayout)
      })
      resizeObserver.observe(bottomLeftRef.current)
    }

    // 监听窗口大小变化
    window.addEventListener('resize', calculateLayout)

    // 监听 bottomRight 显示状态变化（通过 mutation observer 或自定义事件）
    const checkRightWidth = () => {
      if (bottomRightRef.current) {
        const isVisible = bottomRightRef.current.offsetParent !== null
        // 如果 visible 状态变化，重新计算
        calculateLayout()
      }
    }

    // 使用 MutationObserver 监听 bottomRight 的显示变化
    let mutationObserver = null
    if (bottomRightRef.current) {
      mutationObserver = new MutationObserver(checkRightWidth)
      mutationObserver.observe(bottomRightRef.current, {
        attributes:      true,
        attributeFilter: [ 'style', 'class' ]
      })
    }

    // 监听 bottomRight 中 item 的变化（因为 textareaTopRightList 可能变化）
    if (bottomRightRef.current) {
      // 使用 ResizeObserver 监听 bottomRight 的大小变化
      const rightResizeObserver = new ResizeObserver(() => {
        requestAnimationFrame(calculateLayout)
      })
      rightResizeObserver.observe(bottomRightRef.current)
      // 保存以便清理
      window.__rightResizeObserver = rightResizeObserver
    }

    return () => {
      clearTimeout(timer)
      if (resizeObserver) {
        resizeObserver.disconnect()
      }
      if (mutationObserver) {
        mutationObserver.disconnect()
      }
      if (window.__rightResizeObserver) {
        window.__rightResizeObserver.disconnect()
        delete window.__rightResizeObserver
      }
      window.removeEventListener('resize', calculateLayout)
    }
  }, [ userArr, visibleItemCount, calculateVisibleCount, mode ])

  // 当 userArr 或 textareaTopRightList 变化时重新计算
  useEffect(() => {
    // 延迟执行确保 DOM 已更新
    const timer = setTimeout(() => {
      if (bottomLeftRef.current) {
        const bottomLeft = bottomLeftRef.current
        const totalWidth = bottomLeft.getBoundingClientRect().width

        let rightWidth = 0
        if (bottomRightRef.current && mode !== PAGE_MODE.COLOR) {
          const rightRect = bottomRightRef.current.getBoundingClientRect()
          rightWidth = rightRect.width
        }

        if (totalWidth > 0 && userArr && userArr.length > 0) {
          const newCount = calculateVisibleCount(userArr, totalWidth, rightWidth)
          setVisibleItemCount(newCount)
        }
      }
    }, 150)

    return () => clearTimeout(timer)
  }, [ userArr, textareaTopRightList, calculateVisibleCount, mode ])

  useEffect(() => {
    // 挂在到window上aiTalk发起直接进行对话的方法
    window['aiTalk'] = (parma) => {
      try {
        // 添加实际的对话逻辑
        if (thinkLoading) return
        handleChangeValue(parma)
        sendChat(false, parma)
      } catch (error) {
        console.error('aiTalk函数不存在:', error)
      }
    }

    // 清理函数，避免内存泄漏
    return () => {
      delete window['aiTalk']
    }
  }, [ thinkLoading ])

  useEffect(() => {
    // 防止当同时存在悬浮ai图标和导航ai插件的时候点击出现两次弹窗
    if (props?.isOpen && domRoot) {
      const isAllReady = Array.from(domRoot?.children || []).some(el =>
        el.id === 'livecloud-aiDrawArea' ||
        el.querySelector('#livecloud-aiDrawArea')
      )
      if (isAllReady) {
        const targetElement = document.getElementById('livecloud-aiDrawArea')
        //  这里判断父节点class是为了防止嵌入方式打开的时候这里宽度为0 不显示了如ai中台的智能体应用
        if (targetElement && targetElement?.parentNode?.className?.length <= 0) {
          targetElement.style.width = '0px'
        }
      }
    }
    // 监听上传文件列表变化
    if (props?.uploadFileList) {
      setState(prev => {
        return { ...prev, uploadFileList: props?.uploadFileList }
      })
    }
  }, [ domRoot, props?.isOpen, props?.uploadFileList ])

  useEffect(() => {
    return () => {
      // 关闭语音识别
      if (recognitionRef?.current) {
        recognitionRef?.current?.stop()
      }

      // 关闭独立页面时显示机器人按钮
      if (props?.type === INDEPENDENT) {
        handleOpenDraw()
        closeDraw()
      }
    }
  }, [])

  useEffect(() => {
    if (contentRef?.current) {
      const container = contentRef.current
      // 使用requestAnimationFrame确保在渲染后执行
      requestAnimationFrame(() => {
        container.scrollTop = container.scrollHeight
      })
    }
    if (thinkAreaRef?.current) {
      requestAnimationFrame(() => {
        thinkAreaRef.current.scrollTop = thinkAreaRef.current.scrollHeight
      })
    }
    // if (props?.subscribeKey) {
    //   sendProcessedResultToPlugin2(props?.subscribeKey, 1111)
    // }
  }, [ talkData ])

  // 监听输入框变化
  useEffect(() => {
    if (value?.length === 0) {
      // 清空输入框
      textareaRef.current.value = ''
    }
  }, [ value ])

  // 方法放这里时为了防止滚动条箭头变化
  const handleScroll = useCallback(() => {
    if (contentRef?.current) {
      const { scrollTop, scrollHeight, clientHeight } = contentRef.current
      // 计算距离底部阈值（5px缓冲）
      const atBottom = scrollHeight - scrollTop <= clientHeight + 5

      // 只在状态真正改变时更新
      if (!atBottom && autoScrollRef.current) {
        autoScrollRef.current = false
      } else if (atBottom && !autoScrollRef.current) {
        autoScrollRef.current = true
      }
    }
  }, [ autoScrollRef ])

  // 通用渲染markDown组件
  const commonMarkDown = (content, item, index = 0) => {
    // 将单个 \n 替换为行尾加两个空格 + \n
    const processedContent = content.replace(/\r?\n/g, '  \n')

    return (
      <Markdown
        remarkPlugins={[ remarkGfm ]}
        key={index}
        components={{
          code({ node, inline, className, children, ...props }) {
            // 匹配否指定语言
            const match = /language-(\w+)/.exec(className || '')
            let [ isShowCode, setIsShowCode ] = useState(true)
            let [ isShowCopy, setIsShowCopy ] = useState(false)
            const handleCopy = async () => {
              try {
                await navigator.clipboard.writeText(String(children))
                setIsShowCopy(true)
                setTimeout(() => {
                  setIsShowCopy(false)
                }, 1500)
              } catch (err) {
                console.error('复制失败:', err)
                // 可以添加错误提示
                setIsShowCopy(false)
              }
            }
            if (match && match[1] === 'plugin') {
              return <PluginRenderer content={children} index={index} {...state} {...item} />
            } else {
              return (
                <>
                  {!inline ? (
                    <>
                      {/* 代码头部 */}
                      <div className={`b-fx ${s.aiCodeHeader}`} id='aiCode'>
                        <div className={`b-fx ${s.codeArrow}`} >
                          <div
                            onClick={() => setIsShowCode(!isShowCode)}
                          >
                            <SvgIcon
                              size='1rem'
                              fill='var(--dark-screen-svg-color,#fff)'
                              href={isShowCode ? '#LiveCloud-common-xiangxiajiantou2' : '#LiveCloud-common-xiangshangjiantou2'}
                            />
                          </div>
                          <div>{match && match[1]}</div>
                        </div>
                        <div
                          className={`b-fx ${s.aiCodeCopy}`}
                          onClick={handleCopy}
                        >
                          {isShowCopy && <span className='opacity-0-1-0 copy-success'>{I18NS.SUCCESSFUL_REPLICATION}</span>}
                          <SvgIcon
                            size='1rem'
                            fill='var(--dark-screen-svg-color,#fff)'
                            href='#LiveCloud-wendangzhongxin-caozuo-fuzhi'
                          />
                        </div>
                        <div
                          className={`b-fx ${s.aiCodeCopy}`}
                          onClick={() => handlePreview(children)}
                        >
                          <SvgIcon
                            size='1rem'
                            fill='var(--dark-screen-svg-color,#fff)'
                            href='#LiveCloud-common-yulan'
                          />
                        </div>
                      </div>
                      {isShowCode && (
                        <SyntaxHighlighter
                          showLineNumbers={true}
                          style={oneDark}
                          language={match && match[1]}
                        >
                          {String(children).replace(/\n$/, '')}
                        </SyntaxHighlighter>
                      )}
                    </>
                  ) : (
                    <code className={className} >
                      {children}
                    </code>
                  )}
                </>
              )
            }
          }
        }}
      >
        {processedContent}
      </Markdown>
    )
  }

  // 流式布局渲染组件
  // 使用 useCallback 包装 MarkdownStream 函数
  const MarkdownStream = useCallback((item) => {
    const rawContent = (item?.other?.length > 0 ? item?.other : item?.message) || ''
    const msgId = item?.sessionId || item?.id || ''
  
    // 检查是否已经标记为模板消息
    const isTemplateMessage = templateMessageIds.current.has(msgId)
  
    // 检测是否包含模板标记或语言关键词
    const hasSpecialMarkers = (str) => {
      const markers = [
        /===FUNCTION_START===/,
        /===TEMPLATE_START===/,
        /===HTML_START===/,
        /===FUNCTION_END===/,
        /===TEMPLATE_END===/,
        /===HTML_END===/
      ]
      return markers.some(pattern => pattern.test(str))
    }
  
    const language = [ 'echarts', 'java', 'html', 'css', 'python', 'javascript', '```json', '"type":', '"option":' ]
    const hasLanguageKeyword = language.some(keyword => rawContent.includes(keyword))
  
    // 如果检测到模板标记或语言关键词，标记为模板消息
    if (!isTemplateMessage && (hasSpecialMarkers(rawContent) || hasLanguageKeyword)) {
      templateMessageIds.current.add(msgId)
    }
  
    // 如果是模板消息，跳过 robustFixEncoding
    let cleanContent
    if (isTemplateMessage || hasSpecialMarkers(rawContent) || hasLanguageKeyword) {
      cleanContent = rawContent.replace(/<think>/g, '')
    } else {
      cleanContent = robustFixEncoding(rawContent).replace(/<think>/g, '')
    }
    // // 检查是否包含需要跳过编码修复的内容
    // const shouldSkipEncodingFix = language.some(keyword => rawContent.includes(keyword))

    // const cleanContent = shouldSkipEncodingFix
    //   ? rawContent.replace(/<think>/g, '')
    //   : robustFixEncoding(rawContent).replace(/<think>/g, '')
    const content = cleanContent
    // --- start ：此步骤是为了识别当===FUNCTION_START===开头，===FUNCTION_END===结尾的用html渲染 其余的内容用markDown---
    const functionRegex = /===FUNCTION_START===([\s\S]*?)===FUNCTION_END===/g
    // 分割文本和HTML片段
    const segments = []
    let lastIndex = 0
    let match
    while ((match = functionRegex.exec(content)) !== null) {
      // 添加前面的普通文本并替换标记
      if (match.index > lastIndex) {
        const markdownContent = content.slice(lastIndex, match.index)
          .replace(/===FUNCTION_START===/g, `${I18NS._FORM_GENERATION}`)  // 替换所有残留标记

        if (markdownContent) {
          segments.push({
            type:    'markdown',
            content: markdownContent
          })
        }
      }
      const templateMatches = match[1].trim().match(/===TEMPLATE_START===([\s\S]*?)===TEMPLATE_END===/g)
      const HtmlMatches = match[1].trim().match(/===HTML_START===([\s\S]*?)===HTML_END===/g)

      if (templateMatches) {
        let combinedContent = ''
        let lastIndex = 0

        templateMatches.forEach((templateMatch) => {
          const templateStartIndex = match[1].indexOf(templateMatch, lastIndex)
          const nonTemplateContent = match[1].slice(lastIndex, templateStartIndex)

          // Add non-template content
          if (nonTemplateContent) {
            combinedContent += nonTemplateContent
          }

          // Process template content
          try {
            const jsonContent = JSON.parse(templateMatch.match(/===TEMPLATE_START===([\s\S]*?)===TEMPLATE_END===/)[1])
            const str = (!jsonContent?.records || jsonContent.length === 0)
              ? '暂无获取record字段数据'
              : (!jsonContent?.templates
                ? '暂无获取templates字段数据'
                : getTemplate(jsonContent)
              )
            if (Array.isArray(str)) {
              str.forEach(item => {
                combinedContent += item
              })
            } else {
              combinedContent += str
            }
          } catch (error) {
            console.error('JSON解析失败:', error)
            combinedContent += '<div style="color: red;">JSON解析失败</div>'
          }

          lastIndex = templateStartIndex + templateMatch.length
        })

        // 凭借非行模板里的文字
        const remainingContent = match[1].slice(lastIndex)
        if (remainingContent) {
          combinedContent += remainingContent
        }

        segments.push({
          type:    'template',
          content: combinedContent
        })
      } else if (HtmlMatches) {
        const htmlStr = match[1].trim()
        // 添加HTML内容
        segments.push({
          type:    'html',
          content: htmlStr.replace(/===HTML_START===/g, '').replace(/===HTML_END===/g, '')
        })
      } else {
        // 添加普通文本
        segments.push({
          type:    'markdown',
          content: match[1].trim()
        })
      }
      lastIndex = match.index + match[0].length
    }

    // 添加剩余文本
    if (lastIndex < content.length) {
      const remainingContent = content.slice(lastIndex)
        .replace(/===FUNCTION_START===/g, `${I18NS._FORM_GENERATION}`)  // 添加替换逻辑
        .replace(/===TEMPLATE_START===/g, '识别行模板中')

      if (remainingContent) {
        segments.push({
          type:    'markdown',
          content: remainingContent
        })
      }
    }
    // --- end ---
    return segments.length > 0 ? (
      <div className={s.htmlArea} id={item?.type !== 0 && 'aiHtmlArea'}>
        {segments.map((segment, index) =>
          segment.type === 'template' ?
            livecloud.isArray(segment.content) ?
              segment.content.map((item, index) => {
                return (
                  <div key={`template_${index}`} dangerouslySetInnerHTML={{ __html: item }} />
                )
              })
              :
              <div key={index} dangerouslySetInnerHTML={{ __html: segment.content }} />
            :
            segment.type === 'html' ?
              <div key={index} dangerouslySetInnerHTML={{ __html: segment.content }} />
              :
              commonMarkDown(segment.content, item)
        )}
      </div>
    ) : commonMarkDown(content, item)
  }, [ commonMarkDown ])
  /** ---start拖拽面板--- */
  // 新增拖拽处理逻辑
  const handleResizeStart = useCallback((e) => {
    isResizing.current = true
    startX.current = e.clientX
    startWidth.current = typeof width === 'string' && width.includes('rem')
      ? parseFloat(width.replace('rem', '')) * 16
      : width
    document.body.style.cursor = 'col-resize'
    document.body.style.userSelect = 'none'
  }, [ width ])

  const handleResize = useCallback((e) => {
    if (!isResizing.current) return
    requestAnimationFrame(() => {
      const deltaX = startX.current - e.clientX
      const newWidth = startWidth.current + deltaX
      const maxWidth = window.innerWidth
      // 最小宽度
      const initWidth = props?.initWidth ?? '57.875rem'
      const minWidth = typeof initWidth === 'string' && initWidth.includes('rem')
        ? parseFloat(initWidth.replace('rem', '')) * 16
        : initWidth

      handleWidth(Math.min(Math.max(newWidth, minWidth), maxWidth))
    })
  }, [])

  const handleResizeEnd = useCallback(() => {
    isResizing.current = false
    document.body.style.cursor = ''
    document.body.style.userSelect = ''
  }, [])

  useEffect(() => {
    document.addEventListener('mousemove', handleResize)
    document.addEventListener('mouseup', handleResizeEnd)
    return () => {
      document.removeEventListener('mousemove', handleResize)
      document.removeEventListener('mouseup', handleResizeEnd)
    }
  }, [ handleResize, handleResizeEnd ])

  /** ---end-- */

  // 渲染数据使用 useMemo
  const renderData = useMemo(() => {
    return loading ? [ ...talkData, { picture: currentRole?.picture, message: '', tip: true, type: 1 } ] : talkData
  }, [ loading, talkData, currentRole?.picture ])

  // 使用 useMemo 缓存 thinkIndex 计算
  const thinkIndex = useMemo(() => {
    return renderData?.map((item, index) => item?.type === 1 ? index : null).filter((item) => item !== null)
  }, [ renderData ])

  return (
    <>
      <div className={s.root} id='aiDrag'
        style={{
          position: props?.pagePosition ?? 'fixed',
          display:  (props?.hideMenu || props?.hideSessionBar) && 'none'
        }}>
        {
          enabled && !props?.isOpen && !props?.subscribeKey?.length > 0 &&
          <div
            className={s.logo}
            onMouseDown={(e) => bindDrag(e)}
            id='aiLogo'
            onClick={(e) => {
              if (mode === PAGE_MODE.COLOR) {
                livecloud.open(`${livecloud.basename}/livecloud/ui.pagex?event=ai.ui`, 0, { title: 'AI' })
              } else {
                handleOpenDraw()
                createChat()
              }
            }}
          >
            <SvgIcon href='#LiveCloud-common-aizhushou' size='3rem' />
          </div>
        }
      </div>
      <div
        style={{
          position:   type !== INDEPENDENT ? 'fixed' : (props?.toolbar === 'window' ? 'relative' : 'absolute'),
          zIndex:     mode !== PAGE_MODE.COLOR && (!props?.toolbar ? '1209' : type !== INDEPENDENT && (fullScreen || width > 900 ? 1209 : 1208)),
          height:     type === INDEPENDENT && '100%',
          width:      type !== INDEPENDENT ? (openDraw && enabled ? 'fit-content' : '0px') : '100%',
          right:      type !== INDEPENDENT ? (openDraw && enabled ? '0px' : '-500px') : '0px',
          transition: mode === PAGE_MODE.COLOR ? 'none' : 'all 0.3s ease-in-out',
          top:        type !== INDEPENDENT && (navHeaderHeight?.[0]?.offsetHeight ?? (isBigScreen ? 70 : 60))
        }}
        id={props?.subscribeKey ? `livecloud-subscribe-${props?.subscribeKey}-aiDrawArea` : 'livecloud-aiDrawArea'}
        className={s.aiDrawArea}
      >
        {
          // 颜色模式下，显示菜单
          mode === PAGE_MODE.COLOR && !openMenu &&
          < div className={`b-fx b-j-c ${s.contentColorMenu}`} style={{ display: props?.hideMenu && 'none' }}>
            <div className={s.menuTitle}>{I18NS.INTELLIGENT_ASSISTANT}</div>
            <Tooltip title={I18NS.EXPAND_THEEBAR}>
              <SvgIcon href='#LiveCloud-ai-zhankaicebianlan' size='1.4rem' fill='var(--dark-screen-svg-color,#333)' onClick={() => handleOpenMenu()} />
            </Tooltip>
            <Tooltip title={I18NS.START_NEW_CONVERSATION}>
              <SvgIcon href='#LiveCloud-ai-duihua' size='1.4rem' fill='var(--dark-screen-svg-color,#333)' onClick={() => handleGotoColorPage()} />
            </Tooltip>
          </div>
        }
        <div
          className={s.panelBox}
          style={{
            paddingLeft: mode === PAGE_MODE.COLOR && openMenu && `${drawerWidth}rem`,
            width:       mode !== PAGE_MODE.COLOR ? (type !== INDEPENDENT ? (openDraw && enabled ? (fullScreen ? '100vw' : width) : '-10px') : '100%') : '100%',
            transition:  isResizing.current || mode === PAGE_MODE.COLOR ? 'none' : 'width 0.3s ease-in-out',
            height:      type !== INDEPENDENT ? `calc(100vh - ${navHeaderHeight?.[0]?.offsetHeight ?? (isBigScreen ? 70 : 60)}px)` : '100%',
            boxShadow:   isBigScreen ? 'rgba(0, 0, 0, 0.5) -5px 0px 10px' : '0px 8px 10px -5px rgba(0, 0, 0, 0.2), 0px 16px 24px 2px rgba(0, 0, 0, 0.14), 0px 6px 30px 5px rgba(0, 0, 0, 0.12)',
            background:  isBigScreen ? 'var(--dark-screen-default-bg)' : `url(${mode === PAGE_MODE.COLOR ? COLOR_BG : BG__PNG}) no-repeat`
          }}
        >
          {/* 新增拖拽手柄 */}
          {!fullScreen && type !== INDEPENDENT && mode !== PAGE_MODE.COLOR && (
            <div
              className={s.resizeHandle}
              onMouseDown={handleResizeStart}
            />
          )}
          {/* 头部关闭和全屏按钮 */}
          {
            type !== INDEPENDENT && openDraw && <div className={`b-fx ${s.head} ${mode === PAGE_MODE.COLOR && s.headColorMode}`}>
              {mode !== PAGE_MODE.COLOR && <Tooltip arrow title='在历史页签中打开ai'>
                <ButtonBase onClick={() => handleJump()} >
                  <SvgIcon
                    href='#LiveCloud-common-ai-text'
                    size='1.5rem'
                  />
                </ButtonBase>
              </Tooltip>}
              <ButtonBase onClick={() => handleFullDraw()} style={{ display: mode !== PAGE_MODE.COLOR ? 'flex' : 'none' }}>
                <SvgIcon
                  href={fullScreen ? '#LiveCloud-common-zuixiaohua1' : '#LiveCloud-common-zuidahua1'}
                  size='1.1rem'
                  fill='var(--dark-screen-svg-color,#333)'
                />
              </ButtonBase>
              <ButtonBase onClick={() => handleOpenDraw()} >
                <SvgIcon
                  href='#LiveCloud-common-guanbi-2'
                  size='1.8rem'
                  fill='var(--dark-screen-svg-color,#333)'
                />
              </ButtonBase>
            </div>
          }
          {/* 炫彩模式下首页 */}
          {
            mode === PAGE_MODE.COLOR && isDefaultColorPage && <div className={`b-fx b-j-c ${s.contentColorTitle}`}>
              <img src={`${livecloud.basename}${colorPageHead?.aipicture}`} />
              <span>{colorPageHead?.welcomeMessage ?? ''}</span>
            </div>
          }
          {/* 对话内容区域 */}
          <div className={`${s.content} ${mode === PAGE_MODE.COLOR && (isModal ? (props?.hideMenu ? s.popup : s.contentColorModal) : s.contentColor)}`}
            ref={contentRef}
            onScroll={handleScroll}
            style={{
              flex:       isDefaultColorPage && mode === PAGE_MODE.COLOR && 0,
              padding:    isDefaultColorPage && mode === PAGE_MODE.COLOR && 0,
              visibility: hideMsg ? 'hidden' : 'visible'
            }}>
            {renderData?.map((item, index) => (
              <MessageItem
                key={item.sessionId || index || JSON.stringify(currentRole)}
                item={item}
                index={index}
                step={steps}
                thinkIndex={thinkIndex}
                isModal={isModal}
                currentRole={currentRole}
                userInfo={userInfo}
                thinkLoading={thinkLoading}
                loading={loading}
                showMoreThink={showMoreThink}
                currentTalkProgress={currentTalkProgress}
                isBigScreen={isBigScreen}
                i18ns={i18ns}
                handleShowMoreThink={handleShowMoreThink}
                actions={actions}
                state={state}
                MarkdownStream={MarkdownStream}
                renderData={renderData}
                {...state}
              />
            ))}
          </div>
          <ClickAwayListener onClickAway={() => { mode === PAGE_MODE.COLOR && handleCloseBottom() }}>
            <div
              className={`b-fx b-fx-col ${s.bottomArea}`}
              style={{
                display:       props?.hideSessionBar && 'none',
                width:         mode === PAGE_MODE.COLOR && (isModal ? '50%' : '900px'),
                flexDirection: isDefaultColorPage && mode === PAGE_MODE.COLOR && 'column-reverse'
              }}>
              {/* 输入框上方的操作按钮 */}
              {
                !hideAssistant && <div
                  className={`b-fx ${s.bottomOperate}`}
                  style={{
                    marginTop: isDefaultColorPage && mode === PAGE_MODE.COLOR && '1rem'
                  }}
                >
                  <div
                    className={`b-fx ${s.bottomLeft}`}
                    ref={bottomLeftRef}
                    style={{
                      height: mode === PAGE_MODE.COLOR && openBottom && '0px'
                    }}
                  >
                    <div className={`b-fx ${s.listArea}`} style={{
                      display: mode === PAGE_MODE.COLOR && openBottom && 'none',
                      flex:    mode === PAGE_MODE.COLOR ? 'none' : 1
                    }}>
                      {
                        visibleUserArr?.map((item, index) => {
                          return (
                            <div
                              key={index}
                              className={`b-fx ${s.item}`}
                              style={{
                                background:  mode === PAGE_MODE.COLOR && isDefaultColorPage ? ' var(--dark-screen-input-bg, #F8F9FF)' : currentRole?.id === item.id && 'var(--dark-screen-active-bg, #F8F9FF)',
                                color:       mode === PAGE_MODE.COLOR && isDefaultColorPage ? 'var(--text-primary)' : (currentRole?.id === item.id && 'var(--dark-screen-hover-text,var(--primary-main))'),
                                borderColor: mode === PAGE_MODE.COLOR && isDefaultColorPage ? '#fff' : currentRole?.id === item.id && 'var(--dark-screen-divider,var(--primary-main))',
                                height:      mode === PAGE_MODE.COLOR && '2.4rem'
                              }}
                              onClick={() => handleCloseActor(item)}
                            >

                              <div className={s.picture}>
                                <img src={item?.picture} />
                              </div>
                              <div className={`b-ellipsis ${s.itemName}`}>{item.name}</div>
                            </div>
                          )
                        })
                      }
                    </div>
                    {
                      showMoreBtn &&
                      <div
                        className={`b-fx ${s.roleDraw}`}
                        onClick={() => handleOpenBottom(ROLE_LIST)}
                        style={{
                          display:     mode === PAGE_MODE.COLOR && (openBottom ? 'none' : 'flex'),
                          height:      mode === PAGE_MODE.COLOR && '2.4rem',
                          borderColor: mode === PAGE_MODE.COLOR && isDefaultColorPage && '#fff'
                        }}
                      >
                        <SvgIcon
                          href='#LiveCloud-znzs-aikuozhan-gengduo'
                          size='0.875rem'
                          className={s.arrowSvg}
                          fill='var(--dark-screen-svg-color,#3294FA)'
                        />
                        <div className={`b-ellipsis ${s.itemName}`}>{I18NS.MORE}</div>
                      </div>
                    }
                  </div>
                  <div
                    className={`b-fx ${s.bottomRight}`}
                    ref={bottomRightRef}
                    style={{
                      display: mode === PAGE_MODE.COLOR && 'none'
                    }}
                  >
                    {
                      textareaTopRightList.map((item, index) => {
                        return (
                          <div
                            key={index}
                            className={s.item}
                            onClick={() => handleChoseType(item.type)}
                          // style={{ flexShrink: 0 }}
                          >
                            <SvgIcon
                              href={item.icon}
                              size='0.9375rem'
                              fill='var(--dark-screen-svg-color,#999)' />
                            <div className={`b-ellipsis ${s.itemName}`}>{item.name}</div>
                          </div>
                        )
                      })
                    }
                  </div>
                  <div className={`b-fx ${toolBarOpen ? s.toolBar : s.hideToolBar}`} style={{
                    display: mode === PAGE_MODE.COLOR ? (!isDefaultColorPage ? 'flex' : 'none') : 'flex'
                  }}>
                    {
                      toolBarOpen ?
                        <>
                          <div onClick={() => handleScrollMsg('first', 1)}>
                            <SvgIcon href='#LiveCloud-common-diyi' size='0.875rem' />
                          </div>
                          <div onClick={() => handleScrollMsg('prev', 1)}>
                            <SvgIcon href='#LiveCloud-common-shangyige' size='0.875rem' />
                          </div>
                          <div onClick={() => handleScrollMsg('next', 1)} >
                            <SvgIcon href='#LiveCloud-common-xiayige' size='0.875rem' />
                          </div>
                          <div onClick={() => handleScrollMsg('last', 1)} >
                            <SvgIcon href='#LiveCloud-common-zuihouyige' size='0.875rem' />
                          </div>
                          <div onClick={() => handleHideMsg()}>
                            <SvgIcon href='#LiveCloud-common-qingchu' size='0.875rem' />
                          </div>
                          <div className={s.hideToolBarIcon} onClick={() => handleOpenToolBar()} >
                            <SvgIcon href='#LiveCloud-common-xiangyoujiantou' size='0.875rem' />
                          </div>
                        </>
                        :
                        <SvgIcon href='#LiveCloud-common-xiangzuojiantou' size='0.875rem' onClick={() => handleOpenToolBar()} />
                    }
                  </div>
                </div>
              }
              {/* 输入框区域 */}
              <div className={`b-fx b-fx-col ${s.bottom}`} style={{
                ...(mode === PAGE_MODE.COLOR && {
                  width:      '100%',
                  alignItems: 'flex-start',
                  background: `linear-gradient(white, white) padding-box,
                   linear-gradient(180deg, rgba(126, 172, 255, 1), rgba(106, 117, 255, 1)) border-box`,
                  border: '1px solid transparent'
                }),
                ...(mode !== PAGE_MODE.COLOR && isBigScreen && {
                  border: '1px solid #1EB8EF'
                })
              }}>
                {/* 展开更多智能体 */}
                {mode === PAGE_MODE.COLOR && openBottom && !isDefaultColorPage && <RolesList {...state} {...actions} />}
                {
                  mode === PAGE_MODE.COLOR && isDefaultColorPage && currentRole &&
                  <div className={`b-fx ${s.currentChoseRole}`}>
                    <span>{currentRole?.name}</span>
                    <SvgIcon onClick={() => handleCloseActor('')} href='#LiveCloud-common-guanbi-2' size='0.75rem' fill='var(--dark-screen-svg-color,#999)' />
                  </div>
                }
                {
                  uploadFileList?.length > 0 && <Tabs
                    variant='scrollable'
                    scrollButtons='auto'
                    className={s.uploadFileListArea}
                  >
                    {
                      uploadFileList?.map((item, index) => (
                        <div key={index} className={`b-fx ${s.fileItem}`} style={{ marginLeft: index === 0 ? '0' : '0.5rem' }}>
                          {item.type === 1 ? <img src={item.url} className={s.uploadImg} /> : <SvgIcon href={item.svg} size='2.5rem' />}
                          <div className={s.fileinfo}>
                            <div className={`b-ellipsis ${s.fileName}`} title={item.fileName}>{item.fileName}</div>
                            <div className={`b-ellipsis b-fx ${s.fileSize}`} title={`${item.extension} ${item.size}`}>
                              {item.extension?.length > 0 && <span>{item.extension}</span>}
                              {item.size && <span>{item.size}</span>}
                            </div>
                          </div>
                          <div className={s.deleteBtn} onClick={() => handleDeleteFile(index)}>
                            <SvgIcon href='#LiveCloud-common-del' size='1.2rem' fill='var(--dark-screen-svg-color,#333)' />
                          </div>
                        </div>
                      ))
                    }
                  </Tabs>
                }
                <textarea
                  onChange={handleChangeValue}
                  closeSearch={true}
                  allowClear={false}
                  ref={textareaRef}
                  placeholder={i18ns ? I18NS.ENTER_CONTENT : ''}
                  disabled={thinkLoading}
                  style={{ minHeight: mode === PAGE_MODE.COLOR && isDefaultColorPage && '3rem' }}
                  onKeyDown={(e) => {  // 添加回车事件监听
                    if (e.key === 'Enter' && !e.shiftKey && !e.ctrlKey) {
                      e.preventDefault()
                      sendChat()
                    }
                  }}
                />
                <div className={s.leftToolBar}>
                  <div className={`b-fx ${s.modeArr}`}>
                    {
                      !hideModel && currentModel && <div className={`b-fx ${s.modeBtn}`} onClick={(e) => handleClickModel(e, !anchorElModel)}>
                        <div className='b-ellipsis'>{currentModel ?? ''}</div>
                        <SvgIcon
                          href={anchorElModel ? '#LiveCloud-common-xiangshangjiantou2' : '#LiveCloud-common-xiangxiajiantou2'}
                          size='0.875rem'
                          fill='var(--dark-screen-svg-color,#333)'
                          className={s.arrowSvg}
                        />
                      </div>
                    }
                    {mode !== PAGE_MODE.COLOR && <div className={`b-fx ${s.aiMoreList}`}>
                      {
                        textareaList.map((item, index) => {
                          return (
                            <div
                              key={index}
                              className={s.item}
                              onClick={() => handleChoseType(item.type)}
                            >
                              <div className={`b-ellipsis ${s.itemName}`}>{item.name}</div>
                            </div>
                          )
                        })
                      }
                    </div>}
                    <ModelPopper {...state} {...actions} isModal={isModal} />
                  </div>
                  {/* 以下是对话和文件的图标 */}
                  <div className={`b-fx ${(currentRole || !thinkLoading) ? s.operateIcon : s.disabledOperateIcon}`} style={{ display: currentRole?.ability?.uploadVoice ? 'block' : 'none' }}>
                    <SvgIcon
                      href={isRecording ? '#LiveCloud-znzs-yuyin' : '#LiveCloud-znzs-aikuozhan-yuyin'}
                      size='1.5rem'
                      onClick={() => !thinkLoading && handleVoiceInput(recognitionRef)}
                      fill='var(--dark-screen-svg-color,var(--primary-main))'
                    />
                  </div>
                  <div className={`b-fx ${(currentRole || !thinkLoading) ? s.operateIcon : s.disabledOperateIcon}`} style={{ cursor: thinkLoading ? 'not-allowed' : 'pointer', display: (currentRole?.ability?.uploadImage || currentRole?.ability?.uploadVideo || currentRole?.ability?.uploadDocument) ? 'block' : 'none' }}>
                    <SvgIcon href='#LiveCloud-znzs-aikuozhan-lianjie' fill='var(--dark-screen-svg-color,var(--primary-main))' size='1.5rem' onClick={() => { !thinkLoading && document.getElementById('aiUploadFile').click() }} />
                    <input id='aiUploadFile' type='file' multiple accept={getAcceptTypes(currentRole?.ability)} onChange={(e) => { !thinkLoading && handleUpload(e) }} />
                  </div>
                  {/* 以下是发起会话或者是暂停图标 */}
                  <div className={`b-fx b-j-c ${currentRole ? s.operateIconStart : s.disabledOperateIconStart}`} style={{ display: thinkLoading && 'none' }} >
                    <SvgIcon
                      href='#LiveCloud-ai-fasong'
                      size='1.5rem'
                      fill='#fff'
                      onClick={() => {
                        sendChat()
                      }}
                    />
                  </div>
                  <div className={`b-fx b-j-c ${currentRole ? s.operateIconStop : s.disabledOperateIconStop}`} style={{ display: !thinkLoading && 'none' }} >
                    <SvgIcon href='#LiveCloud-ai-zanting' size='1.5rem' onClick={() => handleStopGeneration()} />
                  </div>
                </div>
                {/* 展开更多智能体 */}
                {mode === PAGE_MODE.COLOR && openBottom && isDefaultColorPage && <RolesList {...state} {...actions} />}
              </div>
            </div>
          </ClickAwayListener >
          {/* 炫彩模式下的左侧菜单 */}
          {i18ns && <MenuDrawer {...state} {...actions} isModal={isModal} type={type} {...props} mode={mode} setParentState={setState} />}
        </div>
      </div >
      {/* 底部弹窗 */}
      {i18ns && mode !== PAGE_MODE.COLOR && <BottomDrawer  {...state} {...actions} type={type} isModal={isModal} {...props} />}
      {/* 预览代码弹窗 */}
      {previewCode && previewCode?.length > 0 && <PreviewCodeDialog {...state} open={Boolean(previewCode)} handleClose={() => handlePreview(null)} />}
    </>
  )
}