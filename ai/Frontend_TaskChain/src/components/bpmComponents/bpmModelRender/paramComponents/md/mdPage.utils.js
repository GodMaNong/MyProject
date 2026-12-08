import { useMemo } from 'react'

export function usePageUtils({ value }) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    /** 目录导航 */
    tocList:          [],
    /** 目录锚点 */
    tocAnchorEl:      null,
    /** 是否开启展开目录 */
    expand:           false,
    /** 是否开启预览 */
    preview:          false,
    /** 当前选中的标题索引 */
    currentTileIndex: null,
    /** 是否开启全屏 */
    fullscreen:       false,
    markdown:         value || '',
    /** 当前行位子*/
    cursorPos:        { line: 0, ch: 0 }
  })

  const { } = state

  const actions = useMemo(() => new class {

    /** 点击展开目录 */
    handleExpand = () => {
      const { expand } = getNewState()
      setState({
        expand: !expand
      })
    }

    /** 点击预览 */
    handlePreview = () => {
      const { preview } = getNewState()
      setState({
        preview: !preview
      })
    }

    /** 点击全屏 */
    handleFullscreen = () => {
      const { fullscreen } = getNewState()
      // 当处于弹窗内的时候点击全屏由于dialog里transform导致偏移所以要其去掉对应样式
      const dom = document.getElementsByClassName('lb-MuiDialog-container')
      if (dom && !fullscreen) {
        const dialog = dom?.[0]?.children[0]
        if (dialog) {
          dialog.style.transform = 'none'
        }
      }
      setState({
        fullscreen: !fullscreen
      })
    }

    /** 清除所有内容 */
    handleClear = () => {
      setState({
        markdown: ''
      })
    }

    // 辅助方法：更新光标位置状态（需要在编辑器中同步）
    updateCursorPosition = (newPos) => {
      // 在实际使用中，需要将光标位置存储到状态
      // 并在编辑器中通过相关方法同步（不同编辑器实现不同）
      setState({ cursorPos: newPos })
    };

    /** 修改markdown */
    handleChangeMarkDown = (value) => {
      setState({
        markdown: value
      })
    }

    /** 快捷键处理函数 */
    handleHeaderShortcut = (editor, level, defaultTitle) => {
      // 获取当前光标位置和选中文本
      const cursor = editor.getCursor()
      const selectedText = editor.getSelection()

      // 生成标题语法
      const headerSyntax = '#'.repeat(level) + ' '
      const headerContent = selectedText || defaultTitle
      const fullHeader = `${headerSyntax}${headerContent}\n`

      // 替换选中内容或当前行
      if (selectedText) {
        editor.replaceSelection(fullHeader)
      } else {
        const currentLine = editor.getLine(cursor.line)
        editor.replaceRange(
          fullHeader,
          { line: cursor.line, ch: 0 },
          { line: cursor.line, ch: currentLine.length }
        )
      }

      // 设置光标位置并保持焦点
      editor.setCursor({
        line: cursor.line,
        ch:   fullHeader.length
      })
      editor.focus()
    }

    /** 解析编辑器内容，提取标题生成目录数组 */
    parseTocFromEditor = (editor) => {
      if (!editor) return []

      const newTocList = []
      const totalLines = editor.lineCount() // 获取编辑器总行数

      // 遍历每一行，匹配Markdown标题格式（# 开头）
      for (let lineNum = 0; lineNum < totalLines; lineNum++) {
        const lineContent = editor.getLine(lineNum).trim() // 获取当前行内容并去空格
        const titleMatch = lineContent.match(/^(#{1,6})\s+(.*)/) // 正则匹配：1-6个# + 空格 + 标题文本

        if (titleMatch) {
          const level = titleMatch[1].length // 标题层级（#数量）
          const titleText = titleMatch[2] // 标题文本

          // 过滤空标题，避免无效目录项
          if (titleText) {
            newTocList.push({
              id:    `${level}-${lineNum}`, // 唯一ID（层级+行号，避免重复）
              level, // 标题层级（1-6）
              title: titleText, // 标题文本
              line:  lineNum // 标题所在行号（核心：用于后续定位）
            })
          }
        }
      }

      return newTocList
    }

    /** 目录生成 */
    setTocList = (tocList) => {
      setState({
        tocList,
        currentTileIndex: tocList?.length - 1
      })
    }

    /** 点击目录项，定位到对应标题行 */
    scrollToTitle = (editor, lineNum, index) => {
      if (!editor) return

      // 步骤1：关闭目录Popover
      setState({
        tocAnchorEl: null
      })

      // 步骤2：设置光标到标题行的开头（视觉聚焦）
      editor.setCursor({ line: lineNum, ch: 0 })

      // 步骤3：滚动编辑器，使标题行居中显示（CodeMirror内置方法）
      editor.scrollIntoView(
        { line: lineNum, ch: 0 }, // 目标位置（标题行开头）
        {
          line: 0.5, // 垂直对齐：0=顶部，0.5=居中，1=底部
          ch:   0 // 水平对齐：0=左侧
        }
      )

      // 步骤4：聚焦编辑器（提升交互体验）
      editor.focus()
      setState({
        currentTileIndex: index
      })
    }

  }, [])

  return {
    state,
    actions
  }
}