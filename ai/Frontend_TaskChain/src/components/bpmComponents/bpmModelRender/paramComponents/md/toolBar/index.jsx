import { useEffect, useState } from 'react'
import { Popover, Tooltip } from '@livebos/ui'
import { I18NS } from 'src/utils/i18ns'
import s from './toolBar.module.scss'

const { icons: { SvgIcon } } = livecloud

export function ToolBar({
  fullscreen,
  preview,
  expand,
  handleExpand,
  handlePreview,
  handleFullscreen,
  handleClear,
  editorRef,
  handleHeaderShortcut
}) {
  const [ anchorEl, setAnchorEl ] = useState(null)

  const titleArr = [ { level: 1, title: I18NS.LEVEL_TITLE }, { level: 2, title: I18NS.SECOND_LEVEL_TITLE }, { level: 3, title: I18NS.THIRD_LEVEL_TITLE }, { level: 4, title: I18NS.FOURTH_LEVEL_TITLE }, { level: 5, title: I18NS.FIFTH_LEVEL_TITLE }, { level: 6, title: I18NS.SIXTH_LEVEL_TITLE } ]

  const handleOpenTitle = (e) => {
    setAnchorEl(e.currentTarget)
  }

  // 在组件初始化时调用自动递增设置
  useEffect(() => {
    const editor = editorRef.current?.editor
    if (editor) {
      // 初始化编辑器配置
      editor.setOption('historyEventDelay', 100)
      // 启用有序列表自动递增功能
      toolbarActions.setupListAutoIncrement()
    }
  }, [])

  // 工具栏功能实现
  const toolbarActions = {
    // 基础操作
    undo:         () => editorRef.current?.editor.undo(),
    redo:         () => editorRef.current?.editor.redo(),
    clearContent: () => {
      handleClear()
      editorRef.current?.editor.setValue('')
    },
    // 插入标题
    insertTitle: (item) => {
      const editor = editorRef.current?.editor
      if (!editor) return
      handleHeaderShortcut(editor, item.level, item.title)
    },
    // 文本格式
    insertBold:          () => applyFormat('**'),
    insertItalic:        () => applyFormat('*'),
    insertStrikethrough: () => applyFormat('~~'), // 删除线

    // 引用
    insertQuote: () => {
      const editor = editorRef.current?.editor
      if (!editor) return

      const cursor = editor.getCursor()
      const currentLine = editor.getLine(cursor.line)
      const isQuoteLine = currentLine.trimStart().startsWith('>')

      if (isQuoteLine) {
        // 移除引用标记
        const contentWithoutQuote = currentLine.replace(/^\s*>\s*/, '')
        editor.replaceRange(
          contentWithoutQuote,
          { line: cursor.line, ch: 0 },
          { line: cursor.line, ch: currentLine.length }
        )
        editor.setCursor({ line: cursor.line, ch: contentWithoutQuote.length })
      } else {
        // 添加引用标记
        const newLine = `> ${currentLine || I18NS.PAGE_QUOTE}`
        editor.replaceRange(
          newLine,
          { line: cursor.line, ch: 0 },
          { line: cursor.line, ch: currentLine.length }
        )
        editor.setCursor({ line: cursor.line, ch: newLine.length })
      }

      editor.focus()
    },

    // 无序列表
    insertUnorderedList: () => insertList('-'),
    // 有序列表
    insertOrderedList:   () => {
      const editor = editorRef.current?.editor
      if (!editor) return

      const cursor = editor.getCursor()
      const selectedText = editor.getSelection()
      const currentLine = editor.getLine(cursor.line).trim()

      // 处理选中的文本（批量生成列表）
      if (selectedText) {
        const orderedListContent = selectedText
          .split('\n')
          .map((line, index) => `${index + 1}. ${line}`)
          .join('\n')
        editor.replaceSelection(orderedListContent)
      } else {
        // 处理单行插入
        const orderedListItem = currentLine
          ? `1. ${currentLine}`
          : '1. 列表项'

        editor.replaceRange(
          orderedListItem,
          { line: cursor.line, ch: 0 },
          { line: cursor.line, ch: currentLine.length }
        )
        editor.setCursor({ line: cursor.line, ch: '1. '.length })
      }

      editor.focus()
    },
    // 监听回车事件，实现有序列表自动递增
    setupListAutoIncrement: () => {
      const editor = editorRef.current?.editor
      if (!editor) return

      editor.on('keydown', (cm, event) => {
        if (event.key !== 'Enter') return

        const cursor = cm.getCursor()
        const currentLine = cm.getLine(cursor.line)

        // 正则匹配有序列表项（提取序号和内容）
        // 分组1：序号数字，分组2：内容部分（含前后空格）
        const listMatch = currentLine.match(/^(\s*)(\d+)\. (.*)$/)

        if (listMatch) {
          // 解构匹配结果：缩进空格、当前序号、内容
          const [ , indent, currentNumberStr, content ] = listMatch
          const currentNumber = parseInt(currentNumberStr, 10)

          // 核心判断：如果列表项内容为空（仅序号），则停止自动递增
          if (content.trim() === '') {
            // 恢复默认回车行为（插入空行，不生成序号）
            return
          }

          // 内容不为空时，正常递增序号
          event.preventDefault()
          const nextNumber = currentNumber + 1

          // 插入换行和下一个序号（保留缩进）
          cm.replaceSelection(`\n${indent}${nextNumber}. `)

          // 调整光标位置到新序号后面
          const newCursorPos = {
            line: cursor.line + 1,
            ch:   `${indent}${nextNumber}. `.length
          }
          cm.setCursor(newCursorPos)
        }
      })
    },

    // 代码块
    insertCodeBlock: () => {
      const editor = editorRef.current?.editor
      if (!editor) return

      const selectedText = editor.getSelection() || I18NS.CODE_CONTENT
      const codeBlock = '```javascript\n' + selectedText + '\n```\n'
      editor.replaceSelection(codeBlock)
      editor.focus()
    },

    // 表格
    insertTable: () => {
      const table = `| ${I18NS.TABLE_HEADER1} | ${I18NS.TABLE_HEADER2} | ${I18NS.TABLE_HEADER3} |\n| --- | --- | --- |\n| ${I18NS.PAGE_CONTENT1} | ${I18NS.PAGE_CONTENT2} | ${I18NS.PAGE_CONTENT3} |\n`
      insertContent(table)
    },

    // 分割线
    insertHorizontalRule: () => insertContent('\n------------------------\n'),

    // 插入链接
    insertLink: () => {
      const selectedText = getSelectedText() || I18NS.LINK_TEXT
      insertContent(`[${selectedText}](http://)\n`)
    },

    // 插入图片
    insertImage: () => {
      const selectedText = getSelectedText() || I18NS.IMAGE_DESCRIPTION
      insertContent(`![${selectedText}](http://)\n`)
    }
  }

  // 辅助函数：获取选中文本
  const getSelectedText = () => {
    return editorRef.current?.editor.getSelection() || ''
  }

  // 辅助函数：插入内容并保持光标位置
  const insertContent = (content) => {
    const editor = editorRef.current?.editor
    if (!editor) return

    editor.replaceSelection(content)
    editor.focus()
  }

  // 辅助函数：应用对称格式（如**bold**）
  const applyFormat = (wrapper) => {
    const editor = editorRef.current?.editor
    if (!editor) return

    const selectedText = getSelectedText()
    const replacement = selectedText
      ? `${wrapper}${selectedText}${wrapper}`
      : `${wrapper}${getDefaultText(wrapper)}${wrapper}`

    editor.replaceSelection(replacement)
    editor.focus()
  }

  // 辅助函数：插入列表
  const insertList = (prefix) => {
    const editor = editorRef.current?.editor
    if (!editor) return

    const cursor = editor.getCursor()
    const currentLine = editor.getLine(cursor.line)
    const newLine = currentLine
      ? `${prefix} ${currentLine}`
      : `${prefix} ${I18NS.LIST_ITEM}`

    editor.replaceRange(newLine, { line: cursor.line, ch: 0 }, { line: cursor.line, ch: currentLine.length })
    editor.setCursor({ line: cursor.line, ch: newLine.length })
    editor.focus()
  }

  // 辅助函数：获取默认文本
  const getDefaultText = (wrapper) => {
    const map = {
      '**': I18NS.PAGE_BOLD,
      '*':  I18NS.PAGE_ITALIC,
      '~~': I18NS.PAGE_STRIKETHROUGH
    }
    return map[wrapper] || ''
  }

  return (
    <div className={`b-fx ${s.root}`}>
      <div className={`b-fx ${s.leftToolBar}`}>
        <div className={s.partOne}>
          <Tooltip arrow title={I18NS.PAGE_UNDO}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.undo()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-undo' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_REDO}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.redo()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-redo' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_CLEAR}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.clearContent()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-clean' size='1rem' />
            </div>
          </Tooltip>
        </div>
        <div className={s.partTwo}>
          <Tooltip arrow title={I18NS.PAGE_TITLE}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcons}`}
              onClick={handleOpenTitle}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-heading' size='1rem' />
              <SvgIcon fill='#E5EAF3' href='#LiveCloud-common-xiangxiajiantou2' size='1rem' />
            </div>
          </Tooltip>
          <Popover
            open={Boolean(anchorEl)}
            anchorEl={anchorEl}
            className={s.bpmPopover}
            onClose={() => setAnchorEl(null)}
            anchorOrigin={{
              vertical:   'bottom',
              horizontal: 'left'
            }}
            transformOrigin={{
              vertical:   'top',
              horizontal: 'left'
            }}
          >
            {
              titleArr.map(item => (
                <div className={s.mdToolTipPopoverItem} key={item.level} onClick={() => toolbarActions.insertTitle(item)}>
                  {item.title}
                </div>
              ))
            }
          </Popover>
          <Tooltip arrow title={I18NS.PAGE_BOLD}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertBold()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-bold' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_ITALIC}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertItalic()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-italic' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_STRIKETHROUGH}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertStrikethrough()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-strikethrough' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_QUOTE}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertQuote()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-quotes' size='1rem' />
            </div>
          </Tooltip>
        </div>
        <div className={s.partThree}>
          <Tooltip arrow title={I18NS.UNORDERED_LIST}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertUnorderedList()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-list-disorder' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.ORDERED_LIST}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertOrderedList()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-list-order' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.PAGE_TABLE}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertTable()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-table' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.HORIZONTAL_RULE}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertHorizontalRule()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-remove-minus' size='1rem' />
            </div>
          </Tooltip>
        </div>
        <div className={s.partFour}>
          <Tooltip arrow title={I18NS.INSERT_LINK}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertLink()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-link' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.IMAGE_LINK}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertImage()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-img' size='1rem' />
            </div>
          </Tooltip>
          <Tooltip arrow title={I18NS.CODE_BLOCK}>
            <div
              className={`b-fx b-j-c ${s.mdToolTipIcon}`}
              onClick={() => toolbarActions.insertCodeBlock()}
            >
              <SvgIcon fill='#E5EAF3' href='#Edit-bjq-code-inline' size='1rem' />
            </div>
          </Tooltip>
        </div>
      </div>
      <div className={`b-fx ${s.rightToolBar}`}>
        <Tooltip arrow title={preview ? I18NS.CLOSE_PREVIEW : I18NS.PAGE_PREVIEW}>
          <div
            className={`b-fx b-j-c ${s.mdToolTipIcon} ${preview && s.mdToolTipIconActive}`}
            onClick={handlePreview}
          >
            <SvgIcon fill='#E5EAF3' href='#Edit-bjq-view' size='1rem' />
          </div>
        </Tooltip>
        <Tooltip arrow title={expand ? I18NS.CLOSE_DIRECTORY_NAVIGATION : I18NS.DIRECTORY_NAVIGATION}>
          <div
            className={`b-fx b-j-c ${s.mdToolTipIcon} ${expand && s.mdToolTipIconActive}`}
            onClick={handleExpand}
          >
            <SvgIcon fill='#E5EAF3' href='#Edit-bjq-layer' size='1rem' />
          </div>
        </Tooltip>
        <Tooltip arrow title={fullscreen ? I18NS.EXIT_FULLSCREEN : I18NS.PAGE_FULLSCREEN}>
          <div
            className={`b-fx b-j-c ${s.mdToolTipIcon} ${fullscreen && s.mdToolTipIconActive}`}
            onClick={handleFullscreen}
          >
            <SvgIcon fill='#E5EAF3' href={fullscreen ? '#Edit-bjq-shrink' : '#Edit-bjq-expand'} size='1rem' />
          </div>
        </Tooltip>
      </div>
    </div>
  )
}
