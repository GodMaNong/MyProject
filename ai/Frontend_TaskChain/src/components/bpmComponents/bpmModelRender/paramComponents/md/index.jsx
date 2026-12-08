import { useEffect, useRef } from 'react'
import { Controlled as CodeMirror } from 'react-codemirror2'
import 'codemirror/lib/codemirror.css'
import 'codemirror/mode/markdown/markdown'
import 'codemirror/theme/material.css'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { Prism as SyntaxHighlighter } from 'react-syntax-highlighter'
import { usePageUtils } from './mdPage.utils'
import { I18NS } from 'src/utils/i18ns'
import { ToolBar } from './toolBar'
import s from './mdPage.module.scss'

const { LazyPlugin, icons: { Icon, SvgIcon } } = livecloud

/** md插件 */
export function MD(props) {
  const { toSubmit, value } = props
  const editorRef = useRef(null)

  // 获取所有状态和操作函数
  const {
    state,
    actions
  } = usePageUtils({ ...props })

  const { fullscreen, preview, currentTileIndex, markdown, tocList, expand } = state
  const { scrollToTitle, setTocList, parseTocFromEditor, handleHeaderShortcut, handleChangeMarkDown, updateCursorPosition } = actions
  
  const headerKeyMap = {
    // Ctrl+1 一级标题
    'Ctrl-1': (editor) => handleHeaderShortcut(editor, 1, I18NS.LEVEL_TITLE),
    // Ctrl+2 二级标题
    'Ctrl-2': (editor) => handleHeaderShortcut(editor, 2, I18NS.SECOND_LEVEL_TITLE),
    // Ctrl+3 三级标题
    'Ctrl-3': (editor) => handleHeaderShortcut(editor, 3, I18NS.THIRD_LEVEL_TITLE),
    // 可以继续添加更多级别
    'Ctrl-4': (editor) => handleHeaderShortcut(editor, 4, I18NS.FOURTH_LEVEL_TITLE),
    'Ctrl-5': (editor) => handleHeaderShortcut(editor, 5, I18NS.FIFTH_LEVEL_TITLE),
    'Ctrl-6': (editor) => handleHeaderShortcut(editor, 6, I18NS.SIXTH_LEVEL_TITLE)
  }

  useEffect(() => {
    if (!props.value) return
    handleChangeMarkDown(props.value)
  }, [ props.value ])

  useEffect(() => {
    // 注册自定义快捷键
    if (editorRef.current) {
      const editor = editorRef.current.editor
      // 添加快捷键映射
      editor.addKeyMap(headerKeyMap)

      // 清理函数：移除快捷键映射
      return () => {
        editor.removeKeyMap(headerKeyMap)
      }
    }
  }, [])

  // 提交表单字段值
  useEffect(() => {
    toSubmit(markdown)
  }, [ markdown ])

  // 初始化编辑器 + 监听内容变化，实时更新目录
  useEffect(() => {
    const editor = editorRef.current?.editor
    if (!editor) return

    // 初始化编辑器配置（原有逻辑保留）
    editor.setOption('historyEventDelay', 100)

    // 首次加载时解析目录
    setTocList(parseTocFromEditor(editor))

    // 监听编辑器内容变化（每次输入/修改后重新解析目录）
    const contentChangeHandler = () => {
      setTocList(parseTocFromEditor(editor))
    }

    // 绑定CodeMirror的内容变化事件（CodeMirror核心事件：change）
    editor.on('change', contentChangeHandler)

    // 组件卸载时移除事件监听（避免内存泄漏）
    return () => {
      editor.off('change', contentChangeHandler)
    }
  }, [ editorRef ])

  return (
    <div className={`b-fx ${s.root} ${fullscreen && s.fullscreen}`}>
      <div
        className={s.menu}
        style={{ width: expand ? 150 : 0 }}
      >
        <div className={s.tocTitle}>{I18NS.DIRECTORY_NAVIGATION}</div>
        {
          tocList.length > 0 && <div className={`b-fx b-fx-col ${s.tocListContainer}`}>
            {tocList.map((item, index) => (
              <div
                key={item.id}
                // 根据标题层级设置缩进（核心：视觉区分层级）
                style={{ fontWeight: index === currentTileIndex && 550, paddingLeft: `calc(${(item.level - 1) * 8}px + var(--spacing))` }}
                className={s.tocItem}
                onClick={() => scrollToTitle(editorRef?.current?.editor, item.line, index)} // 点击定位
              >
                {item.title}
              </div>
            ))}
          </div>
        }
      </div>
      <div className={s.mdArea}>
        <div className={s.head}>
          <ToolBar {...actions} {...state} editorRef={editorRef} />
        </div>
        <div className={`b-fx ${s.content}`}>
          <div className={`b-fx ${s.textArea}`}>
            <CodeMirror
              ref={ref => editorRef.current = ref}
              // 确保传递正确的 value
              value={markdown || ''}
              options={{
                mode:              'markdown',
                lineNumbers:       true,
                lineWrapping:      true,
                autoCloseTags:     true,
                autoCloseBrackets: true,
                indentUnit:        2,
                smartIndent:       true,
                // 确保没有开启只读模式
                readOnly:          false,
                // 添加焦点相关配置
                focus:             true,
                // 确保光标可见
                cursorBlinkRate:   530,
                autofocus:         true // 基于状态控制聚焦
              }}
              // 修正 onBeforeChange 回调参数
              onBeforeChange={(editor, data, value) => {
                handleChangeMarkDown(value)
              }}
              // 跟踪光标位置变化
              onCursorActivity={(editor) => {
                updateCursorPosition(editor.getCursor())
              }}
            />
          </div>
          {
            preview && (
              <div className={s.preview}>
                <ReactMarkdown
                  remarkPlugins={[ remarkGfm ]}
                  components={{
                    // 自定义链接组件（带新标签页功能）
                    a: ({ node, href, children, ...props }) => {
                      const isExternal = href && (href.startsWith('http://') || href.startsWith('https://'))
                      return (
                        <a
                          href={href}
                          {...props}
                          target={isExternal ? '_blank' : undefined}
                          rel={isExternal ? 'noopener noreferrer' : undefined}
                        >
                          {children}
                        </a>
                      )
                    },

                    // 自定义图片组件（确保换行）
                    img: ({ node, src, alt, ...props }) => (
                      <img
                        src={src}
                        {...props}
                      />
                    ),

                    // 代码块样式保持不变
                    code: ({ node, inline, className, children, ...props }) => {
                      // 检查是否为代码块（有className或无inline标记）
                      const isCodeBlock = !inline || className

                      if (isCodeBlock) {
                        const match = /language-(\w+)/.exec(className || '')
                        const language = match ? match[1] : 'text' // 默认为纯文本

                        return (
                          <SyntaxHighlighter
                            language={language}
                            PreTag='div'
                            {...props}
                          >
                            {String(children).replace(/\n$/, '')}
                          </SyntaxHighlighter>
                        )
                      } else {
                        return (
                          <code className={className} {...props}>
                            {children}
                          </code>
                        )
                      }
                    }
                  }}
                >
                  {markdown}
                </ReactMarkdown>
              </div>
            )
          }
        </div>
      </div>
    </div>
  )
}