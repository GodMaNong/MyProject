import { memo, useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Stepper, Step, StepContent, StepLabel, Accordion, AccordionSummary, AccordionDetails, ButtonBase, Drawer, Tabs } from 'lb-mobile-webui'
import Markdown from 'react-markdown'
import SyntaxHighlighter from 'react-syntax-highlighter'
// 代码高亮主题风格
import { darcula, oneDark, prism, vs } from 'react-syntax-highlighter/dist/esm/styles/prism'
import remarkGfm from 'remark-gfm'
import { usePageUtils } from './page.utils'
import { BottomDrawer } from './bottomDrawer'
import { ModelPopper } from './modelPopper'
import { UploadPopper } from './uploadPopper'
import { CREATOR_ID, ROLE_LIST } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import BG__PNG from 'src/static/image/bg.jpg'
import { getAcceptTypes, getTemplate, robustFixEncoding } from 'src/utils'
import { EchartsRenderer } from './echartsRender'
import { View } from './view'
import s from './page.module.scss'

const { LazyPlugin, icons: { Icon, SvgIcon } } = livecloud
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
  i18ns,
  handleShowMoreThink,
  actions,
  state,
  step,
  MarkdownStream,
  thinkAreaRef,
  renderData
}) => {
  //  优先从全局 steps 中获取，如果没有则从 item.step 获取（兼容历史数据）
  const currentSteps = step?.[item.sessionId] || item?.step || []

  //  状态提升到组件顶层
  const [ expandedStep, setExpandedStep ] = useState(false)
  const [ openSteps, setOpenSteps ] = useState({}) // 管理每个步骤的展开状态

  // 切换单个步骤的展开状态
  const toggleStep = (stepIndex) => {
    setOpenSteps(prev => ({
      ...prev,
      [stepIndex]: !prev[stepIndex]
    }))
  }

  // 自定义 StepIcon 组件
  const CustomStepIcon = ({ status }) => {
    // status 1: 进行中, 2: 完成, 3: 失败
    if (status === 1) {
      return <div className={s.spinLoadingIcon}>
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

  // 消息项组件
  return (
    <div className={`b-fx b-fx-col ${s.talkItem}`} id={item?.type !== 0 && 'talkItem'}>
      <div className={item?.type === 0 ? s.userLogoRight : s.userLogoLeft}>
        <img src={(item?.type === 1 ? (item?.picture ?? (currentRole?.picture)) : (userInfo?.photoUrl ?? ''))} />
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
          style={{ padding: item?.message?.length > 0 && '0.5rem' }}
        >
          <div
            className={s.think}
            ref={thinkAreaRef}
            style={{
              // maxHeight: !item?.think?.length > 0 && !showMoreThink && '50px',
              overflow: !item?.think?.length > 0 && 'auto'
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
                        <span>执行步骤 ({currentSteps.length})</span>
                      </div>
                    </AccordionSummary>
                    <AccordionDetails className={s.stepsDetails}>
                      <div className={s.stepsList}>
                        <Stepper orientation='vertical' activeStep={-1} className={s.stepper}>
                          {currentSteps.map((stepItem, stepIndex) => {
                            const status = stepItem.step?.status
                            const isOpen = openSteps[stepIndex] || false

                            return (
                              <Step key={stepIndex}>
                                <StepLabel
                                  StepIconComponent={() => (
                                    <CustomStepIcon status={status} />
                                  )}
                                >
                                  <div className={`b-fx ${s.stepLabelContent}`}>
                                    <span className={s.stepText}>{`${stepIndex + 1}. ${stepItem.text}`}</span>
                                    <span className={s.stepTime}>{stepItem.step?.time}</span>
                                    <SvgIcon
                                      className={s.stepIcon}
                                      href={isOpen ? '#LiveCloud-common-xiangshangjiantou' : '#LiveCloud-common-xiangxiajiantou'}
                                      size='0.875rem'
                                      fill='#999'
                                      onClick={(e) => {
                                        e.stopPropagation()
                                        toggleStep(stepIndex)
                                      }}
                                    />
                                  </div>
                                  <div className={s.stepDetail} style={{ display: isOpen ? 'block' : 'none' }}>
                                    {stepItem.step?.message}
                                  </div>
                                </StepLabel>
                              </Step>
                            )
                          })}
                        </Stepper>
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
    </div>
  )
}, (prevProps, nextProps) => {
  // 自定义比较函数，只有消息内容变化时才重新渲染
  return prevProps.item.message === nextProps.item.message &&
    prevProps.item.think === nextProps.item.think &&
    prevProps.item.other === nextProps.item.other &&
    prevProps.thinkLoading === nextProps.thinkLoading &&
    prevProps.showMoreThink === nextProps.showMoreThink
})
/** 首页 */
export function Page(props) {
  const contentRef = useRef(null)
  const textareaRef = useRef(null)
  const thinkAreaRef = useRef(null)
  // 语音识别
  const recognitionRef = useRef(null)
  // 添加ref管理滚动状态，避免触发重新渲染
  const autoScrollRef = useRef(true)
  // 使用ref管理输入状态，完全避免状态更新
  const inputValueRef = useRef('')

  // 获取所有状态和操作函数
  const {
    state,
    actions
  } = usePageUtils({ ...props, contentRef, textareaRef, inputValueRef })

  const { steps, userArr, currentTalkProgress, uploadFileList, hideAssistant, hideModel, isRecording, showMoreThink, textareaList, textareaTopRightList, i18ns, userInfo, thinkLoading, anchorElModel, autoScroll, loading, currentModel, value, talkData, currentRole } = state
  const { handleCloseActor, handleUpload, handleVoiceInput, handleOpenFile, handleChoseType, handleClickModel, handleStopGeneration, handleAutoScroll, sendChat, handleShowMoreThink, handleOpenBottom, handleClose, handleChangeValue } = actions

  useEffect(() => {
    // 挂在到window上aiTalk发起直接进行对话的方法
    window['aiTalk'] = (parma) => {
      try {
        if (thinkLoading) return
        handleChangeValue(parma)
        sendChat(false, parma)
        // 这里可以添加实际的对话逻辑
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
    return () => {
      // 组件卸载关闭语音识别
      if (recognitionRef?.current) {
        recognitionRef?.current?.stop()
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
  }, [ talkData ])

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
              return <EchartsRenderer content={children} index={index} {...state} {...item} />
            } else {
              return (
                <>
                  {!inline ? (
                    <>
                      {/* 代码头部 */}
                      <div className={`b-fx ${s.aiCodeHeader}`} id='aiCode'>
                        <div
                          className={s.codeArrow}
                          style={{}}
                          onClick={() => setIsShowCode(!isShowCode)}
                        >
                          <SvgIcon
                            size='1rem'
                            fill='var(--dark-screen-svg-color,#fff)'
                            href={isShowCode ? '#LiveCloud-common-xiangxiajiantou2' : '#LiveCloud-common-xiangshangjiantou2'}
                          />
                        </div>
                        <div>{match && match[1]}</div>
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
        {content}
      </Markdown>
    )
  }

  // 流式布局渲染组件
  // 使用 useCallback 包装 MarkdownStream 函数
  const MarkdownStream = useCallback((item) => {
    // const content = (item?.other?.length > 0 ? item?.other : item?.message).replace(/<think>/g, '')
    // 提取并修复内容乱码
    const rawContent = (item?.other?.length > 0 ? item?.other : item?.message) || ''
    // 特殊语言排出
    const language = [ 'echarts', 'java', 'html', 'css', 'python', 'javascript', '```json', '\"type\":', '\"option\":' ]

    // 检查是否包含需要跳过编码修复的内容
    const shouldSkipEncodingFix = language.some(keyword => rawContent.includes(keyword))

    const cleanContent = shouldSkipEncodingFix
      ? rawContent.replace(/<think>/g, '')
      : robustFixEncoding(rawContent).replace(/<think>/g, '')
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
      <div className={s.aiDrawArea} >
        <div
          className={s.panelBox}
          style={{ background: `url(${BG__PNG}) no-repeat` }}
        >
          {/* 头部返回按钮 */}
          <div className={`b-fx ${s.head}`}>
            <ButtonBase onClick={() => handleClose()} >
              <SvgIcon
                href='#LiveCloud-common-xiangzuojiantou'
                size='1.8rem'
                fill='var(--dark-screen-svg-color,#333)'
              />
            </ButtonBase>
            <div className={`${s.headTitle}`}>
              AI助理
            </div>
          </div>
          {/* 内容区域 */}
          <div className={s.content} ref={contentRef} onScroll={handleScroll}>
            {renderData?.map((item, index) => (
              <MessageItem
                key={item.sessionId || index}
                item={item}
                index={index}
                step={steps}
                thinkAreaRef={thinkAreaRef}
                thinkIndex={thinkIndex}
                currentRole={currentRole}
                userInfo={userInfo}
                thinkLoading={thinkLoading}
                loading={loading}
                showMoreThink={showMoreThink}
                currentTalkProgress={currentTalkProgress}
                i18ns={i18ns}
                handleShowMoreThink={handleShowMoreThink}
                actions={actions}
                state={state}
                MarkdownStream={MarkdownStream}
                renderData={renderData}
              />
            ))}
          </div>
          {/* 选择助手 */}
          {
            !hideAssistant && <div className={`b-fx ${s.bottomOperate}`}>
              <div className={`b-fx ${s.bottomLeft}`}>
                <div className={`b-fx ${s.listArea}`}>
                  {
                    userArr?.filter((t, i) => i < 3 && i !== 0)?.map((item, index) => {
                      return (
                        <div
                          key={index}
                          className={`b-fx ${s.item}`}
                          style={{
                            background:  currentRole?.id === item.id && 'var(--dark-screen-active-bg, #F7F9FC)',
                            color:       currentRole?.id === item.id && 'var(--dark-screen-hover-text,var(--primary-main))',
                            borderColor: currentRole?.id === item.id && 'var(--dark-screen-divider,var(--primary-main))'
                          }}
                          onClick={() => handleCloseActor(item)}
                        >
                          {
                            item.id === CREATOR_ID ? <SvgIcon
                              href={item.icon}
                              size='0.9375rem'
                              fill={item.id === CREATOR_ID && 'var(--dark-screen-svg-color,#DAECFF)'}
                            />
                              :
                              <div className={s.picture}>
                                <img src={item?.picture} />
                              </div>
                          }
                          <div className={`b-ellipsis ${s.itemName}`}>{item.name}</div>
                        </div>
                      )
                    })
                  }
                </div>
                {
                  userArr?.length > 3 &&
                  <div
                    className={`b-fx ${s.roleDraw}`}
                    onClick={() => handleOpenBottom(ROLE_LIST)}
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
              <div className={`b-fx ${s.bottomRight}`}>
                {
                  textareaTopRightList.map((item, index) => {
                    return (
                      <div
                        key={index}
                        className={s.item}
                        onClick={() => handleChoseType(item.type)}
                      >
                        <SvgIcon
                          href={item.icon}
                          size='0.9375rem'
                          fill='var(--dark-screen-svg-color,#999)' />
                        <div className={` ${s.itemName}`}>{item.name}</div>
                      </div>
                    )
                  })
                }
              </div>
            </div>
          }
          {/* 输入框区域 */}
          <div
            className={`b-fx b-fx-col ${s.bottom}`}
            style={{
              background: thinkLoading && '#f5f5f5'
            }}>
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
                        <div className={`${s.fileName}`} title={item.fileName}>{item.fileName}</div>
                        <div className={` b-fx ${s.fileSize}`} title={`${item.extension} ${item.size}`}>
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
              onKeyDown={(e) => {  // 添加回车事件监听
                if (e.key === 'Enter' && !e.shiftKey && !e.ctrlKey) {
                  e.preventDefault()
                  sendChat()
                }
              }}
            />
            <div className={s.leftToolBar}>
              <div className={`b-fx ${s.modeArr}`}>
                {/* 语音 */}
                <div className={s.operateIcon} style={{ display: currentRole?.ability?.uploadVoice ? 'block' : 'none' }}>
                  <SvgIcon
                    onClick={() => handleVoiceInput(recognitionRef)}
                    href={isRecording ? '#LiveCloud-znzs-yuyin' : '#LiveCloud-znzs-aikuozhan-yuyin'}
                    size='1.5rem'
                    fill='var(--primary-main)'
                  />
                </div>
                {
                  !hideModel && <div className={`b-fx ${s.modeBtn}`} onClick={(e) => handleClickModel(e, !anchorElModel)}>
                    <div >{currentModel ?? ''}</div>
                    <SvgIcon
                      href={anchorElModel ? '#LiveCloud-common-xiangshangjiantou2' : '#LiveCloud-common-xiangxiajiantou2'}
                      size='0.75rem'
                      className={s.arrowSvg}
                    />
                  </div>
                }
                <div className={`b-fx ${s.aiMoreList}`}>
                  {
                    textareaList.map((item, index) => {
                      return (
                        <div
                          key={index}
                          className={s.item}
                          onClick={() => handleChoseType(item.type)}
                        >
                          <div className={` ${s.itemName}`}>{item.name}</div>
                        </div>
                      )
                    })
                  }
                </div>
                <ModelPopper {...state} {...actions} />
              </div>
              {/* 以下是上传图片和文件的图标 */}
              {/* <div className={`b-fx ${s.operateIcon}`} onClick={(e) => handleOpenFile(e)}>
                <SvgIcon href='#LiveCloud-common-tianjia1' size='1.5rem' />
              </div> */}
              <div className={`b-fx ${s.operateIcon}`} style={{ display: (currentRole?.ability?.uploadImage || currentRole?.ability?.uploadVideo || currentRole?.ability?.uploadDocument) ? 'block' : 'none' }}>
                <SvgIcon href='#LiveCloud-znzs-aikuozhan-lianjie' fill='var(--dark-screen-svg-color,var(--primary-main))' size='1.5rem' onClick={() => document.getElementById('aiUploadFile').click()} />
                <input id='aiUploadFile' type='file' multiple accept={getAcceptTypes(currentRole?.ability)} onChange={(e) => handleUpload(e)} />
              </div>
              {/* <UploadPopper  {...state} {...actions} /> */}
              {/* 以下是发起会话或者是暂停图标 */}
              <div className='b-fx' style={{ display: thinkLoading && 'none' }} >
                <SvgIcon
                  href='#LiveCloud-znzs-fasong'
                  size='2rem'
                  onClick={() => {
                    sendChat()
                  }}
                />
              </div>
              <div className='b-fx' style={{ display: !thinkLoading && 'none' }} >
                <SvgIcon href='#LiveCloud-znzs-zhinengzhuli-zanting' size='1.5rem' onClick={() => handleStopGeneration()} />
              </div>
            </div>
          </div>
        </div>
      </div>
      {/* 底部弹窗 */}
      {i18ns && <BottomDrawer  {...state} {...actions} />}
    </>

  )
}